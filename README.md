# نور الإسلام — ويب + أندرويد + آيفون + ويندوز

```
web/       التطبيق نفسه (index.html + PWA)  ← المصدر الوحيد
android/   مشروع APK (WebView)
ios/       مشروع iPhone (SwiftUI + XcodeGen)
windows/   مثبّت EXE (Electron)  ← مضاف حديثاً
site/      صفحة اختيار التحميل (أندرويد / آيفون / ويندوز)
.github/workflows/
  release.yml   يبني APK + EXE + IPA وينشرها في Releases بأسماء ثابتة
  pages.yml     ينشر صفحة التحميل على الجذر، والتطبيق على /app/
```
رابط الصفحة بعد التفعيل:  https://<حسابك>.github.io/<المستودع>/

## التعديل
عدّل `web/index.html` فقط، ثم أصدر نسخة جديدة بوسم `v...` وسيُبنى كل شيء تلقائياً.
تنبيه: لم يُبنَ أي جزء محلياً؛ أول بناء على GitHub هو الاختبار الفعلي.
