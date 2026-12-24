import SwiftUI
import CoreText

public enum SUIFont {
    private static var registered = false
    private static let lock = NSLock()

    public static func registerBundledFonts(directory: URL? = nil) {
        lock.lock()
        defer { lock.unlock() }
        if registered && directory == nil { return }

        var candidateDirs: [URL] = []
        if let dir = directory {
            candidateDirs.append(dir)
        }
        if let res = Bundle.main.resourceURL {
            candidateDirs.append(res.appendingPathComponent("fonts"))
            candidateDirs.append(res)
        }
        // Fallback during local SPM tests relative to Fonts.swift -> ../../../assets/fonts
        let thisFile = URL(fileURLWithPath: #filePath)
        let repoFonts = thisFile
            .deletingLastPathComponent() // SaolaUI
            .deletingLastPathComponent() // Sources
            .deletingLastPathComponent() // swift
            .deletingLastPathComponent() // saola-ui
            .appendingPathComponent("assets/fonts")
        candidateDirs.append(repoFonts)

        var foundAny = false
        for dir in candidateDirs {
            guard let items = try? FileManager.default.contentsOfDirectory(
                at: dir,
                includingPropertiesForKeys: nil
            ) else { continue }
            for url in items where url.pathExtension.lowercased() == "ttf" {
                CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil)
                foundAny = true
            }
            if foundAny { break }
        }
        if foundAny {
            registered = true
        }
    }

    public static func swiftWeight(_ w: Int) -> Font.Weight {
        switch w {
        case ...449: return .regular
        case 450...549: return .medium
        case 550...649: return .semibold
        default: return .bold
        }
    }

    public static func weightFromName(_ name: String, fallback: Int) -> Int {
        switch name.lowercased() {
        case "regular", "400": return 400
        case "medium", "500": return 500
        case "semibold", "600": return 600
        case "bold", "700": return 700
        default: return fallback
        }
    }

    public static func font(
        size: CGFloat,
        weight: Int = 400,
        italic: Bool = false,
        scale: CGFloat = 1.0,
        tabular: Bool = false
    ) -> Font {
        registerBundledFonts()
        let scaled = size * scale
        let postscriptName: String
        switch (weight, italic) {
        case (...449, false): postscriptName = "BeVietnamPro-Regular"
        case (...449, true): postscriptName = "BeVietnamPro-Italic"
        case (450...549, false): postscriptName = "BeVietnamPro-Medium"
        case (450...549, true): postscriptName = "BeVietnamPro-MediumItalic"
        case (550...649, false): postscriptName = "BeVietnamPro-SemiBold"
        case (550...649, true): postscriptName = "BeVietnamPro-SemiBoldItalic"
        case (_, false): postscriptName = "BeVietnamPro-Bold"
        case (_, true): postscriptName = "BeVietnamPro-BoldItalic"
        }
        var f = Font.custom(postscriptName, size: scaled)
        if !hasCustomFont(postscriptName) {
            f = .system(size: scaled, weight: swiftWeight(weight), design: .default)
            if italic { f = f.italic() }
        }
        if tabular {
            f = f.monospacedDigit()
        }
        return f
    }

    private static func hasCustomFont(_ psName: String) -> Bool {
        let cfName = psName as CFString
        let ctFont = CTFontCreateWithName(cfName, 14, nil)
        let actual = CTFontCopyPostScriptName(ctFont) as String
        return actual == psName
    }
}
