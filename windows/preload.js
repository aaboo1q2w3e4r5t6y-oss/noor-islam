const { contextBridge, ipcRenderer, webFrame } = require('electron');

contextBridge.exposeInMainWorld('__noorIpGeo', () => ipcRenderer.invoke('noor:geo'));

// يستبدل navigator.geolocation بنسخة تعتمد على الموقع التقريبي (IP) لأن Electron لا يوفّر GPS/Wi‑Fi بدون مفتاح Google
webFrame.executeJavaScript(`(function(){
  if (window.__noorGeoPatched) return; window.__noorGeoPatched = true;
  function fail(err){ err && err({ code: 2, message: 'Position unavailable', PERMISSION_DENIED: 1, POSITION_UNAVAILABLE: 2, TIMEOUT: 3 }); }
  const g = {
    getCurrentPosition(ok, err){
      window.__noorIpGeo().then(p => {
        if (!p) return fail(err);
        ok({ coords: { latitude: p.lat, longitude: p.lon, accuracy: 20000, altitude: null, altitudeAccuracy: null, heading: null, speed: null }, timestamp: Date.now() });
      }).catch(() => fail(err));
    },
    watchPosition(ok, err){ g.getCurrentPosition(ok, err); return 1; },
    clearWatch(){}
  };
  try { Object.defineProperty(navigator, 'geolocation', { value: g, configurable: true }); } catch (e) {}
})();`);
