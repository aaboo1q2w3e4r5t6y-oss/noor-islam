package com.noor.islam

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder

class AdhanService : Service() {
    private var mp: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationHelper.ensureChannels(this)
        val name = intent?.getStringExtra("name").orEmpty()
        val sound = (intent?.getStringExtra("sound") ?: "abdulbasit").lowercase().replace(Regex("[^a-z0-9_]"), "")
        val note = NotificationHelper.adhan(this, if (name.isNotEmpty()) "حان الآن وقت صلاة $name" else "حان وقت الصلاة")
        if (Build.VERSION.SDK_INT >= 29) startForeground(101, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(101, note)

        release()
        val res = resources.getIdentifier(sound, "raw", packageName).takeIf { it != 0 }
            ?: resources.getIdentifier("abdulbasit", "raw", packageName)
        try {
            mp = MediaPlayer.create(this, res)?.apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                setOnCompletionListener { stopSelf() }
                start()
            }
        } catch (_: Exception) {}
        if (mp == null) stopSelf()
        return START_NOT_STICKY
    }

    private fun release() { try { mp?.stop() } catch (_: Exception) {}; mp?.release(); mp = null }
    override fun onDestroy() { release(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
