//! Token thiết kế: `spec/tokens/*.json` → bảng màu từ seed (HCT), CSS, Swift, Kotlin, Rust.

use std::collections::BTreeMap;

use serde_json::Value;

use crate::hct;
use crate::library::kebab;

/// Bảng màu: ở đâu lấy hue/chroma. `P` theo seed (chroma kẹp 36–56), `S`/`T`/`N`/`Nv` cũng theo hue của seed với chroma cố định,
/// `E`/`Su`/`W`/`I` theo màu thương hiệu (không đổi theo seed).
#[derive(Clone, Copy, PartialEq)]
enum Pal { P, S, T, E, Su, W, I, N, Nv }
use Pal::*;

/// Giá trị một vai trong một chế độ: tone HCT trên một bảng màu, hoặc màu cố định.
#[derive(Clone, Copy)]
enum Cell { Tone(Pal, f64), Hex(&'static str) }
use Cell::*;

/// Một nguồn cho cả bảng sinh sẵn (HCT, `color.schemes`) và CSS đổi theo `seed` lúc chạy (`.sui-theme[data-seed]`).
/// Thứ tự cột: light, dark, contrast.
const COLOR_ROLES: &[(&str, [Cell; 3])] = &[
    ("primary", [Tone(P, 40.0), Tone(P, 80.0), Tone(P, 20.0)]),
    ("onPrimary", [Tone(P, 100.0), Tone(P, 20.0), Hex("#ffffff")]),
    ("primaryContainer", [Tone(P, 90.0), Tone(P, 30.0), Tone(P, 30.0)]),
    ("onPrimaryContainer", [Tone(P, 10.0), Tone(P, 90.0), Hex("#ffffff")]),
    ("secondary", [Tone(S, 40.0), Tone(S, 80.0), Tone(S, 20.0)]),
    ("onSecondary", [Tone(S, 100.0), Tone(S, 20.0), Hex("#ffffff")]),
    ("secondaryContainer", [Tone(S, 90.0), Tone(S, 30.0), Tone(S, 30.0)]),
    ("onSecondaryContainer", [Tone(S, 10.0), Tone(S, 90.0), Hex("#ffffff")]),
    ("tertiary", [Tone(T, 40.0), Tone(T, 80.0), Tone(T, 20.0)]),
    ("onTertiary", [Tone(T, 100.0), Tone(T, 20.0), Hex("#ffffff")]),
    ("tertiaryContainer", [Tone(T, 90.0), Tone(T, 30.0), Tone(T, 30.0)]),
    ("onTertiaryContainer", [Tone(T, 10.0), Tone(T, 90.0), Hex("#ffffff")]),
    ("error", [Tone(E, 40.0), Tone(E, 80.0), Tone(E, 20.0)]),
    ("onError", [Tone(E, 100.0), Tone(E, 20.0), Hex("#ffffff")]),
    ("errorContainer", [Tone(E, 90.0), Tone(E, 30.0), Tone(E, 30.0)]),
    ("onErrorContainer", [Tone(E, 10.0), Tone(E, 90.0), Hex("#ffffff")]),
    ("success", [Tone(Su, 38.0), Tone(Su, 80.0), Tone(Su, 20.0)]),
    ("onSuccess", [Tone(Su, 100.0), Tone(Su, 20.0), Hex("#ffffff")]),
    ("successContainer", [Hex("#d4eedd"), Tone(Su, 30.0), Tone(Su, 30.0)]),
    ("onSuccessContainer", [Tone(Su, 10.0), Tone(Su, 90.0), Hex("#ffffff")]),
    ("warning", [Tone(W, 38.0), Tone(W, 80.0), Tone(W, 20.0)]),
    ("onWarning", [Tone(W, 100.0), Tone(W, 20.0), Hex("#ffffff")]),
    ("warningContainer", [Tone(W, 90.0), Tone(W, 30.0), Tone(W, 30.0)]),
    ("onWarningContainer", [Tone(W, 10.0), Tone(W, 90.0), Hex("#ffffff")]),
    ("info", [Tone(I, 40.0), Tone(I, 80.0), Tone(I, 20.0)]),
    ("onInfo", [Tone(I, 100.0), Tone(I, 20.0), Hex("#ffffff")]),
    ("infoContainer", [Tone(I, 90.0), Tone(I, 30.0), Tone(I, 30.0)]),
    ("onInfoContainer", [Tone(I, 10.0), Tone(I, 90.0), Hex("#ffffff")]),
    ("surface", [Tone(N, 98.0), Tone(N, 6.0), Hex("#ffffff")]),
    ("surfaceDim", [Tone(N, 87.0), Tone(N, 6.0), Tone(N, 86.0)]),
    ("surfaceBright", [Tone(N, 98.0), Tone(N, 24.0), Hex("#ffffff")]),
    ("surfaceContainerLowest", [Tone(N, 100.0), Tone(N, 4.0), Hex("#ffffff")]),
    ("surfaceContainerLow", [Tone(N, 96.0), Tone(N, 10.0), Tone(N, 96.0)]),
    ("surfaceContainer", [Tone(N, 94.0), Tone(N, 12.0), Tone(N, 92.0)]),
    ("surfaceContainerHigh", [Tone(N, 92.0), Tone(N, 17.0), Tone(N, 88.0)]),
    ("surfaceContainerHighest", [Tone(N, 90.0), Tone(N, 22.0), Tone(N, 84.0)]),
    ("sidebar", [Tone(N, 96.0), Tone(N, 10.0), Tone(N, 96.0)]),
    ("rail", [Tone(N, 96.0), Tone(N, 10.0), Tone(N, 96.0)]),
    ("onSurface", [Tone(N, 10.0), Tone(N, 90.0), Hex("#000000")]),
    ("onSurfaceVariant", [Tone(Nv, 30.0), Tone(Nv, 80.0), Tone(Nv, 15.0)]),
    ("outline", [Tone(Nv, 50.0), Tone(Nv, 60.0), Tone(Nv, 30.0)]),
    ("outlineVariant", [Tone(Nv, 80.0), Tone(Nv, 30.0), Tone(Nv, 40.0)]),
    ("inverseSurface", [Tone(N, 20.0), Tone(N, 90.0), Tone(N, 10.0)]),
    ("inverseOnSurface", [Tone(N, 95.0), Tone(N, 20.0), Hex("#ffffff")]),
    ("inversePrimary", [Tone(P, 80.0), Tone(P, 40.0), Tone(P, 90.0)]),
    ("scrim", [Hex("#000000"), Hex("#000000"), Hex("#000000")]),
    ("shadow", [Hex("#000000"), Hex("#000000"), Hex("#000000")]),
];
const MODES: [&str; 3] = ["light", "dark", "contrast"];
/// Vai mà dự án đổi được bằng `<Theme :colors>` (sáng và tối; bảng tương phản cao giữ nguyên).
const PROJECT_ROLES: [&str; 3] = ["surface", "sidebar", "rail"];
const SEC_C: f64 = 16.0;
const TER_C: f64 = 24.0;
const NEU_C: f64 = 4.0;
const NV_C: f64 = 8.0;
/// Hue của bảng tertiary lệch so với primary (CAM16).
const TER_SHIFT: f64 = 48.0;

pub fn build_schemes_from_seed(color_json: &Value) -> Result<Value, String> {
    let seed = color_json["seed"].as_str().ok_or("color.json missing seed")?;
    let hue_of = |key: &str, fallback: &str| -> Result<f64, String> { Ok(hct::cam16_hc(hct::Rgb::from_hex(color_json["brand"][key].as_str().unwrap_or(fallback))?).0) };
    let (p_hue, p_chr) = hct::cam16_hc(hct::Rgb::from_hex(seed)?);
    let (e_hue, s_hue, w_hue, i_hue) = (hue_of("error", "#cf222e")?, hue_of("success", "#1a7f37")?, hue_of("warning", "#9a6700")?, hue_of("info", "#0969da")?);
    let t_hue = (p_hue + TER_SHIFT).rem_euclid(360.0);
    let p_c = p_chr.clamp(36.0, 56.0);
    let palette = |p: Pal| match p {
        P => (p_hue, p_c),
        S => (p_hue, SEC_C),
        T => (t_hue, TER_C),
        E => (e_hue, 52.0),
        Su => (s_hue, 48.0),
        W => (w_hue, 48.0),
        I => (i_hue, 48.0),
        N => (p_hue, NEU_C),
        Nv => (p_hue, NV_C),
    };
    let mut out = serde_json::Map::new();
    for (m, mode) in MODES.iter().enumerate() {
        let mut scheme = serde_json::Map::new();
        for (name, cells) in COLOR_ROLES {
            let v = match cells[m] {
                Tone(p, t) => {
                    let (h, c) = palette(p);
                    hct::tonal(h, c, t)
                }
                Hex(x) => x.to_string(),
            };
            scheme.insert((*name).to_string(), Value::String(v));
        }
        out.insert((*mode).to_string(), Value::Object(scheme));
    }
    Ok(Value::Object(out))
}

/// Một vai màu suy từ seed lúc chạy (web: `oklch(from var(--sui-seed) …)`, Swift/Kotlin: `SUIColorScheme.seeded`).
/// Tone HCT → L của OKLab = `(t+16)/116` (đúng với màu xám, sai lệch < 0,01 trên token thật); chroma HCT × 0,0028, không quá
/// trần gam màu sRGB gần hai đầu sáng/tối. `None`: vai giữ bảng sinh sẵn (màu thương hiệu error/success/warning/info, màu cố định).
struct SeedRole {
    l: f64,
    /// `Some((min, max))`: chroma của seed kẹp trong khoảng (bảng primary, như HCT 36–56); `None`: chroma cố định `c`.
    seed_chroma: Option<(f64, f64)>,
    c: f64,
    /// Lệch hue OKLCH so với seed: tertiary +48° CAM16 ≈ +60° OKLCH quanh dải xanh dương của seed mặc định.
    hue_shift: f64,
}

fn seed_role(cell: Cell) -> Option<SeedRole> {
    let Tone(p, t) = cell else { return None };
    if matches!(p, E | Su | W | I) {
        return None;
    }
    let r = |x: f64| (x * 10000.0).round() / 10000.0;
    let l = if t > 8.0 { (t + 16.0) / 116.0 } else { (t / 903.3).cbrt() };
    let cap = r((0.5 * (1.0 - l)).min(0.25 * l));
    let fixed = |c: f64| r((c * 0.0028).min(cap));
    Some(match p {
        P => SeedRole { l: r(l), seed_chroma: Some((r(36.0 * 0.0028), r(56.0 * 0.0028))), c: cap, hue_shift: 0.0 },
        S => SeedRole { l: r(l), seed_chroma: None, c: fixed(SEC_C), hue_shift: 0.0 },
        T => SeedRole { l: r(l), seed_chroma: None, c: fixed(TER_C), hue_shift: 60.0 },
        N => SeedRole { l: r(l), seed_chroma: None, c: fixed(NEU_C), hue_shift: 0.0 },
        _ => SeedRole { l: r(l), seed_chroma: None, c: fixed(NV_C), hue_shift: 0.0 },
    })
}

/// Nền nhấn ở chế độ sáng `(l, chroma)`. `secondaryContainer` là nền mục đang chọn (NavItem, ListItem, Chip, TableRow): nhạt
/// nhưng phải còn sắc của seed; gần như không màu (0.008) thì nó thành một ô xám bẩn. Với seed `#ff5a36` là `#fff1ee`.
fn light_container(name: &str) -> Option<(f64, f64)> {
    match name {
        "primaryContainer" => Some((0.955, 0.008)),
        "secondaryContainer" => Some((0.9683, 0.0157)),
        _ => None,
    }
}

/// Một dòng khai báo vai màu. Vai dự án đổi được đọc `--sui-light-*`/`--sui-dark-*` do `Theme.sao` đặt (Theme lồng kế thừa) trước khi lấy màu của bảng.
fn color_css(m: usize, name: &str, value: &str) -> String {
    let role = kebab(name);
    if m < 2 && PROJECT_ROLES.contains(&name) {
        return format!("--sui-color-{role}: var(--sui-{}-{role}, {value});\n", MODES[m]);
    }
    format!("--sui-color-{role}: {value};\n")
}

fn seed_scheme_css(m: usize, indent: &str) -> String {
    let mut out = String::new();
    for (name, cells) in COLOR_ROLES {
        if m == 0 && *name == "primary" {
            // Preserve vivid brand lightness/chroma on white (clamp prevents pale yellows or murky browns on #f04e00).
            out.push_str(&format!("{indent}--sui-color-primary: oklch(from var(--sui-seed) clamp(0.45, l, 0.64) clamp(0.12, c, 0.25) h);\n"));
            continue;
        }
        if m == 0 && let Some((l, c)) = light_container(name) {
            out.push_str(&format!("{indent}--sui-color-{}: oklch(from var(--sui-seed) {l} {c} h);\n", kebab(name)));
            continue;
        }
        let Some(s) = seed_role(cells[m]) else { continue };
        let chroma = match s.seed_chroma {
            Some((lo, hi)) => format!("min(clamp({lo}, c, {hi}), {})", s.c),
            None => s.c.to_string(),
        };
        let hue = if s.hue_shift != 0.0 { format!("calc(h + {})", s.hue_shift) } else { "h".into() };
        out.push_str(&format!("{indent}{}", color_css(m, name, &format!("oklch(from var(--sui-seed) {} {chroma} {hue})", s.l))));
    }
    out
}

/// Vai trung tính của `<Theme surface="neutral">` ở chế độ sáng và tối: thang slate cố định, không theo seed.
/// Nền trang (`surface`) xám rất nhạt; rail, sidebar, thẻ, menu, hộp thoại (`surfaceContainerLowest`/`Low`) trắng, tách bằng viền `outlineVariant`.
const NEUTRAL: &[(&str, [&str; 2])] = &[
    ("surface", ["#f8fafc", "#0b1120"]),
    ("surfaceDim", ["#e2e8f0", "#0b1120"]),
    ("surfaceBright", ["#f8fafc", "#334155"]),
    ("surfaceContainerLowest", ["#ffffff", "#111827"]),
    ("surfaceContainerLow", ["#ffffff", "#0f172a"]),
    ("sidebar", ["#ffffff", "#0f172a"]),
    ("rail", ["#ffffff", "#0f172a"]),
    ("surfaceContainer", ["#f1f5f9", "#1e293b"]),
    ("surfaceContainerHigh", ["#f1f5f9", "#1e293b"]),
    ("surfaceContainerHighest", ["#e2e8f0", "#334155"]),
    ("onSurface", ["#0f172a", "#e2e8f0"]),
    ("onSurfaceVariant", ["#475569", "#cbd5e1"]),
    ("outline", ["#64748b", "#94a3b8"]),
    ("outlineVariant", ["#e2e8f0", "#1e293b"]),
    ("inverseSurface", ["#1e293b", "#e2e8f0"]),
    ("inverseOnSurface", ["#f1f5f9", "#1e293b"]),
];

/// Vai trung tính (bảng N/NV) ở chế độ `m` → `(l, chroma, hue)`; màu seed chỉ còn ở các vai nhấn (primary, secondary, tertiary, container).
fn neutral_role(m: usize, name: &str, cell: Cell) -> Option<(f64, f64, f64)> {
    if m < 2 {
        return NEUTRAL.iter().find(|(role, _)| *role == name).map(|(_, hex)| hex_oklch(hex[m]));
    }
    match cell {
        Tone(N | Nv, _) => seed_role(cell).map(|s| (s.l, slate_chroma(s.l), SLATE_HUE)),
        _ => None,
    }
}

/// `#rrggbb` → OKLCH, làm tròn vừa đủ để `oklch_hex` trả lại đúng mã màu.
fn hex_oklch(hex: &str) -> (f64, f64, f64) {
    let rgb = hct::Rgb::from_hex(hex).expect("hex");
    let lin = |c: u8| {
        let c = f64::from(c) / 255.0;
        if c <= 0.04045 { c / 12.92 } else { ((c + 0.055) / 1.055).powf(2.4) }
    };
    let (r, g, b) = (lin(rgb.r), lin(rgb.g), lin(rgb.b));
    let l = (0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b).cbrt();
    let m = (0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b).cbrt();
    let s = (0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b).cbrt();
    let a = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s;
    let bb = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s;
    let round = |x: f64, k: f64| (x * k).round() / k;
    let c = round(a.hypot(bb), 1e4);
    let h = if c == 0.0 { 0.0 } else { round(bb.atan2(a).to_degrees().rem_euclid(360.0), 10.0) };
    (round(0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s, 1e4), c, h)
}

const SLATE_HUE: f64 = 255.0;

/// Độ đậm của bảng slate theo độ sáng: trắng và đen tuyền không màu, giữa thang rõ nhất.
fn slate_chroma(l: f64) -> f64 {
    if l >= 0.99 { 0.0 } else if l > 0.9 { 0.006 } else if l > 0.7 { 0.015 } else if l > 0.3 { 0.035 } else { 0.028 }
}

fn neutral_scheme_css(m: usize, indent: &str) -> String {
    let mut out = String::new();
    for (name, cells) in COLOR_ROLES {
        if let Some((l, c, h)) = neutral_role(m, name, cells[m]) {
            out.push_str(&format!("{indent}{}", color_css(m, name, &format!("oklch({l} {c} {h})"))));
        }
    }
    out
}

/// `neutralized(mode:)`: bản sao của bảng màu với vai trung tính không sắc độ, cùng công thức với CSS `[data-surface="neutral"]`.
fn neutral_scheme_native(kotlin: bool) -> String {
    let mut out = String::new();
    for (m, _) in MODES.iter().enumerate() {
        out.push_str(&if kotlin { format!("        {m} -> SUIColorScheme(\n") } else { format!("        case {m}:\n            return SUIColorScheme(\n") });
        for (i, (name, cells)) in COLOR_ROLES.iter().enumerate() {
            let comma = if i + 1 < COLOR_ROLES.len() { "," } else { "" };
            let v = match neutral_role(m, name, cells[m]) {
                Some((l, c, h)) => format!("SUIOklch.color({l:?}, {c:?}, {h:?})"),
                None => if kotlin { name.to_string() } else { format!("self.{name}") },
            };
            out.push_str(&format!("            {name}{}{v}{comma}\n", if kotlin { " = " } else { ": " }));
        }
        out.push_str("        )\n");
    }
    out
}

/// Thân hàm `seeded` cho Swift/Kotlin: một nhánh mỗi chế độ, gọi `o(l, chroma, hueShift)` hoặc lấy vai từ bảng sinh sẵn `base`.

const SWIFT_OKLCH: &str = r##"
/// sRGB `#rrggbb` ↔ OKLCH, cùng phép đổi mà trình duyệt dùng cho `oklch(from …)`: bảng màu theo seed ra cùng màu trên web và native.
public enum SUIOklch {
    public static func fromHex(_ hex: String) -> (l: Double, c: Double, h: Double)? {
        var s = hex.trimmingCharacters(in: .whitespaces)
        if s.hasPrefix("#") { s.removeFirst() }
        if s.count == 3 { s = s.map { "\($0)\($0)" }.joined() }
        guard s.count == 6, let v = UInt32(s, radix: 16) else { return nil }
        func lin(_ x: UInt32) -> Double { let c = Double(x) / 255; return c <= 0.04045 ? c / 12.92 : pow((c + 0.055) / 1.055, 2.4) }
        let r = lin(v >> 16 & 0xff), g = lin(v >> 8 & 0xff), b = lin(v & 0xff)
        let l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        let m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        let q = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        let L = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * q
        let A = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * q
        let B = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * q
        var h = atan2(B, A) * 180 / .pi
        if h < 0 { h += 360 }
        return (L, (A * A + B * B).squareRoot(), h)
    }

    /// Ngoài gam sRGB thì kẹp từng kênh, như trình duyệt vẽ trên màn hình sRGB.
    public static func color(_ l: Double, _ c: Double, _ h: Double) -> Color {
        let hr = h * .pi / 180, a = c * cos(hr), b = c * sin(hr)
        let l1 = l + 0.3963377774 * a + 0.2158037573 * b
        let m1 = l - 0.1055613458 * a - 0.0638541728 * b
        let s1 = l - 0.0894841775 * a - 1.2914855480 * b
        let (L, M, S) = (l1 * l1 * l1, m1 * m1 * m1, s1 * s1 * s1)
        func enc(_ x: Double) -> Double { let x = min(max(x, 0), 1); return x <= 0.0031308 ? 12.92 * x : 1.055 * pow(x, 1 / 2.4) - 0.055 }
        return Color(.sRGB,
                     red: enc(4.0767416621 * L - 3.3077115913 * M + 0.2309699292 * S),
                     green: enc(-1.2684380046 * L + 2.6097574011 * M - 0.3413193965 * S),
                     blue: enc(-0.0041960863 * L - 0.7034186147 * M + 1.7076147010 * S),
                     opacity: 1)
    }
}

public extension SUIColorScheme {
    /// Bảng màu suy từ `seed` lúc chạy, cùng công thức với CSS `.sui-theme[data-seed]` (xtask sinh từ một bảng vai).
    /// `mode`: 0 light, 1 dark, 2 contrast. `nil` khi seed không phải `#rrggbb`/`#rgb`.
    static func seeded(_ seed: String, mode: Int) -> SUIColorScheme? {
        guard let s = SUIOklch.fromHex(seed) else { return nil }
        let seedC = s.c
        func o(_ l: Double, _ c: Double, _ shift: Double) -> Color { SUIOklch.color(l, c, s.h + shift) }
        switch mode {
"##;

const KOTLIN_OKLCH: &str = r##"
/** sRGB `#rrggbb` ↔ OKLCH, cùng phép đổi mà trình duyệt dùng cho `oklch(from …)`: bảng màu theo seed ra cùng màu trên web và native. */
object SUIOklch {
    data class Lch(val l: Double, val c: Double, val h: Double)

    fun fromHex(hex: String): Lch? {
        var s = hex.trim().removePrefix("#")
        if (s.length == 3) s = s.map { "$it$it" }.joinToString("")
        if (s.length != 6) return null
        val v = s.toLongOrNull(16) ?: return null
        fun lin(x: Long): Double { val c = x / 255.0; return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4) }
        val r = lin(v shr 16 and 0xff); val g = lin(v shr 8 and 0xff); val b = lin(v and 0xff)
        val l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        val m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        val q = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        val L = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * q
        val A = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * q
        val B = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * q
        var h = Math.toDegrees(Math.atan2(B, A))
        if (h < 0) h += 360.0
        return Lch(L, Math.hypot(A, B), h)
    }

    /** Ngoài gam sRGB thì kẹp từng kênh, như trình duyệt vẽ trên màn hình sRGB. */
    fun color(l: Double, c: Double, h: Double): Color {
        val hr = Math.toRadians(h); val a = c * Math.cos(hr); val b = c * Math.sin(hr)
        val l1 = l + 0.3963377774 * a + 0.2158037573 * b
        val m1 = l - 0.1055613458 * a - 0.0638541728 * b
        val s1 = l - 0.0894841775 * a - 1.2914855480 * b
        val L = l1 * l1 * l1; val M = m1 * m1 * m1; val S = s1 * s1 * s1
        fun enc(x: Double): Float { val y = x.coerceIn(0.0, 1.0); return (if (y <= 0.0031308) 12.92 * y else 1.055 * Math.pow(y, 1 / 2.4) - 0.055).toFloat() }
        return Color(
            enc(4.0767416621 * L - 3.3077115913 * M + 0.2309699292 * S),
            enc(-1.2684380046 * L + 2.6097574011 * M - 0.3413193965 * S),
            enc(-0.0041960863 * L - 0.7034186147 * M + 1.7076147010 * S),
        )
    }
}

/**
 * Bảng màu suy từ `seed` lúc chạy, cùng công thức với CSS `.sui-theme[data-seed]` (xtask sinh từ một bảng vai).
 * `mode`: 0 light, 1 dark, 2 contrast. `null` khi seed không phải `#rrggbb`/`#rgb`.
 */
fun SUIColorScheme.Companion.seeded(seed: String, mode: Int): SUIColorScheme? {
    val s = SUIOklch.fromHex(seed) ?: return null
    val seedC = s.c
    fun o(l: Double, c: Double, shift: Double) = SUIOklch.color(l, c, s.h + shift)
    return when (mode) {
"##;

fn seed_scheme_native(kotlin: bool) -> String {
    let mut out = String::new();
    let (eq, ind) = if kotlin { (" = ", "                ") } else { (": ", "                ") };
    for (m, mode) in MODES.iter().enumerate() {
        let base = *mode;
        out.push_str(&if kotlin { format!("            {m} -> SUIColorScheme(\n") } else { format!("        case {m}:\n            return SUIColorScheme(\n") });
        for (i, (name, cells)) in COLOR_ROLES.iter().enumerate() {
            let comma = if i + 1 < COLOR_ROLES.len() { "," } else { "" };
            let v = if m == 0 && *name == "primary" {
                if kotlin {
                    "o(s.l.coerceIn(0.45, 0.64), seedC.coerceIn(0.12, 0.25), 0.0)".to_string()
                } else {
                    "o(min(max(s.l, 0.45), 0.64), min(max(seedC, 0.12), 0.25), 0.0)".to_string()
                }
            } else if m == 0 && let Some((l, c)) = light_container(name) {
                format!("o({l:?}, {c:?}, 0.0)")
            } else {
                match seed_role(cells[m]) {
                    Some(s) => {
                        let c = match s.seed_chroma {
                            Some((lo, hi)) => if kotlin { format!("minOf(seedC.coerceIn({lo:?}, {hi:?}), {:?})", s.c) } else { format!("min(max(seedC, {lo:?}), {hi:?}, {:?})", s.c) },
                            None => format!("{:?}", s.c),
                        };
                        format!("o({:?}, {c}, {:?})", s.l, s.hue_shift)
                    }
                    None => format!("{base}.{name}"),
                }
            };
            out.push_str(&format!("{ind}{name}{eq}{v}{comma}\n"));
        }
        out.push_str(&if kotlin { "            )\n".to_string() } else { "            )\n".to_string() });
    }
    out
}

pub fn verify_contrast(schemes: &Value) -> Result<(), String> {
    let pairs = [
        ("primary", "onPrimary"),
        ("primaryContainer", "onPrimaryContainer"),
        ("secondary", "onSecondary"),
        ("secondaryContainer", "onSecondaryContainer"),
        ("tertiary", "onTertiary"),
        ("tertiaryContainer", "onTertiaryContainer"),
        ("error", "onError"),
        ("errorContainer", "onErrorContainer"),
        ("success", "onSuccess"),
        ("successContainer", "onSuccessContainer"),
        ("warning", "onWarning"),
        ("warningContainer", "onWarningContainer"),
        ("info", "onInfo"),
        ("infoContainer", "onInfoContainer"),
        ("surface", "onSurface"),
        ("surface", "onSurfaceVariant"),
        ("inverseSurface", "inverseOnSurface"),
    ];
    for mode in ["light", "dark", "contrast"] {
        let m = schemes[mode].as_object().ok_or_else(|| format!("missing scheme {mode}"))?;
        for (bg_k, fg_k) in pairs {
            let bg = hct::Rgb::from_hex(m[bg_k].as_str().ok_or(bg_k)?)?;
            let fg = hct::Rgb::from_hex(m[fg_k].as_str().ok_or(fg_k)?)?;
            let ratio = hct::contrast_ratio(bg, fg);
            if ratio < 4.5 {
                return Err(format!("contrast {mode}.{fg_k} on {bg_k} is {ratio:.2} < 4.5"));
            }
        }
    }
    Ok(())
}

pub fn gen_tokens_css(tokens: &BTreeMap<String, Value>) -> String {
    let mut out = String::from("/* Generated by cargo xtask gen. Do not edit by hand. */\n");
    let color = &tokens["color"]["schemes"];
    let emit_scheme = |out: &mut String, name: &str, indent: &str| {
        let m = MODES.iter().position(|x| *x == name).expect("mode");
        if let Some(obj) = color[name].as_object() {
            for (k, v) in obj {
                out.push_str(&format!("{indent}{}", color_css(m, k, v.as_str().unwrap())));
            }
        }
    };
    out.push_str(":root, .sui-theme[data-mode=\"light\"] {\n");
    emit_scheme(&mut out, "light", "  ");
    let typo = &tokens["typography"];
    out.push_str(&format!("  --sui-font-sans: '{}', system-ui, -apple-system, sans-serif;\n", typo["fontFamily"].as_str().unwrap()));
    for (role, val) in typo["roles"].as_object().unwrap() {
        let rk = kebab(role);
        out.push_str(&format!("  --sui-type-{rk}-size: {}px;\n", val["size"]));
        out.push_str(&format!("  --sui-type-{rk}-line: {}px;\n", val["lineHeight"]));
        out.push_str(&format!("  --sui-type-{rk}-weight: {};\n", val["weight"]));
        out.push_str(&format!("  --sui-type-{rk}-tracking: {}px;\n", val["tracking"]));
    }
    for (k, v) in tokens["space"]["scale"].as_object().unwrap() {
        out.push_str(&format!("  --sui-space-{k}: {v}px;\n"));
    }
    for (k, v) in tokens["space"]["aliases"].as_object().unwrap() {
        out.push_str(&format!("  --sui-space-{k}: {v}px;\n"));
    }
    for (k, v) in tokens["space"]["control"].as_object().unwrap() {
        out.push_str(&format!("  --sui-control-{k}: {v}px;\n"));
    }
    out.push_str(&format!("  --sui-min-target: {}px;\n", tokens["space"]["minTarget"]));
    for (k, v) in tokens["shape"]["radius"].as_object().unwrap() {
        out.push_str(&format!("  --sui-radius-{k}: {v}px;\n"));
    }
    for (lvl, v) in tokens["elevation"]["levels"].as_object().unwrap() {
        let key = &v["key"];
        let amb = &v["ambient"];
        if lvl == "0" {
            out.push_str("  --sui-shadow-0: none;\n");
        } else {
            out.push_str(&format!(
                "  --sui-shadow-{lvl}: 0 {}px {}px {}px rgba(0,0,0,{}), 0 {}px {}px {}px rgba(0,0,0,{});\n",
                key["y"], key["blur"], key["spread"], key["alpha"],
                amb["y"], amb["blur"], amb["spread"], amb["alpha"]
            ));
        }
    }
    for (k, v) in tokens["motion"]["duration"].as_object().unwrap() {
        out.push_str(&format!("  --sui-motion-{k}: {v}ms;\n"));
    }
    for (k, v) in tokens["motion"]["easing"].as_object().unwrap() {
        let a = v.as_array().unwrap();
        out.push_str(&format!("  --sui-ease-{}: cubic-bezier({}, {}, {}, {});\n", kebab(k), a[0], a[1], a[2], a[3]));
    }
    for (k, v) in tokens["layer"]["z"].as_object().unwrap() {
        out.push_str(&format!("  --sui-z-{}: {v};\n", kebab(k)));
    }
    for (k, v) in tokens["state"]["opacity"].as_object().unwrap() {
        out.push_str(&format!("  --sui-state-{}: {v};\n", kebab(k)));
    }
    out.push_str("  --sui-density-delta: 0px;\n  --sui-font-scale: 1;\n}\n\n");
    out.push_str("@media (prefers-color-scheme: dark) {\n  :root:not(.sui-theme[data-mode=\"light\"]):not(.sui-theme[data-mode=\"contrast\"]) {\n");
    emit_scheme(&mut out, "dark", "    ");
    out.push_str("  }\n}\n\n");
    out.push_str(".sui-theme[data-mode=\"dark\"] {\n");
    emit_scheme(&mut out, "dark", "  ");
    out.push_str("}\n\n.sui-theme[data-mode=\"contrast\"] {\n");
    emit_scheme(&mut out, "contrast", "  ");
    out.push_str("}\n");
    // `<Theme seed="…">`: bảng màu suy từ seed lúc chạy (đặt sau để thắng bảng sinh sẵn cùng độ ưu tiên)
    out.push_str("\n.sui-theme[data-seed][data-mode=\"light\"], .sui-theme[data-seed][data-mode=\"system\"] {\n");
    out.push_str(&seed_scheme_css(0, "  "));
    out.push_str("}\n\n@media (prefers-color-scheme: dark) {\n  .sui-theme[data-seed][data-mode=\"system\"] {\n");
    out.push_str(&seed_scheme_css(1, "    "));
    out.push_str("  }\n}\n\n.sui-theme[data-seed][data-mode=\"dark\"] {\n");
    out.push_str(&seed_scheme_css(1, "  "));
    out.push_str("}\n\n.sui-theme[data-seed][data-mode=\"contrast\"] {\n");
    out.push_str(&seed_scheme_css(2, "  "));
    out.push_str("}\n");
    // `<Theme surface="neutral">`: nền và chữ trung tính (không ám màu seed); đặt sau cùng để thắng cả hai bảng trên
    out.push_str("\n.sui-theme[data-surface=\"neutral\"][data-mode=\"light\"], .sui-theme[data-surface=\"neutral\"][data-mode=\"system\"] {\n");
    out.push_str(&neutral_scheme_css(0, "  "));
    out.push_str("}\n\n@media (prefers-color-scheme: dark) {\n  .sui-theme[data-surface=\"neutral\"][data-mode=\"system\"] {\n");
    out.push_str(&neutral_scheme_css(1, "    "));
    out.push_str("  }\n}\n\n.sui-theme[data-surface=\"neutral\"][data-mode=\"dark\"] {\n");
    out.push_str(&neutral_scheme_css(1, "  "));
    out.push_str("}\n\n.sui-theme[data-surface=\"neutral\"][data-mode=\"contrast\"] {\n");
    out.push_str(&neutral_scheme_css(2, "  "));
    out.push_str("}\n");
    // `<Theme :colors>` với seed mặc định, `mode="system"`, không `neutral`: các khối trên không khớp nên màu lấy từ `:root`, nơi không thấy màu của dự án
    for mode in &MODES[..2] {
        out.push_str(&format!("\n@media (prefers-color-scheme: {mode}) {{\n"));
        for role in PROJECT_ROLES {
            out.push_str(&format!("  .sui-theme[style*=\"--sui-{mode}-{role}:\"][data-mode=\"system\"] {{ --sui-color-{role}: var(--sui-{mode}-{role}); }}\n"));
        }
        out.push_str("}\n");
    }
    out
}

fn hex_tuple(hex: &str) -> Result<(u8, u8, u8), String> {
    let rgb = hct::Rgb::from_hex(hex)?;
    Ok((rgb.r, rgb.g, rgb.b))
}

pub fn gen_tokens_swift(tokens: &BTreeMap<String, Value>) -> Result<String, String> {
    let mut out = String::from("// Generated by cargo xtask gen. Do not edit by hand.\nimport SwiftUI\nimport SaolaNative\n\n");
    out.push_str("public enum SUIMode: String, Sendable, Equatable {\n    case system, light, dark, contrast\n}\n\n");
    out.push_str("public enum SUIDensity: String, Sendable, Equatable {\n    case comfortable, compact\n}\n\n");
    out.push_str("public enum SUIStyle: String, Sendable, Equatable {\n    case saola, glass, cupertino\n}\n\n");
    out.push_str("public enum SUIPressMode: String, Sendable, Equatable {\n    case inherit, ripple, fade, none\n}\n\n");
    out.push_str(&format!("/// Seed của bảng sinh sẵn (`color.json`): `SUITheme(seed:)` khác giá trị này mới suy bảng lúc chạy.\npublic let suiDefaultSeed = \"{}\"\n\n", tokens["color"]["seed"].as_str().unwrap_or_default()));
    out.push_str("public struct SUIColorScheme: Sendable {\n");
    let keys: Vec<String> = tokens["color"]["schemes"]["light"].as_object().unwrap().keys().cloned().collect();
    for k in &keys {
        out.push_str(&format!("    public internal(set) var {k}: Color\n"));
    }
    out.push_str("    public init(\n");
    for (i, k) in keys.iter().enumerate() {
        let comma = if i + 1 < keys.len() { "," } else { "" };
        out.push_str(&format!("        {k}: Color{comma}\n"));
    }
    out.push_str("    ) {\n");
    for k in &keys {
        out.push_str(&format!("        self.{k} = {k}\n"));
    }
    out.push_str("    }\n\n    public func role(_ name: String) -> Color {\n        switch name {\n");
    for k in &keys {
        out.push_str(&format!("        case \"{k}\": return {k}\n"));
    }
    out.push_str("        default: return onSurface\n        }\n    }\n");
    for scheme in ["light", "dark", "contrast"] {
        out.push_str(&format!("\n    public static let {scheme} = SUIColorScheme(\n"));
        let map = tokens["color"]["schemes"][scheme].as_object().unwrap();
        for (i, k) in keys.iter().enumerate() {
            let (r, g, b) = hex_tuple(map[k].as_str().unwrap())?;
            let comma = if i + 1 < keys.len() { "," } else { "" };
            out.push_str(&format!("        {k}: Color.sao({r}, {g}, {b}){comma}\n"));
        }
        out.push_str("    )\n");
    }
    out.push_str("}\n");
    out.push_str(SWIFT_OKLCH);
    out.push_str(&seed_scheme_native(false));
    out.push_str("        default:\n            return nil\n        }\n    }\n}\n\n");
    out.push_str("public extension SUIColorScheme {\n    /// Vai trung tính không sắc độ (`surface: neutral`), cùng công thức với CSS `.sui-theme[data-surface=\"neutral\"]`.\n    /// `mode`: 0 light, 1 dark, 2 contrast.\n    func neutralized(mode: Int) -> SUIColorScheme {\n        switch mode {\n");
    out.push_str(&neutral_scheme_native(false).replace("            return SUIColorScheme(", "            return SUIColorScheme(").replace("        case 2:", "        default:"));
    out.push_str("        }\n    }\n}\n\n");

    out.push_str("public struct SUITypeSpec: Sendable {\n    public let size: CGFloat\n    public let lineHeight: CGFloat\n    public let weight: Int\n    public let tracking: CGFloat\n}\n\n");
    out.push_str("public enum SUITypography {\n    public static let fontFamily = \"Be Vietnam Pro\"\n    public static func role(_ name: String) -> SUITypeSpec {\n        switch name {\n");
    for (k, v) in tokens["typography"]["roles"].as_object().unwrap() {
        out.push_str(&format!(
            "        case \"{k}\": return SUITypeSpec(size: {}, lineHeight: {}, weight: {}, tracking: {})\n",
            v["size"], v["lineHeight"], v["weight"], v["tracking"]
        ));
    }
    out.push_str("        default: return SUITypeSpec(size: 14, lineHeight: 20, weight: 400, tracking: 0.25)\n        }\n    }\n}\n\n");

    out.push_str("public enum SUISpace {\n");
    for (k, v) in tokens["space"]["aliases"].as_object().unwrap() {
        out.push_str(&format!("    public static let {k}: CGFloat = {v}\n"));
    }
    for (k, v) in tokens["space"]["control"].as_object().unwrap() {
        out.push_str(&format!("    public static let control{}: CGFloat = {v}\n", pascal(k)));
    }
    out.push_str(&format!("    public static let minTarget: CGFloat = {}\n", tokens["space"]["minTarget"]));
    out.push_str("    public static func parse(_ value: String) -> CGFloat {\n        switch value.trimmingCharacters(in: .whitespacesAndNewlines) {\n");
    for (k, v) in tokens["space"]["aliases"].as_object().unwrap() {
        out.push_str(&format!("        case \"{k}\": return {v}\n"));
    }
    out.push_str("        default: return CGFloat(Double(value.replacingOccurrences(of: \"px\", with: \"\")) ?? 0)\n        }\n    }\n}\n\n");

    out.push_str("public enum SUIShape {\n    public static func radius(_ name: String) -> CGFloat {\n        switch name {\n");
    for (k, v) in tokens["shape"]["radius"].as_object().unwrap() {
        let name = if k == "none" { "none" } else { k.as_str() };
        out.push_str(&format!("        case \"{name}\": return {v}\n"));
    }
    out.push_str("        default: return 0\n        }\n    }\n}\n\n");

    out.push_str("public struct SUIShadowLayer: Sendable {\n    public let y: CGFloat\n    public let blur: CGFloat\n    public let spread: CGFloat\n    public let alpha: Double\n}\n\n");
    out.push_str("public enum SUIElevation {\n    public static func layers(_ level: Int) -> (key: SUIShadowLayer, ambient: SUIShadowLayer) {\n        switch level {\n");
    for (lvl, v) in tokens["elevation"]["levels"].as_object().unwrap() {
        let key = &v["key"];
        let amb = &v["ambient"];
        out.push_str(&format!(
            "        case {lvl}: return (SUIShadowLayer(y: {}, blur: {}, spread: {}, alpha: {}), SUIShadowLayer(y: {}, blur: {}, spread: {}, alpha: {}))\n",
            key["y"], key["blur"], key["spread"], key["alpha"],
            amb["y"], amb["blur"], amb["spread"], amb["alpha"]
        ));
    }
    out.push_str("        default: return layers(0)\n        }\n    }\n}\n");
    Ok(out)
}

pub fn gen_tokens_kotlin(tokens: &BTreeMap<String, Value>) -> Result<String, String> {
    let mut out = String::from("// Generated by cargo xtask gen. Do not edit by hand.\npackage dev.saola.ui\n\nimport androidx.compose.ui.graphics.Color\nimport androidx.compose.ui.unit.Dp\nimport androidx.compose.ui.unit.dp\n\n");
    out.push_str("enum class SUIMode { SYSTEM, LIGHT, DARK, CONTRAST }\n");
    out.push_str("enum class SUIDensity { COMFORTABLE, COMPACT }\n");
    out.push_str("enum class SUIStyle { SAOLA, GLASS, CUPERTINO }\n\n");
    out.push_str(&format!("/** Seed của bảng sinh sẵn (`color.json`): `SUITheme(seed = …)` khác giá trị này mới suy bảng lúc chạy. */\nconst val SUI_DEFAULT_SEED = \"{}\"\n\n", tokens["color"]["seed"].as_str().unwrap_or_default()));
    let keys: Vec<String> = tokens["color"]["schemes"]["light"].as_object().unwrap().keys().cloned().collect();
    out.push_str("data class SUIColorScheme(\n");
    for (i, k) in keys.iter().enumerate() {
        let comma = if i + 1 < keys.len() { "," } else { "" };
        out.push_str(&format!("    val {k}: Color{comma}\n"));
    }
    out.push_str(") {\n    fun role(name: String): Color = when (name) {\n");
    for k in &keys {
        out.push_str(&format!("        \"{k}\" -> {k}\n"));
    }
    out.push_str("        else -> onSurface\n    }\n\n    companion object {\n");
    for scheme in ["light", "dark", "contrast"] {
        out.push_str(&format!("        val {scheme} = SUIColorScheme(\n"));
        let map = tokens["color"]["schemes"][scheme].as_object().unwrap();
        for (i, k) in keys.iter().enumerate() {
            let hex = map[k].as_str().unwrap().trim_start_matches('#').to_ascii_uppercase();
            let comma = if i + 1 < keys.len() { "," } else { "" };
            out.push_str(&format!("            {k} = Color(0xFF{hex}){comma}\n"));
        }
        out.push_str("        )\n");
    }
    out.push_str("    }\n}\n");
    out.push_str(KOTLIN_OKLCH);
    out.push_str(&seed_scheme_native(true));
    out.push_str("        else -> null\n    }\n}\n\n");
    out.push_str("/** Vai trung tính không sắc độ (`surface = \"neutral\"`), cùng công thức với CSS `.sui-theme[data-surface=\"neutral\"]`. `mode`: 0 light, 1 dark, 2 contrast. */\n");
    out.push_str("fun SUIColorScheme.neutralized(mode: Int): SUIColorScheme = when (mode) {\n");
    out.push_str(&neutral_scheme_native(true).replace("        2 -> SUIColorScheme(", "        else -> SUIColorScheme("));
    out.push_str("}\n\n");

    out.push_str("data class SUITypeSpec(val size: Float, val lineHeight: Float, val weight: Int, val tracking: Float)\n\n");
    out.push_str("object SUITypography {\n    fun role(name: String): SUITypeSpec = when (name) {\n");
    for (k, v) in tokens["typography"]["roles"].as_object().unwrap() {
        out.push_str(&format!(
            "        \"{k}\" -> SUITypeSpec({}f, {}f, {}, {}f)\n",
            v["size"], v["lineHeight"], v["weight"], v["tracking"]
        ));
    }
    out.push_str("        else -> SUITypeSpec(14f, 20f, 400, 0.25f)\n    }\n}\n\n");

    out.push_str("object SUISpace {\n");
    for (k, v) in tokens["space"]["aliases"].as_object().unwrap() {
        out.push_str(&format!("    val {k}: Dp = {v}.dp\n"));
    }
    for (k, v) in tokens["space"]["control"].as_object().unwrap() {
        out.push_str(&format!("    val control{}: Dp = {v}.dp\n", pascal(k)));
    }
    out.push_str(&format!("    val minTarget: Dp = {}.dp\n", tokens["space"]["minTarget"]));
    out.push_str("    fun parsePx(value: String): Float = when (value.trim()) {\n");
    for (k, v) in tokens["space"]["aliases"].as_object().unwrap() {
        out.push_str(&format!("        \"{k}\" -> {v}f\n"));
    }
    out.push_str("        else -> value.replace(\"px\", \"\").toFloatOrNull() ?: 0f\n    }\n}\n\n");

    out.push_str("object SUIShape {\n    fun radius(name: String): Dp = when (name) {\n");
    for (k, v) in tokens["shape"]["radius"].as_object().unwrap() {
        out.push_str(&format!("        \"{k}\" -> {v}.dp\n"));
    }
    out.push_str("        else -> 0.dp\n    }\n}\n\n");

    out.push_str("data class SUIShadowLayer(val y: Float, val blur: Float, val spread: Float, val alpha: Float)\n\n");
    out.push_str("object SUIElevation {\n    fun layers(level: Int): Pair<SUIShadowLayer, SUIShadowLayer> = when (level) {\n");
    for (lvl, v) in tokens["elevation"]["levels"].as_object().unwrap() {
        let key = &v["key"];
        let amb = &v["ambient"];
        out.push_str(&format!(
            "        {lvl} -> SUIShadowLayer({}f, {}f, {}f, {}f) to SUIShadowLayer({}f, {}f, {}f, {}f)\n",
            key["y"], key["blur"], key["spread"], key["alpha"],
            amb["y"], amb["blur"], amb["spread"], amb["alpha"]
        ));
    }
    out.push_str("        else -> layers(0)\n    }\n}\n");
    Ok(out)
}

/// OKLCH → sRGB `#rrggbb`, cùng phép đổi với `SUIOklch.color` bản native.
fn oklch_hex((l, c, h): (f64, f64, f64)) -> String {
    let (a, b) = (c * h.to_radians().cos(), c * h.to_radians().sin());
    let l1 = (l + 0.3963377774 * a + 0.2158037573 * b).powi(3);
    let m1 = (l - 0.1055613458 * a - 0.0638541728 * b).powi(3);
    let s1 = (l - 0.0894841775 * a - 1.2914855480 * b).powi(3);
    let enc = |x: f64| {
        let x = x.clamp(0.0, 1.0);
        let v = if x <= 0.0031308 { 12.92 * x } else { 1.055 * x.powf(1.0 / 2.4) - 0.055 };
        (v * 255.0).round() as u8
    };
    format!(
        "#{:02x}{:02x}{:02x}",
        enc(4.0767416621 * l1 - 3.3077115913 * m1 + 0.2309699292 * s1),
        enc(-1.2684380046 * l1 + 2.6097574011 * m1 - 0.3413193965 * s1),
        enc(-0.0041960863 * l1 - 0.7034186147 * m1 + 1.7076147010 * s1)
    )
}

pub fn gen_tokens_rust(tokens: &BTreeMap<String, Value>) -> String {
    let mut out = String::from("// Generated by cargo xtask gen. Do not edit by hand.\n\n");
    out.push_str("pub struct TypeRole {\n    pub size: f64,\n    pub line_height: f64,\n    pub weight: u16,\n    pub tracking: f64,\n}\n\n");
    out.push_str("pub fn type_role(name: &str) -> TypeRole {\n    match name {\n");
    for (k, v) in tokens["typography"]["roles"].as_object().unwrap() {
        out.push_str(&format!(
            "        {k:?} => TypeRole {{ size: {:.1}, line_height: {:.1}, weight: {}, tracking: {:.2} }},\n",
            v["size"].as_f64().unwrap(), v["lineHeight"].as_f64().unwrap(), v["weight"], v["tracking"].as_f64().unwrap()
        ));
    }
    out.push_str("        _ => TypeRole { size: 14.0, line_height: 20.0, weight: 400, tracking: 0.25 },\n    }\n}\n\n");

    out.push_str("pub fn space_px(value: &str) -> f64 {\n    match value.trim() {\n");
    for (k, v) in tokens["space"]["aliases"].as_object().unwrap() {
        out.push_str(&format!("        {k:?} => {:.1},\n", v.as_f64().unwrap()));
    }
    out.push_str("        other => other.trim_end_matches(\"px\").parse::<f64>().unwrap_or(0.0),\n    }\n}\n\n");

    out.push_str("pub fn shape_radius(name: &str) -> f64 {\n    match name {\n");
    for (k, v) in tokens["shape"]["radius"].as_object().unwrap() {
        out.push_str(&format!("        {k:?} => {:.1},\n", v.as_f64().unwrap()));
    }
    out.push_str("        _ => 0.0,\n    }\n}\n\n");

    out.push_str("pub fn color(mode: &str, role: &str) -> &'static str {\n    match (mode, role) {\n");
    for scheme in ["light", "dark", "contrast"] {
        for (k, v) in tokens["color"]["schemes"][scheme].as_object().unwrap() {
            out.push_str(&format!("        ({scheme:?}, {k:?}) => {:?},\n", v.as_str().unwrap()));
        }
    }
    out.push_str("        (\"dark\", _) => \"#e3e2e6\",\n        (\"contrast\", _) => \"#000000\",\n        _ => \"#1a1b1f\",\n    }\n}\n\n");

    out.push_str("pub fn neutral_color(mode: &str, role: &str) -> Option<&'static str> {\n    match (mode, role) {\n");
    for (m, scheme) in MODES.iter().enumerate() {
        for (name, cells) in COLOR_ROLES {
            if let Some(lch) = neutral_role(m, name, cells[m]) {
                out.push_str(&format!("        ({scheme:?}, {name:?}) => Some({:?}),\n", oklch_hex(lch)));
            }
        }
    }
    out.push_str("        _ => None,\n    }\n}\n\n");

    out.push_str("pub fn color_with_surface(mode: &str, surface: &str, role: &str) -> &'static str {\n    if surface == \"neutral\" && let Some(hex) = neutral_color(mode, role) {\n        return hex;\n    }\n    color(mode, role)\n}\n\n");

    out.push_str("pub fn control_height(size: &str, compact: bool) -> f64 {\n    let base = match size {\n");
    for (k, v) in tokens["space"]["control"].as_object().unwrap() {
        out.push_str(&format!("        {k:?} => {:.1},\n", v.as_f64().unwrap()));
    }
    out.push_str("        _ => 40.0,\n    };\n    if compact { f64::max(base - 8.0, 24.0) } else { base }\n}\n");
    out
}

fn pascal(s: &str) -> String {
    s.split(|c: char| !c.is_ascii_alphanumeric())
        .filter(|w| !w.is_empty())
        .map(|w| {
            let mut ch = w.chars();
            ch.next().map(|f| f.to_ascii_uppercase().to_string() + ch.as_str()).unwrap_or_default()
        })
        .collect()
}
