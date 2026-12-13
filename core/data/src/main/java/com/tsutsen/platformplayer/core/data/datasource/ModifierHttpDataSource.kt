package com.tsutsen.platformplayer.core.data.datasource

import android.net.Uri
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener

/**
 * [DataSource] that asks a plugin-provided [StreamRequestModifier] to rewrite
 * the URL and headers of every request before opening it.
 *
 * Wrapping the *upstream* data source (rather than rewriting the media URL
 * once at resolve time) keeps the modifier in charge of each request: the
 * YouTube VisionOS modifier increments an `rn` request number and swaps the
 * User-Agent per request. Missing that made every video request 403 even
 * though the plugin's own playback verification passed.
 */
@UnstableApi
class ModifierHttpDataSource
    private constructor(
        private val upstream: DataSource,
        private val modifier: StreamRequestModifier,
    ) : DataSource {
        private var appliedSpec: DataSpec? = null

        override fun addTransferListener(transferListener: TransferListener) {
            upstream.addTransferListener(transferListener)
        }

        override fun open(dataSpec: DataSpec): Long {
            val modified =
                runCatching {
                    modifier.modify(dataSpec.uri.toString(), dataSpec.httpRequestHeaders)
                }.getOrNull()
            val requestSpec =
                if (modified == null) {
                    dataSpec
                } else {
                    dataSpec
                        .withUri(Uri.parse(modified.url))
                        .withRequestHeaders(modified.headers)
                }
            appliedSpec = requestSpec
            return upstream.open(requestSpec)
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
            upstream.read(buffer, offset, length)

        override fun getUri(): Uri? = upstream.uri ?: appliedSpec?.uri

        override fun getResponseHeaders(): Map<String, List<String>> =
            upstream.responseHeaders

        override fun close() {
            appliedSpec = null
            upstream.close()
        }

        /** Creates [ModifierHttpDataSource]s over the given upstream factory. */
        class Factory(
            private val upstreamFactory: DataSource.Factory,
            private val modifier: StreamRequestModifier,
        ) : DataSource.Factory {
            override fun createDataSource(): DataSource =
                ModifierHttpDataSource(upstreamFactory.createDataSource(), modifier)
        }
    }
