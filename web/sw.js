/* نور الإسلام — Service Worker */
const VERSION = 'noor-v2.5.0';
const SHELL = ['./', './index.html', './manifest.webmanifest', './icons/icon-192.png', './icons/icon-512.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(VERSION).then(c => c.addAll(SHELL).catch(() => {})).then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k !== VERSION).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', e => {
  const req = e.request;
  if (req.method !== 'GET') return;
  const url = new URL(req.url);
  if (url.origin !== location.origin) return;            // لا نتدخل في API والصوتيات الخارجية
  if (req.mode === 'navigate') {                          // الصفحة: الشبكة أولاً ثم الكاش
    e.respondWith(fetch(req).then(r => { const c = r.clone(); caches.open(VERSION).then(x => x.put('./index.html', c)); return r; })
      .catch(() => caches.match('./index.html')));
    return;
  }
  e.respondWith(caches.match(req).then(hit => {           // باقي الملفات: كاش ثم تحديث في الخلفية
    const net = fetch(req).then(r => { if (r.ok) { const c = r.clone(); caches.open(VERSION).then(x => x.put(req, c)); } return r; }).catch(() => hit);
    return hit || net;
  }));
});
self.addEventListener('notificationclick', e => {
  e.notification.close();
  e.waitUntil(self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then(list => {
    for (const c of list) { if ('focus' in c) return c.focus(); }
    return self.clients.openWindow('./index.html');
  }));
});
self.addEventListener('periodicsync', e => {              // تحديث دوري (Chrome/Android للتطبيق المثبّت)
  if (e.tag === 'noor-prayer-refresh') e.waitUntil(self.clients.matchAll().then(l => l.forEach(c => c.postMessage({ type: 'refresh-prayer' }))));
});
self.addEventListener('message', e => { if (e.data === 'skipWaiting') self.skipWaiting(); });