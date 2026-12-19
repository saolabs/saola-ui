use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub selected: bool,
    pub count: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let theme = current_theme();
    let count = if props.count.is_empty() { String::new() } else { format!(" ({})", props.count) };
    let mut node = text_node(key, format!("{}{count}", props.label));
    node.style.set("padding", "14px 16px");
    node.style.set("font-size", "14px");
    set_role_color(&mut node.style, &theme, "color", if props.selected { "primary" } else { "onSurfaceVariant" });
    node.on_click = on_click;
    props.layout.apply(&mut node.style);
    node
}
