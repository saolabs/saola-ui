use super::{LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut node = text_node(key, props.label.clone());
    node.style.set("font-size", "11px");
    node.style.set("font-weight", "700");
    node.style.set("padding", "0 7px");
    node.style.set("border-radius", "9999px");
    set_role_color(&mut node.style, &theme, "background-color", "primary");
    set_role_color(&mut node.style, &theme, "color", "onPrimary");
    props.layout.apply(&mut node.style);
    node
}
