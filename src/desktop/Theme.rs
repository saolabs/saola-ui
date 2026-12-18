use super::{
    ThemeState, current_theme, font_dir_css, intern, push_theme, set_role_color, Node, Style,
};

#[derive(Clone, Debug)]
pub struct Props {
    pub seed: String,
    pub mode: String,
    pub density: String,
    pub style: String,
    pub surface: String,
    pub font_scale: f64,
    pub press: String,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            seed: "#1f6feb".to_string(),
            mode: "system".to_string(),
            density: "comfortable".to_string(),
            style: "saola".to_string(),
            surface: "tinted".to_string(),
            font_scale: 1.0,
            press: "ripple".to_string(),
        }
    }
}

pub fn render(props: &Props, key: impl Into<String>, build: impl FnOnce() -> Vec<Node>) -> Node {
    let prev = current_theme();
    let state = ThemeState {
        mode: if props.mode.is_empty() { prev.mode } else { props.mode.clone() },
        density: if props.density.is_empty() { prev.density } else { props.density.clone() },
        style: if props.style.is_empty() { prev.style } else { props.style.clone() },
        surface: if props.surface.is_empty() { prev.surface } else { props.surface.clone() },
        font_scale: if props.font_scale > 0.0 { props.font_scale } else { prev.font_scale },
        press: if props.press.is_empty() { prev.press } else { props.press.clone() },
    };
    let children = {
        let _guard = push_theme(state.clone());
        build()
    };
    let mut style = Style::default();
    style.set("-sui-font-dir", font_dir_css());
    style.set("font-family", "Be Vietnam Pro");
    set_role_color(&mut style, &state, "background-color", "surface");
    set_role_color(&mut style, &state, "color", "onSurface");
    let _ = intern("");

    let mut node = Node::new("div", key);
    node.style = style;
    node.children = children;
    node
}
