package com.hkm.shotsnap.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hkm.shotsnap.data.local.dao.CaptureDao
import com.hkm.shotsnap.data.local.entity.CaptureEntity

@Database(
    entities = [CaptureEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShotSnapDatabase : RoomDatabase() {
    abstract fun captureDao(): CaptureDao

    companion object {
        @Volatile
        private var INSTANCE: ShotSnapDatabase? = null

        fun getInstance(context: Context): ShotSnapDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShotSnapDatabase::class.java,
                    "shotsnap_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}