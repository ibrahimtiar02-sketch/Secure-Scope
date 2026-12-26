package com.securescope.core.database

import com.securescope.core.database.dao.AuditSessionDao
import com.securescope.core.database.dao.FileRecordDao
import com.securescope.core.database.dao.FindingDao
import com.securescope.core.database.dao.ProjectDao
import com.securescope.domain.models.AuditSession
import com.securescope.domain.models.FileRecord
import com.securescope.domain.models.Finding
import com.securescope.domain.models.Project
import com.securescope.domain.repositories.AuditSessionRepository
import com.securescope.domain.repositories.FileRecordRepository
import com.securescope.domain.repositories.FindingRepository
import com.securescope.domain.repositories.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProjectRepository(private val dao: ProjectDao) : ProjectRepository {
    override fun observeProjects(): Flow<List<Project>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeProjectCount(): Flow<Int> = dao.observeCount()

    override fun observeProjectById(projectId: String): Flow<Project?> =
        dao.observeById(projectId).map { it?.toDomain() }

    override suspend fun getProjectById(projectId: String): Project? =
        dao.getById(projectId)?.toDomain()

    override suspend fun upsertProject(project: Project) =
        dao.upsert(project.toEntity())

    override suspend fun removeProjectReference(projectId: String) =
        dao.deleteById(projectId)
}

class RoomAuditSessionRepository(private val dao: AuditSessionDao) : AuditSessionRepository {
    override fun observeAllSessions(): Flow<List<AuditSession>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSessionCount(): Flow<Int> = dao.observeCount()

    override fun observeSessionsForProject(projectId: String): Flow<List<AuditSession>> =
        dao.observeByProject(projectId).map { list -> list.map { it.toDomain() } }

    override suspend fun insertSession(session: AuditSession) =
        dao.insert(session.toEntity())

    override suspend fun updateSession(session: AuditSession) =
        dao.update(session.toEntity())
}

class RoomFindingRepository(private val dao: FindingDao) : FindingRepository {
    override fun observeFindingsForSession(sessionId: String): Flow<List<Finding>> =
        dao.observeBySession(sessionId).map { list -> list.map { it.toDomain() } }

    override suspend fun insertFindings(findings: List<Finding>) =
        dao.insertAll(findings.map { it.toEntity() })
}

class RoomFileRecordRepository(private val dao: FileRecordDao) : FileRecordRepository {
    override fun observeFilesForProject(projectId: String): Flow<List<FileRecord>> =
        dao.observeByProject(projectId).map { list -> list.map { it.toDomain() } }

    override fun observeTotalFileCount(): Flow<Int> = dao.observeIndexedCount()

    override suspend fun replaceFilesForProject(projectId: String, files: List<FileRecord>) =
        dao.replaceForProject(projectId, files.map { it.toEntity() })
}
