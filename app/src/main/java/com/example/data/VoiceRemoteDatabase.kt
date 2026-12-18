package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SecurityAuditLog::class,
        VoiceMacro::class,
        AppPermissionRule::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VoiceRemoteDatabase : RoomDatabase() {
    abstract fun securityAuditLogDao(): SecurityAuditLogDao
    abstract fun voiceMacroDao(): VoiceMacroDao
    abstract fun appPermissionRuleDao(): AppPermissionRuleDao

    companion object {
        @Volatile
        private var INSTANCE: VoiceRemoteDatabase? = null

        fun getDatabase(context: Context): VoiceRemoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VoiceRemoteDatabase::class.java,
                    "voice_remote_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
