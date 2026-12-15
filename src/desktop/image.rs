use super::{LayoutProps, Node, Style, intern};

#[derive(Clone, Debug)]
pub struct Props {
    pub src: String,
    pub alt: String,
    pub fit: String,
    pub ratio: f64,
    pub placeholder: String,
    pub lazy: bool,
    pub shape: String,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            src: String::new(),
            alt: String::new(),
            fit: "cover".to_string(),
            ratio: 0.0,
            placeholder: String::new(),
            lazy: true,
            shape: "none".to_string(),
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let mut style = Style::default();
    style.set("-sui-fit", intern(props.fit.clone()));
    style.set("overflow", "hidden");
    let radius = crate::tokens::shape_radius(&props.shape);
    if radius > 0.0 {
        style.set("border-radius", intern(format!("{radius}px")));
    }
    if !props.placeholder.is_empty() {
        style.set("background-color", intern(props.placeholder.clone()));
    }
    props.layout.apply(&mut style);

    let mut node = Node::new("img", key);
    node.value = props.src.clone();
    node.placeholder = props.alt.clone();
    node.style = style;
    node
}
