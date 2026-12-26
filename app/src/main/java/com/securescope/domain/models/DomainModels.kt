package com.securescope.domain.models

enum class ProjectType(val label: String) {
    ANDROID("Android"),
    KOTLIN_JVM("Kotlin / JVM"),
    PYTHON("Python"),
    WEB("Web / JS / TS"),
    ASSETS_3D("3D Assets (GLB/GLTF)"),
    MULTI_LANGUAGE("Multi-Language"),
    UNKNOWN("Other / Unknown")
}

enum class ProjectStatus {
    IMPORTING,
    READY,
    PARTIAL_IMPORT,
    FAILED,
    CANCELLED
}

data class Project(
    val id: String,
    val name: String,
    val sourceUri: String,
    val projectType: ProjectType,
    val importedAt: Long,
    val status: ProjectStatus,
    val totalFiles: Int = 0,
    val skippedFiles: Int = 0,
    val inaccessibleFiles: Int = 0
)

enum class AuditSessionStatus {
    CREATED,
    NOT_RUN,
    IN_PROGRESS,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class AuditSession(
    val id: String,
    val projectId: String,
    val startedAt: Long,
    val completedAt: Long?,
    val status: AuditSessionStatus,
    val notes: String = ""
)

enum class Severity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW,
    INFO
}

enum class ConfidenceLevel {
    HIGH,
    MEDIUM,
    LOW
}

enum class FindingStatus {
    CONFIRMED,
    SUSPECTED,
    FALSE_POSITIVE,
    FIX_VERIFIED,
    UNRESOLVED
}

data class Finding(
    val id: String,
    val projectId: String,
    val auditSessionId: String,
    val title: String,
    val description: String,
    val severity: Severity,
    val confidence: ConfidenceLevel,
    val filePath: String,
    val lineNumber: Int?,
    val evidence: String,
    val remediation: String,
    val status: FindingStatus,
    val reproductionSteps: String = "",
    val impact: String = ""
)

enum class FileInspectionStatus {
    INDEXED,
    SKIPPED_SIZE_LIMIT,
    SKIPPED_PATH_REJECTED,
    SKIPPED_DEPTH_LIMIT,
    INACCESSIBLE,
    ERROR
}

data class FileRecord(
    val id: String,
    val projectId: String,
    val relativePath: String,
    val fileSize: Long,
    val fileType: String,
    val contentHash: String?,
    val inspectionStatus: FileInspectionStatus
)

data class ImportLimits(
    val maxFileSizeBytes: Long = DEFAULT_MAX_FILE_SIZE_BYTES,
    val maxFileCount: Int = DEFAULT_MAX_FILE_COUNT,
    val maxNestingDepth: Int = DEFAULT_MAX_NESTING_DEPTH,
    val maxPathLength: Int = DEFAULT_MAX_PATH_LENGTH
) {
    companion object {
        const val DEFAULT_MAX_FILE_SIZE_BYTES: Long = 50L * 1024L * 1024L // 50 MB
        const val DEFAULT_MAX_FILE_COUNT: Int = 10_000
        const val DEFAULT_MAX_NESTING_DEPTH: Int = 16
        const val DEFAULT_MAX_PATH_LENGTH: Int = 512
    }
}

data class ImportSummary(
    val projectId: String,
    val totalDiscovered: Int,
    val indexedCount: Int,
    val skippedSizeLimit: Int,
    val skippedPathRejected: Int,
    val skippedDepthLimit: Int,
    val inaccessibleCount: Int,
    val errorCount: Int,
    val cancelled: Boolean
)

data class DashboardSummary(
    val projectCount: Int,
    val auditSessionCount: Int,
    val indexedFileCount: Int,
    val registeredScannerCount: Int
)

data class AppPreferences(
    val maxFileSizeMb: Int = 50,
    val maxFileCount: Int = 10_000,
    val maxNestingDepth: Int = 16,
    val redactPathsInLogs: Boolean = true
)
