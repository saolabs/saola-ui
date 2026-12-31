fn parse_hex(hex: &str) -> (f64, f64, f64) {
    let h = hex.trim_start_matches('#');
    let r = u8::from_str_radix(&h[0..2], 16).unwrap() as f64 / 255.0;
    let g = u8::from_str_radix(&h[2..4], 16).unwrap() as f64 / 255.0;
    let b = u8::from_str_radix(&h[4..6], 16).unwrap() as f64 / 255.0;
    (r, g, b)
}

fn rel_luminance((r, g, b): (f64, f64, f64)) -> f64 {
    let ch = |c: f64| {
        if c <= 0.03928 {
            c / 12.92
        } else {
            ((c + 0.055) / 1.055).powf(2.4)
        }
    };
    0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)
}

fn contrast_ratio(a: (f64, f64, f64), b: (f64, f64, f64)) -> f64 {
    let la = rel_luminance(a);
    let lb = rel_luminance(b);
    let (hi, lo) = if la > lb { (la, lb) } else { (lb, la) };
    (hi + 0.05) / (lo + 0.05)
}

fn composite(fg: (f64, f64, f64), alpha: f64, bg: (f64, f64, f64)) -> (f64, f64, f64) {
    (
        fg.0 * alpha + bg.0 * (1.0 - alpha),
        fg.1 * alpha + bg.1 * (1.0 - alpha),
        fg.2 * alpha + bg.2 * (1.0 - alpha),
    )
}

#[test]
fn wcag_contrast_pairs_and_glass_tint_hold() {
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
        for (bg_role, fg_role) in pairs {
            let bg = parse_hex(saola_ui::tokens::color(mode, bg_role));
            let fg = parse_hex(saola_ui::tokens::color(mode, fg_role));
            let c = contrast_ratio(bg, fg);
            assert!(c >= 4.5, "{mode}: {fg_role} on {bg_role} contrast {c:.2} < 4.5");
        }
        // Glass material tint (78% opacity) must maintain >= 4.5 contrast over harsh light/dark backdrops.
        let surface = parse_hex(saola_ui::tokens::color(mode, "surface"));
        let on_surface = parse_hex(saola_ui::tokens::color(mode, "onSurface"));
        for backdrop in [(1.0, 1.0, 1.0), (0.0, 0.0, 0.0)] {
            let eff_bg = composite(surface, 0.78, backdrop);
            let c = contrast_ratio(eff_bg, on_surface);
            assert!(
                c >= 4.5,
                "{mode} glass over backdrop {backdrop:?}: contrast {c:.2} < 4.5"
            );
        }
    }
}

/// Mục đang chọn (`secondaryContainer`) phải còn màu seed, không nhạt tới mức thành xám. `surface="neutral"`: nền trang rất nhạt,
/// rail/sidebar/thẻ/menu trắng, một màu viền, và đổi qua OKLCH rồi về vẫn đúng mã màu.
#[test]
fn selected_container_keeps_the_seed_colour_and_neutral_palette_is_exact() {
    let css = include_str!("../sao/_tokens.css");
    let chroma: f64 = css
        .lines()
        .find_map(|l| l.trim().strip_prefix("--sui-color-secondary-container: oklch(from var(--sui-seed) "))
        .and_then(|v| v.split(' ').nth(1))
        .and_then(|c| c.parse().ok())
        .expect("light seeded secondary-container");
    assert!(chroma >= 0.015, "secondary-container chroma {chroma} reads as grey");
    for (role, light, dark) in [
        ("surface", "#f8fafc", "#0b1120"),
        ("surfaceContainerLowest", "#ffffff", "#111827"),
        ("surfaceContainerLow", "#ffffff", "#0f172a"),
        ("sidebar", "#ffffff", "#0f172a"),
        ("rail", "#ffffff", "#0f172a"),
        ("surfaceContainerHigh", "#f1f5f9", "#1e293b"),
        ("onSurface", "#0f172a", "#e2e8f0"),
        ("onSurfaceVariant", "#475569", "#cbd5e1"),
        ("outlineVariant", "#e2e8f0", "#1e293b"),
    ] {
        assert_eq!(saola_ui::tokens::color_with_surface("light", "neutral", role), light, "{role}");
        assert_eq!(saola_ui::tokens::color_with_surface("dark", "neutral", role), dark, "{role}");
    }
}

/// `<Theme :colors>`: mọi biến `--sui-{light,dark}-*` mà `Theme.sao` đặt đều được CSS đọc trong từng bảng màu, và bảng tương phản cao không đọc.
#[test]
fn project_colors_reach_every_palette_except_contrast() {
    let theme = include_str!("../sao/foundation/Theme.sao");
    let css = include_str!("../sao/_tokens.css");
    // khoá compiler nhận (`keys` của spec) phải đúng bằng các vai dưới đây, ở cả hai nền
    let spec: serde_json::Value = serde_json::from_str(include_str!("../spec/components/foundation/Theme.json")).unwrap();
    let keys = |v: &serde_json::Value| v.as_object().unwrap().keys().filter(|k| *k != "dark").cloned().collect::<std::collections::BTreeSet<_>>();
    let known = &spec["props"]["colors"]["keys"];
    assert_eq!(keys(known), ["surface", "sidebar", "rail"].map(String::from).into());
    assert_eq!(keys(&known["dark"]), keys(known));
    for role in ["surface", "sidebar", "rail"] {
        for mode in ["light", "dark"] {
            let var = format!("--sui-{mode}-{role}");
            assert!(theme.contains(&format!("'; {var}: '")), "Theme.sao không đặt {var}");
            // bảng sinh sẵn, bảng theo seed, bảng neutral (nền tối và `system` có thêm khối trong @media)
            let reads = css.matches(&format!("--sui-color-{role}: var({var}, ")).count();
            assert_eq!(reads, if mode == "light" { 3 } else { 6 }, "{var}");
            assert!(css.contains(&format!("[style*=\"{var}:\"][data-mode=\"system\"]")), "{var} khi mode=system");
        }
    }
    let contrast = css.split("[data-mode=\"contrast\"] {").skip(1).filter_map(|b| b.split('}').next());
    assert!(contrast.clone().count() == 3 && contrast.into_iter().all(|b| !b.contains("var(--sui-light") && !b.contains("var(--sui-dark")));
}
