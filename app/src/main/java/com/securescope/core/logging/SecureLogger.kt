package com.securescope.core.logging

import android.util.Log

/**
 * Redacts potential secrets (API keys, passwords, bearer tokens, private key headers)
 * and optional file paths before emitting log entries.
 */
object SecureLogger {

    @Volatile
    var redactPaths: Boolean = true

    private val secretPatterns = listOf(
        Regex("(?i)(password|passwd|pwd|secret|api[_-]?key|token|authorization)\\s*[:=]\\s*['\\\"]?[^\\s'\\\"&,]+"),
        Regex("Bearer\\s+[A-Za-z0-9\\-._~+/]+=*"),
        Regex("AIza[0-9A-Za-z\\-_]{20,}"),
        Regex("sk-[A-Za-z0-9\\-_]{20,}"),
        Regex("gh[pousr]_[A-Za-z0-9]{20,}"),
        Regex("-----BEGIN [A-Z ]*PRIVATE KEY-----[\\s\\S]*?-----END [A-Z ]*PRIVATE KEY-----")
    )

    private val pathPattern = Regex("(/data/user/[0-9]+/[^\\s]+|/storage/emulated/[0-9]+/[^\\s]+|content://[^\\s]+)")

    fun sanitize(message: String, maskPaths: Boolean = redactPaths): String {
        var sanitized = message
        for (pattern in secretPatterns) {
            sanitized = pattern.replace(sanitized, "[REDACTED_SECRET]")
        }
        if (maskPaths) {
            sanitized = pathPattern.replace(sanitized, "[REDACTED_PATH]")
        }
        return sanitized
    }

    fun info(tag: String, message: String) {
        Log.i("SecureScope:$tag", sanitize(message))
    }

    fun warn(tag: String, message: String) {
        Log.w("SecureScope:$tag", sanitize(message))
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        val safeMsg = sanitize(message)
        if (throwable != null) {
            Log.e("SecureScope:$tag", "$safeMsg | cause=${throwable.javaClass.simpleName}")
        } else {
            Log.e("SecureScope:$tag", safeMsg)
        }
    }
}
