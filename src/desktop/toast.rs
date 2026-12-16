use super::{LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub open: bool,
    pub message: String,
    pub layout: LayoutProps,
}

/// ponytail: hiện tại chỗ, không tự đóng (runtime desktop chưa có hẹn giờ)
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut node = text_node(key, props.message.clone());
    node.style.set("display", if props.open { "flex" } else { "none" });
    node.style.set("padding", "14px 16px");
    set_role_color(&mut node.style, &theme, "background-color", "inverseSurface");
    set_role_color(&mut node.style, &theme, "color", "inverseOnSurface");
    props.layout.apply(&mut node.style);
    node
}
