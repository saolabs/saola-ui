use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, items: Vec<Node>) -> Node {
    let mut node = styled("nav", key, &[("display", "flex"), ("flex-direction", "row"), ("align-items", "center"), ("justify-content", "space-evenly"), ("height", "64px")], items);
    set_role_color(&mut node.style, &current_theme(), "background-color", "surfaceContainerLow");
    props.layout.apply(&mut node.style);
    node
}
