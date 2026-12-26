package com.securescope.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.securescope.core.database.entity.AuditSessionEntity
import com.securescope.core.database.entity.FileRecordEntity
import com.securescope.core.database.entity.FindingEntity
import com.securescope.core.database.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY importedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT COUNT(*) FROM projects")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AuditSessionDao {
    @Query("SELECT * FROM audit_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<AuditSessionEntity>>

    @Query("SELECT COUNT(*) FROM audit_sessions")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM audit_sessions WHERE projectId = :projectId ORDER BY startedAt DESC")
    fun observeByProject(projectId: String): Flow<List<AuditSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: AuditSessionEntity)

    @Update
    suspend fun update(session: AuditSessionEntity)
}

@Dao
interface FindingDao {
    @Query("SELECT * FROM findings WHERE auditSessionId = :sessionId ORDER BY severity ASC")
    fun observeBySession(sessionId: String): Flow<List<FindingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(findings: List<FindingEntity>)
}

@Dao
interface FileRecordDao {
    @Query("SELECT * FROM file_records WHERE projectId = :projectId ORDER BY relativePath ASC")
    fun observeByProject(projectId: String): Flow<List<FileRecordEntity>>

    @Query("SELECT COUNT(*) FROM file_records WHERE inspectionStatus = 'INDEXED'")
    fun observeIndexedCount(): Flow<Int>

    @Query("DELETE FROM file_records WHERE projectId = :projectId")
    suspend fun deleteByProject(projectId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<FileRecordEntity>)

    @Transaction
    suspend fun replaceForProject(projectId: String, records: List<FileRecordEntity>) {
        deleteByProject(projectId)
        insertAll(records)
    }
}
