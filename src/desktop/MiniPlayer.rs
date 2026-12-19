use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub playing: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_toggle: Option<Handler>, on_next: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut text = vec![text_node(format!("{key}-t"), props.title.clone())];
    if !props.subtitle.is_empty() {
        text.push(text_node(format!("{key}-s"), props.subtitle.clone()));
    }
    let info = styled("div", format!("{key}-i"), &[("display", "flex"), ("flex-direction", "column"), ("flex-grow", "1")], text);
    let mut toggle = styled("button", format!("{key}-p"), &[("padding", "8px")], vec![text_node(format!("{key}-pt"), if props.playing { "Tạm dừng" } else { "Phát" }.to_string())]);
    toggle.on_click = on_toggle;
    let mut next = styled("button", format!("{key}-n"), &[("padding", "8px")], vec![text_node(format!("{key}-nt"), "Bài kế".to_string())]);
    next.on_click = on_next;
    let mut node = styled("div", key, &[("display", "flex"), ("align-items", "center"), ("gap", "8px"), ("padding", "8px"), ("border-radius", "16px")], vec![info, toggle, next]);
    set_role_color(&mut node.style, &theme, "background-color", "surfaceContainerHigh");
    props.layout.apply(&mut node.style);
    node
}
