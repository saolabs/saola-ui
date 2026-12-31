use std::cell::RefCell;
use std::collections::HashSet;
use std::sync::{Mutex, OnceLock};

pub use saola_native::{Ctx, Handler, Node, Style};

#[path = "MediaCard.rs"]
pub mod media_card;
#[path = "MiniPlayer.rs"]
pub mod mini_player;
#[path = "Hero.rs"]
pub mod hero;
#[path = "Footer.rs"]
pub mod footer;
#[path = "Table.rs"]
pub mod table;
#[path = "TableRow.rs"]
pub mod table_row;
#[path = "TableCell.rs"]
pub mod table_cell;
#[path = "CodeBlock.rs"]
pub mod code_block;
#[path = "TypingIndicator.rs"]
pub mod typing_indicator;
#[path = "Tabs.rs"]
pub mod tabs;
#[path = "TabItem.rs"]
pub mod tab_item;
#[path = "EmptyState.rs"]
pub mod empty_state;
#[path = "Banner.rs"]
pub mod banner;
#[path = "Stat.rs"]
pub mod stat;
#[path = "Pagination.rs"]
pub mod pagination;
#[path = "Accordion.rs"]
pub mod accordion;
#[path = "Alert.rs"]
pub mod alert;
#[path = "Avatar.rs"]
pub mod avatar;
#[path = "Badge.rs"]
pub mod badge;
#[path = "Box.rs"]
pub mod box_;
#[path = "Breadcrumb.rs"]
pub mod breadcrumb;
#[path = "Breadcrumbs.rs"]
pub mod breadcrumbs;
#[path = "Button.rs"]
pub mod button;
#[path = "Card.rs"]
pub mod card;
#[path = "Carousel.rs"]
pub mod carousel;
#[path = "Checkbox.rs"]
pub mod checkbox;
#[path = "Chip.rs"]
pub mod chip;
#[path = "Composer.rs"]
pub mod composer;
#[path = "Cover.rs"]
pub mod cover;
#[path = "DatePicker.rs"]
pub mod date_picker;
#[path = "Divider.rs"]
pub mod divider;
#[path = "Em.rs"]
pub mod em;
#[path = "Fab.rs"]
pub mod fab;
#[path = "Grid.rs"]
pub mod grid;
#[path = "Icon.rs"]
pub mod icon;
#[path = "IconButton.rs"]
pub mod icon_button;
#[path = "Image.rs"]
pub mod image;
#[path = "Link.rs"]
pub mod link;
#[path = "ListItem.rs"]
pub mod list_item;
#[path = "ListGroup.rs"]
pub mod list_group;
#[path = "Loading.rs"]
pub mod loading;
#[path = "Menu.rs"]
pub mod menu;
#[path = "MenuItem.rs"]
pub mod menu_item;
#[path = "Message.rs"]
pub mod message;
#[path = "Modal.rs"]
pub mod modal;
#[path = "NavBar.rs"]
pub mod nav_bar;
#[path = "NavItem.rs"]
pub mod nav_item;
#[path = "NavRail.rs"]
pub mod nav_rail;
#[path = "ProgressBar.rs"]
pub mod progress_bar;
#[path = "ProgressRing.rs"]
pub mod progress_ring;
#[path = "Radio.rs"]
pub mod radio;
#[path = "Rating.rs"]
pub mod rating;
#[path = "ReorderItem.rs"]
pub mod reorder_item;
#[path = "ReorderList.rs"]
pub mod reorder_list;
#[path = "Row.rs"]
pub mod row;
#[path = "Scaffold.rs"]
pub mod scaffold;
#[path = "ScrollView.rs"]
pub mod scroll_view;
#[path = "SearchField.rs"]
pub mod search_field;
#[path = "SectionHeader.rs"]
pub mod section_header;
#[path = "Segment.rs"]
pub mod segment;
#[path = "SegmentItem.rs"]
pub mod segment_item;
#[path = "Select.rs"]
pub mod select;
#[path = "SelectOption.rs"]
pub mod select_option;
#[path = "Skeleton.rs"]
pub mod skeleton;
#[path = "Shortcut.rs"]
pub mod shortcut;
#[path = "Slider.rs"]
pub mod slider;
#[path = "Spacer.rs"]
pub mod spacer;
#[path = "Spinner.rs"]
pub mod spinner;
#[path = "Stack.rs"]
pub mod stack;
#[path = "Strong.rs"]
pub mod strong;
#[path = "Surface.rs"]
pub mod surface;
#[path = "SwipeAction.rs"]
pub mod swipe_action;
#[path = "SwipeItem.rs"]
pub mod swipe_item;
#[path = "Switch.rs"]
pub mod switch;
#[path = "Text.rs"]
pub mod text;
#[path = "TextField.rs"]
pub mod text_field;
#[path = "Theme.rs"]
pub mod theme;
#[path = "Toast.rs"]
pub mod toast;
#[path = "TopAppBar.rs"]
pub mod top_app_bar;
#[path = "WebView.rs"]
pub mod webview;

