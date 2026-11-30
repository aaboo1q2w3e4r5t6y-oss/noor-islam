package com.noor.islam

import android.app.ActivityManager
import android.app.AlarmManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.webkit.JavascriptInterface

/** واجهة window.AndroidNative — كل الدوال التي يستدعيها الويب (مركز الصلاحيات، الويدجت، الإشعارات). */
class NativeBridge(private val a: MainActivity) {
    private val c: Context = a.applicationContext
    private fun ui(f: () -> Unit) = a.runOnUiThread(f)
    private fun launch(i: Intent) = ui { try { a.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {} }

    // ---- الصلاحيات ----
    @JavascriptInterface fun requestAllPerms() { ui { a.requestAll() } }
    @JavascriptInterface fun requestSensors() { /* مستشعرات الحركة لا تحتاج إذناً على أندرويد */ }
    @JavascriptInterface fun hasNotificationPermission(): Boolean = a.hasNotif() &&
        androidx.core.app.NotificationManagerCompat.from(c).areNotificationsEnabled()
    @JavascriptInterface fun requestNotificationPermission() {
        if (a.hasNotif()) openAppSettings() else ui { a.requestNotif() }
    }
    @JavascriptInterface fun requestLocationPermission() { ui { if (!a.hasLocation()) a.requestLocation() } }
    @JavascriptInterface fun openAppSettings() =
        launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${c.packageName}")))

    // ---- التنبيهات الدقيقة ----
    @JavascriptInterface fun canScheduleExactAlarms(): Boolean = AdhanScheduler.canExact(c)
    @JavascriptInterface fun requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= 31)
            launch(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${c.packageName}")))
    }

    // ---- البطارية والخلفية ----
    @JavascriptInterface fun isIgnoringBatteryOptimizations(): Boolean =
        c.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(c.packageName)
    @JavascriptInterface fun requestIgnoreBatteryOptimizations() =
        launch(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${c.packageName}")))
    @JavascriptInterface fun isBackgroundRestricted(): Boolean =
        Build.VERSION.SDK_INT >= 28 && c.getSystemService(ActivityManager::class.java).isBackgroundRestricted

    // ---- الويدجت ----
    @JavascriptInterface fun isWidgetPinned(): Boolean {
        val m = AppWidgetManager.getInstance(c)
        return m.getAppWidgetIds(ComponentName(c, PrayerWidget::class.java)).isNotEmpty()
    }
    @JavascriptInterface fun requestPinWidget() = ui {
        val m = AppWidgetManager.getInstance(c)
        if (Build.VERSION.SDK_INT >= 26 && m.isRequestPinAppWidgetSupported)
            m.requestPinAppWidget(ComponentName(c, PrayerWidget::class.java), null, null)
        else android.widget.Toast.makeText(c, "اضغط مطولاً على الشاشة الرئيسية ← الأدوات ← نور الإسلام", android.widget.Toast.LENGTH_LONG).show()
    }
    /** json = [{"at":<ms>,"name":"الفجر","sound":"..."}, ...] */
    @JavascriptInterface fun updateWidget(json: String) {
        Store.saveWidget(c, json)
        PrayerWidget.refreshAll(c)
    }

    // ---- الإشعار الثابت والتذكير ----
    @JavascriptInterface fun updateOngoingNotification(title: String, body: String) = NotificationHelper.ongoing(c, title, body)
    @JavascriptInterface fun clearOngoingNotification() = NotificationHelper.clearOngoing(c)
    @JavascriptInterface fun setReminderMinutes(m: Int) {
        Store.saveReminder(c, if (m in 5..15) m else 0)
        AdhanScheduler.scheduleReminder(c)
    }
}
