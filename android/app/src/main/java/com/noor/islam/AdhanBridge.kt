package com.noor.islam

import android.content.Context
import android.content.Intent
import android.webkit.JavascriptInterface
import android.widget.Toast
import org.json.JSONArray

/** واجهة window.AndroidAdhan التي يستدعيها تبويب الأذان في الويب. */
class AdhanBridge(private val c: Context) {
    @JavascriptInterface fun schedule(json: String) {
        Store.saveList(c, json)
        AdhanScheduler.schedule(c, try { JSONArray(json) } catch (e: Exception) { JSONArray() })
    }
    @JavascriptInterface fun stop() { c.stopService(Intent(c, AdhanService::class.java)) }
    @JavascriptInterface fun test(voice: String) {
        val arr = JSONArray().put(org.json.JSONObject()
            .put("at", System.currentTimeMillis() + 10_000L).put("sound", voice).put("name", "تجربة"))
        AdhanScheduler.schedule(c, arr)
    }
    @JavascriptInterface fun download(id: String, name: String) {
        android.os.Handler(c.mainLooper).post { Toast.makeText(c, "أصوات الأذان مدمجة في التطبيق ✓", Toast.LENGTH_SHORT).show() }
    }
}
