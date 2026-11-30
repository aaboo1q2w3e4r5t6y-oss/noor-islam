package com.noor.islam

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.core.content.ContextCompat

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val svc = Intent(c, AdhanService::class.java)
            .putExtra("sound", i.getStringExtra("sound") ?: "abdulbasit")
            .putExtra("name", i.getStringExtra("name") ?: "")
        ContextCompat.startForegroundService(c, svc)
        PrayerWidget.refreshAll(c)
    }
}

class StopReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) { c.stopService(Intent(c, AdhanService::class.java)) }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        NotificationHelper.ensureChannels(c)
        NotificationHelper.reminder(c)
        try {
            val id = c.resources.getIdentifier(if (System.currentTimeMillis() / 60000 % 2 == 0L) "r1" else "r2", "raw", c.packageName)
            if (id != 0) {
                val mp = MediaPlayer.create(c, id)
                mp?.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                mp?.setOnCompletionListener { it.release() }
                mp?.start()
            }
        } catch (_: Exception) {}
        AdhanScheduler.scheduleReminder(c) // الجدولة التالية
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        NotificationHelper.ensureChannels(c)
        AdhanScheduler.rescheduleFromStore(c)
    }
}
