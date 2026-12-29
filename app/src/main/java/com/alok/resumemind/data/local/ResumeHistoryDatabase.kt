
package com.alok.resumemind.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ResumeHistoryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(ResumeHistoryTypeConverters::class)
abstract class ResumeHistoryDatabase : RoomDatabase() {

    abstract fun resumeHistoryDao(): ResumeHistoryDao

}
