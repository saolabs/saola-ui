use super::{LayoutProps, Node, avatar, current_theme, set_role_color, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub role: String,
    pub name: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, content: Vec<Node>) -> Node {
    let key = key.into();
    let user = props.role == "user";
    let mut body = styled("div", format!("{key}-b"), &[("display", "flex"), ("flex-direction", "column"), ("gap", "8px")], content);
    let mut children = Vec::new();
    if user {
        let theme = current_theme();
        set_role_color(&mut body.style, &theme, "background-color", "primaryContainer");
        set_role_color(&mut body.style, &theme, "color", "onPrimaryContainer");
        body.style.set("padding", "10px 16px");
        body.style.set("border-radius", "16px");
    } else if !props.name.is_empty() {
        children.push(avatar::render(&avatar::Props { name: props.name.clone(), size: 32.0, ..Default::default() }, format!("{key}-a")));
    }
    children.push(body);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("gap", "12px"), ("justify-content", if user { "flex-end" } else { "flex-start" })], children);
    props.layout.apply(&mut node.style);
    node
}
