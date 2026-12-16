#![cfg(feature = "desktop")]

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
