use serde_json::Value;
use saola_ui::layout_algo::{
    Align, Axis, ChildInput, DimSpec, Edges, Justify, ParentInput, solve_layout,
};
use saola_ui::{SPEC_VERSION, manifest_path, resources_dir};
use std::collections::BTreeSet;
use std::fs;
use std::path::PathBuf;

fn root() -> PathBuf {
    PathBuf::from(env!("CARGO_MANIFEST_DIR"))
}

#[test]
fn manifest_and_four_targets_stay_in_sync() {
    assert_eq!(SPEC_VERSION, 1);
    let mpath = manifest_path();
    assert!(mpath.exists(), "manifest missing: {}", mpath.display());
    let manifest: Value = serde_json::from_str(&fs::read_to_string(&mpath).unwrap()).unwrap();
    assert_eq!(manifest["specVersion"], 1);
    assert_eq!(manifest["library"], "saolaui");

    let components = manifest["components"].as_object().unwrap();
    let spec_dir = resources_dir().join("spec/components");
    let mut spec_names = BTreeSet::new();
    for group_entry in fs::read_dir(&spec_dir).unwrap() {
        let group = group_entry.unwrap().path();
        if !group.is_dir() {
            continue;
        }
        let gname = group.file_name().unwrap().to_str().unwrap().to_string();
        for comp_entry in fs::read_dir(&group).unwrap() {
            let p = comp_entry.unwrap().path();
            if p.extension().and_then(|s| s.to_str()) != Some("json") {
                continue;
            }
            let cname = p.file_stem().unwrap().to_str().unwrap().to_string();
            let qual = format!("{gname}::{cname}");
            spec_names.insert(qual.clone());
            let entry = &components[&qual];
            assert!(
                entry.is_object(),
                "component `{qual}` missing from resources/saola-ui.json"
            );
            let web_sao = resources_dir().join(entry["targets"]["web"]["sao"].as_str().unwrap());
            let swift_file = resources_dir().join(entry["targets"]["swift"]["file"].as_str().unwrap());
            let kotlin_file = resources_dir().join(entry["targets"]["kotlin"]["file"].as_str().unwrap());
            let rust_file = root().join(entry["targets"]["rust"]["file"].as_str().unwrap());
            assert!(web_sao.exists(), "missing web impl {}", web_sao.display());
            assert!(swift_file.exists(), "missing swift impl {}", swift_file.display());
            assert!(kotlin_file.exists(), "missing kotlin impl {}", kotlin_file.display());
            assert!(rust_file.exists(), "missing rust impl {}", rust_file.display());
        }
    }
    assert!(spec_names.len() >= 14, "expected >=14 specs, found {}", spec_names.len());
}

#[test]
fn all_bundled_icons_and_fonts_exist() {
    let manifest: Value =
        serde_json::from_str(&fs::read_to_string(manifest_path()).unwrap()).unwrap();
    let icons = manifest["icons"].as_array().unwrap();
    assert_eq!(icons.len(), 26);
    assert_eq!(saola_ui::icons::ALL_ICONS.len(), 26);
    for icon in icons {
        let name = icon.as_str().unwrap();
        assert!(
            resources_dir().join(format!("icons/svg/{name}.svg")).exists(),
            "missing svg for {name}"
        );
        assert!(
            !saola_ui::icons::paths(name).is_empty(),
            "missing rust paths for {name}"
        );
    }
    let fonts = manifest["fonts"].as_array().unwrap();
    assert_eq!(fonts.len(), 8);
    for font in fonts {
        assert!(resources_dir().join(font.as_str().unwrap()).exists());
    }
}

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

