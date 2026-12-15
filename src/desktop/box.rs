use super::{
    LayoutProps, Node, Style, apply_padding, current_theme, elevation_shadow_css, intern,
    set_role_color,
};

#[derive(Clone, Debug)]
pub struct Props {
    pub padding: String,
    pub background: String,
    pub shape: String,
    pub border: bool,
    pub elevation: u8,
    pub material: String,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            padding: "0".to_string(),
            background: String::new(),
            shape: "none".to_string(),
            border: false,
            elevation: 0,
            material: "solid".to_string(),
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let theme = current_theme();
    let mut style = Style::default();
    apply_padding(&mut style, &props.padding);
    let radius = crate::tokens::shape_radius(&props.shape);
    if radius > 0.0 {
        style.set("border-radius", intern(format!("{radius}px")));
    }
    if !props.background.is_empty() {
        set_role_color(&mut style, &theme, "background-color", &props.background);
    } else if props.material == "glass" {
        set_role_color(&mut style, &theme, "background-color", "surfaceContainerLow");
    }
    if props.border {
        style.set("border-width", "1px");
        style.set("border-style", "solid");
        set_role_color(&mut style, &theme, "border-color", "outlineVariant");
    }
    let sh = elevation_shadow_css(props.elevation);
    if sh != "none" {
        style.set("box-shadow", sh);
    }
    props.layout.apply(&mut style);

    let mut node = Node::new("div", key);
    node.style = style;
    node.children = children;
    node
}
