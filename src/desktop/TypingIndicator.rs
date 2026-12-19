use super::{LayoutProps, Node, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let key = key.into();
    let mut node = text_node(key, "…".to_string());
    props.layout.apply(&mut node.style);
    node
}
