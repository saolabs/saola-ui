use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub variant: String,
    pub eyebrow: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut art = styled("div", format!("{key}-a"), &[("min-height", "120px"), ("border-radius", "8px")], vec![]);
    set_role_color(&mut art.style, &theme, "background-color", "surfaceContainerHigh");
    let mut children = vec![art, text_node(format!("{key}-t"), props.title.clone())];
    if !props.subtitle.is_empty() {
        let mut sub = text_node(format!("{key}-s"), props.subtitle.clone());
        set_role_color(&mut sub.style, &theme, "color", "onSurfaceVariant");
        children.push(sub);
    }
    let mut node = styled("button", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "4px")], children);
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
