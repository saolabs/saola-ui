use super::{Handler, LayoutProps, Node, current_theme, set_field_border, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub headline: String,
    pub supporting: String,
    pub selected: bool,
    pub disabled: bool,
    pub variant: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, trailing: Vec<Node>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut text = vec![text_node(format!("{key}-h"), props.headline.clone())];
    if !props.supporting.is_empty() {
        let mut s = text_node(format!("{key}-s"), props.supporting.clone());
        set_role_color(&mut s.style, &theme, "color", "onSurfaceVariant");
        s.style.set("font-size", "12px");
        text.push(s);
    }
    let mut children = vec![styled("div", format!("{key}-t"), &[("display", "flex"), ("flex-direction", "column"), ("flex-grow", "1")], text)];
    children.extend(trailing);
    let mut node = styled("button", key, &[("display", "flex"), ("align-items", "center"), ("gap", "12px"), ("min-height", "48px"), ("padding", "8px 16px"), ("border-radius", "9999px")], children);
    if props.selected {
        set_role_color(&mut node.style, &theme, "background-color", "secondaryContainer");
    }
    if props.variant == "outlined" {
        node.style.set("border-radius", "16px");
        set_field_border(&mut node.style, &theme);
    }
    props.layout.apply(&mut node.style);
    node.disabled = props.disabled;
    node.on_click = if props.disabled { None } else { on_click };
    node
}
