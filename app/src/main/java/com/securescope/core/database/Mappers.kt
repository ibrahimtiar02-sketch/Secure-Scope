package com.securescope.core.database

import com.securescope.core.database.entity.AuditSessionEntity
import com.securescope.core.database.entity.FileRecordEntity
import com.securescope.core.database.entity.FindingEntity
import com.securescope.core.database.entity.ProjectEntity
import com.securescope.domain.models.AuditSession
import com.securescope.domain.models.AuditSessionStatus
import com.securescope.domain.models.ConfidenceLevel
import com.securescope.domain.models.FileInspectionStatus
import com.securescope.domain.models.FileRecord
import com.securescope.domain.models.Finding
import com.securescope.domain.models.FindingStatus
import com.securescope.domain.models.Project
import com.securescope.domain.models.ProjectStatus
import com.securescope.domain.models.ProjectType
import com.securescope.domain.models.Severity

fun ProjectEntity.toDomain(): Project = Project(
    id = id,
    name = name,
    sourceUri = sourceUri,
    projectType = runCatching { ProjectType.valueOf(projectType) }.getOrDefault(ProjectType.UNKNOWN),
    importedAt = importedAt,
    status = runCatching { ProjectStatus.valueOf(status) }.getOrDefault(ProjectStatus.READY),
    totalFiles = totalFiles,
    skippedFiles = skippedFiles,
    inaccessibleFiles = inaccessibleFiles
)

fun Project.toEntity(): ProjectEntity = ProjectEntity(
    id = id,
    name = name,
    sourceUri = sourceUri,
    projectType = projectType.name,
    importedAt = importedAt,
    status = status.name,
    totalFiles = totalFiles,
    skippedFiles = skippedFiles,
    inaccessibleFiles = inaccessibleFiles
)

fun AuditSessionEntity.toDomain(): AuditSession = AuditSession(
    id = id,
    projectId = projectId,
    startedAt = startedAt,
    completedAt = completedAt,
    status = runCatching { AuditSessionStatus.valueOf(status) }.getOrDefault(AuditSessionStatus.NOT_RUN),
    notes = notes
)

fun AuditSession.toEntity(): AuditSessionEntity = AuditSessionEntity(
    id = id,
    projectId = projectId,
    startedAt = startedAt,
    completedAt = completedAt,
    status = status.name,
    notes = notes
)

fun FindingEntity.toDomain(): Finding = Finding(
    id = id,
    projectId = projectId,
    auditSessionId = auditSessionId,
    title = title,
    description = description,
    severity = runCatching { Severity.valueOf(severity) }.getOrDefault(Severity.INFO),
    confidence = runCatching { ConfidenceLevel.valueOf(confidence) }.getOrDefault(ConfidenceLevel.LOW),
    filePath = filePath,
    lineNumber = lineNumber,
    evidence = evidence,
    remediation = remediation,
    status = runCatching { FindingStatus.valueOf(status) }.getOrDefault(FindingStatus.UNRESOLVED),
    reproductionSteps = reproductionSteps,
    impact = impact
)

fun Finding.toEntity(): FindingEntity = FindingEntity(
    id = id,
    projectId = projectId,
    auditSessionId = auditSessionId,
    title = title,
    description = description,
    severity = severity.name,
    confidence = confidence.name,
    filePath = filePath,
    lineNumber = lineNumber,
    evidence = evidence,
    remediation = remediation,
    status = status.name,
    reproductionSteps = reproductionSteps,
    impact = impact
)

fun FileRecordEntity.toDomain(): FileRecord = FileRecord(
    id = id,
    projectId = projectId,
    relativePath = relativePath,
    fileSize = fileSize,
    fileType = fileType,
    contentHash = contentHash,
    inspectionStatus = runCatching { FileInspectionStatus.valueOf(inspectionStatus) }
        .getOrDefault(FileInspectionStatus.ERROR)
)

fun FileRecord.toEntity(): FileRecordEntity = FileRecordEntity(
    id = id,
    projectId = projectId,
    relativePath = relativePath,
    fileSize = fileSize,
    fileType = fileType,
    contentHash = contentHash,
    inspectionStatus = inspectionStatus.name
)
