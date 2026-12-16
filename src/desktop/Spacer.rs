use super::{LayoutProps, Node, Style, intern};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub size: String,
    pub layout: LayoutProps,
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let mut style = Style::default();
    if props.size.is_empty() {
        style.set("flex-grow", "1");
    } else {
        let px = intern(format!("{}px", crate::tokens::space_px(&props.size)));
        style.set("width", px);
        style.set("height", px);
    }
    props.layout.apply(&mut style);

    let mut node = Node::new("div", key);
    node.style = style;
    node
}
