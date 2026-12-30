use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub compact: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, header: Vec<Node>, items: Vec<Node>, footer: Vec<Node>) -> Node {
    let key = key.into();
    let col = &[("display", "flex"), ("flex-direction", "column"), ("align-items", "center"), ("gap", "12px")];
    let mut items = styled("div", format!("{key}-items"), col, items);
    items.style.set("flex-grow", "1");
    let children = vec![styled("div", format!("{key}-h"), col, header), items, styled("div", format!("{key}-f"), col, footer)];
    let mut node = styled("nav", key, &[("display", "flex"), ("flex-direction", "column"), ("align-items", "center"), ("width", if props.compact { "56px" } else { "80px" }), ("padding", "12px 0"), ("gap", "12px")], children);
    set_role_color(&mut node.style, &current_theme(), "background-color", "surfaceContainerLow");
    props.layout.apply(&mut node.style);
    node
}
