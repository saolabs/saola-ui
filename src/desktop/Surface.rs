use super::{
    LayoutProps, Node, Style, apply_padding, current_theme, elevation_shadow_css, intern,
    set_role_color,
};

#[derive(Clone, Debug)]
pub struct Props {
    pub material: String,
    pub elevation: u8,
    pub shape: String,
    pub border: bool,
    pub tone: String,
    pub padding: String,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            material: "solid".to_string(),
            elevation: 0,
            shape: "md".to_string(),
            border: false,
            tone: "surface".to_string(),
            padding: "0".to_string(),
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(
    props: &Props,
    key: impl Into<String>,
    header: Vec<Node>,
    body: Vec<Node>,
    footer: Vec<Node>,
) -> Node {
    let theme = current_theme();
    let key = key.into();
    let mut style = Style::default();
    style.set("display", "flex");
    style.set("flex-direction", "column");
    let tone_role = if props.material == "tonal" && props.tone == "surface" {
        "surfaceContainerLow"
    } else {
        props.tone.as_str()
    };
    set_role_color(&mut style, &theme, "background-color", tone_role);
    set_role_color(&mut style, &theme, "color", "onSurface");
    let radius = crate::tokens::shape_radius(&props.shape);
    style.set("border-radius", intern(format!("{radius}px")));
    let eff_elev = if props.material == "glass" && props.elevation == 0 { 1 } else { props.elevation };
    let shadow = elevation_shadow_css(eff_elev);
    if shadow != "none" {
        style.set("box-shadow", shadow);
    }
    if props.border || props.material == "glass" {
        style.set("border-width", "1px");
        style.set("border-style", "solid");
        set_role_color(&mut style, &theme, "border-color", "outlineVariant");
    }
    props.layout.apply(&mut style);

    let mut children = Vec::new();
    if !header.is_empty() {
        let mut h = Node::new("div", format!("{key}-header"));
        apply_padding(&mut h.style, "sm md");
        set_role_color(&mut h.style, &theme, "border-bottom-color", "outlineVariant");
        h.style.set("border-bottom-width", "1px");
        h.style.set("border-bottom-style", "solid");
        h.children = header;
        children.push(h);
    }

    let mut b = Node::new("div", format!("{key}-body"));
    apply_padding(&mut b.style, &props.padding);
    b.children = body;
    children.push(b);

    if !footer.is_empty() {
        let mut f = Node::new("div", format!("{key}-footer"));
        apply_padding(&mut f.style, "sm md");
        set_role_color(&mut f.style, &theme, "border-top-color", "outlineVariant");
        f.style.set("border-top-width", "1px");
        f.style.set("border-top-style", "solid");
        f.children = footer;
        children.push(f);
    }

    let mut node = Node::new("div", key);
    node.style = style;
    node.children = children;
    node
}
