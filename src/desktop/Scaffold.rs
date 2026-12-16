use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub layout: LayoutProps,
}

/// Desktop luôn là bố cục rộng: rail + sidebar + nội dung (topBar/bottomBar/ngăn kéo chỉ dùng ở màn hẹp).
pub fn render(props: &Props, key: impl Into<String>, rail: Vec<Node>, sidebar: Vec<Node>, content: Vec<Node>) -> Node {
    let key = key.into();
    let mut children = rail;
    if !sidebar.is_empty() {
        children.push(styled("aside", format!("{key}-side"), &[("display", "flex"), ("flex-direction", "column"), ("width", "280px")], sidebar));
    }
    children.push(styled("div", format!("{key}-main"), &[("display", "flex"), ("flex-direction", "column"), ("flex-grow", "1")], content));
    let mut node = styled("div", key, &[("display", "flex"), ("flex-direction", "row"), ("height", "100%")], children);
    props.layout.apply(&mut node.style);
    node
}
