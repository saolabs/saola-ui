use super::{LayoutProps, Node, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub value: String,
    pub label: String,
    pub layout: LayoutProps,
}

/// ponytail: chỉ hiện giá trị; runtime desktop chưa có hộp chọn ngày
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let mut node = text_node(key, format!("{} {}", props.label, props.value));
    node.style.set("min-height", "48px");
    props.layout.apply(&mut node.style);
    node
}
