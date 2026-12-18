use super::{LayoutProps, Node, current_theme, icon, set_role_color, styled, text_node};

#[derive(Clone, Debug)]
pub struct Props {
    pub icon: String,
    pub label: String,
    pub caret: bool,
    pub placement: String,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            icon: "more-vertical".to_string(),
            label: String::new(),
            caret: false,
            placement: "bottom".to_string(),
            layout: LayoutProps::default(),
        }
    }
}

/// ponytail: các mục luôn hiện thành hàng nút; runtime desktop chưa có popup
pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let key = key.into();
    let mut nodes = Vec::new();
    if !props.label.is_empty() {
        let theme = current_theme();
        let mut trigger_children = vec![text_node(format!("{key}-lbl"), props.label.clone())];
        if props.caret {
            trigger_children.push(icon::render(
                &icon::Props { name: "chevron-down".to_string(), size: 15.0, ..Default::default() },
                format!("{key}-caret"),
            ));
        }
        let mut trigger = styled(
            "button",
            format!("{key}-trigger"),
            &[("display", "flex"), ("flex-direction", "row"), ("align-items", "center"), ("gap", "4px")],
            trigger_children,
        );
        set_role_color(&mut trigger.style, &theme, "color", "onSurfaceVariant");
        nodes.push(trigger);
    }
    nodes.extend(children);
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("gap", "4px")], nodes);
    props.layout.apply(&mut node.style);
    node
}
