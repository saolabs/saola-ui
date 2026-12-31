use super::{LayoutProps, Node, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub tone: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let theme = current_theme();
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "12px"), ("padding", "16px"), ("border-radius", "12px")], children);
    let bg = match props.tone.as_str() {
        "primary" => Some("primaryContainer"),
        "secondary" => Some("secondaryContainer"),
        "success" => Some("successContainer"),
        "warning" => Some("warningContainer"),
        "error" => Some("errorContainer"),
        _ => None,
    };
    if let Some(role) = bg {
        set_role_color(&mut node.style, &theme, "background-color", role);
    }
    props.layout.apply(&mut node.style);
    node
}
