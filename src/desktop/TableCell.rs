use super::{LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub text: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let mut all = Vec::new();
    if !props.text.is_empty() {
        all.push(text_node(format!("{key}-t"), props.text.clone()));
    }
    all.extend(children);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-grow", "1"), ("gap", "8px"), ("padding", "8px 16px")], all);
    props.layout.apply(&mut node.style);
    node
}
