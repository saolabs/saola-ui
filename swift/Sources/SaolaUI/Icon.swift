import SwiftUI
#if os(iOS)
import UIKit
#endif

public enum SUISvgPathParser {
    public static func parse(_ d: String) -> Path {
        var path = Path()
        let tokens = tokenize(d)
        var i = 0
        var cmd: Character = "M"
        var cur = CGPoint.zero
        var start = CGPoint.zero
        var lastCtrl: CGPoint? = nil

        func nextNum() -> CGFloat? {
            guard i < tokens.count else { return nil }
            if tokens[i].isCommand { return nil }
            defer { i += 1 }
            return CGFloat(tokens[i].number)
        }

        func nextFlag() -> Bool? {
            guard let n = nextNum() else { return nil }
            return n != 0
        }

        while i < tokens.count {
            if tokens[i].isCommand {
                cmd = tokens[i].command
                i += 1
            }

            switch cmd {
            case "M", "m":
                guard let x = nextNum(), let y = nextNum() else { i += 1; break }
                let pt = cmd == "m" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                path.move(to: pt)
                cur = pt
                start = pt
                lastCtrl = nil
                cmd = cmd == "m" ? "l" : "L"

            case "L", "l":
                guard let x = nextNum(), let y = nextNum() else { i += 1; break }
                let pt = cmd == "l" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                path.addLine(to: pt)
                cur = pt
                lastCtrl = nil

            case "H", "h":
                guard let x = nextNum() else { i += 1; break }
                let pt = CGPoint(x: cmd == "h" ? cur.x + x : x, y: cur.y)
                path.addLine(to: pt)
                cur = pt
                lastCtrl = nil

            case "V", "v":
                guard let y = nextNum() else { i += 1; break }
                let pt = CGPoint(x: cur.x, y: cmd == "v" ? cur.y + y : y)
                path.addLine(to: pt)
                cur = pt
                lastCtrl = nil

            case "C", "c":
                guard let x1 = nextNum(), let y1 = nextNum(),
                      let x2 = nextNum(), let y2 = nextNum(),
                      let x = nextNum(), let y = nextNum() else { i += 1; break }
                let c1 = cmd == "c" ? CGPoint(x: cur.x + x1, y: cur.y + y1) : CGPoint(x: x1, y: y1)
                let c2 = cmd == "c" ? CGPoint(x: cur.x + x2, y: cur.y + y2) : CGPoint(x: x2, y: y2)
                let pt = cmd == "c" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                path.addCurve(to: pt, control1: c1, control2: c2)
                lastCtrl = c2
                cur = pt

            case "S", "s":
                guard let x2 = nextNum(), let y2 = nextNum(),
                      let x = nextNum(), let y = nextNum() else { i += 1; break }
                let c1 = lastCtrl.map { CGPoint(x: 2 * cur.x - $0.x, y: 2 * cur.y - $0.y) } ?? cur
                let c2 = cmd == "s" ? CGPoint(x: cur.x + x2, y: cur.y + y2) : CGPoint(x: x2, y: y2)
                let pt = cmd == "s" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                path.addCurve(to: pt, control1: c1, control2: c2)
                lastCtrl = c2
                cur = pt

            case "Q", "q":
                guard let x1 = nextNum(), let y1 = nextNum(),
                      let x = nextNum(), let y = nextNum() else { i += 1; break }
                let c1 = cmd == "q" ? CGPoint(x: cur.x + x1, y: cur.y + y1) : CGPoint(x: x1, y: y1)
                let pt = cmd == "q" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                path.addQuadCurve(to: pt, control: c1)
                lastCtrl = c1
                cur = pt

            case "T", "t":
                guard let x = nextNum(), let y = nextNum() else { i += 1; break }
                let c1 = lastCtrl.map { CGPoint(x: 2 * cur.x - $0.x, y: 2 * cur.y - $0.y) } ?? cur
                let pt = cmd == "t" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                path.addQuadCurve(to: pt, control: c1)
                lastCtrl = c1
                cur = pt

            case "A", "a":
                guard let rx = nextNum(), let ry = nextNum(),
                      let rot = nextNum(), let large = nextFlag(), let sweep = nextFlag(),
                      let x = nextNum(), let y = nextNum() else { i += 1; break }
                let pt = cmd == "a" ? CGPoint(x: cur.x + x, y: cur.y + y) : CGPoint(x: x, y: y)
                addArc(to: &path, from: cur, to: pt, rx: rx, ry: ry, xRotDeg: rot, largeArc: large, sweep: sweep)
                cur = pt
                lastCtrl = nil

            case "Z", "z":
                path.closeSubpath()
                cur = start
                lastCtrl = nil

            default:
                i += 1
            }
        }
        return path
    }

