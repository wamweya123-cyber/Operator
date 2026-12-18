package com.example.data

import kotlinx.coroutines.flow.Flow

class VoiceRemoteRepository(private val database: VoiceRemoteDatabase) {
    private val logDao = database.securityAuditLogDao()
    private val macroDao = database.voiceMacroDao()
    private val appRuleDao = database.appPermissionRuleDao()

    val allLogs: Flow<List<SecurityAuditLog>> = logDao.getAllLogs()
    val allMacros: Flow<List<VoiceMacro>> = macroDao.getAllMacros()
    val allAppRules: Flow<List<AppPermissionRule>> = appRuleDao.getAllAppRules()

    suspend fun insertLog(log: SecurityAuditLog) = logDao.insertLog(log)

    suspend fun clearLogs() = logDao.clearLogs()

    suspend fun insertMacro(macro: VoiceMacro) = macroDao.insertMacro(macro)

    suspend fun updateMacro(macro: VoiceMacro) = macroDao.updateMacro(macro)

    suspend fun deleteMacro(macroId: Long) = macroDao.deleteMacro(macroId)

    suspend fun insertOrUpdateAppRule(rule: AppPermissionRule) = appRuleDao.insertOrUpdateAppRule(rule)

    suspend fun insertDefaultRulesIfEmpty() {
        if (appRuleDao.countRules() == 0) {
            appRuleDao.insertAll(
                listOf(
                    AppPermissionRule(
                        packageName = "com.android.settings",
                        appName = "Settings",
                        category = "SYSTEM",
                        isRemoteControlAllowed = true,
                        requiresVoicePin = false
                    ),
                    AppPermissionRule(
                        packageName = "com.google.android.youtube",
                        appName = "YouTube",
                        category = "MEDIA",
                        isRemoteControlAllowed = true,
                        requiresVoicePin = false
                    ),
                    AppPermissionRule(
                        packageName = "com.android.camera",
                        appName = "Camera",
                        category = "MEDIA",
                        isRemoteControlAllowed = true,
                        requiresVoicePin = false
                    ),
                    AppPermissionRule(
                        packageName = "com.google.android.apps.messaging",
                        appName = "Messages",
                        category = "MESSAGING",
                        isRemoteControlAllowed = true,
                        requiresVoicePin = false
                    ),
                    AppPermissionRule(
                        packageName = "com.example.mobilebanking",
                        appName = "Mobile Banking",
                        category = "FINANCE",
                        isRemoteControlAllowed = true,
                        requiresVoicePin = true
                    )
                )
            )
        }
        if (macroDao.countMacros() == 0) {
            macroDao.insertMacro(
                VoiceMacro(
                    title = "Good Morning Routine",
                    voiceTrigger = "good morning routine",
                    actionsList = "Unmute Audio | Set Volume 60% | Open Settings",
                    isEnabled = true
                )
            )
            macroDao.insertMacro(
                VoiceMacro(
                    title = "Bedtime Mode",
                    voiceTrigger = "bedtime mode",
                    actionsList = "Mute Audio | Dim Brightness | Lock Screen",
                    isEnabled = true
                )
            )
        }
    }
}
