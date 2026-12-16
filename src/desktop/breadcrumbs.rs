use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: chưa có dấu ›
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("flex-wrap", "wrap"), ("gap", "8px")], children);
    props.layout.apply(&mut node.style);
    node
}
