use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: chưa vẽ tiêu đề/phụ đề, chỉ khung
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "12px"), ("padding", "16px"), ("border-radius", "12px")], children);
    props.layout.apply(&mut node.style);
    node
}
