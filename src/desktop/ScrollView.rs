use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: chưa bám đáy (`anchor="bottom"`); runtime desktop cần cuộn theo chương trình trước
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("flex-grow", "1"), ("overflow-y", "auto")], children);
    props.layout.apply(&mut node.style);
    node
}
