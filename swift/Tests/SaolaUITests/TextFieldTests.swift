#if os(macOS)
import AppKit
import SwiftUI
import XCTest
@testable import SaolaUI

@MainActor
final class TextFieldTests: XCTestCase {
    private final class Log { var state = ""; var calls = 0 }

    /// Như view sinh từ `.sao`: `value` là state của cha, `onInput` ghi lại state đó. Vẽ lại chậm như một màn thật.
    private struct Parent: View {
        @State var value = ""
        let type: String
        let log: Log
        var body: some View {
            let _ = Thread.sleep(forTimeInterval: 0.004)
            SUITextField(value: value, type: type, onInput: { value = $0; log.state = $0; log.calls += 1 })
        }
    }

    private func field(in view: NSView) -> NSTextField? {
        (view as? NSTextField) ?? view.subviews.lazy.compactMap { self.field(in: $0) }.first
    }

    /// SwiftUI có thể bỏ lượt `onChange` của phím cuối khi phím tới giữa lúc đang vẽ, nên `onInput` phải gọi ngay lúc gõ.
    func testFastTypingReportsEveryCharacterOnce() throws {
        let typed = "thu@demo.vn"
        for type in ["text", "password"] {
            for round in 0..<20 {
                let log = Log()
                let host = NSHostingView(rootView: Parent(type: type, log: log))
                let window = NSWindow(contentRect: NSRect(x: 0, y: 0, width: 320, height: 120), styleMask: [.titled], backing: .buffered, defer: false)
                window.isReleasedWhenClosed = false
                window.contentView = host
                host.layoutSubtreeIfNeeded()
                let input = try XCTUnwrap(field(in: host))
                XCTAssertTrue(window.makeFirstResponder(input))
                let editor = try XCTUnwrap(input.currentEditor() as? NSTextView)
                for (i, c) in typed.enumerated() {
                    editor.insertText(String(c), replacementRange: editor.selectedRange())
                    let gap = (i * 7 + round * 5 + i * round) % 13
                    if gap > 2 { RunLoop.main.run(until: Date(timeIntervalSinceNow: Double(gap) * 0.0009)) }
                }
                XCTAssertEqual(log.state, typed, "\(type), lượt \(round)")
                window.makeFirstResponder(nil)
                RunLoop.main.run(until: Date(timeIntervalSinceNow: 0.03))
                XCTAssertEqual(input.stringValue, typed, "ô \(type), lượt \(round)")
                XCTAssertEqual(log.calls, typed.count, "\(type), lượt \(round)")
                window.close()
            }
        }
    }
}
#endif
