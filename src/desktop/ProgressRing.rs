use super::{LayoutProps, Node, current_theme, intern, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub value: f64,
    pub size: f64,
    pub thickness: f64,
    pub tone: String,
    pub label: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let sz = if props.size > 0.0 { props.size } else { 64.0 };
    let pct = (props.value.clamp(0.0, 1.0) * 100.0).round() as i32;
    let center = if !children.is_empty() {
        children
    } else if !props.label.is_empty() {
        vec![text_node(format!("{key}-lbl"), props.label.clone())]
    } else {
        vec![text_node(format!("{key}-pct"), format!("{pct}%"))]
    };
    let mut node = styled(
        "div",
        key,
        &[("display", "flex"), ("align-items", "center"), ("justify-content", "center"), ("border-radius", "9999px")],
        center,
    );
    node.style.set("width", intern(format!("{sz}px")));
    node.style.set("height", intern(format!("{sz}px")));
    let role = match props.tone.as_str() {
        "secondary" => "secondary",
        "success" => "success",
        "warning" => "warning",
        "error" => "error",
        _ => "primary",
    };
    set_role_color(&mut node.style, &theme, "color", role);
    props.layout.apply(&mut node.style);
    node
}
