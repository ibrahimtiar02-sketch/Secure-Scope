package com.securescope.core.auditengine

import com.securescope.domain.contracts.ScanRequest
import com.securescope.domain.contracts.ScannerExecutionStatus
import com.securescope.domain.contracts.ScannerResult
import com.securescope.domain.contracts.SecurityScanner
import kotlinx.coroutines.CancellationException

/**
 * Coordinates registered SecurityScanner plugins without depending on any concrete implementation.
 * In Phase 1, zero scanners are registered, so runs honestly return NOT_RUN with zero fake findings.
 * CancellationException is always rethrown to preserve structured concurrency.
 */
class AuditEngineCoordinator(
    private val scanners: List<SecurityScanner> = emptyList()
) {
    val registeredCount: Int get() = scanners.size

    suspend fun runSession(request: ScanRequest): List<ScannerResult> {
        if (!request.readOnlyConfirmed) {
            return listOf(
                ScannerResult(
                    scannerId = "core.read-only-guard",
                    executionStatus = ScannerExecutionStatus.NOT_RUN,
                    reason = "Read-only source protection was not confirmed."
                )
            )
        }
        if (scanners.isEmpty()) {
            return listOf(
                ScannerResult(
                    scannerId = "core.phase1-foundation",
                    executionStatus = ScannerExecutionStatus.NOT_RUN,
                    reason = "No security scanner modules are registered in Phase 1."
                )
            )
        }
        return scanners.map { scanner ->
            try {
                scanner.scan(request)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                ScannerResult(
                    scannerId = scanner.scannerId,
                    executionStatus = ScannerExecutionStatus.FAILED,
                    reason = "Scanner failed: ${e.javaClass.simpleName}"
                )
            }
        }
    }
}
