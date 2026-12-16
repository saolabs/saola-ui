use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: chia đều bằng flex-grow của từng mục
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("gap", "4px"), ("padding", "4px"), ("border-radius", "9999px")], children);
    props.layout.apply(&mut node.style);
    node
}
