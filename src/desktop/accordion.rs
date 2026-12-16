use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: luôn mở; runtime desktop chưa có state nội bộ cho component
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "8px")], children);
    props.layout.apply(&mut node.style);
    node
}
