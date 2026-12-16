use saola_ui::layout_algo::{
    Align, Axis, ChildInput, DimSpec, Edges, Justify, ParentInput, solve_layout,
};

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