#[test]
fn layout_algorithm_20_vectors() {
    let eps = 0.5;
    let approx = |a: f64, b: f64, msg: &str| {
        assert!((a - b).abs() <= eps, "{msg}: {a} != {b}");
    };

    // 1. Fixed children horizontal start
    let m50 = |_: Option<f64>, _: Option<f64>| (50.0, 20.0);
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(200.0), available_cross: Some(40.0), padding: Edges::default(), gap: 10.0, align: Align::Start, justify: Justify::Start },
        &[ChildInput { width: DimSpec::Fixed(50.0), ..ChildInput::new(&m50) }, ChildInput { width: DimSpec::Fixed(60.0), ..ChildInput::new(&m50) }],
    );
    approx(sol.frames[0].w, 50.0, "v1.0");
    approx(sol.frames[1].x, 60.0, "v1.1");

    // 2. Grow with max freeze redistribution
    let m20 = |_: Option<f64>, _: Option<f64>| (20.0, 24.0);
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(400.0), available_cross: Some(48.0), padding: Edges::uniform(8.0), gap: 8.0, align: Align::Center, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(80.0), ..ChildInput::new(&m20) },
            ChildInput { max_width: Some(100.0), grow: Some(1.0), ..ChildInput::new(&m20) },
            ChildInput { grow: Some(1.0), ..ChildInput::new(&m20) },
        ],
    );
    approx(sol.frames[0].w, 80.0, "v2.0");
    approx(sol.frames[1].w, 100.0, "v2.1");
    approx(sol.frames[2].w, 188.0, "v2.2");

    // 3. Weighted shrink with min freeze
    let m200 = |_: Option<f64>, _: Option<f64>| (200.0, 30.0);
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(300.0), available_cross: Some(40.0), padding: Edges::default(), gap: 0.0, align: Align::Start, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(200.0), min_width: Some(160.0), shrink: Some(1.0), ..ChildInput::new(&m200) },
            ChildInput { width: DimSpec::Fixed(200.0), shrink: Some(1.0), ..ChildInput::new(&m200) },
        ],
    );
    approx(sol.frames[0].w, 160.0, "v3.0");
    approx(sol.frames[1].w, 140.0, "v3.1");

    // 4. Fill width default grow=1
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(300.0), available_cross: Some(40.0), padding: Edges::default(), gap: 0.0, align: Align::Start, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(100.0), ..ChildInput::new(&m50) },
            ChildInput { fill: true, ..ChildInput::new(&m50) },
        ],
    );
    approx(sol.frames[1].w, 200.0, "v4");

    // 5. Percent sizing
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(200.0), available_cross: Some(100.0), padding: Edges::default(), gap: 0.0, align: Align::Start, justify: Justify::Start },
        &[ChildInput { width: DimSpec::Percent(25.0), height: DimSpec::Percent(50.0), ..ChildInput::new(&m50) }],
    );
    approx(sol.frames[0].w, 50.0, "v5.w");
    approx(sol.frames[0].h, 50.0, "v5.h");

    // 6-11. All 6 justify modes
    for (justify, exp0, exp1) in [
        (Justify::Start, 0.0, 40.0),
        (Justify::Center, 60.0, 100.0),
        (Justify::End, 120.0, 160.0),
        (Justify::Between, 0.0, 160.0),
        (Justify::Around, 30.0, 130.0),
        (Justify::Evenly, 40.0, 120.0),
    ] {
        let sol = solve_layout(
            &ParentInput { axis: Axis::Horizontal, available_main: Some(200.0), available_cross: Some(40.0), padding: Edges::default(), gap: 0.0, align: Align::Start, justify },
            &[ChildInput { width: DimSpec::Fixed(40.0), ..ChildInput::new(&m50) }, ChildInput { width: DimSpec::Fixed(40.0), ..ChildInput::new(&m50) }],
        );
        approx(sol.frames[0].x, exp0, "justify.0");
        approx(sol.frames[1].x, exp1, "justify.1");
    }

    // 12-15. Align + align_self (start, center, end, stretch)
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(300.0), available_cross: Some(100.0), padding: Edges::default(), gap: 0.0, align: Align::Start, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(20.0), height: DimSpec::Fixed(20.0), ..ChildInput::new(&m20) },
            ChildInput { width: DimSpec::Fixed(20.0), height: DimSpec::Fixed(20.0), align_self: Some(Align::Center), ..ChildInput::new(&m20) },
            ChildInput { width: DimSpec::Fixed(20.0), height: DimSpec::Fixed(20.0), align_self: Some(Align::End), ..ChildInput::new(&m20) },
            ChildInput { width: DimSpec::Fixed(20.0), align_self: Some(Align::Stretch), ..ChildInput::new(&m20) },
        ],
    );
    approx(sol.frames[0].y, 0.0, "v12.start");
    approx(sol.frames[1].y, 40.0, "v13.center");
    approx(sol.frames[2].y, 80.0, "v14.end");
    approx(sol.frames[3].h, 100.0, "v15.stretch");

    // 16. Hidden child takes 0 space & skips gap
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(200.0), available_cross: Some(40.0), padding: Edges::default(), gap: 10.0, align: Align::Start, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(40.0), hidden: true, ..ChildInput::new(&m50) },
            ChildInput { width: DimSpec::Fixed(40.0), ..ChildInput::new(&m50) },
        ],
    );
    approx(sol.frames[0].w, 0.0, "v16.hidden");
    approx(sol.frames[1].x, 0.0, "v16.visible");

    // 17. Order sorting (stable)
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(200.0), available_cross: Some(40.0), padding: Edges::default(), gap: 10.0, align: Align::Start, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(30.0), order: 2, ..ChildInput::new(&m50) },
            ChildInput { width: DimSpec::Fixed(30.0), order: 1, ..ChildInput::new(&m50) },
        ],
    );
    approx(sol.frames[1].x, 0.0, "v17.order1");
    approx(sol.frames[0].x, 40.0, "v17.order2");

    // 18. Vertical Stack axis with margins
    let sol = solve_layout(
        &ParentInput { axis: Axis::Vertical, available_main: Some(200.0), available_cross: Some(100.0), padding: Edges::uniform(10.0), gap: 4.0, align: Align::Stretch, justify: Justify::Start },
        &[
            ChildInput { height: DimSpec::Fixed(30.0), margin: Edges { top: 5.0, end: 10.0, bottom: 5.0, start: 10.0 }, ..ChildInput::new(&m50) },
            ChildInput { grow: Some(1.0), ..ChildInput::new(&m50) },
        ],
    );
    approx(sol.frames[0].x, 20.0, "v18.x");
    approx(sol.frames[0].y, 15.0, "v18.y");
    approx(sol.frames[0].w, 60.0, "v18.w");

    // 19. Cross re-measure for wrapping text inside Row
    let wrap_measure = |w: Option<f64>, _: Option<f64>| match w {
        Some(limit) if limit < 100.0 => (limit, 48.0),
        _ => (120.0, 24.0),
    };
    let sol = solve_layout(
        &ParentInput { axis: Axis::Horizontal, available_main: Some(160.0), available_cross: None, padding: Edges::default(), gap: 0.0, align: Align::Start, justify: Justify::Start },
        &[
            ChildInput { width: DimSpec::Fixed(80.0), ..ChildInput::new(&m50) },
            ChildInput { shrink: Some(1.0), ..ChildInput::new(&wrap_measure) },
        ],
    );
    // CSS: cả hai co theo shrink*basis (80:120) → thiếu 40 chia 16/24.
    approx(sol.frames[0].w, 64.0, "v19.fixed_w");
    approx(sol.frames[1].w, 96.0, "v19.w");
    approx(sol.frames[1].h, 48.0, "v19.wrapped_h");

    // 20. Infinite main axis (ScrollView) sizes container tightly to children
    let sol = solve_layout(
        &ParentInput { axis: Axis::Vertical, available_main: None, available_cross: Some(200.0), padding: Edges::uniform(16.0), gap: 8.0, align: Align::Stretch, justify: Justify::Start },
        &[
            ChildInput { height: DimSpec::Fixed(30.0), ..ChildInput::new(&m50) },
            ChildInput { height: DimSpec::Fixed(50.0), ..ChildInput::new(&m50) },
        ],
    );
    approx(sol.height, 16.0 + 30.0 + 8.0 + 50.0 + 16.0, "v20.scroll_h");
}

