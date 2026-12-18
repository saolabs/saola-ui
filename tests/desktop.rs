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

#[test]
fn desktop_sync_props_neutral_scaffold_and_menus() {
    use saola_ui::desktop::*;
    assert_eq!(saola_ui::tokens::color_with_surface("light", "neutral", "surface"), "#f9f9f9");
    assert_ne!(saola_ui::tokens::color("light", "surface"), "#f9f9f9");
    let tree = theme::render(
        &theme::Props { mode: "light".into(), surface: "neutral".into(), ..Default::default() },
        "root",
        || {
            vec![scaffold::render_with_header(
                &scaffold::Props {
                    drawer_only: true,
                    skip_label: Some("Skip".into()),
                    ..Default::default()
                },
                "sc",
                vec![],
                vec![text::render(&text::Props::default(), "drawer", &[text::Span::Plain("Drawer".into())])],
                vec![
                    top_app_bar::render(
                        &top_app_bar::Props { title: "Docs".into(), back_button: true, ..Default::default() },
                        "bar",
                        vec![],
                        vec![menu::render(
                            &menu::Props { label: "English".into(), caret: true, ..Default::default() },
                            "lang",
                            vec![
                                menu_item::render(
                                    &menu_item::Props { label: "English".into(), href: "/".into(), selected: true, ..Default::default() },
                                    "en",
                                    None,
                                ),
                                menu_item::render(
                                    &menu_item::Props { label: "Tiếng Việt".into(), href: "/vi".into(), selected: false, ..Default::default() },
                                    "vi",
                                    None,
                                ),
                            ],
                        )],
                    ),
                ],
                vec![nav_item::render(
                    &nav_item::Props { icon: "home".into(), label: "Home".into(), active: true, badge: "1".into(), to: "web.home".into(), ..Default::default() },
                    "nav",
                    None,
                )],
            )]
        },
    );
    let sc = &tree.children[0];
    // drawer_only=true hides sidebar on desktop, leaving only the main column
    assert_eq!(sc.children.len(), 1);
    // header + content inside main column
    assert_eq!(sc.children[0].children.len(), 2);
}
