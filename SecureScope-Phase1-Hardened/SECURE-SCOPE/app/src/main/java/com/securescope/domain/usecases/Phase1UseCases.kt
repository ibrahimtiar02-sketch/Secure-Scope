package com.securescope.domain.usecases

import com.securescope.core.common.AppResult
import com.securescope.domain.contracts.SecurityScanner
import com.securescope.domain.models.AuditSession
import com.securescope.domain.models.AuditSessionStatus
import com.securescope.domain.models.DashboardSummary
import com.securescope.domain.models.Project
import com.securescope.domain.models.ProjectStatus
import com.securescope.domain.models.ProjectType
import com.securescope.domain.repositories.AuditSessionRepository
import com.securescope.domain.repositories.FileRecordRepository
import com.securescope.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class ValidateProjectMetadataUseCase {
    operator fun invoke(name: String, sourceUri: String): AppResult<Unit> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return AppResult.Failure("Project name cannot be empty.")
        }
        if (trimmedName.length > MAX_NAME_LENGTH) {
            return AppResult.Failure("Project name must be $MAX_NAME_LENGTH characters or fewer.")
        }
        if (sourceUri.isBlank()) {
            return AppResult.Failure("A valid read-only source URI is required.")
        }
        return AppResult.Success(Unit)
    }

    companion object {
        const val MAX_NAME_LENGTH = 100
    }
}

class CreateProjectUseCase(
    private val projectRepository: ProjectRepository,
    private val validateMetadata: ValidateProjectMetadataUseCase = ValidateProjectMetadataUseCase()
) {
    suspend operator fun invoke(
        name: String,
        sourceUri: String,
        projectType: ProjectType,
        nowMillis: Long = System.currentTimeMillis()
    ): AppResult<Project> {
        val validation = validateMetadata(name, sourceUri)
        if (validation is AppResult.Failure) return validation

        val project = Project(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            sourceUri = sourceUri.trim(),
            projectType = projectType,
            importedAt = nowMillis,
            status = ProjectStatus.READY
        )
        projectRepository.upsertProject(project)
        return AppResult.Success(project)
    }
}

class RemoveProjectReferenceUseCase(
    private val projectRepository: ProjectRepository
) {
    /** Removes only Secure Scope's local metadata reference. Original files are untouched. */
    suspend operator fun invoke(projectId: String): AppResult<Unit> {
        if (projectId.isBlank()) {
            return AppResult.Failure("Invalid project identifier.")
        }
        projectRepository.removeProjectReference(projectId)
        return AppResult.Success(Unit)
    }
}

class CreateAuditSessionUseCase(
    private val projectRepository: ProjectRepository,
    private val auditSessionRepository: AuditSessionRepository
) {
    /**
     * Phase 1 records a real session with status NOT_RUN because no automated
     * vulnerability scanners are registered yet. No fake scans or scores are emitted.
     */
    suspend operator fun invoke(
        projectId: String,
        notes: String = "",
        nowMillis: Long = System.currentTimeMillis()
    ): AppResult<AuditSession> {
        val project = projectRepository.getProjectById(projectId)
            ?: return AppResult.Failure("Project not found.")

        val session = AuditSession(
            id = UUID.randomUUID().toString(),
            projectId = project.id,
            startedAt = nowMillis,
            completedAt = null,
            status = AuditSessionStatus.NOT_RUN,
            notes = notes.trim().ifEmpty {
                "Phase 1 session created. No automated scanners registered yet."
            }
        )
        auditSessionRepository.insertSession(session)
        return AppResult.Success(session)
    }
}

class ObserveDashboardSummaryUseCase(
    private val projectRepository: ProjectRepository,
    private val auditSessionRepository: AuditSessionRepository,
    private val fileRecordRepository: FileRecordRepository,
    private val registeredScanners: List<SecurityScanner>
) {
    operator fun invoke(): Flow<DashboardSummary> = combine(
        projectRepository.observeProjectCount(),
        auditSessionRepository.observeSessionCount(),
        fileRecordRepository.observeTotalFileCount()
    ) { projectCount, sessionCount, fileCount ->
        DashboardSummary(
            projectCount = projectCount,
            auditSessionCount = sessionCount,
            indexedFileCount = fileCount,
            registeredScannerCount = registeredScanners.size
        )
    }
}
