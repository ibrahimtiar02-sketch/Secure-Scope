package com.securescope.core.security

/**
 * Enforces Secure Scope's Read-Only Project Inspection invariant.
 * Any attempt to request write/delete/execute modes against imported source URIs is rejected.
 */
object ReadOnlyGuard {

    private val allowedModes = setOf("r")

    fun assertReadOnlyMode(openMode: String): Boolean = openMode in allowedModes

    fun verifyNoWriteFlags(intentFlags: Int, writeFlagMask: Int): Boolean =
        (intentFlags and writeFlagMask) == 0

    fun isSafeSourceScheme(scheme: String?): Boolean =
        scheme != null && scheme.lowercase() == "content"
}
