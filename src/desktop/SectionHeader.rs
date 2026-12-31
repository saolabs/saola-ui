use super::{Handler, LayoutProps, Node, current_theme, set_role_color, styled, text_node};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub title: String,
    pub subtitle: String,
    pub action_label: String,
    pub collapsible: bool,
    pub open: bool,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>, on_click: Option<Handler>, on_action: Option<Handler>) -> Node {
    let key = key.into();
    let theme = current_theme();
    let mut title = text_node(format!("{key}-t"), props.title.clone());
    title.style.set("font-size", "22px");
    title.style.set("font-weight", "700");
    let mut children = vec![title];
    if !props.subtitle.is_empty() {
        let mut s = text_node(format!("{key}-s"), props.subtitle.clone());
        set_role_color(&mut s.style, &theme, "color", "onSurfaceVariant");
        children.push(s);
    }
    if !props.action_label.is_empty() {
        let mut action = styled("button", format!("{key}-a"), &[], vec![text_node(format!("{key}-al"), format!("{} →", props.action_label))]);
        set_role_color(&mut action.style, &theme, "color", "primary");
        action.on_click = on_action;
        let mut row = styled("div", key, &[("display", "flex"), ("align-items", "center"), ("justify-content", "space-between"), ("gap", "12px")], vec![children.swap_remove(0), action]);
        props.layout.apply(&mut row.style);
        return row;
    }
    let mut node = styled("button", key, &[("display", "flex"), ("flex-direction", "column"), ("gap", "2px")], children);
    props.layout.apply(&mut node.style);
    node.on_click = on_click;
    node
}
