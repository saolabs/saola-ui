use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: khối tĩnh, chưa nhấp nháy
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut node = styled("div", key, &[("height", "16px"), ("border-radius", "4px")], vec![]);
    set_role_color(&mut node.style, &theme, "background-color", "surfaceContainerHighest");
    props.layout.apply(&mut node.style);
    node
}
