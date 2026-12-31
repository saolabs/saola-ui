use super::{LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub back_button: bool,
    pub subtitle: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, leading: Vec<Node>, trailing: Vec<Node>) -> Node {
    let key = key.into();
    let mut title = text_node(format!("{key}-t"), props.title.clone());
    title.style.set("font-size", "22px");
    let head = if props.subtitle.is_empty() {
        title.style.set("flex-grow", "1");
        title
    } else {
        let mut sub = text_node(format!("{key}-sub"), props.subtitle.clone());
        sub.style.set("font-size", "13px");
        styled("div", format!("{key}-h"), &[("display", "flex"), ("flex-direction", "column"), ("flex-grow", "1")], vec![title, sub])
    };
    let mut children = leading;
    children.push(head);
    children.extend(trailing);
    let mut node = styled("header", key, &[("display", "flex"), ("flex-direction", "row"), ("align-items", "center"), ("gap", "4px"), ("height", "64px"), ("padding", "0 4px")], children);
    props.layout.apply(&mut node.style);
    node
}
