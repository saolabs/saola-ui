use super::{Handler, LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub layout: LayoutProps,
}

/// ponytail: nền xám cố định, chưa có `color`/`src`/tỉ lệ
pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>) -> Node {
    let key = key.into();
    let mut children = vec![text_node(format!("{key}-t"), props.title.clone())];
    if !props.subtitle.is_empty() {
        children.push(text_node(format!("{key}-s"), props.subtitle.clone()));
    }
    let mut node = styled("button", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "4px"), ("padding", "12px"), ("min-height", "200px"), ("background-color", "#334155"), ("color", "#ffffff"), ("border-radius", "4px")], children);
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
