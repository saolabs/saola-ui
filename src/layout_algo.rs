#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Axis {
    Horizontal,
    Vertical,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Align {
    Start,
    Center,
    End,
    Stretch,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Justify {
    Start,
    Center,
    End,
    Between,
    Around,
    Evenly,
}

#[derive(Clone, Copy, Debug, PartialEq)]
pub enum DimSpec {
    Hug,
    Fill,
    Fixed(f64),
    Percent(f64),
}

impl DimSpec {
    pub fn parse(raw: &str) -> Self {
        let s = raw.trim();
        if s.is_empty() || s == "hug" || s == "auto" {
            return Self::Hug;
        }
        if s == "fill" || s == "full" {
            return Self::Fill;
        }
        if let Some(p) = s.strip_suffix('%') {
            if let Ok(v) = p.parse::<f64>() {
                return Self::Percent(v);
            }
        }
        if let Some(px) = s.strip_suffix("px") {
            if let Ok(v) = px.parse::<f64>() {
                return Self::Fixed(v);
            }
        }
        if let Ok(v) = s.parse::<f64>() {
            return Self::Fixed(v);
        }
        let sp = crate::tokens::space_px(s);
        if sp > 0.0 || s == "none" || s == "0" {
            return Self::Fixed(sp);
        }
        Self::Hug
    }
}

#[derive(Clone, Copy, Debug, Default, PartialEq)]
pub struct Edges {
    pub top: f64,
    pub end: f64,
    pub bottom: f64,
    pub start: f64,
}

impl Edges {
    pub fn uniform(v: f64) -> Self {
        Self { top: v, end: v, bottom: v, start: v }
    }

    pub fn parse_padding(raw: &str) -> Self {
        let parts: Vec<f64> = raw.split_whitespace().map(crate::tokens::space_px).collect();
        match parts.as_slice() {
            [] => Self::default(),
            [a] => Self::uniform(*a),
            [v, h] => Self { top: *v, end: *h, bottom: *v, start: *h },
            [t, h, b] => Self { top: *t, end: *h, bottom: *b, start: *h },
            [t, e, b, s, ..] => Self { top: *t, end: *e, bottom: *b, start: *s },
        }
    }
}

pub struct ChildInput<'a> {
    pub margin: Edges,
    pub width: DimSpec,
    pub height: DimSpec,
    pub min_width: Option<f64>,
    pub max_width: Option<f64>,
    pub min_height: Option<f64>,
    pub max_height: Option<f64>,
    pub fill: bool,
    pub grow: Option<f64>,
    pub shrink: Option<f64>,
    pub align_self: Option<Align>,
    pub hidden: bool,
    pub order: i32,
    pub measure: &'a dyn Fn(Option<f64>, Option<f64>) -> (f64, f64),
}

impl<'a> ChildInput<'a> {
    pub fn new(measure: &'a dyn Fn(Option<f64>, Option<f64>) -> (f64, f64)) -> Self {
        Self {
            margin: Edges::default(),
            width: DimSpec::Hug,
            height: DimSpec::Hug,
            min_width: None,
            max_width: None,
            min_height: None,
            max_height: None,
            fill: false,
            grow: None,
            shrink: None,
            align_self: None,
            hidden: false,
            order: 0,
            measure,
        }
    }

    fn effective_width(&self) -> DimSpec {
        if self.width != DimSpec::Hug {
            self.width
        } else if self.fill {
            DimSpec::Fill
        } else {
            DimSpec::Hug
        }
    }

    fn effective_height(&self) -> DimSpec {
        self.height
    }
}

pub struct ParentInput {
    pub axis: Axis,
    pub available_main: Option<f64>,
    pub available_cross: Option<f64>,
    pub padding: Edges,
    pub gap: f64,
    pub align: Align,
    pub justify: Justify,
}

#[derive(Clone, Copy, Debug, Default, PartialEq)]
pub struct Rect {
    pub x: f64,
    pub y: f64,
    pub w: f64,
    pub h: f64,
}

#[derive(Clone, Debug, PartialEq)]
pub struct Solution {
    pub width: f64,
    pub height: f64,
    pub frames: Vec<Rect>,
}

struct SolverItem {
    orig_idx: usize,
    m_start: f64,
    m_end: f64,
    c_start: f64,
    c_end: f64,
    cross_spec: DimSpec,
    min_main: f64,
    max_main: f64,
    min_cross: f64,
    max_cross: f64,
    grow: f64,
    shrink: f64,
    align_self: Option<Align>,
    basis: f64,
    final_main: f64,
    final_cross: f64,
}

