package com.tsutsen.platformplayer.core.data.datasource

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener
import java.io.IOException

/**
 * A [DataSource] that rotates its upstream connection every [chunkSizeBytes].
 *
 * Some CDNs (notably `googlevideo.com`) throttle a single long-lived response
 * after a few megabytes: the transfer starts at full speed, drops to a crawl
 * for tens of seconds, then recovers. A fresh connection — even to the same
 * URL — is not throttled, so re-opening with an updated `Range` every couple
 * of megabytes keeps the download at full speed.
 *
 * The first `open` uses the caller's [DataSpec] unchanged, so for an unbounded
 * progressive request the upstream still reports the resource's true length
 * (ExoPlayer stores it for duration/size bookkeeping). Every subsequent chunk
 * is opened with an explicit `Range` for exactly [chunkSizeBytes] bytes (or
 * whatever is left of the requested range), which the server terminates at
 * the boundary — no mid-stream abort.
 *
 * If a server ignores `Range` (no `Content-Range` on a mid-stream chunk), the
 * wrapper stops rotating and serves the rest of the request over the one
 * connection: `DefaultHttpDataSource` would otherwise re-read and discard
 * `position` bytes on every reopen, turning a linear download quadratic.
 */
@UnstableApi
class ChunkedHttpDataSource private constructor(
    private val upstreamFactory: DataSource.Factory,
    private val chunkSizeBytes: Long,
) : DataSource {
    private val transferListeners = ArrayList<TransferListener>(1)

    private var dataSpec: DataSpec? = null
    private var upstream: DataSource? = null

    /** Absolute position of the next byte to be read from the resource. */
    private var nextPosition = 0L

    /** Absolute end of the requested range, or [C.LENGTH_UNSET]. */
    private var endPosition = C.LENGTH_UNSET.toLong()

    /** Bytes the current connection may still serve before it is rotated. */
    private var chunkBytesLeft = 0L

    private var chunkingDisabled = false
    private var finished = false
    private var closed = true

    override fun addTransferListener(transferListener: TransferListener) {
        if (!transferListeners.contains(transferListener)) {
            transferListeners.add(transferListener)
        }
    }

    @Throws(IOException::class)
    override fun open(dataSpec: DataSpec): Long {
        close()
        this.dataSpec = dataSpec
        this.nextPosition = dataSpec.position
        this.endPosition =
            if (dataSpec.length == C.LENGTH_UNSET.toLong()) {
                C.LENGTH_UNSET.toLong()
            } else {
                dataSpec.position + dataSpec.length
            }
        this.chunkingDisabled = false
        this.finished = false
        this.closed = false

        val first = createUpstream()
        val resolved =
            try {
                first.open(dataSpec)
            } catch (e: IOException) {
                upstream = first
                throw e
            }
        upstream = first
        chunkBytesLeft =
            if (dataSpec.length == C.LENGTH_UNSET.toLong()) {
                chunkSizeBytes
            } else {
                minOf(chunkSizeBytes, dataSpec.length)
            }
        if (dataSpec.length == C.LENGTH_UNSET.toLong() && resolved != C.LENGTH_UNSET.toLong()) {
            endPosition = dataSpec.position + resolved
        }
        return if (dataSpec.length == C.LENGTH_UNSET.toLong()) resolved else dataSpec.length
    }

    @Throws(IOException::class)
    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (closed || finished) return C.RESULT_END_OF_INPUT
        while (true) {
            if (chunkBytesLeft <= 0) {
                if (endPosition != C.LENGTH_UNSET.toLong() && nextPosition >= endPosition) {
                    finished = true
                    return C.RESULT_END_OF_INPUT
                }
                openNextChunk()
                if (finished) return C.RESULT_END_OF_INPUT
            }
            val source = upstream ?: return C.RESULT_END_OF_INPUT
            val maxBytes = minOf(chunkBytesLeft, length.toLong()).toInt()
            val read = source.read(buffer, offset, maxBytes)
            if (read == C.RESULT_END_OF_INPUT) {
                // The upstream ended before the chunk boundary: the resource
                // itself is exhausted (or truncated).
                finished = true
                chunkBytesLeft = 0
                closeUpstream()
                return C.RESULT_END_OF_INPUT
            }
            chunkBytesLeft -= read
            nextPosition += read
            return read
        }
    }

    override fun getUri(): Uri? = upstream?.uri ?: dataSpec?.uri

    override fun getResponseHeaders(): Map<String, List<String>> = upstream?.responseHeaders ?: emptyMap()

    @Throws(IOException::class)
    override fun close() {
        closed = true
        finished = true
        dataSpec = null
        closeUpstream()
    }

    @Throws(IOException::class)
    private fun openNextChunk() {
        val spec = dataSpec ?: run {
            finished = true
            return
        }
        val remaining =
            if (endPosition == C.LENGTH_UNSET.toLong()) {
                C.LENGTH_UNSET.toLong()
            } else {
                endPosition - nextPosition
            }
        if (remaining != C.LENGTH_UNSET.toLong() && remaining <= 0) {
            finished = true
            return
        }
        val requestedLength =
            when {
                chunkingDisabled -> remaining
                remaining == C.LENGTH_UNSET.toLong() -> chunkSizeBytes
                else -> minOf(chunkSizeBytes, remaining)
            }
        val chunkSpec =
            spec
                .buildUpon()
                .setPosition(nextPosition)
                .setLength(requestedLength)
                .build()
        val source = createUpstream()
        val resolved =
            try {
                source.open(chunkSpec)
            } catch (e: IOException) {
                upstream = source
                throw e
            }
        upstream = source
        chunkBytesLeft =
            when {
                requestedLength != C.LENGTH_UNSET.toLong() -> requestedLength
                resolved != C.LENGTH_UNSET.toLong() -> resolved
                else -> chunkSizeBytes
            }
        if (nextPosition > spec.position && !chunkingDisabled && !hasContentRange(source)) {
            // Range ignored: DefaultHttpDataSource is now skipping to the
            // position on this connection, so rotating again would restart
            // the download from zero. Finish in one go.
            chunkingDisabled = true
            chunkBytesLeft = if (remaining == C.LENGTH_UNSET.toLong()) Long.MAX_VALUE else remaining
        }
    }

    private fun hasContentRange(source: DataSource): Boolean =
        source.responseHeaders.keys.any { it.equals("Content-Range", ignoreCase = true) }

    private fun createUpstream(): DataSource {
        val source = upstreamFactory.createDataSource()
        for (listener in transferListeners) {
            source.addTransferListener(listener)
        }
        return source
    }

    @Throws(IOException::class)
    private fun closeUpstream() {
        val source = upstream ?: return
        upstream = null
        source.close()
    }

    /** Creates [ChunkedHttpDataSource] instances over [upstreamFactory]. */
    class Factory(
        private val upstreamFactory: DataSource.Factory,
        private val chunkSizeBytes: Long = DEFAULT_CHUNK_SIZE_BYTES,
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource = ChunkedHttpDataSource(upstreamFactory, chunkSizeBytes)
    }

    companion object {
        /** 2 MiB: comfortably below the ~7 MB point where long responses get throttled. */
        const val DEFAULT_CHUNK_SIZE_BYTES: Long = 2L * 1024 * 1024
    }
}
