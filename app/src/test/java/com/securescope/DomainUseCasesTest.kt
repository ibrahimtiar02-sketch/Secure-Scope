package com.securescope

import com.securescope.core.common.AppResult
import com.securescope.core.security.ReadOnlyGuard
import com.securescope.domain.models.AuditSession
import com.securescope.domain.models.AuditSessionStatus
import com.securescope.domain.models.FileRecord
import com.securescope.domain.models.Project
import com.securescope.domain.models.ProjectType
import com.securescope.domain.repositories.AuditSessionRepository
import com.securescope.domain.repositories.FileRecordRepository
import com.securescope.domain.repositories.ProjectRepository
import com.securescope.domain.usecases.CreateAuditSessionUseCase
import com.securescope.domain.usecases.CreateProjectUseCase
import com.securescope.domain.usecases.ObserveDashboardSummaryUseCase
import com.securescope.domain.usecases.RemoveProjectReferenceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeProjectRepo : ProjectRepository {
    val store = MutableStateFlow<List<Project>>(emptyList())
    override fun observeProjects(): Flow<List<Project>> = store
    override fun observeProjectCount(): Flow<Int> = store.map { it.size }
    override fun observeProjectById(projectId: String): Flow<Project?> = store.map { l -> l.find { it.id == projectId } }
    override suspend fun getProjectById(projectId: String): Project? = store.value.find { it.id == projectId }
    override suspend fun upsertProject(project: Project) {
        store.value = store.value.filterNot { it.id == project.id } + project
    }
    override suspend fun removeProjectReference(projectId: String) {
        store.value = store.value.filterNot { it.id == projectId }
    }
}

private class FakeSessionRepo : AuditSessionRepository {
    val store = MutableStateFlow<List<AuditSession>>(emptyList())
    override fun observeAllSessions(): Flow<List<AuditSession>> = store
    override fun observeSessionCount(): Flow<Int> = store.map { it.size }
    override fun observeSessionsForProject(projectId: String): Flow<List<AuditSession>> = store.map { l -> l.filter { it.projectId == projectId } }
    override suspend fun insertSession(session: AuditSession) { store.value = store.value + session }
    override suspend fun updateSession(session: AuditSession) {
        store.value = store.value.filterNot { it.id == session.id } + session
    }
}

private class FakeFileRepo : FileRecordRepository {
    val store = MutableStateFlow<List<FileRecord>>(emptyList())
    override fun observeFilesForProject(projectId: String): Flow<List<FileRecord>> = store.map { l -> l.filter { it.projectId == projectId } }
    override fun observeTotalFileCount(): Flow<Int> = store.map { it.size }
    override suspend fun replaceFilesForProject(projectId: String, files: List<FileRecord>) {
        store.value = store.value.filterNot { it.projectId == projectId } + files
    }
}

class DomainUseCasesTest {

    @Test
    fun createProjectRejectsInvalidMetadata() = runTest {
        val useCase = CreateProjectUseCase(FakeProjectRepo())
        assertTrue(useCase("", "content://tree/abc", ProjectType.ANDROID) is AppResult.Failure)
        assertTrue(useCase("Demo", "", ProjectType.ANDROID) is AppResult.Failure)
    }

    @Test
    fun createAndRemoveProjectReferenceWorks() = runTest {
        val repo = FakeProjectRepo()
        val create = CreateProjectUseCase(repo)
        val remove = RemoveProjectReferenceUseCase(repo)

        val created = create("Sample", "content://tree/sample", ProjectType.ANDROID) as AppResult.Success
        assertEquals(1, repo.observeProjectCount().first())

        remove(created.data.id)
        assertEquals(0, repo.observeProjectCount().first())
    }

    @Test
    fun createAuditSessionMarksNotRunInPhase1() = runTest {
        val pRepo = FakeProjectRepo()
        val sRepo = FakeSessionRepo()
        val created = CreateProjectUseCase(pRepo)("Sample", "content://tree/sample", ProjectType.ANDROID) as AppResult.Success
        val session = CreateAuditSessionUseCase(pRepo, sRepo)(created.data.id) as AppResult.Success

        assertEquals(AuditSessionStatus.NOT_RUN, session.data.status)
    }

    @Test
    fun dashboardReturnsGenuineCountsOnly() = runTest {
        val pRepo = FakeProjectRepo()
        val sRepo = FakeSessionRepo()
        val fRepo = FakeFileRepo()
        val useCase = ObserveDashboardSummaryUseCase(pRepo, sRepo, fRepo, emptyList())

        val initial = useCase().first()
        assertEquals(0, initial.projectCount)
        assertEquals(0, initial.auditSessionCount)
        assertEquals(0, initial.indexedFileCount)
        assertEquals(0, initial.registeredScannerCount)
    }

    @Test
    fun readOnlyGuardBlocksWriteModesAndUnsafeSchemes() {
        assertTrue(ReadOnlyGuard.assertReadOnlyMode("r"))
        assertFalse(ReadOnlyGuard.assertReadOnlyMode("rw"))
        assertFalse(ReadOnlyGuard.assertReadOnlyMode("w"))
        assertTrue(ReadOnlyGuard.isSafeSourceScheme("content"))
        assertFalse(ReadOnlyGuard.isSafeSourceScheme("file"))
        assertFalse(ReadOnlyGuard.isSafeSourceScheme("http"))
    }
}
