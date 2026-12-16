use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: desktop chưa kéo được; danh sách giữ nguyên thứ tự
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column")], children);
    props.layout.apply(&mut node.style);
    node
}
