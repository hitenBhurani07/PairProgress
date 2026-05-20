package com.hiten.pairprogress.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.hiten.pairprogress.data.local.converters.PairProgressTypeConverters
import com.hiten.pairprogress.data.local.dao.HabitDraftDao
import com.hiten.pairprogress.data.local.dao.HabitLogDao
import com.hiten.pairprogress.data.local.dao.SyncQueueDao
import com.hiten.pairprogress.data.local.entity.HabitDraftEntity
import com.hiten.pairprogress.data.local.entity.HabitEntity
import com.hiten.pairprogress.data.local.entity.HabitLogEntity
import com.hiten.pairprogress.data.local.entity.SyncQueueEntity

@Database(
    entities = [
        HabitEntity::class,
        HabitDraftEntity::class,
        HabitLogEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(PairProgressTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun habitDraftDao(): HabitDraftDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun syncQueueDao(): SyncQueueDao
}
