use super::{LayoutProps, Node, Style, current_theme, intern, set_role_color};

#[derive(Clone, Debug)]
pub struct Props {
    pub name: String,
    pub size: f64,
    pub color: String,
    pub filled: bool,
    pub weight: f64,
    pub label: String,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            name: String::new(),
            size: 24.0,
            color: "inherit".to_string(),
            filled: false,
            weight: 2.0,
            label: String::new(),
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut style = Style::default();
    let paths = crate::icons::paths(&props.name).join("||");
    style.set("-sui-svg", intern(paths));
    style.set("-sui-stroke-width", intern(format!("{}", props.weight)));
    style.set("-sui-filled", if props.filled { "true" } else { "false" });
    style.set("width", intern(format!("{}px", props.size)));
    style.set("height", intern(format!("{}px", props.size)));
    if props.color != "inherit" {
        set_role_color(&mut style, &theme, "color", &props.color);
    }
    props.layout.apply(&mut style);

    let mut node = Node::new("svg", key);
    node.style = style;
    node
}
