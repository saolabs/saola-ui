use super::{Handler, LayoutProps, Node, current_theme, set_field_border, icon_button, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub placeholder: String,
    pub disabled: bool,
    pub send_icon: String,
    pub layout: LayoutProps,
}

/// `bind` = tên state giữ chữ đang gõ (runtime desktop ghi thẳng vào đó); `on_send` đọc state rồi xoá.
pub fn render(props: &Props, key: impl Into<String>, bind: &'static str, trailing: Vec<Node>, on_send: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut input = Node::new("textarea", format!("{key}-in"));
    input.placeholder = props.placeholder.clone();
    input.bind = Some(bind);
    input.disabled = props.disabled;
    input.style.set("flex-grow", "1");
    let send = icon_button::render(&icon_button::Props { icon: if props.send_icon.is_empty() { "send".into() } else { props.send_icon.clone() }, label: "Gửi".into(), variant: "filled".into(), disabled: props.disabled, ..Default::default() }, format!("{key}-send"), on_send);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("align-items", "flex-end"), ("gap", "8px"), ("padding", "8px 8px 8px 20px")], {
        let mut row = vec![input];
        row.extend(trailing);
        row.push(send);
        row
    });
    set_role_color(&mut node.style, &theme, "background-color", "surfaceContainerLowest");
    set_field_border(&mut node.style, &theme);
    node.style.set("border-top-left-radius", "28px");
    node.style.set("border-top-right-radius", "28px");
    node.style.set("border-bottom-right-radius", "28px");
    node.style.set("border-bottom-left-radius", "28px");
    props.layout.apply(&mut node.style);
    node
}
