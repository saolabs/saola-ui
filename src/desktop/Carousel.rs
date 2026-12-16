use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: chưa có snap/gap theo prop; runtime desktop cuộn ngang thường
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("gap", "16px"), ("overflow-x", "auto")], children);
    props.layout.apply(&mut node.style);
    node
}
