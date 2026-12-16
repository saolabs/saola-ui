use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: các mục luôn hiện thành hàng nút; runtime desktop chưa có popup
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("gap", "4px")], children);
    props.layout.apply(&mut node.style);
    node
}
