use super::{LayoutProps, Node, current_theme, intern, set_role_color, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub name: String,
    pub size: f64,
    pub shape: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let size = if props.size > 0.0 { props.size } else { 40.0 };
    let mut node = Node::new("span", key.clone());
    for (k, v) in [("display", "flex"), ("align-items", "center"), ("justify-content", "center"), ("border-radius", if props.shape == "rounded" { "12px" } else { "9999px" })] {
        node.style.set(k, v);
    }
    node.style.set("width", intern(format!("{size}px")));
    node.style.set("height", intern(format!("{size}px")));
    node.style.set("font-size", intern(format!("{}px", size * 0.4)));
    set_role_color(&mut node.style, &theme, "background-color", "primaryContainer");
    set_role_color(&mut node.style, &theme, "color", "onPrimaryContainer");
    props.layout.apply(&mut node.style);
    let initial: String = props.name.trim().chars().take(1).flat_map(char::to_uppercase).collect();
    node.children = vec![text_node(format!("{key}-i"), initial)];
    node
}
