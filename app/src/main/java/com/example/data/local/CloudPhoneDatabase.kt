package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CloudPhoneInstance
import com.example.data.model.PhoneSnapshot

@Database(
    entities = [CloudPhoneInstance::class, PhoneSnapshot::class],
    version = 1,
    exportSchema = false
)
abstract class CloudPhoneDatabase : RoomDatabase() {
    abstract fun cloudPhoneDao(): CloudPhoneDao

    companion object {
        @Volatile
        private var INSTANCE: CloudPhoneDatabase? = null

        fun getInstance(context: Context): CloudPhoneDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CloudPhoneDatabase::class.java,
                    "cloudphone_noreload.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
