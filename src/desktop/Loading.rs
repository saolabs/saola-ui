use super::{LayoutProps, Node, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub open: bool,
    pub message: String,
    pub layout: LayoutProps,
}

/// ponytail: chữ thay vòng xoay, hiện tại chỗ
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let mut node = text_node(key, if props.message.is_empty() { "Đang tải…".to_string() } else { props.message.clone() });
    node.style.set("display", if props.open { "flex" } else { "none" });
    props.layout.apply(&mut node.style);
    node
}