pub fn solve_layout(parent: &ParentInput, children: &[ChildInput<'_>]) -> Solution {
    let horiz = parent.axis == Axis::Horizontal;
    let pad_main = if horiz { parent.padding.start + parent.padding.end } else { parent.padding.top + parent.padding.bottom };
    let pad_cross = if horiz { parent.padding.top + parent.padding.bottom } else { parent.padding.start + parent.padding.end };
    let pad_main_start = if horiz { parent.padding.start } else { parent.padding.top };
    let pad_cross_start = if horiz { parent.padding.top } else { parent.padding.start };

    let mut visible: Vec<(usize, &ChildInput<'_>)> = children
        .iter()
        .enumerate()
        .filter(|(_, c)| !c.hidden)
        .collect();
    visible.sort_by_key(|(idx, c)| (c.order, *idx));

    let mut frames = vec![Rect::default(); children.len()];
    let m = visible.len();
    if m == 0 {
        let w = if horiz { pad_main } else { pad_cross };
        let h = if horiz { pad_cross } else { pad_main };
        return Solution { width: w, height: h, frames };
    }

    let inner_main = parent.available_main.map(|v| (v - pad_main).max(0.0));
    let inner_cross = parent.available_cross.map(|v| (v - pad_cross).max(0.0));

    let mut items = Vec::with_capacity(m);
    for &(orig_idx, c) in &visible {
        let (m_start, m_end, c_start, c_end) = if horiz {
            (c.margin.start, c.margin.end, c.margin.top, c.margin.bottom)
        } else {
            (c.margin.top, c.margin.bottom, c.margin.start, c.margin.end)
        };
        let main_spec = if horiz { c.effective_width() } else { c.effective_height() };
        let cross_spec = if horiz { c.effective_height() } else { c.effective_width() };
        let min_main = (if horiz { c.min_width } else { c.min_height }).unwrap_or(0.0);
        let max_main = (if horiz { c.max_width } else { c.max_height }).unwrap_or(f64::INFINITY);
        let min_cross = (if horiz { c.min_height } else { c.min_width }).unwrap_or(0.0);
        let max_cross = (if horiz { c.max_height } else { c.max_width }).unwrap_or(f64::INFINITY);
        let eff_align = c.align_self.unwrap_or(parent.align);

        let cross_constraint = match cross_spec {
            DimSpec::Fixed(v) => Some(v),
            DimSpec::Percent(p) => inner_cross.map(|ic| ic * p / 100.0),
            DimSpec::Fill => inner_cross.map(|ic| (ic - c_start - c_end).max(0.0)),
            DimSpec::Hug => {
                if eff_align == Align::Stretch {
                    inner_cross.map(|ic| (ic - c_start - c_end).max(0.0))
                } else {
                    None
                }
            }
        };

        let measure_child = |main_lim: Option<f64>, cross_lim: Option<f64>| -> (f64, f64) {
            let (mw, mh) = if horiz {
                (c.measure)(main_lim, cross_lim)
            } else {
                (c.measure)(cross_lim, main_lim)
            };
            if horiz { (mw, mh) } else { (mh, mw) }
        };

        let (raw_basis, measured_cross) = match main_spec {
            DimSpec::Fixed(v) => (v, measure_child(Some(v), cross_constraint).1),
            DimSpec::Percent(p) => {
                if let Some(im) = inner_main {
                    let v = im * p / 100.0;
                    (v, measure_child(Some(v), cross_constraint).1)
                } else {
                    measure_child(None, cross_constraint)
                }
            }
            DimSpec::Fill => (0.0, measure_child(None, cross_constraint).1),
            DimSpec::Hug => measure_child(None, cross_constraint),
        };

        let basis = raw_basis.clamp(min_main, max_main);
        let raw_grow = c.grow.unwrap_or(if main_spec == DimSpec::Fill { 1.0 } else { 0.0 });
        let shrink = c.shrink.unwrap_or(1.0);

        items.push(SolverItem {
            orig_idx,
            m_start,
            m_end,
            c_start,
            c_end,
            cross_spec,
            min_main,
            max_main,
            min_cross,
            max_cross,
            grow: raw_grow,
            shrink,
            align_self: c.align_self,
            basis,
            final_main: basis,
            final_cross: measured_cross,
        });
    }

    let total_gap = parent.gap * m.saturating_sub(1) as f64;
    let used_main: f64 = total_gap + items.iter().map(|i| i.basis + i.m_start + i.m_end).sum::<f64>();
    let mut remaining = inner_main.unwrap_or(used_main) - used_main;

    if inner_main.is_some() && remaining > 1e-4 {
        let mut active: Vec<usize> = (0..items.len())
            .filter(|&i| items[i].grow > 0.0 && items[i].basis < items[i].max_main)
            .collect();
        let mut rem = remaining;
        while !active.is_empty() && rem > 1e-4 {
            let total_w: f64 = active.iter().map(|&i| items[i].grow).sum();
            if total_w <= 0.0 {
                break;
            }
            let mut froze_any = false;
            let mut next_active = Vec::new();
            for &idx in &active {
                let target = items[idx].basis + rem * (items[idx].grow / total_w);
                if target >= items[idx].max_main - 1e-4 {
                    items[idx].final_main = items[idx].max_main;
                    rem -= items[idx].max_main - items[idx].basis;
                    froze_any = true;
                } else {
                    items[idx].final_main = target;
                    next_active.push(idx);
                }
            }
            if !froze_any {
                rem = 0.0;
                break;
            }
            active = next_active;
        }
        remaining = rem.max(0.0);
    } else if inner_main.is_some() && remaining < -1e-4 {
        let mut deficit = -remaining;
        let mut active: Vec<usize> = (0..items.len())
            .filter(|&i| items[i].shrink > 0.0 && items[i].basis > items[i].min_main)
            .collect();
        while !active.is_empty() && deficit > 1e-4 {
            let mut weighted: f64 = active.iter().map(|&i| items[i].shrink * items[i].basis).sum();
            let use_raw = weighted <= 1e-4;
            if use_raw {
                weighted = active.iter().map(|&i| items[i].shrink).sum();
            }
            if weighted <= 0.0 {
                break;
            }
            let mut froze_any = false;
            let mut next_active = Vec::new();
            for &idx in &active {
                let w = if use_raw { items[idx].shrink } else { items[idx].shrink * items[idx].basis };
                let cut = deficit * (w / weighted);
                if items[idx].basis - cut <= items[idx].min_main + 1e-4 {
                    items[idx].final_main = items[idx].min_main;
                    deficit -= items[idx].basis - items[idx].min_main;
                    froze_any = true;
                } else {
                    items[idx].final_main = items[idx].basis - cut;
                    next_active.push(idx);
                }
            }
            if !froze_any {
                break;
            }
            active = next_active;
        }
        remaining = 0.0;
    }

    let mut max_measured_cross = 0.0_f64;
    for (i, item) in items.iter_mut().enumerate() {
        let (_, orig_c) = visible[i];
        let eff_align = item.align_self.unwrap_or(parent.align);
        let cross_avail = inner_cross.map(|ic| (ic - item.c_start - item.c_end).max(0.0));
        let (mw, mh) = if horiz {
            (orig_c.measure)(Some(item.final_main), cross_avail)
        } else {
            (orig_c.measure)(cross_avail, Some(item.final_main))
        };
        let mut fc = if horiz { mh } else { mw };
        match item.cross_spec {
            DimSpec::Fixed(v) => fc = v,
            DimSpec::Percent(p) => {
                if let Some(ic) = inner_cross {
                    fc = ic * p / 100.0;
                }
            }
            DimSpec::Fill => {
                if let Some(ic) = inner_cross {
                    fc = (ic - item.c_start - item.c_end).max(0.0);
                }
            }
            DimSpec::Hug => {
                if eff_align == Align::Stretch {
                    if let Some(ic) = inner_cross {
                        fc = (ic - item.c_start - item.c_end).max(0.0);
                    }
                }
            }
        }
        fc = fc.clamp(item.min_cross, item.max_cross);
        item.final_cross = fc;
        max_measured_cross = max_measured_cross.max(fc + item.c_start + item.c_end);
    }

    let resolved_inner_cross = inner_cross.unwrap_or(max_measured_cross);
    let final_inner_main = inner_main.unwrap_or_else(|| {
        total_gap + items.iter().map(|i| i.final_main + i.m_start + i.m_end).sum::<f64>()
    });

    let free = if inner_main.is_some() { remaining.max(0.0) } else { 0.0 };
    let (lead, step_gap) = match parent.justify {
        Justify::Start => (0.0, parent.gap),
        Justify::Center => (free / 2.0, parent.gap),
        Justify::End => (free, parent.gap),
        Justify::Between => (0.0, parent.gap + if m > 1 { free / (m - 1) as f64 } else { 0.0 }),
        Justify::Around => {
            let slot = free / m as f64;
            (slot / 2.0, parent.gap + slot)
        }
        Justify::Evenly => {
            let slot = free / (m + 1) as f64;
            (slot, parent.gap + slot)
        }
    };

    let mut cursor = pad_main_start + lead;
    for (pos, item) in items.iter().enumerate() {
        cursor += item.m_start;
        let eff_align = item.align_self.unwrap_or(parent.align);
        let cross_pos = match eff_align {
            Align::Start | Align::Stretch => pad_cross_start + item.c_start,
            Align::Center => pad_cross_start + (resolved_inner_cross - item.c_start - item.c_end - item.final_cross) / 2.0 + item.c_start,
            Align::End => pad_cross_start + resolved_inner_cross - item.c_end - item.final_cross,
        };
        frames[item.orig_idx] = if horiz {
            Rect { x: cursor, y: cross_pos, w: item.final_main, h: item.final_cross }
        } else {
            Rect { x: cross_pos, y: cursor, w: item.final_cross, h: item.final_main }
        };
        cursor += item.final_main + item.m_end;
        if pos + 1 < m {
            cursor += step_gap;
        }
    }

    let total_w = if horiz { final_inner_main + pad_main } else { resolved_inner_cross + pad_cross };
    let total_h = if horiz { resolved_inner_cross + pad_cross } else { final_inner_main + pad_main };
    Solution { width: total_w, height: total_h, frames }
}
