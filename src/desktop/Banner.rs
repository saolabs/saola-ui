use super::{LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub message: String,
    pub tone: String,
    pub icon: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let theme = current_theme();
    let key = key.into();
    let tone = match props.tone.as_str() { "success" => "success", "warning" => "warning", "error" => "error", _ => "info" };
    let mut all = Vec::new();
    for (suffix, text) in [("t", &props.title), ("m", &props.message)] {
        if !text.is_empty() {
            all.push(text_node(format!("{key}-{suffix}"), text.clone()));
        }
    }
    all.extend(children);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "4px"), ("padding", "12px 16px"), ("border-radius", "12px")], all);
    set_role_color(&mut node.style, &theme, "background-color", &format!("{tone}Container"));
    props.layout.apply(&mut node.style);
    node
}
