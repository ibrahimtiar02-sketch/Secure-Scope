package com.securescope

import com.securescope.core.auditengine.AuditEngineCoordinator
import com.securescope.domain.contracts.ScanRequest
import com.securescope.domain.contracts.ScannerExecutionStatus
import com.securescope.domain.models.Project
import com.securescope.domain.models.ProjectStatus
import com.securescope.domain.models.ProjectType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditEngineCoordinatorTest {

    private val sampleProject = Project(
        id = "p-1",
        name = "Demo",
        sourceUri = "content://tree/demo",
        projectType = ProjectType.ANDROID,
        importedAt = 1L,
        status = ProjectStatus.READY
    )

    @Test
    fun returnsNotRunWhenNoScannersRegistered() = runTest {
        val coordinator = AuditEngineCoordinator(emptyList())
        val results = coordinator.runSession(ScanRequest("s-1", sampleProject, emptyList(), readOnlyConfirmed = true))
        assertEquals(1, results.size)
        assertEquals(ScannerExecutionStatus.NOT_RUN, results[0].executionStatus)
        assertTrue(results[0].findings.isEmpty())
    }

    @Test
    fun refusesRunWhenReadOnlyNotConfirmed() = runTest {
        val coordinator = AuditEngineCoordinator(emptyList())
        val results = coordinator.runSession(ScanRequest("s-1", sampleProject, emptyList(), readOnlyConfirmed = false))
        assertEquals(ScannerExecutionStatus.NOT_RUN, results[0].executionStatus)
    }
}
