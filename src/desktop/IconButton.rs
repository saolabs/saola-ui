use super::{Handler, LayoutProps, Node, current_theme, icon, set_role_color};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub icon: String,
    pub label: String,
    pub variant: String,
    pub selected: bool,
    pub disabled: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut node = Node::new("button", key.clone());
    node.style.set("width", "40px");
    node.style.set("height", "40px");
    node.style.set("border-radius", "9999px");
    let (bg, fg) = match props.variant.as_str() {
        "filled" => (Some("primary"), "onPrimary"),
        "tonal" => (Some("secondaryContainer"), "onSecondaryContainer"),
        "glass" => (Some("surfaceContainerLow"), if props.selected { "primary" } else { "onSurface" }),
        _ => (None, if props.selected { "primary" } else { "onSurfaceVariant" }),
    };
    if let Some(bg) = bg {
        set_role_color(&mut node.style, &theme, "background-color", bg);
    }
    set_role_color(&mut node.style, &theme, "color", fg);
    props.layout.apply(&mut node.style);
    node.placeholder = props.label.clone();
    node.disabled = props.disabled;
    node.on_click = if props.disabled { None } else { on_click };
    node.children = vec![icon::render(&icon::Props { name: props.icon.clone(), ..Default::default() }, format!("{key}-icon"))];
    node
}