    private struct Token {
        let isCommand: Bool
        let command: Character
        let number: Double
    }

    private static func tokenize(_ s: String) -> [Token] {
        var out: [Token] = []
        let chars = Array(s)
        var i = 0
        while i < chars.count {
            let c = chars[i]
            if c.isWhitespace || c == "," {
                i += 1
                continue
            }
            if c.isLetter && c != "e" && c != "E" {
                out.append(Token(isCommand: true, command: c, number: 0))
                i += 1
                continue
            }
            var j = i
            if chars[j] == "-" || chars[j] == "+" { j += 1 }
            var sawDot = false
            while j < chars.count {
                let ch = chars[j]
                if ch.isNumber { j += 1 }
                else if ch == "." && !sawDot { sawDot = true; j += 1 }
                else if (ch == "e" || ch == "E") && j + 1 < chars.count {
                    j += 1
                    if chars[j] == "-" || chars[j] == "+" { j += 1 }
                } else { break }
            }
            if j > i, let v = Double(String(chars[i..<j])) {
                out.append(Token(isCommand: false, command: " ", number: v))
                i = j
            } else {
                i += 1
            }
        }
        return out
    }

    private static func addArc(
        to path: inout Path,
        from p1: CGPoint,
        to p2: CGPoint,
        rx rawRx: CGFloat,
        ry rawRy: CGFloat,
        xRotDeg: CGFloat,
        largeArc: Bool,
        sweep: Bool
    ) {
        if p1 == p2 { return }
        var rx = abs(rawRx)
        var ry = abs(rawRy)
        if rx < 1e-6 || ry < 1e-6 {
            path.addLine(to: p2)
            return
        }
        let phi = xRotDeg * .pi / 180.0
        let cosPhi = cos(phi)
        let sinPhi = sin(phi)
        let dx2 = (p1.x - p2.x) / 2.0
        let dy2 = (p1.y - p2.y) / 2.0
        let x1p = cosPhi * dx2 + sinPhi * dy2
        let y1p = -sinPhi * dx2 + cosPhi * dy2

        let lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry)
        if lambda > 1.0 {
            let s = sqrt(lambda)
            rx *= s
            ry *= s
        }

        let rx2 = rx * rx
        let ry2 = ry * ry
        let x1p2 = x1p * x1p
        let y1p2 = y1p * y1p
        let num = max(0, rx2 * ry2 - rx2 * y1p2 - ry2 * x1p2)
        let den = rx2 * y1p2 + ry2 * x1p2
        let coef = (largeArc == sweep ? -1.0 : 1.0) * (den > 1e-9 ? sqrt(num / den) : 0)
        let cxp = coef * ((rx * y1p) / ry)
        let cyp = coef * (-(ry * x1p) / rx)

        let cx = cosPhi * cxp - sinPhi * cyp + (p1.x + p2.x) / 2.0
        let cy = sinPhi * cxp + cosPhi * cyp + (p1.y + p2.y) / 2.0

        func vecAngle(_ ux: CGFloat, _ uy: CGFloat, _ vx: CGFloat, _ vy: CGFloat) -> CGFloat {
            let dot = ux * vx + uy * vy
            let len = max(1e-9, sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy))
            var ang = acos(max(-1.0, min(1.0, dot / len)))
            if ux * vy - uy * vx < 0 { ang = -ang }
            return ang
        }

        let theta1 = vecAngle(1, 0, (x1p - cxp) / rx, (y1p - cyp) / ry)
        var dTheta = vecAngle((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry)
        if !sweep && dTheta > 0 { dTheta -= 2.0 * .pi }
        if sweep && dTheta < 0 { dTheta += 2.0 * .pi }

        let segments = max(1, Int(ceil(abs(dTheta) / (.pi / 4.0))))
        let delta = dTheta / CGFloat(segments)
        for seg in 0..<segments {
            let t1 = theta1 + CGFloat(seg) * delta
            let t2 = t1 + delta
            let alpha = (4.0 / 3.0) * tan((t2 - t1) / 4.0)
            let pA = CGPoint(x: cos(t1), y: sin(t1))
            let pB = CGPoint(x: cos(t2), y: sin(t2))
            let cA = CGPoint(x: pA.x - alpha * pA.y, y: pA.y + alpha * pA.x)
            let cB = CGPoint(x: pB.x + alpha * pB.y, y: pB.y - alpha * pB.x)

            func mapPt(_ pt: CGPoint) -> CGPoint {
                let sx = pt.x * rx
                let sy = pt.y * ry
                return CGPoint(x: cosPhi * sx - sinPhi * sy + cx, y: sinPhi * sx + cosPhi * sy + cy)
            }
            path.addCurve(to: mapPt(pB), control1: mapPt(cA), control2: mapPt(cB))
        }
    }
}

