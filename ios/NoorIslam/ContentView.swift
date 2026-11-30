import SwiftUI
import WebKit

struct ContentView: View {
    var body: some View {
        NoorWebView()
            .background(Color(red: 0.008, green: 0.173, blue: 0.133))
    }
}

#if os(iOS)
struct NoorWebView: UIViewRepresentable {
    func makeCoordinator() -> Bridge { Bridge() }
    func makeUIView(context: Context) -> WKWebView { context.coordinator.makeWebView() }
    func updateUIView(_ uiView: WKWebView, context: Context) {}
}
#else
struct NoorWebView: NSViewRepresentable {
    func makeCoordinator() -> Bridge { Bridge() }
    func makeNSView(context: Context) -> WKWebView { context.coordinator.makeWebView() }
    func updateNSView(_ nsView: WKWebView, context: Context) {}
}
#endif
