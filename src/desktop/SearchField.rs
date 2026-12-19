use super::{LayoutProps, Node, current_theme, set_field_border, set_role_color};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub placeholder: String,
    pub disabled: bool,
    pub layout: LayoutProps,
}

/// `bind` = tên state giữ chữ đang gõ (như Composer).
pub fn render(props: &Props, key: impl Into<String>, bind: &'static str) -> Node {
    let theme = current_theme();
    let mut node = Node::new("input", key);
    node.placeholder = props.placeholder.clone();
    node.bind = Some(bind);
    node.disabled = props.disabled;
    node.style.set("height", "44px");
    node.style.set("padding", "0 12px");
    set_role_color(&mut node.style, &theme, "background-color", "surfaceContainerLowest");
    set_field_border(&mut node.style, &theme);
    node.style.set("border-top-left-radius", "12px");
    node.style.set("border-top-right-radius", "12px");
    node.style.set("border-bottom-right-radius", "12px");
    node.style.set("border-bottom-left-radius", "12px");
    props.layout.apply(&mut node.style);
    node
}
