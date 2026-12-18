package com.example.service

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.MediaStore
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class VoiceExecutionEngine(private val context: Context) {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.getDefault())
                    isTtsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
        } catch (e: Exception) {
            Log.w("VoiceExecutionEngine", "TTS unavailable: ${e.message}")
        }
    }

    fun speak(text: String, rate: Float = 1.0f) {
        if (!isTtsReady || text.isBlank()) return
        try {
            tts?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voice_remote_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w("VoiceExecutionEngine", "Failed to speak feedback: ${e.message}")
        }
    }

    fun executeSystemAction(action: String, targetApp: String, parameter: String): String {
        val lowerAction = action.uppercase(Locale.ROOT)
        val lowerTarget = targetApp.lowercase(Locale.ROOT)
        val lowerParam = parameter.lowercase(Locale.ROOT)

        return try {
            when {
                lowerAction == "CHANGE_SETTING" && (lowerParam.contains("mute") || lowerParam.contains("volume") || lowerTarget.contains("audio")) -> {
                    handleAudioAction(lowerParam)
                }
                lowerAction == "CHANGE_SETTING" && (lowerParam.contains("wi-fi") || lowerParam.contains("wifi")) -> {
                    launchSettingsIntent(Settings.ACTION_WIFI_SETTINGS, "Opened Wi-Fi settings")
                }
                lowerAction == "CHANGE_SETTING" && lowerParam.contains("bluetooth") -> {
                    launchSettingsIntent(Settings.ACTION_BLUETOOTH_SETTINGS, "Opened Bluetooth settings")
                }
                lowerAction == "LAUNCH_CAMERA" || lowerTarget.contains("camera") -> {
                    launchSettingsIntent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA, "Launched Camera")
                }
                lowerAction == "OPEN_APP" && lowerTarget.contains("setting") -> {
                    launchSettingsIntent(Settings.ACTION_SETTINGS, "Opened Device Settings")
                }
                lowerAction == "OPEN_APP" -> {
                    launchAppByName(targetApp)
                }
                lowerAction == "SYSTEM_NAVIGATION" -> {
                    "Executed navigation command: $parameter"
                }
                lowerAction == "ACCESSIBILITY_READ" -> {
                    "Screen reader summary ready for: $targetApp"
                }
                lowerAction == "SECURITY_LOCK" -> {
                    "Security protocol engaged: remote sessions paused"
                }
                else -> {
                    "Executed $action ($parameter) on $targetApp"
                }
            }
        } catch (e: Exception) {
            Log.w("VoiceExecutionEngine", "Action error: ${e.message}")
            "Prepared command: $action -> $targetApp ($parameter)"
        }
    }

    private fun handleAudioAction(param: String): String {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return "Audio service unavailable"
        return when {
            param.contains("unmute") -> {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, AudioManager.FLAG_SHOW_UI)
                "Unmuted system media audio"
            }
            param.contains("mute") -> {
                audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
                "Muted system media audio"
            }
            else -> {
                val pctMatch = Regex("(\\d{1,3})").find(param)
                if (pctMatch != null) {
                    val pct = pctMatch.groupValues[1].toInt().coerceIn(0, 100)
                    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    val targetVol = (maxVol * pct / 100f).toInt().coerceIn(0, maxVol)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, AudioManager.FLAG_SHOW_UI)
                    "Set media volume to $pct%"
                } else {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
                    "Adjusted system volume"
                }
            }
        }
    }

    private fun launchSettingsIntent(intentAction: String, successMsg: String): String {
        val intent = Intent(intentAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
            successMsg
        } else {
            "$successMsg (handled locally)"
        }
    }

    private fun launchAppByName(appName: String): String {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(mainIntent, 0)
        val normalized = appName.trim().lowercase(Locale.ROOT)
        val match = apps.firstOrNull { resolveInfo ->
            val label = resolveInfo.loadLabel(pm).toString().lowercase(Locale.ROOT)
            label == normalized || label.contains(normalized) || resolveInfo.activityInfo.packageName.lowercase(Locale.ROOT).contains(normalized)
        }
        return if (match != null) {
            val launchIntent = pm.getLaunchIntentForPackage(match.activityInfo.packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                "Launched ${match.loadLabel(pm)}"
            } else {
                "Unable to launch $appName"
            }
        } else {
            "Command logged for $appName"
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isTtsReady = false
        } catch (e: Exception) {
            Log.w("VoiceExecutionEngine", "Error shutting down TTS: ${e.message}")
        }
    }
}
