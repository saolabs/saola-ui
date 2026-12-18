use super::{Handler, LayoutProps, Node, current_theme, icon, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub icon: String,
    pub destructive: bool,
    pub disabled: bool,
    pub href: String,
    pub selected: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut children = Vec::new();
    if !props.icon.is_empty() {
        children.push(icon::render(
            &icon::Props { name: props.icon.clone(), size: 20.0, ..Default::default() },
            format!("{key}-ico"),
        ));
    }
    let mut lbl = text_node(format!("{key}-lbl"), props.label.clone());
    if props.selected {
        lbl.style.set("font-weight", "600");
    }
    children.push(lbl);
    if props.selected {
        children.push(icon::render(
            &icon::Props { name: "check".to_string(), size: 20.0, ..Default::default() },
            format!("{key}-chk"),
        ));
    }
    let mut node = styled(
        "button",
        key,
        &[("display", "flex"), ("flex-direction", "row"), ("align-items", "center"), ("gap", "8px"), ("min-height", "48px"), ("padding", "0 16px")],
        children,
    );
    node.disabled = props.disabled;
    if props.destructive {
        set_role_color(&mut node.style, &theme, "color", "error");
    }
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
