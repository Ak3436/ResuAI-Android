
package com.alok.resumemind.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ResumeHistoryEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(ResumeHistoryTypeConverters::class)
abstract class ResumeHistoryDatabase : RoomDatabase() {

    abstract fun resumeHistoryDao(): ResumeHistoryDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(
                database: SupportSQLiteDatabase
            ) {
                database.execSQL(
                    "ALTER TABLE resume_history ADD COLUMN targetJobRole TEXT"
                )
            }
        }
    }
}
