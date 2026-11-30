package com.noor.islam

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) manager.updateAppWidget(id, build(context))
        scheduleNextRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION) refreshAll(context)
    }

    companion object {
        const val ACTION = "com.noor.islam.WIDGET_REFRESH"

        fun refreshAll(c: Context) {
            val m = AppWidgetManager.getInstance(c)
            val ids = m.getAppWidgetIds(ComponentName(c, PrayerWidget::class.java))
            if (ids.isEmpty()) return
            val v = build(c)
            for (id in ids) m.updateAppWidget(id, v)
            scheduleNextRefresh(c)
        }

        private fun build(c: Context): RemoteViews {
            val v = RemoteViews(c.packageName, R.layout.widget_prayer)
            val now = System.currentTimeMillis()
            val list = Store.widget(c).let { if (it.length() > 0) it else Store.list(c) }
            val next = Store.nextAfter(list, now)
            val fmt = SimpleDateFormat("h:mm a", Locale("ar"))
            if (next != null) {
                val at = next.optLong("at")
                v.setTextViewText(R.id.w_name, next.optString("name", "--"))
                v.setTextViewText(R.id.w_time, fmt.format(Date(at)))
                val mins = ((at - now) / 60000L).toInt()
                v.setTextViewText(R.id.w_rest, "بعد ${mins / 60} ساعة و${mins % 60} دقيقة")
                val rest = StringBuilder()
                var shown = 0
                for (i in 0 until list.length()) {
                    val o = list.optJSONObject(i) ?: continue
                    if (o.optLong("at") > at && shown < 3) { rest.append(o.optString("name")).append(' ').append(fmt.format(Date(o.optLong("at")))).append("  "); shown++ }
                }
                v.setTextViewText(R.id.w_list, rest.toString().trim())
            } else {
                v.setTextViewText(R.id.w_name, "افتح التطبيق")
                v.setTextViewText(R.id.w_time, "لتحديث المواقيت")
                v.setTextViewText(R.id.w_rest, ""); v.setTextViewText(R.id.w_list, "")
            }
            v.setOnClickPendingIntent(R.id.widget_root, NotificationHelper.openApp(c))
            return v
        }

        /** تحديث الويدجت عند موعد الصلاة التالية (أو كل 30 دقيقة كحد أقصى). */
        private fun scheduleNextRefresh(c: Context) {
            val list = Store.widget(c).let { if (it.length() > 0) it else Store.list(c) }
            val now = System.currentTimeMillis()
            val next = Store.nextAfter(list, now)?.optLong("at") ?: (now + 30 * 60_000L)
            val at = minOf(next + 1000, now + 30 * 60_000L)
            val i = Intent(c, PrayerWidget::class.java).setAction(ACTION)
            val p = PendingIntent.getBroadcast(c, 5151, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val am = c.getSystemService(AlarmManager::class.java)
            try { am.setAndAllowWhileIdle(AlarmManager.RTC, at, p) } catch (_: Exception) {}
        }
    }
}
