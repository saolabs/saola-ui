use super::{Handler, LayoutProps, Node, current_theme, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub tone: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let theme = current_theme();
    let mut node = text_node(key, props.label.clone());
    node.tag = "button";
    node.style.set("min-width", "72px");
    node.style.set("padding", "0 12px");
    let (bg, fg) = match props.tone.as_str() {
        "danger" => ("error", "onError"),
        "neutral" => ("secondary", "onSecondary"),
        _ => ("primary", "onPrimary"),
    };
    set_role_color(&mut node.style, &theme, "background-color", bg);
    set_role_color(&mut node.style, &theme, "color", fg);
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
