package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityAuditLogDao {
    @Query("SELECT * FROM security_audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<SecurityAuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SecurityAuditLog)

    @Query("DELETE FROM security_audit_logs")
    suspend fun clearLogs()
}

@Dao
interface VoiceMacroDao {
    @Query("SELECT * FROM voice_macros ORDER BY id DESC")
    fun getAllMacros(): Flow<List<VoiceMacro>>

    @Query("SELECT COUNT(*) FROM voice_macros")
    suspend fun countMacros(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMacro(macro: VoiceMacro)

    @Update
    suspend fun updateMacro(macro: VoiceMacro)

    @Query("DELETE FROM voice_macros WHERE id = :macroId")
    suspend fun deleteMacro(macroId: Long)
}

@Dao
interface AppPermissionRuleDao {
    @Query("SELECT * FROM app_permission_rules ORDER BY appName ASC")
    fun getAllAppRules(): Flow<List<AppPermissionRule>>

    @Query("SELECT COUNT(*) FROM app_permission_rules")
    suspend fun countRules(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAppRule(rule: AppPermissionRule)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<AppPermissionRule>)
}