#[cfg(feature = "desktop")]
#[test]
fn desktop_builders_render_all_14_components() {
    use saola_ui::desktop::*;
    let tree = theme::render(
        &theme::Props { mode: "dark".into(), density: "compact".into(), ..Default::default() },
        "root",
        || {
            vec![
                surface::render(
                    &surface::Props { material: "glass".into(), elevation: 2, padding: "md".into(), ..Default::default() },
                    "card",
                    vec![text::render(&text::Props { variant: "titleMedium".into(), ..Default::default() }, "hdr", &[text::Span::Strong("Ừ, ợ, Ỷ, ặ".into())])],
                    vec![row::render(
                        &row::Props { gap: "sm".into(), ..Default::default() },
                        "row1",
                        vec![
                            icon::render(&icon::Props { name: "sparkles".into(), ..Default::default() }, "ico"),
                            text::render(
                                &text::Props::default(),
                                "body",
                                &[
                                    text::Span::Plain("Xem ".into()),
                                    text::Span::Em("chi tiết ".into()),
                                    text::Span::Link { label: "tại đây".into(), to: "web.home".into(), external: false },
                                ],
                            ),
                            spacer::render(&spacer::Props::default(), "sp"),
                            button::render_label(&button::Props { variant: "tonal".into(), size: "sm".into(), ..Default::default() }, "btn", "Lưu", None),
                        ],
                    )],
                    vec![
                        divider::render(&divider::Props::default(), "div1"),
                        stack::render(
                            &stack::Props { gap: "xs".into(), ..Default::default() },
                            "st1",
                            vec![
                                box_::render(&box_::Props { padding: "sm".into(), ..Default::default() }, "bx", vec![strong::render("s", "S"), em::render("e", "E")]),
                                image::render(&image::Props { src: "logo.png".into(), alt: "Logo".into(), ..Default::default() }, "img"),
                                link::render(&link::Props { to: "web.docs".into(), ..Default::default() }, "lnk", "Tài liệu", None),
                            ],
                        ),
                    ],
                ),
            ]
        },
    );
    assert_eq!(tree.children.len(), 1);
    assert!(tree.children[0].children.len() == 3);
}
