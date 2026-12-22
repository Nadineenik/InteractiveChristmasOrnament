package com.nadinee.interactivechristmasornament.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [OrnamentEntity::class], version = 1, exportSchema = false)
abstract class OrnamentDatabase : RoomDatabase() {
    abstract fun ornamentDao(): OrnamentDao

    companion object {
        @Volatile
        private var INSTANCE: OrnamentDatabase? = null

        fun getInstance(context: Context): OrnamentDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    OrnamentDatabase::class.java,
                    "ornament_studio.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