#[derive(Clone, Debug, PartialEq)]
pub struct ThemeState {
    pub mode: String,
    pub density: String,
    pub style: String,
    pub surface: String,
    pub font_scale: f64,
    pub press: String,
}

impl Default for ThemeState {
    fn default() -> Self {
        Self {
            mode: "system".to_string(),
            density: "comfortable".to_string(),
            style: "saola".to_string(),
            surface: "tinted".to_string(),
            font_scale: 1.0,
            press: "ripple".to_string(),
        }
    }
}

thread_local! {
    static THEME_STACK: RefCell<Vec<ThemeState>> = RefCell::new(Vec::new());
}

pub fn current_theme() -> ThemeState {
    THEME_STACK.with(|s| s.borrow().last().cloned().unwrap_or_default())
}

pub struct ThemeGuard;

impl Drop for ThemeGuard {
    fn drop(&mut self) {
        THEME_STACK.with(|s| {
            s.borrow_mut().pop();
        });
    }
}

pub fn push_theme(state: ThemeState) -> ThemeGuard {
    THEME_STACK.with(|s| s.borrow_mut().push(state));
    ThemeGuard
}

/// Deduplicated `&'static str` interner for dynamic CSS strings required by `saola_native::Style`.
pub fn intern(s: impl Into<String>) -> &'static str {
    static POOL: OnceLock<Mutex<HashSet<&'static str>>> = OnceLock::new();
    let s = s.into();
    let pool = POOL.get_or_init(|| Mutex::new(HashSet::new()));
    let mut guard = pool.lock().unwrap();
    if let Some(&existing) = guard.get(s.as_str()) {
        return existing;
    }
    let leaked: &'static str = Box::leak(s.into_boxed_str());
    guard.insert(leaked);
    leaked
}

#[derive(Clone, Debug, Default)]
pub struct LayoutProps {
    pub margin: Option<String>,
    pub margin_x: Option<String>,
    pub margin_y: Option<String>,
    pub margin_top: Option<String>,
    pub margin_bottom: Option<String>,
    pub margin_start: Option<String>,
    pub margin_end: Option<String>,
    pub width: Option<String>,
    pub height: Option<String>,
    pub min_width: Option<f64>,
    pub max_width: Option<f64>,
    pub min_height: Option<f64>,
    pub max_height: Option<f64>,
    pub fill: bool,
    pub grow: Option<f64>,
    pub shrink: Option<f64>,
    pub align_self: Option<String>,
    pub span: Option<u32>,
    pub anchor: Option<String>,
    pub offset: Option<(f64, f64)>,
    pub hidden: bool,
    pub order: Option<i32>,
}

impl LayoutProps {
    pub fn apply(&self, style: &mut Style) {
        if self.hidden {
            style.set("display", "none");
        }
        let m_base = self.margin.as_deref().map(crate::tokens::space_px);
        let mx = self.margin_x.as_deref().map(crate::tokens::space_px).or(m_base);
        let my = self.margin_y.as_deref().map(crate::tokens::space_px).or(m_base);
        let mt = self.margin_top.as_deref().map(crate::tokens::space_px).or(my);
        let mb = self.margin_bottom.as_deref().map(crate::tokens::space_px).or(my);
        let ms = self.margin_start.as_deref().map(crate::tokens::space_px).or(mx);
        let me = self.margin_end.as_deref().map(crate::tokens::space_px).or(mx);
        if let Some(v) = mt { style.set("margin-top", intern(format!("{v}px"))); }
        if let Some(v) = me { style.set("margin-right", intern(format!("{v}px"))); }
        if let Some(v) = mb { style.set("margin-bottom", intern(format!("{v}px"))); }
        if let Some(v) = ms { style.set("margin-left", intern(format!("{v}px"))); }

        if self.fill {
            style.set("width", "100%");
            if self.grow.is_none() {
                style.set("flex-grow", "1");
            }
        } else if let Some(ref w) = self.width {
            style.set("width", intern(dim_to_css(w)));
        }
        if let Some(ref h) = self.height {
            style.set("height", intern(dim_to_css(h)));
        }
        if let Some(v) = self.min_width { style.set("min-width", intern(format!("{v}px"))); }
        if let Some(v) = self.max_width { style.set("max-width", intern(format!("{v}px"))); }
        if let Some(v) = self.min_height { style.set("min-height", intern(format!("{v}px"))); }
        if let Some(v) = self.max_height { style.set("max-height", intern(format!("{v}px"))); }
        if let Some(g) = self.grow { style.set("flex-grow", intern(format!("{g}"))); }
        if let Some(s) = self.shrink { style.set("flex-shrink", intern(format!("{s}"))); }
        if let Some(ref a) = self.align_self {
            let mapped = match a.as_str() {
                "start" => "flex-start",
                "end" => "flex-end",
                other => other,
            };
            style.set("align-self", intern(mapped));
        }
    }
}

