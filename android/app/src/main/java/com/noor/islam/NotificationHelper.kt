package com.noor.islam

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationHelper {
    const val CH_ADHAN = "adhan"
    const val CH_REMINDER = "reminder"
    const val CH_ONGOING = "ongoing"
    const val ID_ONGOING = 9001

    fun ensureChannels(c: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_ADHAN, "الأذان", NotificationManager.IMPORTANCE_HIGH).apply { setSound(null, null) })
        nm.createNotificationChannel(NotificationChannel(CH_REMINDER, "الصلاة على النبي ﷺ", NotificationManager.IMPORTANCE_DEFAULT).apply { setSound(null, null) })
        nm.createNotificationChannel(NotificationChannel(CH_ONGOING, "الصلاة القادمة", NotificationManager.IMPORTANCE_LOW))
    }

    fun openApp(c: Context): PendingIntent =
        PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    fun adhan(c: Context, text: String): Notification {
        val stop = PendingIntent.getBroadcast(c, 1, Intent(c, StopReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(c, CH_ADHAN)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("نور الإسلام")
            .setContentText(text)
            .setContentIntent(openApp(c))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .addAction(0, "إيقاف", stop)
            .build()
    }

    fun ongoing(c: Context, title: String, body: String) {
        val n = NotificationCompat.Builder(c, CH_ONGOING)
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle(title).setContentText(body)
            .setContentIntent(openApp(c)).setOngoing(true).setOnlyAlertOnce(true).setSilent(true)
            .build()
        try { c.getSystemService(NotificationManager::class.java).notify(ID_ONGOING, n) } catch (_: SecurityException) {}
    }
    fun clearOngoing(c: Context) = c.getSystemService(NotificationManager::class.java).cancel(ID_ONGOING)

    fun reminder(c: Context) {
        val n = NotificationCompat.Builder(c, CH_REMINDER)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("نور الإسلام").setContentText("صلِّ على النبي ﷺ")
            .setContentIntent(openApp(c)).setAutoCancel(true).build()
        try { c.getSystemService(NotificationManager::class.java).notify(9002, n) } catch (_: SecurityException) {}
    }
}
