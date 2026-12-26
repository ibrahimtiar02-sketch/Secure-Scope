package com.securescope

import com.securescope.core.logging.SecureLogger
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureLoggerTest {

    @Test
    fun redactsSecretsAndPaths() {
        val raw = "api_key=AIzaSy1234567890123456789012345 path=content://com.android.externalstorage/tree/primary"
        val sanitized = SecureLogger.sanitize(raw, maskPaths = true)
        assertFalse(sanitized.contains("AIzaSy"))
        assertFalse(sanitized.contains("content://"))
        assertTrue(sanitized.contains("[REDACTED_SECRET]"))
        assertTrue(sanitized.contains("[REDACTED_PATH]"))
    }
}
