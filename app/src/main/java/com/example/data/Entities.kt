package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "security_audit_logs")
data class SecurityAuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val voiceCommand: String,
    val detectedIntent: String,
    val targetApp: String,
    val status: String,
    val details: String
)

@Entity(tableName = "voice_macros")
data class VoiceMacro(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val voiceTrigger: String,
    val actionsList: String,
    val isEnabled: Boolean = true
)

@Entity(tableName = "app_permission_rules")
data class AppPermissionRule(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String,
    val isRemoteControlAllowed: Boolean = true,
    val requiresVoicePin: Boolean = false
)
