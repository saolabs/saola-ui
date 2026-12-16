use super::{
    Handler, LayoutProps, Node, Style, current_theme, elevation_shadow_css, icon, intern,
    set_role_color,
};

#[derive(Clone, Debug)]
pub struct Props {
    pub variant: String,
    pub size: String,
    pub disabled: bool,
    pub loading: bool,
    pub icon: String,
    pub trailing_icon: String,
    pub full_width: bool,
    pub r#type: String,
    pub press: String,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            variant: "filled".to_string(),
            size: "md".to_string(),
            disabled: false,
            loading: false,
            icon: String::new(),
            trailing_icon: String::new(),
            full_width: false,
            r#type: "button".to_string(),
            press: "inherit".to_string(),
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(
    props: &Props,
    key: impl Into<String>,
    label: impl Into<String>,
    on_click: Option<Handler>,
) -> Node {
    render_label(props, key, label, on_click)
}

pub fn render_label(
    props: &Props,
    key: impl Into<String>,
    label: impl Into<String>,
    on_click: Option<Handler>,
) -> Node {
    let key = key.into();
    let label = label.into();
    let mut text_node = Node::new("span", format!("{key}-label"));
    text_node.text = Some(if props.loading { "...".to_string() } else { label });
    render_children(props, key, vec![text_node], on_click)
}

pub fn render_children(
    props: &Props,
    key: impl Into<String>,
    children: Vec<Node>,
    on_click: Option<Handler>,
) -> Node {
    let theme = current_theme();
    let key = key.into();
    let compact = theme.density == "compact";
    let h = crate::tokens::control_height(&props.size, compact);
    let mut style = Style::default();
    style.set("display", "inline-flex");
    style.set("flex-direction", "row");
    style.set("align-items", "center");
    style.set("justify-content", "center");
    style.set("gap", "6px");
    style.set("font-family", "Be Vietnam Pro");
    style.set("font-weight", "500");
    style.set("font-size", intern(format!("{}px", 14.0 * theme.font_scale)));
    style.set("min-height", intern(format!("{h}px")));
    let hpad = match props.size.as_str() {
        "sm" => "12px",
        "lg" => "20px",
        _ => "16px",
    };
    style.set("padding-left", hpad);
    style.set("padding-right", hpad);
    style.set("border-radius", intern(format!("{}px", crate::tokens::shape_radius("md"))));
    if props.full_width {
        style.set("width", "100%");
    }

    match props.variant.as_str() {
        "tonal" => {
            set_role_color(&mut style, &theme, "background-color", "secondaryContainer");
            set_role_color(&mut style, &theme, "color", "onSecondaryContainer");
        }
        "outlined" => {
            style.set("background-color", "transparent");
            set_role_color(&mut style, &theme, "color", "primary");
            style.set("border-width", "1px");
            style.set("border-style", "solid");
            set_role_color(&mut style, &theme, "border-color", "outline");
        }
        "text" => {
            style.set("background-color", "transparent");
            set_role_color(&mut style, &theme, "color", "primary");
        }
        "elevated" => {
            set_role_color(&mut style, &theme, "background-color", "surfaceContainerLow");
            set_role_color(&mut style, &theme, "color", "primary");
            style.set("box-shadow", elevation_shadow_css(1));
        }
        "glass" => {
            set_role_color(&mut style, &theme, "background-color", "surfaceContainerLow");
            set_role_color(&mut style, &theme, "color", "onSurface");
            style.set("border-width", "1px");
            style.set("border-style", "solid");
            set_role_color(&mut style, &theme, "border-color", "outlineVariant");
            style.set("box-shadow", elevation_shadow_css(1));
        }
        _ => {
            set_role_color(&mut style, &theme, "background-color", "primary");
            set_role_color(&mut style, &theme, "color", "onPrimary");
        }
    }

    let blocked = props.disabled || props.loading;
    if blocked {
        style.set("opacity", "0.52");
    }
    props.layout.apply(&mut style);

    let mut content = Vec::new();
    if !props.icon.is_empty() {
        content.push(icon::render(
            &icon::Props { name: props.icon.clone(), size: 18.0, ..Default::default() },
            format!("{key}-icon"),
        ));
    }
    content.extend(children);
    if !props.trailing_icon.is_empty() {
        content.push(icon::render(
            &icon::Props { name: props.trailing_icon.clone(), size: 18.0, ..Default::default() },
            format!("{key}-trailing"),
        ));
    }

    let mut node = Node::new("button", key);
    node.disabled = blocked;
    node.on_click = if blocked { None } else { on_click };
    node.style = style;
    node.children = content;
    node
}
