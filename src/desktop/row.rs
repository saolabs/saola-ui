use super::{LayoutProps, Node, Style, apply_padding, intern};

#[derive(Clone, Debug)]
pub struct Props {
    pub gap: String,
    pub align: String,
    pub justify: String,
    pub padding: String,
    pub wrap: bool,
    pub layout: LayoutProps,
}

impl Default for Props {
    fn default() -> Self {
        Self {
            gap: "0".to_string(),
            align: "center".to_string(),
            justify: "start".to_string(),
            padding: "0".to_string(),
            wrap: false,
            layout: LayoutProps::default(),
        }
    }
}

pub fn render(props: &Props, key: impl Into<String>, children: Vec<Node>) -> Node {
    let mut style = Style::default();
    style.set("display", "flex");
    style.set("flex-direction", "row");
    style.set("gap", intern(format!("{}px", crate::tokens::space_px(&props.gap))));
    let align = match props.align.as_str() {
        "start" => "flex-start",
        "end" => "flex-end",
        other => other,
    };
    style.set("align-items", intern(align));
    let justify = match props.justify.as_str() {
        "start" => "flex-start",
        "end" => "flex-end",
        "between" => "space-between",
        "around" => "space-around",
        "evenly" => "space-evenly",
        other => other,
    };
    style.set("justify-content", intern(justify));
    if props.wrap {
        style.set("flex-wrap", "wrap");
    }
    apply_padding(&mut style, &props.padding);
    props.layout.apply(&mut style);

    let mut node = Node::new("div", key);
    node.style = style;
    node.children = children;
    node
}
