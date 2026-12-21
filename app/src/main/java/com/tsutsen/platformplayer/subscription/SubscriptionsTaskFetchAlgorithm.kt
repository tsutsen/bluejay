package com.tsutsen.platformplayer.subscription

import SubsExchangeClient
import com.tsutsen.platformplayer.UIDialogs
import com.tsutsen.platformplayer.activities.MainActivity
import com.tsutsen.platformplayer.api.media.models.ResultCapabilities
import com.tsutsen.platformplayer.api.media.models.contents.IPlatformContent
import com.tsutsen.platformplayer.api.media.models.video.IPlatformVideo
import com.tsutsen.platformplayer.api.media.models.video.SerializedPlatformContent
import com.tsutsen.platformplayer.api.media.models.video.SerializedPlatformVideo
import com.tsutsen.platformplayer.api.media.platforms.js.JSClient
import com.tsutsen.platformplayer.api.media.platforms.js.SourcePluginConfig
import com.tsutsen.platformplayer.api.media.structures.DedupContentPager
import com.tsutsen.platformplayer.api.media.structures.EmptyPager
import com.tsutsen.platformplayer.api.media.structures.IPager
import com.tsutsen.platformplayer.api.media.structures.MultiChronoContentPager
import com.tsutsen.platformplayer.api.media.structures.PlatformContentPager
import com.tsutsen.platformplayer.debug.Stopwatch
import com.tsutsen.platformplayer.engine.exceptions.PluginException
import com.tsutsen.platformplayer.engine.exceptions.ScriptCaptchaRequiredException
import com.tsutsen.platformplayer.engine.exceptions.ScriptCriticalException
import com.tsutsen.platformplayer.exceptions.ChannelException
import com.tsutsen.platformplayer.findNonRuntimeException
import com.tsutsen.platformplayer.getNowDiffMiliseconds
import com.tsutsen.platformplayer.logging.Logger
import com.tsutsen.platformplayer.models.Subscription
import com.tsutsen.platformplayer.states.EnabledClientResolver
import com.tsutsen.platformplayer.states.StateApp
import com.tsutsen.platformplayer.states.StateCache
import com.tsutsen.platformplayer.states.*
import com.tsutsen.platformplayer.states.StatePlatform
import com.tsutsen.platformplayer.states.StatePlugins
import com.tsutsen.platformplayer.states.StateSubscriptions
import com.tsutsen.platformplayer.subsexchange.ChannelRequest
import com.tsutsen.platformplayer.subsexchange.ChannelResolve
import com.tsutsen.platformplayer.subsexchange.ExchangeContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.util.concurrent.ExecutionException
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.ForkJoinTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.system.measureTimeMillis

