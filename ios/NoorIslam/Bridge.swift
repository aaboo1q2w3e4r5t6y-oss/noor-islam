import Foundation
import WebKit
import UserNotifications
import CoreLocation
import WidgetKit
#if os(iOS)
import UIKit
#endif

/// يحاكي واجهتي AndroidNative / AndroidAdhan التي يستدعيها index.html،
/// فتعمل نفس ميزات الويب (الأذان المجدول، مركز الصلاحيات، تحديث الويدجت) على iOS/macOS.
final class Bridge: NSObject, WKScriptMessageHandler, WKNavigationDelegate, CLLocationManagerDelegate {
    private weak var web: WKWebView?
    private let loc = CLLocationManager()
    private var notifGranted = false

    func makeWebView() -> WKWebView {
        let cfg = WKWebViewConfiguration()
        cfg.allowsInlineMediaPlayback = true
        cfg.mediaTypesRequiringUserActionForPlayback = []
        cfg.preferences.javaScriptCanOpenWindowsAutomatically = false
        let uc = WKUserContentController()
        uc.add(self, name: "noor")
        uc.addUserScript(WKUserScript(source: Bridge.shim, injectionTime: .atDocumentStart, forMainFrameOnly: true))
        cfg.userContentController = uc
        let w = WKWebView(frame: .zero, configuration: cfg)
        w.navigationDelegate = self
        #if os(iOS)
        w.scrollView.contentInsetAdjustmentBehavior = .always
        w.isOpaque = false
        #endif
        web = w
        loc.delegate = self
        refreshNotifState()
        if let url = Bundle.main.url(forResource: "index", withExtension: "html", subdirectory: "web") ?? Bundle.main.url(forResource: "index", withExtension: "html") {
            w.loadFileURL(url, allowingReadAccessTo: url.deletingLastPathComponent())
        }
        #if os(iOS)
        NotificationCenter.default.addObserver(forName: UIApplication.willEnterForegroundNotification, object: nil, queue: .main) { [weak self] _ in self?.pushState() }
        #endif
        return w
    }

    // ---------- JS shim ----------
    static let shim = """
    (function(){
      var S = window.__noorState = {notif:false, loc:'unknown'};
      var p = function(a,d){ try{ window.webkit.messageHandlers.noor.postMessage({a:a,d:d||null}); }catch(e){} };
      window.AndroidNative = {
        requestAllPerms:function(){p('requestAll')},
        requestSensors:function(){},
        hasNotificationPermission:function(){return S.notif},
        requestNotificationPermission:function(){p('requestNotif')},
        requestLocationPermission:function(){p('requestLoc')},
        openAppSettings:function(){p('openSettings')},
        updateWidget:function(j){p('widget',j)},
        setReminderMinutes:function(m){p('reminder',m)},
        updateOngoingNotification:function(){}, clearOngoingNotification:function(){}
      };
      window.AndroidAdhan = {
        schedule:function(j){p('schedule',j)},
        stop:function(){p('stopAdhan')},
        test:function(v){p('testAdhan',v)},
        download:function(){}
      };
    })();
    """

    func pushState() {
        refreshNotifState()
        let status = loc.authorizationStatus
        let l = (status == .authorizedWhenInUse || status == .authorizedAlways) ? "granted" : (status == .denied ? "denied" : "unknown")
        web?.evaluateJavaScript("window.__noorState && (window.__noorState.loc='\(l)', document.dispatchEvent(new Event('visibilitychange')))", completionHandler: nil)
    }
    private func refreshNotifState() {
        UNUserNotificationCenter.current().getNotificationSettings { [weak self] s in
            self?.notifGranted = (s.authorizationStatus == .authorized || s.authorizationStatus == .provisional)
            DispatchQueue.main.async {
                self?.web?.evaluateJavaScript("window.__noorState && (window.__noorState.notif=\(self?.notifGranted == true ? "true" : "false"))", completionHandler: nil)
            }
        }
    }

    // ---------- رسائل الويب ----------
    func userContentController(_ uc: WKUserContentController, didReceive m: WKScriptMessage) {
        guard let body = m.body as? [String: Any], let a = body["a"] as? String else { return }
        let d = body["d"]
        switch a {
        case "requestAll": requestNotif(); loc.requestWhenInUseAuthorization()
        case "requestNotif": requestNotif()
        case "requestLoc": loc.requestWhenInUseAuthorization()
        case "openSettings": openSettings()
        case "widget":
            if let j = d as? String { SharedStore.saveWidget(json: j); WidgetCenter.shared.reloadAllTimelines() }
        case "schedule":
            if let j = d as? String { Notifier.schedule(json: j) }
        case "testAdhan":
            Notifier.scheduleTest()
        case "stopAdhan":
            UNUserNotificationCenter.current().removeAllDeliveredNotifications()
        default: break
        }
    }

    private func requestNotif() {
        UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge]) { [weak self] _, _ in self?.refreshNotifState() }
    }
    private func openSettings() {
        #if os(iOS)
        if let u = URL(string: UIApplication.openSettingsURLString) { UIApplication.shared.open(u) }
        #else
        if let u = URL(string: "x-apple.systempreferences:com.apple.preference.notifications") { NSWorkspace.shared.open(u) }
        #endif
    }

    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) { pushState() }
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) { pushState() }
}
#if os(macOS)
import AppKit
#endif
