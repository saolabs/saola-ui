use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: các lựa chọn hiện thành cột (mục đang chọn có ✓); chưa chọn được trên desktop
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column")], children);
    props.layout.apply(&mut node.style);
    node
}
