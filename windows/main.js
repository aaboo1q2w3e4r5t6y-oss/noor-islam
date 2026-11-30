// نور الإسلام — غلاف سطح المكتب (Windows) فوق نفس ملف web/index.html
const { app, BrowserWindow, protocol, net, session, shell, Menu, Tray, ipcMain, nativeImage } = require('electron');
const path = require('path');
const { pathToFileURL } = require('url');

// مخطّط app:// آمن (secure context) ليعمل الإشعار والـ Clipboard وغيرها كما في المتصفح
protocol.registerSchemesAsPrivileged([
  { scheme: 'app', privileges: { standard: true, secure: true, supportFetchAPI: true, corsEnabled: true, stream: true } }
]);

const WEB_DIR = app.isPackaged ? path.join(process.resourcesPath, 'web') : path.join(__dirname, '..', 'web');
const ICON = path.join(__dirname, 'build', 'icon.png');
const HOME = 'app://noor/index.html';

let win = null, tray = null, quitting = false;

if (!app.requestSingleInstanceLock()) { app.quit(); }
app.on('second-instance', () => { if (win) { if (win.isMinimized()) win.restore(); win.show(); win.focus(); } });

function createWindow() {
  win = new BrowserWindow({
    width: 1180, height: 820, minWidth: 380, minHeight: 560,
    title: 'نور الإسلام', icon: ICON, backgroundColor: '#022c22',
    autoHideMenuBar: true, show: false,
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, nodeIntegration: false, sandbox: true }
  });
  win.once('ready-to-show', () => win.show());
  win.loadURL(HOME);

  // الروابط الخارجية تُفتح في المتصفح الافتراضي
  win.webContents.setWindowOpenHandler(({ url }) => {
    if (/^https?:/i.test(url)) shell.openExternal(url);
    return { action: 'deny' };
  });
  win.webContents.on('will-navigate', (e, url) => {
    if (!url.startsWith('app://')) { e.preventDefault(); if (/^https?:/i.test(url)) shell.openExternal(url); }
  });

  // الإغلاق يخفي التطبيق في صينية النظام ليستمر تنبيه الأذان؛ الخروج الكامل من قائمة الصينية
  win.on('close', (e) => { if (!quitting) { e.preventDefault(); win.hide(); } });
}

function createTray() {
  try {
    tray = new Tray(nativeImage.createFromPath(ICON).resize({ width: 24, height: 24 }));
    tray.setToolTip('نور الإسلام');
    tray.setContextMenu(Menu.buildFromTemplate([
      { label: 'فتح نور الإسلام', click: () => { win.show(); win.focus(); } },
      { type: 'separator' },
      { label: 'خروج', click: () => { quitting = true; app.quit(); } }
    ]));
    tray.on('click', () => { win.isVisible() ? win.focus() : win.show(); });
  } catch (_) { /* الصينية اختيارية */ }
}

app.setAppUserModelId('com.noor.islam');   // مطلوب لظهور إشعارات ويندوز باسم التطبيق

app.whenReady().then(() => {
  Menu.setApplicationMenu(null);

  // تقديم ملفات web/ عبر app://
  protocol.handle('app', (req) => {
    const u = new URL(req.url);
    let rel = decodeURIComponent(u.pathname);
    if (rel === '/' || rel === '') rel = '/index.html';
    const file = path.normalize(path.join(WEB_DIR, rel));
    if (!file.startsWith(path.normalize(WEB_DIR))) return new Response('Forbidden', { status: 403 });
    return net.fetch(pathToFileURL(file).toString());
  });

  // السماح بالموقع والإشعارات والصوت لصفحة التطبيق فقط
  const allowed = new Set(['geolocation', 'notifications', 'media', 'clipboard-sanitized-write', 'fullscreen', 'audioCapture']);
  session.defaultSession.setPermissionRequestHandler((wc, perm, cb) => cb(allowed.has(perm) && wc.getURL().startsWith('app://')));
  session.defaultSession.setPermissionCheckHandler((wc, perm) => allowed.has(perm));

  // تحديد الموقع التقريبي من الـ IP (Chromium داخل Electron لا يملك مزود موقع بدون مفتاح Google)
  ipcMain.handle('noor:geo', async () => {
    const sources = [
      ['https://ipwho.is/', j => [j.latitude, j.longitude]],
      ['https://get.geojs.io/v1/ip/geo.json', j => [j.latitude, j.longitude]],
      ['https://ipapi.co/json/', j => [j.latitude, j.longitude]]
    ];
    for (const [url, pick] of sources) {
      try {
        const r = await net.fetch(url, { signal: AbortSignal.timeout(6000) });
        const [lat, lon] = pick(await r.json()).map(Number);
        if (Number.isFinite(lat) && Number.isFinite(lon)) return { lat, lon };
      } catch (_) { /* جرّب المصدر التالي */ }
    }
    return null;
  });

  createWindow();
  createTray();
});

app.on('before-quit', () => { quitting = true; });
app.on('activate', () => { if (win) win.show(); });
app.on('window-all-closed', () => { /* يبقى في الصينية */ });
