use super::{LayoutProps, Node, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub selected: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let mut node = text_node(key, format!("{} {}", if props.selected { "✓" } else { " " }, props.label));
    node.style.set("min-height", "40px");
    props.layout.apply(&mut node.style);
    node
}
