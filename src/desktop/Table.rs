use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("border-width", "1px"), ("border-style", "solid"), ("border-radius", "12px")], children);
    set_role_color(&mut node.style, &theme, "border-color", "outlineVariant");
    props.layout.apply(&mut node.style);
    node
}
