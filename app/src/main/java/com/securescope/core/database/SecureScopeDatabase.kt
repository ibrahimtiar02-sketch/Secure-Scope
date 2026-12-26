package com.securescope.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import com.securescope.core.database.dao.AuditSessionDao
import com.securescope.core.database.dao.FileRecordDao
import com.securescope.core.database.dao.FindingDao
import com.securescope.core.database.dao.ProjectDao
import com.securescope.core.database.entity.AuditSessionEntity
import com.securescope.core.database.entity.FileRecordEntity
import com.securescope.core.database.entity.FindingEntity
import com.securescope.core.database.entity.ProjectEntity

@Database(
    entities = [
        ProjectEntity::class,
        AuditSessionEntity::class,
        FindingEntity::class,
        FileRecordEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SecureScopeDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun auditSessionDao(): AuditSessionDao
    abstract fun findingDao(): FindingDao
    abstract fun fileRecordDao(): FileRecordDao

    companion object {
        private const val DB_NAME = "secure_scope_local.db"

        /** Register explicit migrations here for schema v2+ to preserve user data. */
        val MIGRATIONS: Array<Migration> = emptyArray()

        @Volatile
        private var instance: SecureScopeDatabase? = null

        fun getInstance(context: Context): SecureScopeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SecureScopeDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(*MIGRATIONS)
                    .build()
                    .also { instance = it }
            }
    }
}
