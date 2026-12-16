use super::{
    LayoutProps, Node, Style, current_theme, intern, set_role_color, xml_escape,
};

#[derive(Clone, Debug)]
pub enum Span {
    Plain(String),
    Strong(String),
    Em(String),
    Link {
        label: String,
        to: String,
        external: bool,
    },
}

#[derive(Clone, Debug)]
pub struct Props {
    pub variant: String,
    pub color: String,
    pub weight: String,
    pub align: String,
    pub max_lines: u32,
    pub ellipsis: bool,
    pub selectable: bool,
    pub tabular_nums: bool,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            variant: "bodyMedium".to_string(),
            color: "onSurface".to_string(),
            weight: String::new(),
            align: "start".to_string(),
            max_lines: 0,
            ellipsis: false,
            selectable: false,
            tabular_nums: false,
            layout: LayoutProps::default(),
        }
    }
}

fn base_style(props: &Props) -> Style {
    let theme = current_theme();
    let spec = crate::tokens::type_role(&props.variant);
    let size = spec.size * theme.font_scale;
    let line = spec.line_height * theme.font_scale;
    let weight = match props.weight.as_str() {
        "regular" => "400",
        "medium" => "500",
        "semibold" => "600",
        "bold" => "700",
        "400" => "400",
        "500" => "500",
        "600" => "600",
        "700" => "700",
        _ => match spec.weight {
            ..=449 => "400",
            450..=549 => "500",
            550..=649 => "600",
            _ => "700",
        },
    };
    let mut style = Style::default();
    style.set("font-family", "Be Vietnam Pro");
    style.set("font-size", intern(format!("{size}px")));
    style.set("line-height", intern(format!("{line}px")));
    style.set("font-weight", weight);
    style.set("letter-spacing", intern(format!("{}px", spec.tracking)));
    style.set("text-align", intern(props.align.clone()));
    if props.tabular_nums {
        style.set("font-variant-numeric", "tabular-nums");
    }
    if props.max_lines > 0 {
        style.set("-sui-max-lines", intern(props.max_lines.to_string()));
    }
    if props.ellipsis {
        style.set("-sui-ellipsis", "true");
    }
    if props.selectable {
        style.set("-sui-selectable", "true");
    }
    set_role_color(&mut style, &theme, "color", &props.color);
    props.layout.apply(&mut style);
    style
}

pub fn render_plain(props: &Props, key: impl Into<String>, text: impl Into<String>) -> Node {
    let mut node = Node::new("p", key);
    node.text = Some(text.into());
    node.style = base_style(props);
    node
}

pub fn render(props: &Props, key: impl Into<String>, spans: &[Span]) -> Node {
    let theme = current_theme();
    let link_color = match theme.mode.as_str() {
        "dark" => crate::tokens::color("dark", "primary"),
        "contrast" => crate::tokens::color("contrast", "primary"),
        _ => crate::tokens::color("light", "primary"),
    };
    let mut markup = String::new();
    let mut has_rich = false;
    for span in spans {
        match span {
            Span::Plain(t) => markup.push_str(&xml_escape(t)),
            Span::Strong(t) => {
                has_rich = true;
                markup.push_str("<b>");
                markup.push_str(&xml_escape(t));
                markup.push_str("</b>");
            }
            Span::Em(t) => {
                has_rich = true;
                markup.push_str("<i>");
                markup.push_str(&xml_escape(t));
                markup.push_str("</i>");
            }
            Span::Link { label, to, external } => {
                has_rich = true;
                let href = if *external {
                    xml_escape(to)
                } else {
                    format!("saola://{}", xml_escape(to))
                };
                markup.push_str(&format!(
                    "<a href=\"{href}\"><span foreground=\"{link_color}\" underline=\"single\">{}</span></a>",
                    xml_escape(label)
                ));
            }
        }
    }
    let mut style = base_style(props);
    let mut node = Node::new("p", key);
    if has_rich {
        style.set("-sui-markup", "true");
        node.text = Some(markup);
    } else {
        let plain: String = spans
            .iter()
            .filter_map(|s| match s {
                Span::Plain(t) => Some(t.as_str()),
                _ => None,
            })
            .collect();
        node.text = Some(plain);
    }
    node.style = style;
    node
}
