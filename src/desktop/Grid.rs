use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: xếp hàng ngang có xuống dòng thay cho chia cột theo minItemWidth
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("flex-wrap", "wrap"), ("gap", "16px")], children);
    props.layout.apply(&mut node.style);
    node
}