public struct SUIIcon: View {
    @Environment(\.colorScheme) private var systemScheme
    @Environment(\.suiTheme) private var theme

    public let name: String
    public let size: CGFloat
    public let color: String
    public let filled: Bool
    public let weight: CGFloat
    public let label: String
    public let layout: SUILayoutProps

    public init(
        name: String,
        size: Double = 24,
        color: String = "inherit",
        filled: Bool = false,
        weight: Double = 2,
        label: String = "",
        layout: SUILayoutProps = .default
    ) {
        self.name = name
        self.size = CGFloat(size)
        self.color = color
        self.filled = filled
        self.weight = CGFloat(weight)
        self.label = label
        self.layout = layout
    }

    public var body: some View {
        let rawPaths = SUIIconCatalog.paths[name] ?? []
        let fg: Color? = color == "inherit" ? nil : theme.color(color, systemScheme: systemScheme)
        let canvas = Canvas { context, canvasSize in
            let sx = canvasSize.width / 24.0
            let sy = canvasSize.height / 24.0
            let transform = CGAffineTransform(scaleX: sx, y: sy)
            for d in rawPaths {
                let p = SUISvgPathParser.parse(d).applying(transform)
                if filled {
                    context.fill(p, with: .foreground)
                }
                if weight > 0 {
                    context.stroke(
                        p,
                        with: .foreground,
                        style: StrokeStyle(lineWidth: weight * min(sx, sy), lineCap: .round, lineJoin: .round)
                    )
                }
            }
        }
        .frame(width: size, height: size)

        Group {
            if let fg { canvas.foregroundStyle(fg) }
            else { canvas }
        }
        .accessibilityHidden(label.isEmpty)
        .accessibilityLabel(label)
        .suiLayout(layout)
    }
}

extension SUIIcon {
    @MainActor private static var images: [String: Image] = [:]

    /// Icon thành ảnh, cho menu hệ thống: mục menu chỉ nhận `Image`, không nhận view tự vẽ. Ảnh `template` nên hệ thống tô màu theo mục
    /// (đỏ khi `destructive`). Giữ lại sau lần vẽ đầu vì menu được dựng lại mỗi lần màn vẽ. Tên không có trong danh mục thì `nil`.
    @MainActor static func image(_ name: String) -> Image? {
        if let ready = images[name] { return ready }
        let (points, scale) = (20.0, 3.0)
        let pixels = Int(points * scale)
        guard let paths = SUIIconCatalog.paths[name],
              let context = CGContext(data: nil, width: pixels, height: pixels, bitsPerComponent: 8, bytesPerRow: 0, space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
        else { return nil }
        // gốc toạ độ của CGContext ở góc dưới, của SVG ở góc trên
        context.translateBy(x: 0, y: CGFloat(pixels))
        context.scaleBy(x: CGFloat(pixels) / 24, y: -CGFloat(pixels) / 24)
        context.setLineWidth(2)
        context.setLineCap(.round)
        context.setLineJoin(.round)
        for d in paths { context.addPath(SUISvgPathParser.parse(d).cgPath) }
        context.strokePath()
        guard let drawn = context.makeImage() else { return nil }
        // không dùng `Image(decorative:)`: menu hệ thống ẩn luôn cả mục đó khỏi VoiceOver
        let image = Image(drawn, scale: scale, label: Text(verbatim: "")).renderingMode(.template)
        images[name] = image
        return image
    }

    #if os(iOS)
    @MainActor private static var uiImages: [String: UIImage] = [:]

    /// Icon thành `UIImage` template (24pt @3x) cho `UITabBarItem` gốc của iOS 26+ để hệ thống tô màu & khúc xạ kính lỏng.
    @MainActor static func uiImage(_ name: String) -> UIImage? {
        if let ready = uiImages[name] { return ready }
        let (points, scale) = (24.0, 3.0)
        let pixels = Int(points * scale)
        guard let paths = SUIIconCatalog.paths[name],
              let context = CGContext(data: nil, width: pixels, height: pixels, bitsPerComponent: 8, bytesPerRow: 0, space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
        else { return nil }
        context.translateBy(x: 0, y: CGFloat(pixels))
        context.scaleBy(x: CGFloat(pixels) / 24, y: -CGFloat(pixels) / 24)
        context.setLineWidth(1.9)
        context.setLineCap(.round)
        context.setLineJoin(.round)
        for d in paths { context.addPath(SUISvgPathParser.parse(d).cgPath) }
        context.strokePath()
        guard let drawn = context.makeImage() else { return nil }
        let img = UIImage(cgImage: drawn, scale: scale, orientation: .up).withRenderingMode(.alwaysTemplate)
        uiImages[name] = img
        return img
    }
    #endif
}
