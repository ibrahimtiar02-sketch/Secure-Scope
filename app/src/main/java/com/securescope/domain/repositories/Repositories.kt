package com.securescope.domain.repositories

import com.securescope.domain.models.AppPreferences
import com.securescope.domain.models.AuditSession
import com.securescope.domain.models.FileRecord
import com.securescope.domain.models.Finding
import com.securescope.domain.models.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeProjects(): Flow<List<Project>>
    fun observeProjectCount(): Flow<Int>
    fun observeProjectById(projectId: String): Flow<Project?>
    suspend fun getProjectById(projectId: String): Project?
    suspend fun upsertProject(project: Project)
    /** Removes only the local reference and metadata. Never modifies or deletes original user files. */
    suspend fun removeProjectReference(projectId: String)
}

interface AuditSessionRepository {
    fun observeAllSessions(): Flow<List<AuditSession>>
    fun observeSessionCount(): Flow<Int>
    fun observeSessionsForProject(projectId: String): Flow<List<AuditSession>>
    suspend fun insertSession(session: AuditSession)
    suspend fun updateSession(session: AuditSession)
}

interface FindingRepository {
    fun observeFindingsForSession(sessionId: String): Flow<List<Finding>>
    suspend fun insertFindings(findings: List<Finding>)
}

interface FileRecordRepository {
    fun observeFilesForProject(projectId: String): Flow<List<FileRecord>>
    fun observeTotalFileCount(): Flow<Int>
    suspend fun replaceFilesForProject(projectId: String, files: List<FileRecord>)
}

interface PreferencesRepository {
    fun observePreferences(): Flow<AppPreferences>
    suspend fun updateLimits(maxFileSizeMb: Int, maxFileCount: Int, maxNestingDepth: Int)
    suspend fun updateRedactPathsInLogs(redact: Boolean)
}
