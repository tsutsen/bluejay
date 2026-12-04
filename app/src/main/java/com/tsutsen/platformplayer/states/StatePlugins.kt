package com.tsutsen.platformplayer.states

import com.tsutsen.platformplayer.states.*
import android.content.Context
import com.tsutsen.platformplayer.R
import com.tsutsen.platformplayer.Settings
import com.tsutsen.platformplayer.UIDialogs
import com.tsutsen.platformplayer.api.http.ManagedHttpClient
import com.tsutsen.platformplayer.api.media.platforms.js.JSClient
import com.tsutsen.platformplayer.api.media.platforms.js.SourceAuth
import com.tsutsen.platformplayer.api.media.platforms.js.SourceCaptchaData
import com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginConfig
import com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginDescriptor
import com.tsutsen.platformplayer.logging.Logger
import com.tsutsen.platformplayer.auth.LoginDialog
import com.tsutsen.platformplayer.states.StateApp
import com.tsutsen.platformplayer.models.ImageVariable
import com.tsutsen.platformplayer.stores.FragmentedStorage
import com.tsutsen.platformplayer.stores.PluginIconStorage
import com.tsutsen.platformplayer.stores.PluginScriptsDirectory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/***
 * Used to maintain plugin settings and configs
 */
class StatePlugins {
    private val TAG = "StatePlugins";

    private val FORCE_REINSTALL_EMBEDDED = false;
    private var _isFirstEmbedUpdate = true;

    private val _pluginScripts = FragmentedStorage.getDirectory<PluginScriptsDirectory>();
    private var _plugins = FragmentedStorage.storeJson<SourcePluginDescriptor>("plugins")
        .load();
    private val iconsDir = FragmentedStorage.getDirectory<PluginIconStorage>();


    private val _syncObject = Object()
    private var _embeddedSources: Map<String, String>? = null
    private var _embeddedSourcesDefault: List<String>? = null
    private var _sourcesUnderConstruction: Map<String, ImageVariable>? = null

    private var _updatesAvailableMap: HashSet<String> = hashSetOf();

    private val _isUpdating: HashSet<String> = hashSetOf();

    // Plugin ids with an unsigned-config heal in flight (see healUnsignedFromSource).
    private val _healingIds: HashSet<String> = hashSetOf();

    fun getPluginIconOrNull(id: String): ImageVariable? {
        if(iconsDir.hasIcon(id))
            return iconsDir.getIconBinary(id);
        return null;
    }

    /**
     * File URI of the plugin's stored icon — both embedded and remote
     * plugins store their icon binary in [iconsDir] on install, so this
     * is the single source for rendering plugin icons. null when the
     * plugin has no stored icon.
     */
    fun getPluginIconUriOrNull(id: String): String? {
        if(!iconsDir.hasIcon(id))
            return null;
        return android.net.Uri.fromFile(iconsDir.getFileReference(id)).toString();
    }

    fun reloadPluginFile(){
        _plugins = FragmentedStorage.storeJson<SourcePluginDescriptor>("plugins")
            .load();
        dedupePlugins();
    }

    /**
     * Repair pass for duplicate plugin store entries (same config id stored
     * more than once — concurrent installs can interleave delete+save): keep
     * the signed descriptor when there is one, else the newest, delete the
     * rest. Without this the "Duplicate plugin ids detected" warning re-fires
     * on every client update.
     */
    private fun dedupePlugins() {
        val items = _plugins.getItems();
        val byId = items.groupBy { it.config.id };
        for ((_, group) in byId) {
            if (group.size <= 1) continue;
            val keeper = group.firstOrNull { !it.config.scriptSignature.isNullOrBlank() }
                ?: group.maxByOrNull { it.config.version }
                ?: group.first();
            for (entry in group) {
                if (entry !== keeper)
                    _plugins.delete(entry);
            }
            _plugins.save(keeper);
            Logger.i(TAG, "Deduped plugin [${keeper.config.id}] ${keeper.config.name}: kept v${keeper.config.version}" +
                (if (keeper.config.scriptSignature.isNullOrBlank()) " (unsigned)" else " (signed)") +
                ", removed ${group.size - 1}");
        }
    }

