use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub header: bool,
    pub selected: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut node = styled("div", key, &[("display", "flex"), ("align-items", "center"), ("min-height", "48px")], children);
    if props.selected {
        set_role_color(&mut node.style, &theme, "background-color", "secondaryContainer");
    }
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
