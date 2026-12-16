use super::{Handler, LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub checked: bool,
    pub layout: LayoutProps,
}

/// ponytail: ký tự thay cho công tắc vẽ
pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let theme = current_theme();
    let text = format!("{} {}", if props.checked { "●━" } else { "━○" }, props.label);
    let mut node = text_node(key, text);
    node.tag = "button";
    node.style.set("min-height", "48px");
    if props.checked {
        set_role_color(&mut node.style, &theme, "color", "primary");
    }
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