    fun isUpdating(id: String): Boolean{
        synchronized(_isUpdating){
            return _isUpdating.contains(id);
        }
    }
    fun setIsUpdating(id: String, value: Boolean){
        synchronized(_isUpdating){
            if(value && !_isUpdating.contains(id)) {
                Logger.i(TAG, "PLUGIN [${id}] UPDATING");
                _isUpdating.add(id);
            }
            if(!value && _isUpdating.contains(id)) {
                Logger.i(TAG, "PLUGIN [${id}] NOT UPDATING");
                _isUpdating.remove(id);
            }
        }
    }
    suspend fun whileUpdating(id: String, handle: suspend ()->Unit){
        try {
            setIsUpdating(id, true);
            handle();
        }
        finally {
            setIsUpdating(id, false);
        }
    }
    fun clearUpdating(){
        synchronized(_isUpdating) {
            _isUpdating.clear();
        }
    }


    suspend fun checkForUpdates(): List<Pair<SourcePluginConfig, SourcePluginConfig>> = withContext(Dispatchers.IO) {
        var configs = mutableListOf<Pair<SourcePluginConfig, SourcePluginConfig>>()
        val updatesAvailableFor = hashSetOf<String>()
        // Only ENABLED plugins: updating a disabled plugin wastes network
        // and tears down/installs a runtime nobody is using. Disabled
        // plugins get checked when they are enabled (PluginBrowserScene).
        for (availableClient in EnabledClientResolver.enabledClients().filter { it is JSClient && it.descriptor.appSettings.checkForUpdates }) {
            if (availableClient !is JSClient) {
                continue
            }

            // One source's network failure must not abort the other plugins'
            // checks (the old blanket try/catch is now per plugin).
            val newConfig =
                try {
                    checkForUpdates(availableClient.config)
                } catch (e: Throwable) {
                    Logger.e(TAG, "Failed to check updates for [${availableClient.config.name}].", e)
                    null
                }
            if (newConfig != null) {
                configs.add(Pair(availableClient.config, newConfig));
                updatesAvailableFor.add(availableClient.config.id)
            }
        }

        _updatesAvailableMap = updatesAvailableFor
        return@withContext configs;
    }
    suspend fun checkForUpdates(c: SourcePluginConfig): SourcePluginConfig? = withContext(Dispatchers.IO) {
        val sourceUrl = c.sourceUrl ?: return@withContext null;

        Logger.i(TAG, "Check for source updates '${c.name}'.");

        // AdGuard VPN / flaky Wi-Fi regularly drops the first connection to
        // the plugin CDN (the same URL succeeds on the next attempt), so a
        // single timeout made the UI claim the check failed. Retry transport
        // failures a few times; HTTP 4xx and parse errors are not retried.
        var lastError: Throwable? = null
        for (attempt in 1..3) {
            try {
                val response = ManagedHttpClient.shared.get(sourceUrl);
                Logger.i(TAG, "Downloading source config '$sourceUrl' (attempt $attempt).");

                if (!response.isOk || response.body == null) {
                    val code = response.code;
                    response.close();
                    val error = IllegalStateException("Update check failed ($code)");
                    if (code in 400..499)
                        throw error;
                    lastError = error;
                } else {
                    val configJson = response.body.string();
                    Logger.i(TAG, "Downloaded source config ($sourceUrl):\n${configJson}");

                    val config = SourcePluginConfig.fromJson(configJson);
                    if (config.version <= c.version) {
                        return@withContext null;
                    }

                    Logger.i(TAG, "Update is available (config.version=${config.version}, source.config.version=${c.version}).");
                    return@withContext config;
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e;
            } catch (e: java.io.IOException) {
                lastError = e;
                Logger.w(TAG, "Update check attempt $attempt/3 failed: ${e.message}");
                if (attempt < 3) delay(600L * attempt);
            }
        }

        throw lastError ?: IllegalStateException("Update check failed");
    }
    fun hasUpdateAvailable(c: SourcePluginConfig): Boolean {
        val updatesAvailableMap = _updatesAvailableMap
        synchronized(updatesAvailableMap) {
            return updatesAvailableMap.contains(c.id)
        }
    }
    fun clearUpdateAvailable(c: SourcePluginConfig) {
        val updatesAvailableMap = _updatesAvailableMap
        synchronized(updatesAvailableMap) {
            updatesAvailableMap.remove(c.id)
        }
    }





    fun loginPlugin(context: Context, id: String, afterLogin: ()->Unit): Boolean {
        val descriptor = getPlugin(id) ?: return false;
        val config = descriptor.config;

        if(config.authentication == null)
            return false;

        LoginDialog.showLogin(config) { result ->

            if(result == null)
                return@showLogin;
            try {
                StatePlugins.instance.setPluginAuth(config.id, result as? com.tsutsen.platformplayer.api.media.platforms.js.SourceAuth);
            } catch (e: Throwable) {
                StateApp.instance.scopeOrNull?.launch(Dispatchers.Main) {
                    UIDialogs.showGeneralErrorDialog(context, "Failed to set plugin authentication (loginPlugin)", e)
                }
                Logger.e("StatePlugins", "Failed to set plugin authentication (loginPlugin)", e)
                return@showLogin
            }

            StateApp.instance.scope.launch(Dispatchers.IO) {
                StatePlatform.instance.reloadClient(context, id) {
                    afterLogin.invoke();
                }
            }
        };
        return true;
    }


    private fun getResourceIdFromString(resourceName: String, c: Class<*> = R.drawable::class.java): Int? {
        return try {
            val idField = c.getDeclaredField(resourceName)
            idField.getInt(idField)
        } catch (exception: Exception) {
            null
        }
    }

    private fun ensureSourcesConfigLoaded(context: Context) {
        if (_embeddedSources != null && _embeddedSourcesDefault != null && _sourcesUnderConstruction != null) {
            return
        }

        val inputStream = context.resources.openRawResource(R.raw.plugin_config)
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        val config = Json.decodeFromString<PluginConfig>(jsonString)

        _embeddedSources = config.SOURCES_EMBEDDED
        _embeddedSourcesDefault = config.SOURCES_EMBEDDED_DEFAULT
        _sourcesUnderConstruction = config.SOURCES_UNDER_CONSTRUCTION.mapNotNull {
            val imageVariable = getResourceIdFromString(it.value)?.let { ImageVariable.fromResource(it) } ?: return@mapNotNull null
            Pair(it.key, imageVariable)
        }.toMap()

        Logger.i(TAG, "ensureSourcesConfigLoaded _embeddedSources:\n${_embeddedSources!!.map { "   { ${it.key}: ${it.value} }" }.joinToString("\n")}")
        Logger.i(TAG, "ensureSourcesConfigLoaded _embeddedSourcesDefault:\n${_embeddedSourcesDefault!!.map { "   ${it}" }.joinToString("\n")}")
        Logger.i(TAG, "ensureSourcesConfigLoaded _sourcesUnderConstruction:\n${_sourcesUnderConstruction!!.map { "   { ${it.key}: ${it.value} }" }.joinToString("\n")}")
    }

    fun getEmbeddedSources(context: Context): Map<String, String> {
        synchronized(_syncObject) {
            ensureSourcesConfigLoaded(context)
            return _embeddedSources!!
        }
    }
    fun getEmbeddedSourcesDefault(context: Context): List<String> {
        synchronized(_syncObject) {
            ensureSourcesConfigLoaded(context)
            return _embeddedSourcesDefault!!
        }
    }
    fun getSourcesUnderConstruction(context: Context): Map<String, ImageVariable> {
        synchronized(_syncObject) {
            ensureSourcesConfigLoaded(context)
            return _sourcesUnderConstruction!!
        }
    }


    suspend fun reinstallEmbeddedPlugins(context: Context) {
        for(embedded in getEmbeddedSources(context))
            instance.deletePlugin(embedded.key);
        StatePlatform.instance.updateAvailableClients(context);
    }
    fun updateEmbeddedPlugins(context: Context, subset: List<String>? = null, force: Boolean = false) {
        for(embedded in getEmbeddedSources(context).filter { subset == null || subset.contains(it.key) }) {
            // A heal owns this plugin until it finishes (it deletes and
            // recreates the store entry); touching it here would race with it.
            val healing = synchronized(_healingIds) { _healingIds.contains(embedded.key) }
            if (healing) continue
            val embeddedConfig = getEmbeddedPluginConfig(context, embedded.value);
            if(embeddedConfig != null) {
                val existing = getPlugin(embedded.key);
                // An UNSIGNED embedded config must never replace a SIGNED
                // installed plugin: the embedded copies in the repo are signed
                // only on FUTO's deploy server, so shipping a newer pin (e.g.
                // Youtube v367 unsigned vs installed v366 signed) silently
                // downgraded the plugin to unsigned — isOfficialAuthor() went
                // false, the gated Browser package disappeared, the plugin's
                // BotGuard fell back to the in-V8 minter and YouTube rejected
                // every po token (SABR "attestation required", no media).
                // Only a SIGNED embedded config may overwrite a signed install.
                val embeddedIsSigned = !embeddedConfig.scriptSignature.isNullOrBlank();
                val existingIsSigned = existing != null && !existing.config.scriptSignature.isNullOrBlank();
                if (existing != null && existingIsSigned && !embeddedIsSigned) {
                    if(_isFirstEmbedUpdate)
                        Logger.i(TAG, "Embedded plugin [${existing.config.id}] ${existing.config.name} skipped: installed v${existing.config.version} is signed, embedded v${embeddedConfig.version} is not");
                }
                else if (existing != null && !existingIsSigned && !embeddedIsSigned && existing.config.sourceUrl != null) {
                    // Already-poisoned installs (the unsigned embedded plugin
                    // replaced a signed one before this guard existed): quietly
                    // re-fetch the signed config from the plugin's sourceUrl.
                    healUnsignedFromSource(context, existing.config.sourceUrl!!, existing.config.id, existing.config.version)
                }
                else if(existing == null || (existing.config.version < embeddedConfig.version || (force || FORCE_REINSTALL_EMBEDDED))) {
                    val wasMissing = existing == null
                    if (existing != null)
                        Logger.i(TAG, "Outdated Embedded plugin [${existing.config.id}] ${existing.config.name} (${existing.config.version} < ${embeddedConfig.version}), reinstalling");
                    else
                        Logger.i(TAG, "Embedded plugin nog installed [${embeddedConfig.id}] ${embeddedConfig.name} (${embeddedConfig.version}), installing");
                    installEmbeddedPlugin(context, embedded.value)
                    // First launch installs the UNSIGNED embedded copy. Start
                    // the signed remote update immediately for the default
                    // source(s) — currently YouTube — instead of waiting for
                    // the next update pass, so the plugin is usable straight
                    // away. Other embedded plugins are healed by the normal
                    // pass, avoiding a first-launch download burst.
                    val isDefaultSource = _embeddedSourcesDefault?.contains(embedded.key) == true
                    if (wasMissing && isDefaultSource) {
                        val justInstalled = getPlugin(embedded.key)?.config
                        if (justInstalled != null &&
                            justInstalled.scriptSignature.isNullOrBlank() &&
                            !justInstalled.sourceUrl.isNullOrBlank()
                        ) {
                            Logger.i(TAG, "Fresh embedded plugin [${justInstalled.id}] ${justInstalled.name} v${justInstalled.version} is unsigned; updating from ${justInstalled.sourceUrl} in the background");
                            healUnsignedFromSource(context, justInstalled.sourceUrl!!, justInstalled.id, justInstalled.version)
                        }
                    }
                }
                else if(existing != null && _isFirstEmbedUpdate) {
                    Logger.i(TAG, "Embedded plugin [${existing.config.id}] ${existing.config.name}, up to date (${existing.config.version} >= ${embeddedConfig.version})");
                }
            }
        }
        _isFirstEmbedUpdate = false;
    }
    fun installMissingEmbeddedPlugins(context: Context) {
        for(embedded in getEmbeddedSources(context)) {
            // A heal is deleting/recreating this plugin right now — the store
            // briefly has no entry, and reinstalling the (unsigned) embedded
            // copy here would clobber the signed config the heal is fetching.
            // That race left fresh installs on the embedded version forever
            // (Youtube 367 while the deploy server already had 380).
            val healing = synchronized(_healingIds) { _healingIds.contains(embedded.key) }
            if (healing) continue
            // Read live per item: the store changes underneath concurrent
            // install/heal passes, so a snapshot taken up front goes stale.
            if(getPlugin(embedded.key) == null) {
                Logger.i(TAG, "Installing missing embedded plugin [${embedded.key}] ${embedded.value}, deleting and reinstalling");
                val success = instance.installEmbeddedPlugin(context, embedded.value, embedded.key);
                if(!success)
                    Logger.i(TAG, "Failed to install embedded plugin [${embedded.key}]: ${embedded.value}");
            }
        }
    }
    fun getEmbeddedPluginConfig(context: Context, assetConfigPath: String): SourcePluginConfig? {
        val configJson = StateAssets.readAsset(context, assetConfigPath) ?: return null;
        return SourcePluginConfig.fromJson(configJson, "");
    }
    fun getEmbeddedPluginConfigFromID(context: Context, pluginId: String): SourcePluginConfig? {
        val embedded = getEmbeddedSources(context);
        if(!embedded.containsKey(pluginId))
            return null;
        return getEmbeddedPluginConfig(context, embedded[pluginId]!!);
    }

    /**
     * Quiet re-install of an unsigned plugin from its [sourceUrl], used to
     * heal installs that the (now-guarded) embedded replacement downgraded to
     * an unsigned config — see [updateEmbeddedPlugins]. No dialogs: failures
     * only log and are retried on the next update pass.
     */
    private fun healUnsignedFromSource(context: Context, sourceUrl: String, pluginId: String, currentVersion: Int) {
        // Serialize heals per plugin: concurrent update passes would otherwise
        // interleave deletePlugin/createPlugin and duplicate store entries
        // ("Duplicate plugin ids detected" loop).
        synchronized(_healingIds) {
            if (!_healingIds.add(pluginId)) return;
        }
        val scope = StateApp.instance.scopeOrNull ?: run {
            synchronized(_healingIds) { _healingIds.remove(pluginId) };
            return;
        };
        scope.launch(Dispatchers.IO) {
            try {
                Logger.i(TAG, "Healing unsigned plugin [$pluginId] v$currentVersion from [$sourceUrl]");
                val config = requestConfig(sourceUrl);
                if (config.id != pluginId) {
                    Logger.w(TAG, "Heal source config id mismatch [${config.id} != $pluginId]");
                    return@launch;
                }
                if (config.scriptSignature.isNullOrBlank()) {
                    Logger.i(TAG, "Heal source config for [$pluginId] is unsigned too; leaving as is");
                    return@launch;
                }
                if (config.version < currentVersion) {
                    // The signed source is older than the active unsigned copy
                    // (e.g. embedded 367 > published 366) — still prefer the
                    // signed one: it keeps the Browser package and botguard.
                    Logger.i(TAG, "Healing [$pluginId] with older signed v${config.version} over unsigned v$currentVersion");
                }
                val scriptResp = ManagedHttpClient.shared.get(config.absoluteScriptUrl);
                if (!scriptResp.isOk) {
                    scriptResp.close();
                    Logger.w(TAG, "Heal script fetch failed [${scriptResp.code}] for [$pluginId]");
                    return@launch;
                }
                val script = scriptResp.body?.string();
                if (script.isNullOrEmpty()) {
                    Logger.w(TAG, "Heal script empty for [$pluginId]");
                    return@launch;
                }
                val icon = config.absoluteIconUrl?.let { absIconUrl ->
                    try {
                        val iconResp = ManagedHttpClient.shared.get(absIconUrl);
                        if (iconResp.isOk) iconResp.body?.byteStream()?.use { it.readBytes() } else null
                    } catch (ex: Throwable) { null }
                };
                val failure = createPlugin(config, script, icon, true);
                if (failure != null)
                    Logger.w(TAG, "Heal install failed for [$pluginId]", failure);
                else
                    Logger.i(TAG, "Healed plugin [$pluginId] to signed v${config.version}");
                StatePlatform.instance.updateAvailableClients(context);
            } catch (ex: Throwable) {
                Logger.w(TAG, "Heal failed for [$pluginId]", ex);
            } finally {
                synchronized(_healingIds) { _healingIds.remove(pluginId) };
            }
        }
    }

    fun installEmbeddedPlugin(context: Context, assetConfigPath: String, id: String? = null): Boolean {
        try {
            val configJson = StateAssets.readAsset(context, assetConfigPath) ?:
                throw IllegalStateException("Plugin config asset [${assetConfigPath}] not found");
            val config = SourcePluginConfig.fromJson(configJson, "");
            if(id != null && config.id != id)
                throw IllegalStateException("Attempted to install embedded plugin with different id [${config.id}]");

            val script = StateAssets.readAssetRelative(context, assetConfigPath, config.scriptUrl);
            if(script.isNullOrEmpty())
                throw IllegalStateException("Plugin script asset [${config.scriptUrl}] could not be found in assets");

            val icon = if(!config.iconUrl.isNullOrEmpty())
                StateAssets.readAssetBinRelative(context, assetConfigPath, config.iconUrl);
            else null;

            //config.version = config.version - 1;
            //createPlugin returns failures instead of throwing — surface them so
            //embedded install failures are visible (and retried) instead of silent.
            createPlugin(config, script, icon, true)?.let { throw it };
            return true;
        }
        catch(ex: Throwable) {
            Logger.e(TAG, "Exception installing embedded plugin", ex);
            return false;
        }
    }
    fun installPlugins(context: Context, scope: CoroutineScope, sourceUrls: List<String>, assumeReinstall: Boolean = false, handler: ((Boolean) -> Unit)? = null) {
        if(sourceUrls.isEmpty()) {
            handler?.invoke(true);
            return;
        }
        installPlugin(context, scope, sourceUrls[0], assumeReinstall) {
           installPlugins(context, scope, sourceUrls.drop(1), assumeReinstall, handler);
        }
    }
    fun requestConfig(sourceUrl: String): SourcePluginConfig {
        val configResp = ManagedHttpClient.shared.get(sourceUrl);
        if(!configResp.isOk)
            throw IllegalStateException("Failed request with ${configResp.code}");
        val configJson = configResp.body?.string();
        if(configJson.isNullOrEmpty())
            throw IllegalStateException("No response");
        return SourcePluginConfig.fromJson(configJson, sourceUrl);
    }
    fun installPlugin(context: Context, scope: CoroutineScope, sourceUrl: String, assumeReinstall: Boolean = false, handler: ((Boolean) -> Unit)? = null) {
        scope.launch(Dispatchers.IO) {
            val client = ManagedHttpClient.shared;
            val config: SourcePluginConfig;
            try {
                val configResp = client.get(sourceUrl);
                if(!configResp.isOk) {
                    configResp.close();
                    throw IllegalStateException("Failed request with ${configResp.code}");
                }
                val configJson = configResp.body?.string();
                if(configJson.isNullOrEmpty())
                    throw IllegalStateException("No response");
                config = SourcePluginConfig.fromJson(configJson, sourceUrl);
                //config.version = config.version - 1;
            }
            catch(ex: SerializationException) {
                Logger.e(TAG, "Failed decode config", ex);
                withContext(Dispatchers.Main) {
                    UIDialogs.showDialog(context, android.R.drawable.ic_dialog_alert,
                        "Invalid Config Format", null, null,
                        0, UIDialogs.Action("Ok", {
                            finish();
                            handler?.invoke(false);
                        }, UIDialogs.ActionStyle.PRIMARY));
                };
                return@launch;
            }
            catch(ex: Exception) {
                Logger.e(TAG, "Failed fetch config", ex);
                withContext(Dispatchers.Main) {
                    UIDialogs.showGeneralErrorDialog(context, "Failed to install plugin\n(${sourceUrl})", ex);
                    handler?.invoke(false);
                };
                return@launch;
            }

            val script: String?
            try {
                val scriptResp = client.get(config.absoluteScriptUrl);
                if (!scriptResp.isOk) {
                    scriptResp.close();
                    throw IllegalStateException("script not available [${scriptResp.code}]");
                }
                script = scriptResp.body?.string();
                if (script.isNullOrEmpty())
                    throw IllegalStateException("script empty");
            } catch (ex: Exception) {
                Logger.e(TAG, "Failed fetch script", ex);
                withContext(Dispatchers.Main) {
                    UIDialogs.showGeneralErrorDialog(context, "Failed to fetch script", ex);
                    // The caller uses the callback to clear its installing
                    // state; without this the update button stays disabled.
                    handler?.invoke(false);
                };
                return@launch;
            }

            withContext(Dispatchers.Main) {
                installPlugin(context, scope, config, script, assumeReinstall, handler);
            }
        }
    }
    fun installPlugin(context: Context, scope: CoroutineScope, config: SourcePluginConfig, script: String, assumeReinstall: Boolean = false, handler: ((Boolean)->Unit)? = null) {
        val client = ManagedHttpClient.shared;
        val warnings = config.getWarnings();

        if (script.isEmpty())
            throw IllegalStateException("script empty");

        fun doInstall(reinstall: Boolean) {
            scope.launch(Dispatchers.IO) {
                try {
                    withContext(Dispatchers.Main) {
                        UIDialogs.toast(context, "Validating script...");
                    }

                    val tempDescriptor = SourcePluginDescriptor(config);
                    val plugin = JSClient(context, tempDescriptor, null, script);
                    plugin.validate();

                    withContext(Dispatchers.Main) {
                        UIDialogs.toast(context, "Downloading Icon...");
                    }

                    val icon = config.absoluteIconUrl?.let { absIconUrl ->
                        val iconResp = client.get(absIconUrl);
                        if(iconResp.isOk)
                            return@let iconResp.body?.byteStream()?.use { it.readBytes() };
                        iconResp.close();
                        return@let null;
                    }

                    withContext(Dispatchers.Main) {
                        UIDialogs.toast(context, "Saving plugin...");
                    }

                    val installEx = StatePlugins.instance.createPlugin(config, script, icon, reinstall);
                    if(installEx != null)
                        throw installEx;

                    withContext(Dispatchers.Main) {
                        UIDialogs.toast(context, "Reloading available plugins...");
                    }
                    StatePlatform.instance.updateAvailableClients(context);

                    withContext(Dispatchers.Main) {
                        UIDialogs.toast(context, "Plugin ${config.name} installed");
                        handler?.invoke(true);
                    }
                } catch (ex: Exception) {
                    Logger.e(TAG, ex.message ?: "null", ex);
                    withContext(Dispatchers.Main) {
                        UIDialogs.showDialogOk(
                            context,
                            android.R.drawable.ic_dialog_alert,
                            "Failed to install due to:\n${ex.message}"
                        ) {
                            handler?.invoke(false);
                        }
                    }
                }
            };
        }
        fun verifyCanInstall() {
            val installed = StatePlatform.instance.getClientOrNull(config.id);
            if(installed != null && assumeReinstall)
                doInstall(true);
            else if(installed != null)
                UIDialogs.showDialog(context, android.R.drawable.ic_dialog_info,
                    "A plugin with this id already exists named:\n" +
                            "${installed.name}\n[${config.id}]\n\n" +
                            "Would you like to reinstall it?", null, null,
                    1,
                    UIDialogs.Action("Reinstall", { doInstall(true) }, UIDialogs.ActionStyle.PRIMARY),
                    UIDialogs.Action("Cancel", { handler?.invoke(false); }, UIDialogs.ActionStyle.NEGATIVE)
                );
            else
                doInstall(false);
        }

        if(!warnings.isEmpty()) {
            UIDialogs.showDialog(context, android.R.drawable.ic_dialog_info,
                "You are trying to install a plugin (${config.name}) with security vunerabilities.\n" +
                        "Are you sure you want to install it", null,
                    warnings.map { "${it.first}:\n${it.second}\n" }.joinToString("\n"),
                1,
                UIDialogs.Action("Install Anyway", { verifyCanInstall() }, UIDialogs.ActionStyle.PRIMARY),
                UIDialogs.Action("Cancel", { handler?.invoke(false) }, UIDialogs.ActionStyle.NEGATIVE));
        }
        else verifyCanInstall();
    }

    fun installPluginBackground(context: Context, scope: CoroutineScope, config: SourcePluginConfig, script: String, onProgress: (text: String, progress: Double)->Unit, onConcluded: (ex: Throwable?)->Unit) {
        scope.launch(Dispatchers.IO) {
            whileUpdating(config.id) {
                withContext(Dispatchers.Main) {
                    onProgress.invoke("Waiting for plugins to finish", 0.1);
                }
                delay(500);

                val client = ManagedHttpClient();
                client.setTimeout(10000);
                try {
                    withContext(Dispatchers.Main) {
                        onProgress.invoke("Validating script", 0.25);
                    }

                    val tempDescriptor = SourcePluginDescriptor(config);
                    val plugin = JSClient(context, tempDescriptor, null, script);
                    plugin.validate();

                    withContext(Dispatchers.Main) {
                        onProgress.invoke("Downloading Icon", 0.5);
                    }

                    val icon = config.absoluteIconUrl?.let { absIconUrl ->
                        val iconResp = client.get(absIconUrl);
                        if (iconResp.isOk)
                            return@let iconResp.body?.byteStream()?.use { it.readBytes() };
                        iconResp.close();
                        return@let null;
                    }
                    withContext(Dispatchers.Main) {
                        onProgress.invoke("Saving plugin", 0.75);
                    }
                    val installEx = StatePlugins.instance.createPlugin(config, script, icon, true);
                    if (installEx != null)
                        throw installEx;
                    StatePlatform.instance.updateAvailableClients(context);

                    withContext(Dispatchers.Main) {
                        onProgress.invoke("Finished", 1.0)
                        onConcluded.invoke(null);
                    }
                } catch (ex: Exception) {
                    Logger.e(TAG, ex.message ?: "null", ex);
                    withContext(Dispatchers.Main) {
                        onConcluded.invoke(ex);
                    }
                }
            }
        }
    }

    fun getPlugin(id: String): SourcePluginDescriptor? {
        if(id == StateDeveloper.DEV_ID)
            throw IllegalStateException("Attempted to retrieve a persistent developer plugin, this is not allowed");

        return _plugins.findItem { it.config.id == id };
    }
    fun getPlugins(): List<SourcePluginDescriptor> {
        return _plugins.getItems();
    }
    fun hasPlugin(id: String): Boolean = _plugins.findItem { it.config.id == id } != null;

    fun deletePlugin(id: String) {
        synchronized(_pluginScripts) {
            _pluginScripts.deleteFile(id);
            val plugins = _plugins.findItems { it.config.id == id };
            for(plugin in plugins)
                _plugins.delete(plugin);
        }
    }
    fun createPlugin(config: SourcePluginConfig, script: String, icon: ByteArray? = null, reinstall: Boolean = false, flags: List<String> = listOf()) : Throwable? {
        try {
            if(config.id == StateDeveloper.DEV_ID)
                throw IllegalStateException("Attempted to make developer plugin persistent, this is not allowed");

            if(!config.scriptSignature.isNullOrBlank()) {
                val isValid = config.validate(script);
                if(!isValid)
                    throw SecurityException("Script signature is invalid. Possible tampering");
            }

            val existing = getPlugin(config.id)
            val existingAuth = existing?.getAuth();
            val existingCaptcha = existing?.getCaptchaData();
            if (existing != null) {
                if(!reinstall)
                    throw IllegalStateException("Plugin with id ${config.id} already exists");
                else deletePlugin(config.id);
            }
            _pluginScripts.setScript(config.id, script);

            if(_pluginScripts.getScript(config.id).isNullOrEmpty())
                throw IllegalStateException("Plugin script corrupted?");

            if(icon != null)
                iconsDir.saveIconBinary(config.id, icon);

            val descriptor = SourcePluginDescriptor(config, existingAuth?.toEncrypted(), existingCaptcha?.toEncrypted(), flags);
            descriptor.settings = existing?.settings ?: descriptor.settings;
            descriptor.appSettings = existing?.appSettings ?: descriptor.appSettings;
            _plugins.save(descriptor);
            return null;
        }
        catch(ex: Throwable) {
            deletePlugin(config.id);
            return ex;
        }
    }

    fun getScript(pluginId: String) : String? {
        return _pluginScripts.getScript(pluginId);
    }

    fun setPluginSettings(id: String, map: Map<String, String?>) {
        val newSettings = HashMap(map);
        if(id == StateDeveloper.DEV_ID)
        {
            val decConfig = StatePlatform.instance.getDevClient()?.config ?: return;
            for(setting in decConfig.settings) {
                if(!newSettings.containsKey(setting.variableOrName) || newSettings[setting.variableOrName] == null)
                    newSettings[setting.variableOrName] = setting.default;
            }
            StateDeveloper.instance.setDevClientSettings(newSettings);
            return;
        }
        val plugin = getPlugin(id);

        if(plugin != null) {
            for(setting in plugin.config.settings) {
                if(!newSettings.containsKey(setting.variableOrName) || newSettings[setting.variableOrName] == null)
                    newSettings[setting.variableOrName] = setting.default;
            }

            plugin.settings = newSettings;
            _plugins.save(plugin, false, true);
        }
    }
    fun savePlugin(id: String) {
        val plugin = getPlugin(id);

        if(plugin != null) {
            _plugins.save(plugin, false, true);
        }
    }

    fun setPluginCaptcha(id: String, captcha: SourceCaptchaData?) {
        if(id == StateDeveloper.DEV_ID) {
            StatePlatform.instance.getDevClient()?.let {
                it.setCaptcha(captcha);
            };
            return;
        }

        val descriptor = getPlugin(id) ?: throw IllegalArgumentException("Plugin [${id}] does not exist");
        descriptor.updateCaptcha(captcha);
        _plugins.save(descriptor);
    }
    fun setPluginAuth(id: String, auth: SourceAuth?) {
        if(id == StateDeveloper.DEV_ID) {
            StatePlatform.instance.getDevClient()?.let {
                it.setAuth(auth);
            };
            return;
        }

        val descriptor = getPlugin(id) ?: throw IllegalArgumentException("Plugin [${id}] does not exist");
        descriptor.updateAuth(auth);
        _plugins.save(descriptor);

        if(auth != null)
            UIDialogs.appToast("Plugin ${descriptor?.config?.name} logged in");
    }

    @Serializable
    private data class PluginConfig(
        val SOURCES_EMBEDDED: Map<String, String>,
        val SOURCES_EMBEDDED_DEFAULT: List<String>,
        val SOURCES_UNDER_CONSTRUCTION: Map<String, String>
    )

    companion object {
        private var _instance : StatePlugins? = null;
        val instance : StatePlugins
            get(){
            if(_instance == null)
                _instance = StatePlugins();
            return _instance!!;
        };

        fun finish() {
            _instance?.let {
                _instance = null;
            }
        }
    }
}