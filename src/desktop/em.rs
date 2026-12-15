use super::Node;

pub struct Props;

pub fn render(key: impl Into<String>, text: impl Into<String>) -> Node {
    let mut node = Node::new("span", key);
    node.text = Some(text.into());
    node.style.set("font-style", "italic");
    node
}
