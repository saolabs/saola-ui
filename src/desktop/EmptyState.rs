use super::{LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub message: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let theme = current_theme();
    let key = key.into();
    let mut all = vec![text_node(format!("{key}-t"), props.title.clone())];
    if !props.message.is_empty() {
        let mut m = text_node(format!("{key}-m"), props.message.clone());
        set_role_color(&mut m.style, &theme, "color", "onSurfaceVariant");
        all.push(m);
    }
    all.extend(children);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("align-items", "center"), ("gap", "8px"), ("padding", "32px 16px")], all);
    props.layout.apply(&mut node.style);
    node
}
