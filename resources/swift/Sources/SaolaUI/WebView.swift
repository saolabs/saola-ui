import SwiftUI
import WebKit

/// Trang web trong app: phiên đăng nhập và dữ liệu lưu của trang nằm riêng trong view này, không lẫn với app.
public struct SUIWebView: View {
    public let url: String
    public let title: String
    public var onLoad: () -> Void
    public var onError: () -> Void
    public let layout: SUILayoutProps

    public init(url: String, title: String = "", layout: SUILayoutProps = .default, onLoad: @escaping () -> Void = {}, onError: @escaping () -> Void = {}) {
        self.url = url
        self.title = title
        self.layout = layout
        self.onLoad = onLoad
        self.onError = onError
    }

    public var body: some View {
        SUIWebHost(url: url, onLoad: onLoad, onError: onError)
            .accessibilityLabel(title)
            .suiLayout(layout)
    }
}

private final class SUIWebCoordinator: NSObject, WKNavigationDelegate {
    var loaded = ""
    var onLoad: () -> Void
    var onError: () -> Void
    init(onLoad: @escaping () -> Void, onError: @escaping () -> Void) { self.onLoad = onLoad; self.onError = onError }
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) { onLoad() }
    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) { onError() }
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) { onError() }
}

#if canImport(UIKit)
private struct SUIWebHost: UIViewRepresentable {
    let url: String
    let onLoad: () -> Void
    let onError: () -> Void
    func makeCoordinator() -> SUIWebCoordinator { SUIWebCoordinator(onLoad: onLoad, onError: onError) }
    func makeUIView(context: Context) -> WKWebView {
        let view = WKWebView(frame: .zero, configuration: WKWebViewConfiguration())
        view.navigationDelegate = context.coordinator
        view.allowsBackForwardNavigationGestures = true
        view.isOpaque = false
        view.backgroundColor = .clear
        return view
    }
    func updateUIView(_ view: WKWebView, context: Context) {
        guard context.coordinator.loaded != url, let target = URL(string: url) else { return }
        context.coordinator.loaded = url
        view.load(URLRequest(url: target))
    }
}
#else
private struct SUIWebHost: NSViewRepresentable {
    let url: String
    let onLoad: () -> Void
    let onError: () -> Void
    func makeCoordinator() -> SUIWebCoordinator { SUIWebCoordinator(onLoad: onLoad, onError: onError) }
    func makeNSView(context: Context) -> WKWebView {
        let view = WKWebView(frame: .zero, configuration: WKWebViewConfiguration())
        view.navigationDelegate = context.coordinator
        return view
    }
    func updateNSView(_ view: WKWebView, context: Context) {
        guard context.coordinator.loaded != url, let target = URL(string: url) else { return }
        context.coordinator.loaded = url
        view.load(URLRequest(url: target))
    }
}
#endif
