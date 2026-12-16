use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: desktop không vuốt; nút hành động luôn hiện cuối hàng
pub fn render(props: &Props, key: impl Into<String>, actions: Vec<Node>, content: Vec<Node>) -> Node {
    let key = key.into();
    let body = styled("div", format!("{key}-body"), &[("flex", "1"), ("min-width", "0")], content);
    let mut children = vec![body];
    children.extend(actions);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("align-items", "stretch")], children);
    props.layout.apply(&mut node.style);
    node
}
