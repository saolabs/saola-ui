use super::{LayoutProps, Node, intern, styled};

#[derive(Clone, Debug)]
pub struct Props {
    pub sidebar_width: f64,
    pub skip_label: Option<String>,
    pub drawer_only: bool,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            sidebar_width: 280.0,
            skip_label: None,
            drawer_only: false,
            layout: LayoutProps::default(),
        }
    }
}

/// Desktop luôn là bố cục rộng: rail + sidebar + header + nội dung (topBar/bottomBar/ngăn kéo chỉ dùng ở màn hẹp).
pub fn render_with_header(
    props: &Props,
    key: impl Into<String>,
    rail: Vec<Node>,
    sidebar: Vec<Node>,
    header: Vec<Node>,
    content: Vec<Node>,
) -> Node {
    let key = key.into();
    let mut children = rail;
    if !sidebar.is_empty() && !props.drawer_only {
        let width = intern(format!("{}px", props.sidebar_width));
        children.push(styled(
            "aside",
            format!("{key}-side"),
            &[("display", "flex"), ("flex-direction", "column"), ("width", width)],
            sidebar,
        ));
    }
    let mut main_children = header;
    main_children.extend(content);
    children.push(styled(
        "div",
        format!("{key}-main"),
        &[("display", "flex"), ("flex-direction", "column"), ("flex-grow", "1")],
        main_children,
    ));
    let mut node = styled(
        "div",
        key,
        &[("display", "flex"), ("flex-direction", "row"), ("height", "100%")],
        children,
    );
    props.layout.apply(&mut node.style);
    node
}

pub fn render(props: &Props, key: impl Into<String>, rail: Vec<Node>, sidebar: Vec<Node>, content: Vec<Node>) -> Node {
    render_with_header(props, key, rail, sidebar, Vec::new(), content)
}
