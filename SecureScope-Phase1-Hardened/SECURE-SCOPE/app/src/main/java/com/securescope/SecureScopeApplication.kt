package com.securescope

import android.app.Application
import com.securescope.core.auditengine.AuditEngineCoordinator
import com.securescope.core.database.DataStorePreferencesRepository
import com.securescope.core.database.RoomAuditSessionRepository
import com.securescope.core.database.RoomFileRecordRepository
import com.securescope.core.database.RoomFindingRepository
import com.securescope.core.database.RoomProjectRepository
import com.securescope.core.database.SecureScopeDatabase
import com.securescope.core.fileaccess.SafProjectImporter
import com.securescope.domain.contracts.SecurityScanner
import com.securescope.domain.repositories.AuditSessionRepository
import com.securescope.domain.repositories.FileRecordRepository
import com.securescope.domain.repositories.FindingRepository
import com.securescope.domain.repositories.PreferencesRepository
import com.securescope.domain.repositories.ProjectRepository
import com.securescope.domain.usecases.CreateAuditSessionUseCase
import com.securescope.domain.usecases.CreateProjectUseCase
import com.securescope.domain.usecases.ObserveDashboardSummaryUseCase
import com.securescope.domain.usecases.RemoveProjectReferenceUseCase

class AppContainer(application: Application) {
    private val database: SecureScopeDatabase = SecureScopeDatabase.getInstance(application)

    // Phase 1 registers zero vulnerability scanners.
    val registeredScanners: List<SecurityScanner> = emptyList()
    val auditEngineCoordinator: AuditEngineCoordinator = AuditEngineCoordinator(registeredScanners)

    val projectRepository: ProjectRepository = RoomProjectRepository(database.projectDao())
    val auditSessionRepository: AuditSessionRepository = RoomAuditSessionRepository(database.auditSessionDao())
    val findingRepository: FindingRepository = RoomFindingRepository(database.findingDao())
    val fileRecordRepository: FileRecordRepository = RoomFileRecordRepository(database.fileRecordDao())
    val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(application)

    val safProjectImporter: SafProjectImporter = SafProjectImporter(application)

    val createProjectUseCase = CreateProjectUseCase(projectRepository)
    val removeProjectReferenceUseCase = RemoveProjectReferenceUseCase(projectRepository)
    val createAuditSessionUseCase = CreateAuditSessionUseCase(projectRepository, auditSessionRepository)
    val observeDashboardSummaryUseCase = ObserveDashboardSummaryUseCase(
        projectRepository = projectRepository,
        auditSessionRepository = auditSessionRepository,
        fileRecordRepository = fileRecordRepository,
        registeredScanners = registeredScanners
    )
}

class SecureScopeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
