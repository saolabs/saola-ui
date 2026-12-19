use super::{Handler, LayoutProps, Node, current_theme, icon, set_field_border, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub icon: String,
    pub label: String,
    pub tone: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut tile = styled("span", format!("{key}-t"), &[("display", "flex"), ("align-items", "center"), ("justify-content", "center"), ("width", "44px"), ("height", "44px"), ("border-radius", "9999px")], vec![icon::render(&icon::Props { name: props.icon.clone(), ..Default::default() }, format!("{key}-i"))]);
    set_field_border(&mut tile.style, &theme);
    if props.tone == "accent" {
        set_role_color(&mut tile.style, &theme, "background-color", "primaryContainer");
        set_role_color(&mut tile.style, &theme, "color", "primary");
    }
    let mut label = text_node(format!("{key}-l"), props.label.clone());
    label.style.set("font-size", "12px");
    let mut node = styled("button", key, &[("display", "flex"), ("flex-direction", "column"), ("align-items", "center"), ("gap", "8px"), ("width", "80px")], vec![tile, label]);
    set_role_color(&mut node.style, &theme, "color", "onSurfaceVariant");
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
