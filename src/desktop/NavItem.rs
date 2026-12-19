use super::{Handler, LayoutProps, Node, current_theme, icon, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub icon: String,
    pub label: String,
    pub active: bool,
    pub badge: String,
    pub to: String,
    pub compact: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut pill = styled("span", format!("{key}-p"), &[("display", "flex"), ("align-items", "center"), ("justify-content", "center"), ("width", if props.compact { "40px" } else { "56px" }), ("height", "32px"), ("border-radius", "9999px")], vec![icon::render(&icon::Props { name: props.icon.clone(), ..Default::default() }, format!("{key}-i"))]);
    if props.active {
        set_role_color(&mut pill.style, &theme, "background-color", "secondaryContainer");
    }
    let mut label = text_node(format!("{key}-l"), props.label.clone());
    label.style.set("font-size", "12px");
    let mut node = styled("button", key, &[("display", "flex"), ("flex-direction", "column"), ("align-items", "center"), ("gap", "4px")], if props.compact { vec![pill] } else { vec![pill, label] });
    set_role_color(&mut node.style, &theme, "color", if props.active { "onSurface" } else { "onSurfaceVariant" });
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
