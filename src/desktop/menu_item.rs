use super::{Handler, LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub destructive: bool,
    pub disabled: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let theme = current_theme();
    let mut node = text_node(key, props.label.clone());
    node.tag = "button";
    node.disabled = props.disabled;
    node.style.set("min-height", "48px");
    node.style.set("padding", "0 16px");
    if props.destructive {
        set_role_color(&mut node.style, &theme, "color", "error");
    }
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
