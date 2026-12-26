package com.securescope.core.common

import java.io.InputStream
import java.security.MessageDigest

class StreamSizeLimitExceededException(message: String) : IllegalStateException(message)

object HashUtils {
    private const val BUFFER_SIZE = 8 * 1024

    /**
     * Computes SHA-256 in streaming mode without loading the whole file into memory.
     * Supports cooperative cancellation via [shouldContinue].
     */
    fun sha256Hex(
        input: InputStream,
        maxBytes: Long = Long.MAX_VALUE,
        shouldContinue: () -> Boolean = { true }
    ): String {
        require(maxBytes >= 0L) { "maxBytes must be non-negative." }
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(BUFFER_SIZE)
        var totalRead = 0L

        while (true) {
            if (!shouldContinue()) {
                throw java.util.concurrent.CancellationException("Hashing cancelled.")
            }
            val read = input.read(buffer)
            if (read == -1) break
            totalRead += read
            if (totalRead > maxBytes) {
                throw StreamSizeLimitExceededException(
                    "Stream exceeded maximum allowed byte limit ($maxBytes)."
                )
            }
            digest.update(buffer, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
