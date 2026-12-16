use super::{LayoutProps, Node, current_theme, set_role_color};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub placeholder: String,
    pub multiline: bool,
    pub disabled: bool,
    pub layout: LayoutProps,
}

/// `bind` = tên state giữ chữ đang gõ (như Composer). ponytail: chưa có label/error.
pub fn render(props: &Props, key: impl Into<String>, bind: &'static str) -> Node {
    let theme = current_theme();
    let mut node = Node::new(if props.multiline { "textarea" } else { "input" }, key);
    node.placeholder = props.placeholder.clone();
    node.bind = Some(bind);
    node.disabled = props.disabled;
    node.style.set("min-height", "48px");
    node.style.set("padding", "12px 16px");
    set_role_color(&mut node.style, &theme, "background-color", "surfaceContainerHighest");
    props.layout.apply(&mut node.style);
    node
}
