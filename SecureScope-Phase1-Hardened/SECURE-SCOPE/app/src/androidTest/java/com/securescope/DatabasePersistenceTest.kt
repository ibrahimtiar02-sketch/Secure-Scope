package com.securescope

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.securescope.core.database.RoomProjectRepository
import com.securescope.core.database.SecureScopeDatabase
import com.securescope.domain.models.Project
import com.securescope.domain.models.ProjectStatus
import com.securescope.domain.models.ProjectType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabasePersistenceTest {

    private lateinit var db: SecureScopeDatabase
    private lateinit var repo: RoomProjectRepository

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SecureScopeDatabase::class.java
        ).allowMainThreadQueries().build()
        repo = RoomProjectRepository(db.projectDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun persistsAndRemovesProjectReference() = runTest {
        val project = Project(
            id = "proj-1",
            name = "Test Project",
            sourceUri = "content://tree/test",
            projectType = ProjectType.ANDROID,
            importedAt = 100L,
            status = ProjectStatus.READY
        )
        repo.upsertProject(project)
        assertEquals(1, repo.observeProjectCount().first())
        assertEquals("Test Project", repo.getProjectById("proj-1")?.name)

        repo.removeProjectReference("proj-1")
        assertNull(repo.getProjectById("proj-1"))
        assertEquals(0, repo.observeProjectCount().first())
    }
}
