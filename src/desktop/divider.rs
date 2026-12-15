use super::{LayoutProps, Node, Style, current_theme, intern, set_role_color};

#[derive(Clone, Debug)]
pub struct Props {
    pub inset: String,
    pub vertical: bool,
    pub thickness: f64,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            inset: "0".to_string(),
            vertical: false,
            thickness: 1.0,
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let mut style = Style::default();
    set_role_color(&mut style, &theme, "background-color", "outlineVariant");
    let inset = crate::tokens::space_px(&props.inset);
    if props.vertical {
        style.set("width", intern(format!("{}px", props.thickness)));
        style.set("align-self", "stretch");
        if inset > 0.0 {
            let p = intern(format!("{inset}px"));
            style.set("margin-top", p);
            style.set("margin-bottom", p);
        }
    } else {
        style.set("height", intern(format!("{}px", props.thickness)));
        style.set("width", "100%");
        if inset > 0.0 {
            let p = intern(format!("{inset}px"));
            style.set("margin-left", p);
            style.set("margin-right", p);
        }
    }
    props.layout.apply(&mut style);

    let mut node = Node::new("div", key);
    node.style = style;
    node
}
