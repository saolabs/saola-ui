use super::{LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub note: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let mut all = children;
    if !props.note.is_empty() {
        all.push(text_node(format!("{key}-n"), props.note.clone()));
    }
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "16px"), ("padding", "32px 24px")], all);
    props.layout.apply(&mut node.style);
    node
}
