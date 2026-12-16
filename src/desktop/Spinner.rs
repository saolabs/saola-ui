use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: chấm tĩnh, chưa quay
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut node = styled("div", key, &[("width", "24px"), ("height", "24px"), ("border-radius", "9999px")], vec![]);
    set_role_color(&mut node.style, &theme, "background-color", "primary");
    props.layout.apply(&mut node.style);
    node
}
