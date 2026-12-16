use super::{LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub open: bool,
    pub title: String,
    pub layout: LayoutProps,
}

/// ponytail: hiện tại chỗ (không phủ); runtime desktop chưa có cửa sổ phủ
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let mut all = Vec::new();
    if !props.title.is_empty() {
        all.push(text_node(format!("{key}-t"), props.title.clone()));
    }
    all.extend(children);
    let mut node = styled("div", key, &[("display", if props.open { "flex" } else { "none" }), ("flex-direction", "column"), ("gap", "8px"), ("padding", "24px")], all);
    props.layout.apply(&mut node.style);
    node
}