abstract class SubscriptionsTaskFetchAlgorithm(
    scope: CoroutineScope,
    allowFailure: Boolean = false,
    withCacheFallback: Boolean = true,
    _threadPool: ForkJoinPool? = null,
    private val subsExchangeClient: SubsExchangeClient? = null
) : SubscriptionFetchAlgorithm(scope, allowFailure, withCacheFallback, _threadPool) {


    override fun countRequests(subs: Map<Subscription, List<String>>): Map<JSClient, Int> {
        return getSubscriptionTasks(subs).groupBy { it.client }.toList()
            .associate { Pair(it.first, it.second.filter { !it.fromCache }.size) };
    }

    override fun getSubscriptions(subs: Map<Subscription, List<String>>): Result {
        var tasks = getSubscriptionTasks(subs).toMutableList()

        val tasksGrouped = tasks.groupBy { it.client }

        Logger.i(TAG, "Starting Subscriptions Fetch:\n" +
            tasksGrouped.map { "   ${it.key.name}: ${it.value.count { !it.fromCache }}, Cached(${it.value.count { it.fromCache } - it.value.count { it.fromPeek && it.fromCache }}), Peek(${it.value.count { it.fromPeek }})" }.joinToString("\n"));

        try {
            for(clientTasks in tasksGrouped) {
                val clientTaskCount = clientTasks.value.count { !it.fromCache };
                val clientCacheCount = clientTasks.value.count { it.fromCache && !it.fromPeek };
                val clientPeekCount = clientTasks.value.count { it.fromPeek };
                val limit = clientTasks.key.getSubscriptionRateLimit();
                // SubscriptionsFeedFragment removed - check Compose navigator route instead
                val isSubscriptionsActive = StateApp.instance.contextOrNull?.let { ctx ->
                    (ctx as? MainActivity)?.navigator?.currentRoute?.value is com.tsutsen.platformplayer.core.navigation.NavDestination.Subscriptions
                } == true
                if(clientCacheCount > 0 && clientTaskCount > 0 && limit != null && clientTaskCount >= limit && isSubscriptionsActive) {
                    UIDialogs.appToast("[${clientTasks.key.name}] only updating ${clientTaskCount} most urgent channels (rqs). " +
                            "(${if(clientPeekCount > 0) "${clientPeekCount} peek, " else ""}${clientCacheCount} cached)");
                }
            }

        } catch (e: Throwable){
            Logger.e(TAG, "Error occurred in task.", e)
        }

        val exs: ArrayList<Throwable> = arrayListOf();

        var contract: ExchangeContract? = null;
        var providedTasks: MutableList<SubscriptionTask>? = null;

        try {
            val contractingTime = measureTimeMillis {
                val contractableTasks =
                    tasks.filter { !it.fromPeek && !it.fromCache && (it.type == ResultCapabilities.TYPE_VIDEOS || it.type == ResultCapabilities.TYPE_MIXED) };
                contract =
                    if (contractableTasks.size > 10) subsExchangeClient?.requestContract(*contractableTasks.map {
                        ChannelRequest(it.url)
                    }.toTypedArray()) else null;
                if (contract?.provided?.isNotEmpty() == true)
                    Logger.i(TAG, "Received subscription exchange contract (Requires ${contract?.required?.size}, Provides ${contract?.provided?.size}), ID: ${contract?.id}");
                if (contract != null && contract!!.required.isNotEmpty()) {
                    providedTasks = mutableListOf()
                    for (task in tasks.toList()) {
                        if (!task.fromCache && !task.fromPeek && contract!!.provided.contains(task.url)) {
                            providedTasks!!.add(task);
                            tasks.remove(task);
                        }
                    }
                }
            }
            if(contract != null)
                Logger.i(TAG, "Subscription Exchange contract received in ${contractingTime}ms");
            else if(contractingTime > 100)
                Logger.i(TAG, "Subscription Exchange contract failed to received in${contractingTime}ms");

        }
        catch(ex: Throwable){
            Logger.e("SubscriptionsTaskFetchAlgorithm", "Failed to retrieve SubsExchange contract due to: " + ex.message, ex);
        }

        val failedPlugins = mutableListOf<String>();
        val cachedChannels = mutableListOf<String>()
        val forkTasks = executeSubscriptionTasks(tasks, failedPlugins, cachedChannels);

        val taskResults = arrayListOf<SubscriptionTaskResult>();
        var resolveCount = 0;
        var resolveTime = 0L;
        val timeTotal = measureTimeMillis {
            for(task in forkTasks) {
                try {
                    val result = task.get(TASK_TIMEOUT_S, TimeUnit.SECONDS);
                    if(result != null) {
                        if(result.pager != null) {
                            taskResults.add(result);
                        }

                        if(result.exception != null) {
                            val ex = result.exception;
                            val nonRuntimeEx = findNonRuntimeException(ex);
                            if (nonRuntimeEx != null && (nonRuntimeEx is PluginException || nonRuntimeEx is ChannelException)) {
                                exs.add(nonRuntimeEx);
                            } else {
                                throw ex.cause ?: ex;
                            }
                        }
                    }
                } catch (ex: ExecutionException) {
                    val nonRuntimeEx = findNonRuntimeException(ex.cause);
                    if(nonRuntimeEx != null && (nonRuntimeEx is PluginException || nonRuntimeEx is ChannelException)) {
                        exs.add(nonRuntimeEx);
                    } else {
                        throw ex.cause ?: ex;
                    }
                } catch (ex: TimeoutException) {
                    Logger.w(TAG, "Subscription task timed out after ${TASK_TIMEOUT_S}s, abandoning");
                    task.cancel(true);
                    exs.add(ex);
                };
            }

            //Resolve Subscription Exchange
            if(contract != null) {
                fun resolve() {
                    try {
                        resolveTime = measureTimeMillis {
                            val resolves = taskResults.filter { it.pager != null && (it.task.type == ResultCapabilities.TYPE_MIXED || it.task.type == ResultCapabilities.TYPE_VIDEOS) && contract!!.required.contains(it.task.url) }.map {
                                ChannelResolve(
                                    it.task.url,
                                    it.pager!!.getResults().filter { it is IPlatformVideo }.map { SerializedPlatformVideo.fromVideo(it as IPlatformVideo) }
                                )
                            }.toTypedArray()

                            val resolveRequestStart = OffsetDateTime.now();

                            val resolve = subsExchangeClient?.resolveContract(
                                contract!!,
                                *resolves
                            );

                            Logger.i(TAG, "Subscription Exchange contract resolved request in ${resolveRequestStart.getNowDiffMiliseconds()}ms");

                            if (resolve != null) {
                                resolveCount = resolves.size;
                                UIDialogs.appToast("SubsExchange (Res: ${resolves.size}, Prov: ${resolve.size})")
                                for(result in resolve){
                                    val task = providedTasks?.find { it.url == result.channelUrl };
                                    if(task != null) {
                                        taskResults.add(SubscriptionTaskResult(task, PlatformContentPager(result.content, result.content.size), null));
                                        providedTasks?.remove(task);
                                    }
                                }
                            }
                            if (providedTasks != null) {
                                for(task in providedTasks!!) {
                                    taskResults.add(SubscriptionTaskResult(task, null, IllegalStateException("No data received from exchange")));
                                }
                            }
                        }
                        Logger.i(TAG, "Subscription Exchange contract resolved in ${resolveTime}ms");

                    }
                    catch(ex: Throwable) {
                        //TODO: fetch remainder after all?
                        Logger.e(TAG, "Failed to resolve Subscription Exchange contract due to: " + ex.message, ex);
                    }
                }
                if(providedTasks?.size ?: 0 == 0)
                    scope.launch(Dispatchers.IO) {
                        resolve();
                    }
                else
                    resolve();
            }
        }

        Logger.i("StateSubscriptions", "Subscriptions results in ${timeTotal}ms");
        if(resolveCount > 0) {
            val selfFetchTime = timeTotal - resolveTime;
            val selfFetchCount = tasks.count { !it.fromPeek && !it.fromCache };
            if(selfFetchCount > 0) {
                val selfResolvePercentage = resolveCount.toDouble() / selfFetchCount;
                val estimateSelfFetchTime = selfFetchTime + selfFetchTime * selfResolvePercentage;
                val selfFetchDelta = timeTotal - estimateSelfFetchTime;
                if(selfFetchDelta > 0)
                    UIDialogs.appToast("Subscription Exchange lost ${selfFetchDelta}ms (out of ${timeTotal}ms)", true);
                else
                    UIDialogs.appToast("Subscription Exchange saved ${(selfFetchDelta * -1).toInt()}ms (out of ${timeTotal}ms)", true);
            }
        }

        //Cache pagers grouped by channel
        val groupedPagers = taskResults.groupBy { it.task.sub.channel.url }
            .map { entry ->
                val sub = if(!entry.value.isEmpty()) entry.value[0].task.sub else null;
                val liveTasks = entry.value.filter { !it.task.fromCache && it.pager != null };
                val cachedTasks = entry.value.filter { it.task.fromCache };
                val livePager = if(liveTasks.isNotEmpty()) StateCache.cachePagerResults(scope, MultiChronoContentPager(liveTasks.map { it.pager!! }, true).apply { this.initialize() }) {
                    onNewCacheHit.emit(sub!!, it);
                } else null;
                val cachedPager = if(cachedTasks.isNotEmpty()) MultiChronoContentPager(cachedTasks.map { it.pager!! }, true).apply { this.initialize() } else null;
                if(livePager != null && cachedPager == null) {
                    return@map livePager;
                } else if(cachedPager != null && livePager == null) {
                    return@map cachedPager;
                } else if(cachedPager == null) {
                    return@map EmptyPager();
                } else {
                    return@map MultiChronoContentPager(listOf(livePager!!, cachedPager), true).apply { this.initialize() }
                }
            }

        val pager = MultiChronoContentPager(groupedPagers, allowFailure, 15);
        pager.initialize();

        return Result(DedupContentPager(pager, EnabledClientResolver.enabledClientIds()), exs);
    }

    fun executeSubscriptionTasks(tasks: List<SubscriptionTask>, failedPlugins: MutableList<String>, cachedChannels: MutableList<String>): List<ForkJoinTask<SubscriptionTaskResult>> {
        val forkTasks = mutableListOf<ForkJoinTask<SubscriptionTaskResult>>();
        var finished = 0;

        for(task in tasks) {
            val forkTask = threadPool.submit<SubscriptionTaskResult> {
                if(StatePlugins.instance.isUpdating(task.client.id)){
                    val isUpdatingException = ScriptCriticalException(task.client.config, "Plugin is updating");
                    synchronized(failedPlugins) {
                        //Fail all subscription calls to plugin if it has a critical issue
                        if(isUpdatingException.config is SourcePluginConfig && !failedPlugins.contains(isUpdatingException.config.id)) {
                            Logger.w(StateSubscriptions.TAG, "Subscriptions ignoring plugin [${isUpdatingException.config.name}] due to critical exception:\n" + isUpdatingException.message);
                            failedPlugins.add(isUpdatingException.config.id);
                        }
                    }
                    return@submit SubscriptionTaskResult(task, StateCache.instance.getChannelCachePager(task.sub.channel.url), isUpdatingException);
                }

                if(task.fromPeek) {
                    try {

                        val time = measureTimeMillis {
                            val peekResults = StatePlatform.instance.peekChannelContents(task.client, task.url, task.type);
                            // RSS entries are ordered newest-first by publish date, but
                            // plugins report <updated> as the date and YouTube bumps it on
                            // every edit: an old video can look fresh. Walk in order and
                            // stop at the first entry that is already cached or older than
                            // the last full fetch - every entry after it is older still.
                            val cacheItems = mutableListOf<IPlatformContent>();
                            var newestDate = OffsetDateTime.MIN;
                            for (item in peekResults) {
                                val date = item.datetime ?: continue;
                                if (newestDate == OffsetDateTime.MIN)
                                    newestDate = date;
                                val cached = StateCache.instance.getCachedContent(item.url)?.objOrNull;
                                if (cached != null) {
                                    // Known video: the cached copy carries the real date.
                                    if (cacheItems.isEmpty())
                                        newestDate = cached.datetime ?: OffsetDateTime.MIN;
                                    break;
                                }
                                if (date <= task.sub.lastVideoUpdate)
                                    break;
                                if (cacheItems.size >= MAX_PEEK_ITEMS)
                                    break;
                                cacheItems.add(item);
                            }
                            task.sub.lastPeekVideo = newestDate;
                            task.sub.saveAsync();
                            //Fix for current situation
                            for(item in cacheItems) {
                                if(item.author.thumbnail.isNullOrEmpty())
                                    item.author.thumbnail = task.sub.channel.thumbnail;
                            }
                            StateCache.instance.cacheContents(cacheItems, false);
                            Logger.i("StateSubscriptions", "Subscription peek [${task.sub.channel.name}]: kept ${cacheItems.size} new of ${peekResults.size}");
                        }
                        Logger.i("StateSubscriptions", "Subscription peek [${task.sub.channel.name}]:${task.type} results in ${time}ms");
                    }
                    catch(ex: Throwable) {
                        Logger.e(StateSubscriptions.TAG, "Subscription peek [${task.sub.channel.name}] failed", ex);
                    }
                }

                //Intercepts task.fromCache & task.fromPeek
                synchronized(cachedChannels) {
                    if(task.fromCache || task.fromPeek) {
                        finished++;
                        onProgress.emit(finished, forkTasks.size);
                        if(cachedChannels.contains(task.url)) {
                            return@submit SubscriptionTaskResult(task, null, null);
                        } else {
                            cachedChannels.add(task.url);
                            return@submit SubscriptionTaskResult(task, StateCache.instance.getChannelCachePager(task.url), null);
                        }
                    }
                }

                val shouldIgnore = synchronized(failedPlugins) { failedPlugins.contains(task.client.id) };
                if(shouldIgnore) {
                    return@submit SubscriptionTaskResult(task, null, null); //skipped
                }

                val taskEx: Throwable?;
                var pager: IPager<IPlatformContent>;
                try {
                    val time = measureTimeMillis {
                        pager = StatePlatform.instance.getChannelContent(task.client,
                            task.url, task.type, ResultCapabilities.ORDER_CHONOLOGICAL);

                        val initialPage = pager.getResults();
                        task.sub.updateSubscriptionState(task.type, initialPage);
                        task.sub.save();

                        finished++;
                        onProgress.emit(finished, forkTasks.size);
                    }
                    Logger.i("StateSubscriptions", "Subscription [${task.sub.channel.name}]:${task.type} results in ${time}ms");
                    return@submit SubscriptionTaskResult(task, pager, null);
                } catch (ex: Throwable) {
                    Logger.e(StateSubscriptions.TAG, "Subscription [${task.sub.channel.name}] failed", ex);
                    val channelEx = ChannelException(task.sub.channel, ex);
                    finished++;
                    onProgress.emit(finished, forkTasks.size);


                    if(ex is ScriptCaptchaRequiredException) {
                        synchronized(failedPlugins) {
                            //Fail all subscription calls to plugin if it has a captcha issue
                            if(ex.config is SourcePluginConfig && !failedPlugins.contains(ex.config.id)) {
                                Logger.w(StateSubscriptions.TAG, "Subscriptions ignoring plugin [${ex.config.name}] due to Captcha");
                                failedPlugins.add(ex.config.id);
                            }
                        }
                    }
                    else if(ex is ScriptCriticalException) {
                        synchronized(failedPlugins) {
                            //Fail all subscription calls to plugin if it has a critical issue
                            if(ex.config is SourcePluginConfig && !failedPlugins.contains(ex.config.id)) {
                                Logger.w(StateSubscriptions.TAG, "Subscriptions ignoring plugin [${ex.config.name}] due to critical exception:\n" + ex.message);
                                failedPlugins.add(ex.config.id);
                            }
                        }
                    }

                    if (!withCacheFallback)
                        throw channelEx;
                    else {
                        Logger.i(StateSubscriptions.TAG, "Channel ${task.sub.channel.name} failed, substituting with cache");
                        pager = StateCache.instance.getChannelCachePager(task.sub.channel.url);
                        taskEx = channelEx;
                        return@submit SubscriptionTaskResult(task, pager, taskEx);
                    }
                }
            }
            forkTasks.add(forkTask);
        }
        return forkTasks;
    }

    abstract fun getSubscriptionTasks(subs: Map<Subscription, List<String>>): List<SubscriptionTask>;

    class SubscriptionTask(
        val client: JSClient,
        val sub: Subscription,
        val url: String,
        val type: String,
        var fromCache: Boolean = false,
        var fromPeek: Boolean = false,
        var urgency: Int = 0
    );

    class SubscriptionTaskResult(
        val task: SubscriptionTask,
        val pager: IPager<IPlatformContent>?,
        val exception: Throwable?
    )

    companion object {
        private const val TASK_TIMEOUT_S = 90L;

        /** Cap on RSS entries accepted from one peek (a feed holds ~15). */
        private const val MAX_PEEK_ITEMS = 15;
    }
}