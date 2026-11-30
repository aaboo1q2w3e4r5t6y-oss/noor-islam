# مشروع أندرويد — نور الإسلام

WebView يحمّل `../web/index.html` عبر `WebViewAssetLoader` (أصل HTTPS آمن: الموقع، البوصلة، Service Worker).
أصوات الأذان (13) وتذكير الصلاة على النبي (2) مستخرجة إلى `res/raw` للتشغيل الأصلي والتطبيق مغلق.

## البناء محلياً (يتطلب Android SDK + Gradle 8.7 + JDK 17)
```bash
cd android
gradle assembleDebug            # الناتج: app/build/outputs/apk/debug/app-debug.apk
```
أو افتح مجلد `android/` في Android Studio ← Run.

## ما الذي يغطيه
| الجزء | الملف |
|---|---|
| جسر `AndroidNative` (الصلاحيات، الويدجت JSON، الإشعار الثابت) | `NativeBridge.kt` |
| جسر `AndroidAdhan` (جدولة/إيقاف/تجربة) | `AdhanBridge.kt` |
| منبهات دقيقة + إعادة الجدولة بعد التشغيل | `AdhanScheduler.kt`, `BootReceiver` |
| تشغيل الأذان في الخلفية (Foreground Service) | `AdhanService.kt` |
| ويدجت الشاشة الرئيسية | `PrayerWidget.kt`, `res/layout/widget_prayer.xml` |

## ملاحظات
- أندرويد 12+: «المنبهات الدقيقة» تُمنح من الإعدادات (يفتحها زر مركز الصلاحيات). بدونها تُجدول منبهات تقريبية.
- التوقيع للإصدار (Release): عرّف أسرار GitHub المذكورة في `.github/workflows/android.yml`.
