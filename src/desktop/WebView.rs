use super::{LayoutProps, Node, styled};

#[derive(Clone, Debug, Default)]
pub struct Props {
    pub url: String,
    pub layout: LayoutProps,
}

/// ponytail: khung trống ghi địa chỉ trang; chưa nhúng webview của hệ điều hành
pub fn render(props: &Props, key: impl Into<String>) -> Node {
    let mut node = styled("div", key, &[("min-height", "240px")], vec![]);
    props.layout.apply(&mut node.style);
    node
}
