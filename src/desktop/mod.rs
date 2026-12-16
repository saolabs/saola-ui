use std::cell::RefCell;
use std::collections::HashSet;
use std::sync::{Mutex, OnceLock};

pub use saolakit::{Ctx, Handler, Node, Style};

pub mod accordion;
pub mod alert;
pub mod avatar;
pub mod badge;
#[path = "box.rs"]
pub mod box_;
pub mod breadcrumb;
pub mod breadcrumbs;
pub mod button;
pub mod card;
pub mod carousel;
pub mod checkbox;
pub mod chip;
pub mod composer;
pub mod cover;
pub mod date_picker;
pub mod divider;
pub mod em;
pub mod fab;
pub mod grid;
pub mod icon;
pub mod icon_button;
pub mod image;
pub mod link;
pub mod list_item;
pub mod loading;
pub mod menu;
pub mod menu_item;
pub mod message;
pub mod modal;
pub mod nav_bar;
pub mod nav_item;
pub mod nav_rail;
pub mod progress_bar;
pub mod radio;
pub mod rating;
pub mod reorder_item;
pub mod reorder_list;
pub mod row;
pub mod scaffold;
pub mod scroll_view;
pub mod search_field;
pub mod section_header;
pub mod segment;
pub mod segment_item;
pub mod select;
pub mod select_option;
pub mod skeleton;
pub mod slider;
pub mod spacer;
pub mod spinner;
pub mod stack;
pub mod strong;
pub mod surface;
pub mod swipe_action;
pub mod swipe_item;
pub mod switch;
pub mod text;
pub mod text_field;
pub mod theme;
pub mod toast;
pub mod top_app_bar;

#[derive(Clone, Debug, PartialEq)]
pub struct ThemeState {
    pub mode: String,
    pub density: String,
    pub style: String,
    pub font_scale: f64,
    pub press: String,
}

impl Default for ThemeState {
    fn default() -> Self {
        Self {
            mode: "system".to_string(),
            density: "comfortable".to_string(),
            style: "saola".to_string(),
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

/// Deduplicated `&'static str` interner for dynamic CSS strings required by `saolakit::Style`.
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

pub fn set_role_color(style: &mut Style, theme: &ThemeState, prop: &'static str, role: &str) {
    if role == "inherit" {
        return;
    }
    if role.starts_with('#') || role.starts_with("rgb") {
        style.set(prop, intern(role));
        return;
    }
    match theme.mode.as_str() {
        "dark" => style.set(prop, crate::tokens::color("dark", role)),
        "contrast" => style.set(prop, crate::tokens::color("contrast", role)),
        "light" => style.set(prop, crate::tokens::color("light", role)),
        _ => {
            style.light(prop, crate::tokens::color("light", role));
            style.dark(prop, crate::tokens::color("dark", role));
        }
    }
}

pub fn font_dir_css() -> &'static str {
    intern(crate::resources_dir().join("fonts").to_string_lossy().to_string())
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
