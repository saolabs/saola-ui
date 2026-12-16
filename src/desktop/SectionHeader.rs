use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut title = text_node(format!("{key}-t"), props.title.clone());
    title.style.set("font-size", "22px");
    title.style.set("font-weight", "700");
    let mut children = vec![title];
    if !props.subtitle.is_empty() {
        let mut s = text_node(format!("{key}-s"), props.subtitle.clone());
        set_role_color(&mut s.style, &theme, "color", "onSurfaceVariant");
        children.push(s);
    }
    let mut node = styled("button", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "2px")], children);
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
