# نسخة الويب / PWA (Windows • Linux • macOS • Android • iOS 16.4+)

الملفات: `index.html` (التطبيق كاملاً)، `manifest.webmanifest`، `sw.js`، `icons/`.

## تشغيل محلي
```bash
cd web
python3 -m http.server 8080      # ثم افتح http://localhost:8080
```
`localhost` يُعتبر آمناً، فتعمل الإشعارات والموقع والبوصلة. للنشر استخدم HTTPS (GitHub Pages — انظر `.github/workflows/web-pages.yml`).

## التثبيت كتطبيق مكتبي
- **Chrome / Edge (Windows, Linux, macOS):** أيقونة التثبيت في شريط العنوان ← «تثبيت».
- **Safari على macOS 14+:** ملف ← «إضافة إلى Dock».
- **iPhone/iPad (iOS 16.4+):** Safari ← مشاركة ← «إضافة إلى الشاشة الرئيسية»، ثم افتح التطبيق من الأيقونة وفعّل الإشعارات من «مركز الصلاحيات».
