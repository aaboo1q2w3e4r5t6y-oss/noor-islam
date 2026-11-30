package com.noor.islam

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** تخزين قائمة الأذان القادمة والتذكير (للجدولة بعد إعادة التشغيل وللويدجت). */
object Store {
    private const val P = "noor_native"
    private fun sp(c: Context) = c.getSharedPreferences(P, Context.MODE_PRIVATE)

    fun saveList(c: Context, json: String) = sp(c).edit().putString("adhan_list", json).apply()
    fun list(c: Context): JSONArray = try { JSONArray(sp(c).getString("adhan_list", "[]")) } catch (e: Exception) { JSONArray() }

    fun saveWidget(c: Context, json: String) = sp(c).edit().putString("widget_list", json).apply()
    fun widget(c: Context): JSONArray = try { JSONArray(sp(c).getString("widget_list", "[]")) } catch (e: Exception) { JSONArray() }

    var reminderMinutes: Int = 0
    fun saveReminder(c: Context, m: Int) = sp(c).edit().putInt("rem_min", m).apply()
    fun reminder(c: Context): Int = sp(c).getInt("rem_min", 0)

    fun requestCodes(c: Context): MutableSet<String> = sp(c).getStringSet("codes", emptySet())!!.toMutableSet()
    fun saveCodes(c: Context, s: Set<String>) = sp(c).edit().putStringSet("codes", s).apply()

    fun nextAfter(arr: JSONArray, now: Long): JSONObject? {
        var best: JSONObject? = null
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val at = o.optLong("at")
            if (at > now && (best == null || at < best.optLong("at"))) best = o
        }
        return best
    }
}
