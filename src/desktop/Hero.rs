use super::{LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub eyebrow: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let mut all = Vec::new();
    if !props.eyebrow.is_empty() {
        all.push(text_node(format!("{key}-e"), props.eyebrow.clone()));
    }
    let mut title = text_node(format!("{key}-t"), props.title.clone());
    title.style.set("font-size", "32px");
    title.style.set("font-weight", "700");
    all.push(title);
    if !props.subtitle.is_empty() {
        all.push(text_node(format!("{key}-s"), props.subtitle.clone()));
    }
    all.push(styled("div", format!("{key}-a"), &[("display", "flex"), ("gap", "12px")], children));
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("align-items", "center"), ("gap", "12px"), ("padding", "48px 24px")], all);
    props.layout.apply(&mut node.style);
    node
}
