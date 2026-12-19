use super::{LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub label: String,
    pub value: String,
    pub hint: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let theme = current_theme();
    let key = key.into();
    let mut label = text_node(format!("{key}-l"), props.label.clone());
    set_role_color(&mut label.style, &theme, "color", "onSurfaceVariant");
    let mut value = text_node(format!("{key}-v"), props.value.clone());
    value.style.set("font-size", "24px");
    value.style.set("font-weight", "700");
    let mut all = vec![label, value];
    if !props.hint.is_empty() {
        all.push(text_node(format!("{key}-h"), props.hint.clone()));
    }
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "4px"), ("padding", "16px"), ("border-width", "1px"), ("border-style", "solid"), ("border-radius", "12px")], all);
    set_role_color(&mut node.style, &theme, "border-color", "outlineVariant");
    props.layout.apply(&mut node.style);
    node
}
