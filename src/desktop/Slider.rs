use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// ponytail: thanh tĩnh; runtime desktop chưa có input range
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut node = styled("div", key, &[("height", "4px"), ("border-radius", "2px")], vec![]);
    set_role_color(&mut node.style, &theme, "background-color", "primary");
    props.layout.apply(&mut node.style);
    node
}
