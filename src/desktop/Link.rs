use std::sync::Arc;

use super::{Handler, LayoutProps, Node, Style, current_theme, intern, set_role_color};

#[derive(Clone, Debug)]
pub struct Props {
    pub to: String,
    pub external: bool,
    pub underline: String,
    pub disabled: bool,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            to: String::new(),
            external: false,
            underline: "hover".to_string(),
            disabled: false,
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(
    props: &Props,
    key: impl Into<String>,
    label: impl Into<String>,
    on_click: Option<Handler>,
) -> Node {
    let theme = current_theme();
    let mut style = Style::default();
    style.set("font-family", "Be Vietnam Pro");
    style.set("font-weight", "500");
    style.set("font-size", intern(format!("{}px", 14.0 * theme.font_scale)));
    set_role_color(&mut style, &theme, "color", "primary");
    if props.underline == "always" {
        style.set("text-decoration-line", "underline");
    }
    if props.disabled {
        style.set("opacity", "0.45");
    }
    props.layout.apply(&mut style);

    let to = props.to.clone();
    let external = props.external;
    let extra = on_click;

    let mut node = Node::new("a", key);
    node.text = Some(label.into());
    node.disabled = props.disabled;
    if !props.disabled {
        node.on_click = Some(Arc::new(move |ctx| {
            if let Some(ref h) = extra {
                h(ctx);
            }
            if external {
                let _ = ctx.native("openUrl", vec![saola_native::Value::String(to.clone())]);
            } else if !to.is_empty() {
                ctx.navigate(&saola_native::Value::String(to.clone()));
            }
        }));
    }
    node.style = style;
    node
}