pub fn dim_to_css(raw: &str) -> String {
    let s = raw.trim();
    match s {
        "fill" | "full" => "100%".to_string(),
        "hug" | "auto" | "" => "auto".to_string(),
        _ if s.ends_with('%') || s.ends_with("px") => s.to_string(),
        _ if s.parse::<f64>().is_ok() => format!("{s}px"),
        _ => format!("{}px", crate::tokens::space_px(s)),
    }
}

pub fn apply_padding(style: &mut Style, padding: &str) {
    let e = crate::layout_algo::Edges::parse_padding(padding);
    style.set("padding-top", intern(format!("{}px", e.top)));
    style.set("padding-right", intern(format!("{}px", e.end)));
    style.set("padding-bottom", intern(format!("{}px", e.bottom)));
    style.set("padding-left", intern(format!("{}px", e.start)));
}

/// Viền 1px của ô nhập (đủ từng cạnh: runtime đọc thuộc tính dài).
pub fn set_field_border(style: &mut Style, theme: &ThemeState) {
    for (width, kind, color) in [
        ("border-top-width", "border-top-style", "border-top-color"),
        ("border-right-width", "border-right-style", "border-right-color"),
        ("border-bottom-width", "border-bottom-style", "border-bottom-color"),
        ("border-left-width", "border-left-style", "border-left-color"),
    ] {
        style.set(width, "1px");
        style.set(kind, "solid");
        set_role_color(style, theme, color, "outlineVariant");
    }
}

pub fn set_role_color(style: &mut Style, theme: &ThemeState, prop: &'static str, role: &str) {
    if role == "inherit" {
        return;
    }
    if role.starts_with('#') || role.starts_with("rgb") {
        style.set(prop, intern(role));
        return;
    }
    match theme.mode.as_str() {
        "dark" => style.set(prop, crate::tokens::color_with_surface("dark", &theme.surface, role)),
        "contrast" => style.set(prop, crate::tokens::color_with_surface("contrast", &theme.surface, role)),
        "light" => style.set(prop, crate::tokens::color_with_surface("light", &theme.surface, role)),
        _ => {
            style.light(prop, crate::tokens::color_with_surface("light", &theme.surface, role));
            style.dark(prop, crate::tokens::color_with_surface("dark", &theme.surface, role));
        }
    }
}

pub fn font_dir_css() -> &'static str {
    intern(crate::library_dir().join("assets/fonts").to_string_lossy().to_string())
}

pub fn elevation_shadow_css(level: u8) -> &'static str {
    match level {
        1 => "0 1px 2px rgba(0, 0, 0, 0.3), 0 1px 3px rgba(0, 0, 0, 0.15)",
        2 => "0 1px 2px rgba(0, 0, 0, 0.3), 0 2px 6px rgba(0, 0, 0, 0.15)",
        3 => "0 1px 3px rgba(0, 0, 0, 0.3), 0 4px 8px rgba(0, 0, 0, 0.15)",
        4 => "0 2px 3px rgba(0, 0, 0, 0.3), 0 6px 10px rgba(0, 0, 0, 0.15)",
        5 => "0 4px 4px rgba(0, 0, 0, 0.3), 0 8px 12px rgba(0, 0, 0, 0.15)",
        _ => "none",
    }
}

pub fn xml_escape(s: &str) -> String {
    s.replace('&', "&amp;")
        .replace('<', "&lt;")
        .replace('>', "&gt;")
        .replace('"', "&quot;")
}

/// Khối flex có style tĩnh + con: dùng chung cho các component bố cục mới (U4/U5).
pub(crate) fn styled(tag: &'static str, key: impl Into<String>, css: &[(&'static str, &'static str)], children: Vec<Node>) -> Node {
    let mut node = Node::new(tag, key);
    for (k, v) in css {
        node.style.set(k, v);
    }
    node.children = children;
    node
}

pub(crate) fn text_node(key: impl Into<String>, text: impl Into<String>) -> Node {
    let mut n = Node::new("span", key);
    n.text = Some(text.into());
    n
}
