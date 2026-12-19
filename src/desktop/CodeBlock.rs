use super::{LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub code: String,
    pub language: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let lines = vec![text_node(format!("{key}-l"), props.language.clone()), text_node(format!("{key}-c"), props.code.clone())];
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "8px"), ("padding", "12px 16px"), ("border-radius", "12px")], lines);
    set_role_color(&mut node.style, &theme, "background-color", "surfaceContainerLow");
    props.layout.apply(&mut node.style);
    node
}
