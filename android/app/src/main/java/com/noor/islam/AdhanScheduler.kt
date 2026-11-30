package com.noor.islam

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray

object AdhanScheduler {
    private const val MAX = 64 // حد أقصى معقول للمنبهات المجدولة

    fun canExact(c: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || c.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    private fun pi(c: Context, code: Int, i: Intent) =
        PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun setAt(c: Context, at: Long, p: PendingIntent) {
        val am = c.getSystemService(AlarmManager::class.java)
        try {
            if (canExact(c)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        }
    }

    /** يلغي القديم ويجدول القائمة [{at, sound, name}] */
    fun schedule(c: Context, arr: JSONArray) {
        cancelAll(c)
        val now = System.currentTimeMillis()
        val codes = mutableSetOf<String>()
        var n = 0
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val at = o.optLong("at")
            if (at <= now || n >= MAX) continue
            val code = (at / 1000L % 1_000_000_000L).toInt()
            val it = Intent(c, AdhanReceiver::class.java)
                .putExtra("sound", o.optString("sound", "abdulbasit"))
                .putExtra("name", o.optString("name", ""))
            setAt(c, at, pi(c, code, it))
            codes.add(code.toString()); n++
        }
        Store.saveCodes(c, codes)
        PrayerWidget.refreshAll(c)
    }

    fun cancelAll(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        for (code in Store.requestCodes(c)) am.cancel(pi(c, code.toInt(), Intent(c, AdhanReceiver::class.java)))
        Store.saveCodes(c, emptySet())
    }

    fun rescheduleFromStore(c: Context) {
        schedule(c, Store.list(c))
        scheduleReminder(c)
    }

    // ---- تذكير الصلاة على النبي ----
    fun scheduleReminder(c: Context) {
        val m = Store.reminder(c)
        val am = c.getSystemService(AlarmManager::class.java)
        val p = pi(c, 4242, Intent(c, ReminderReceiver::class.java))
        am.cancel(p)
        if (m > 0) setAt(c, System.currentTimeMillis() + m * 60_000L, p)
    }
}
