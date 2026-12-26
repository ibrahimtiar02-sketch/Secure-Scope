package com.securescope.domain.contracts

import com.securescope.domain.models.FileRecord
import com.securescope.domain.models.Finding
import com.securescope.domain.models.Project

/**
 * Contract for all future security analysis engines (Phases 2-10).
 * The core audit engine depends ONLY on this contract and never on concrete scanners.
 * No concrete vulnerability scanner is registered in Phase 1.
 */
interface SecurityScanner {
    val scannerId: String
    val displayName: String
    val version: String
    val supportedPhases: Set<Int>

    suspend fun scan(request: ScanRequest): ScannerResult
}

data class ScanRequest(
    val auditSessionId: String,
    val project: Project,
    val files: List<FileRecord>,
    val readOnlyConfirmed: Boolean
)

enum class ScannerExecutionStatus {
    EXECUTED,
    NOT_RUN,
    FAILED,
    CANCELLED
}

data class ScannerResult(
    val scannerId: String,
    val executionStatus: ScannerExecutionStatus,
    val reason: String = "",
    val inspectedFileCount: Int = 0,
    val skippedFileCount: Int = 0,
    val findings: List<Finding> = emptyList()
)
