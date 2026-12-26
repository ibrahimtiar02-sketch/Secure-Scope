package com.securescope.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sourceUri: String,
    val projectType: String,
    val importedAt: Long,
    val status: String,
    val totalFiles: Int,
    val skippedFiles: Int,
    val inaccessibleFiles: Int
)

@Entity(
    tableName = "audit_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class AuditSessionEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val startedAt: Long,
    val completedAt: Long?,
    val status: String,
    val notes: String
)

@Entity(
    tableName = "findings",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AuditSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["auditSessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId"), Index("auditSessionId")]
)
data class FindingEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val auditSessionId: String,
    val title: String,
    val description: String,
    val severity: String,
    val confidence: String,
    val filePath: String,
    val lineNumber: Int?,
    val evidence: String,
    val remediation: String,
    val status: String,
    val reproductionSteps: String,
    val impact: String
)

@Entity(
    tableName = "file_records",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId"), Index(value = ["projectId", "relativePath"], unique = true)]
)
data class FileRecordEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val relativePath: String,
    val fileSize: Long,
    val fileType: String,
    val contentHash: String?,
    val inspectionStatus: String
)
