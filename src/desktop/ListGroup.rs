use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub collapsible: bool,
    pub open: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_toggle: Option<Handler>, children: Vec<Node>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut parts = Vec::new();
    if !props.title.is_empty() {
        let mut t = text_node(format!("{key}-t"), props.title.clone());
        t.style.set("font-size", "13px");
        t.style.set("font-weight", "700");
        set_role_color(&mut t.style, &theme, "color", "onSurfaceVariant");
        let mut head = styled(if props.collapsible { "button" } else { "div" }, format!("{key}-h"), &[("padding", "0 4px")], vec![t]);
        if props.collapsible {
            head.on_click = on_toggle;
        }
        parts.push(head);
    }
    if !props.collapsible || props.open {
        let mut body = styled("div", format!("{key}-b"), &[("display", "flex"), ("flex-direction", "column"), ("border-radius", "16px")], children);
        set_role_color(&mut body.style, &theme, "background-color", "surfaceContainerLowest");
        parts.push(body);
    }
    let mut node = styled("section", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "6px")], parts);
    props.layout.apply(&mut node.style);
    node
}
