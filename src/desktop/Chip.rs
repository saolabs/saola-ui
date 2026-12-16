use super::{Handler, LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub selected: bool,
    pub layout: LayoutProps,
}

/// ponytail: chưa có icon
pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let theme = current_theme();
    let text = props.label.clone();
    let mut node = text_node(key, text);
    node.tag = "button";
    node.style.set("min-height", "32px");
    if props.selected {
        set_role_color(&mut node.style, &theme, "color", "primary");
    }
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
