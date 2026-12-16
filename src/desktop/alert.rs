use super::{Handler, LayoutProps, Node, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub open: bool,
    pub title: String,
    pub message: String,
    pub confirm: String,
    pub layout: LayoutProps,
}

/// ponytail: hiện tại chỗ (không phủ), chỉ nút xác nhận
pub fn render(props: &Props, key: impl Into<String>, on_confirm: Option<Handler>) -> Node {
    let key = key.into();
    let mut btn = text_node(format!("{key}-ok"), props.confirm.clone());
    btn.tag = "button";
    btn.on_click = on_confirm;
    let kids = vec![text_node(format!("{key}-t"), props.title.clone()), text_node(format!("{key}-m"), props.message.clone()), btn];
    let mut node = styled("div", key, &[("display", if props.open { "flex" } else { "none" }), ("flex-direction", "column"), ("gap", "16px"), ("padding", "24px")], kids);
    props.layout.apply(&mut node.style);
    node
}
