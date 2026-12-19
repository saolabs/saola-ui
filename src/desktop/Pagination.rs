use super::{LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub page: f64,
    pub pages: f64,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut node = text_node(key, format!("{} / {}", props.page, props.pages));
    set_role_color(&mut node.style, &theme, "color", "onSurfaceVariant");
    props.layout.apply(&mut node.style);
    node
}
