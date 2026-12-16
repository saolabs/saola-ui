use super::{LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub value: String,
    pub count: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let count = if props.count.is_empty() { String::new() } else { format!(" ({})", props.count) };
    let mut node = text_node(key, format!("★ {}{count}", props.value));
    node.style.set("font-size", "12px");
    set_role_color(&mut node.style, &theme, "color", "onSurfaceVariant");
    props.layout.apply(&mut node.style);
    node
}
