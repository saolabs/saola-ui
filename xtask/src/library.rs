//! Phần chung của mọi thư viện UI Saola: danh tính trong `Cargo.toml`, spec, manifest, CSS gộp, bảng tra và kiểm cấu trúc.

use std::collections::BTreeMap;
use std::fs;
use std::path::{Path, PathBuf};

use serde_json::{Map, Value, json};

/// Prop bố cục ngoài mà compiler hiểu, theo thứ tự tham số của `SUILayoutProps`.
const LAYOUT_PROPS: [&str; 22] = [
    "margin", "marginX", "marginY", "marginTop", "marginBottom", "marginStart", "marginEnd",
    "width", "height", "minWidth", "maxWidth", "minHeight", "maxHeight",
    "fill", "grow", "shrink", "alignSelf", "span", "anchor", "offset", "hidden", "order",
];

/// Prop ngầm compiler truyền cho bản web của component nhận prop bố cục.
const WEB_LAYOUT_PROPS: [&str; 4] = ["suiLayoutStyle", "suiHidden", "suiClass", "suiStyle"];

pub struct Spec {
    pub group: String,
    pub name: String,
    pub json: Value,
}

impl Spec {
    fn key(&self) -> String {
        format!("{}::{}", self.group, self.name)
    }

    fn sao(&self) -> String {
        format!("sao/{}/{}.sao", self.group, self.name)
    }

    fn css(&self) -> String {
        format!("sao/{}/{}.css", self.group, self.name)
    }
}

/// Danh tính đọc từ `[package]` và `[package.metadata.saola]`: không tên nào viết cứng trong công cụ.
pub struct Library {
    root: PathBuf,
    pub crate_name: String,
    version: String,
    /// Tiền tố sau `@use` (`saolaui`).
    ui: String,
    symbol_prefix: String,
    swift_module: Option<String>,
    kotlin_package: Option<String>,
    /// Có `src/desktop/`: thư viện cài cả bản GTK/WinUI.
    pub desktop: bool,
    css_order: Vec<String>,
    pub specs: Vec<Spec>,
}

impl Library {
    pub fn open(root: &Path) -> Result<Library, String> {
        let out = std::process::Command::new(std::env::var("CARGO").unwrap_or_else(|_| "cargo".into()))
            .args(["metadata", "--no-deps", "--format-version=1", "--manifest-path"])
            .arg(root.join("Cargo.toml"))
            .output()
            .map_err(|e| format!("cargo metadata: {e}"))?;
        if !out.status.success() {
            return Err(String::from_utf8_lossy(&out.stderr).trim().to_string());
        }
        let meta: Value = serde_json::from_slice(&out.stdout).map_err(|e| format!("cargo metadata: {e}"))?;
        let pkg = meta["packages"].as_array().into_iter().flatten().find(|p| p["metadata"]["saola"]["ui"].is_string());
        let pkg = pkg.ok_or("Cargo.toml thiếu `[package.metadata.saola] ui = \"<tiền tố>\"`")?;
        let saola = &pkg["metadata"]["saola"];
        // saola-kit, builder và compiler tìm thư viện qua hai khoá này
        if saola["resources"] != "." || saola["manifest"] != "saola-ui.json" {
            return Err("[package.metadata.saola] phải có resources = \".\" và manifest = \"saola-ui.json\"".into());
        }
        let ui = saola["ui"].as_str().unwrap_or_default().to_string();
        if !ui.starts_with(|c: char| c.is_ascii_lowercase()) || !ui.chars().all(|c| c.is_ascii_lowercase() || c.is_ascii_digit() || c == '_') {
            return Err(format!("ui = \"{ui}\": tiền tố chỉ gồm a-z, 0-9, _ và bắt đầu bằng chữ"));
        }
        let text = |k: &str| saola["library"][k].as_str().map(String::from);
        Ok(Library {
            root: root.to_path_buf(),
            crate_name: pkg["name"].as_str().unwrap_or_default().to_string(),
            version: pkg["version"].as_str().unwrap_or_default().to_string(),
            symbol_prefix: text("symbol-prefix").unwrap_or_default(),
            swift_module: text("swift-module"),
            kotlin_package: text("kotlin-package"),
            desktop: root.join("src/desktop").is_dir(),
            css_order: saola["library"]["css-order"].as_array().into_iter().flatten().filter_map(|v| v.as_str().map(String::from)).collect(),
            specs: collect_specs(root, &ui)?,
            ui,
        })
    }

    pub fn swift_dir(&self) -> Option<String> {
        self.swift_module.as_ref().map(|m| format!("swift/Sources/{m}"))
    }

    pub fn kotlin_dir(&self) -> Option<String> {
        self.kotlin_package.as_ref().map(|p| format!("kotlin/{}/src/main/kotlin/{}", self.ui, p.replace('.', "/")))
    }

    /// Bản cài của component trên từng đích thư viện có hỗ trợ: `(đích, tệp, ký hiệu)`.
    fn targets(&self, s: &Spec) -> Vec<(&'static str, String, String)> {
        let symbol = format!("{}{}", self.symbol_prefix, s.name);
        let mut out = Vec::new();
        if let Some(dir) = self.swift_dir() {
            out.push(("swift", format!("{dir}/{}.swift", s.name), symbol.clone()));
        }
        if let Some(dir) = self.kotlin_dir() {
            out.push(("kotlin", format!("{dir}/{}.kt", s.name), symbol));
        }
        if self.desktop {
            // `box` là từ khoá của Rust
            let function = if s.name == "Box" { "box_".into() } else { snake(&s.name) };
            out.push(("rust", format!("src/desktop/{}.rs", s.name), format!("{}::desktop::{function}", self.crate_name.replace('-', "_"))));
        }
        out
    }

    pub fn manifest(&self, icons: &[&str]) -> Result<Value, String> {
        let (mut comps, mut exports) = (Map::new(), Map::new());
        for s in &self.specs {
            let mut targets = Map::new();
            targets.insert("web".into(), json!({ "sao": s.sao() }));
            for (target, file, symbol) in self.targets(s) {
                targets.insert(target.into(), json!({ "file": file, "symbol": symbol }));
            }
            comps.insert(s.key(), json!({
                "name": s.name,
                "group": s.group,
                "saoView": format!("{}.{}.{}", self.ui, s.group, s.name),
                "spec": format!("spec/components/{}/{}.json", s.group, s.name),
                "targets": targets
            }));
            if s.json["exportRoot"] == true && exports.insert(s.name.clone(), Value::String(s.key())).is_some() {
                return Err(format!("hai component cùng xuất tên `{}` ở gốc: bỏ `exportRoot` của một bên", s.name));
            }
        }
        let mut m = Map::new();
        m.insert("specVersion".into(), json!(1));
        m.insert("library".into(), json!(self.ui));
        m.insert("crate".into(), json!(self.crate_name));
        m.insert("version".into(), json!(self.version));
        if let (Some(module), Some(dir)) = (&self.swift_module, self.swift_dir()) {
            m.insert("swiftModule".into(), json!(module));
            m.insert("swiftSources".into(), json!(dir));
        }
        if let Some(package) = &self.kotlin_package {
            m.insert("kotlinPackage".into(), json!(package));
            m.insert("kotlinModule".into(), json!(format!("kotlin/{}", self.ui)));
        }
        m.insert("fonts".into(), json!(files(&self.root.join("assets/fonts"), &["ttf", "otf"]).iter().map(|n| format!("assets/fonts/{n}")).collect::<Vec<_>>()));
        m.insert("icons".into(), json!(icons));
        m.insert("layoutProps".into(), json!(LAYOUT_PROPS));
        // không có token riêng: thang khoảng cách của saola-ui
        let space = self.root.join("spec/tokens/space.json");
        m.insert("space".into(), if space.is_file() { read_json(&space)?["aliases"].clone() } else { json!({ "none": 0, "xs": 4, "sm": 8, "md": 16, "lg": 24, "xl": 32 }) });
        m.insert("components".into(), Value::Object(comps));
        m.insert("exports".into(), Value::Object(exports));
        Ok(Value::Object(m))
    }

    /// CSS gộp `sao/<crate>.css`. Thứ tự ghép là thứ tự cascade: `css-order` trong `Cargo.toml`, không khai thì theo nhóm và tên.
    /// Đã khai `css-order` thì phải đủ, để component mới không bị bỏ sót hay rơi nhầm chỗ.
    pub fn css(&self) -> Result<Option<String>, String> {
        let styled: Vec<&Spec> = self.specs.iter().filter(|s| self.root.join(s.css()).is_file()).collect();
        let ordered = if self.css_order.is_empty() {
            styled
        } else {
            if let Some(s) = styled.iter().find(|s| !self.css_order.contains(&s.name)) {
                return Err(format!("{} chưa có trong `css-order` (Cargo.toml)", s.css()));
            }
            self.css_order
                .iter()
                .map(|n| styled.iter().copied().find(|s| s.name == *n).ok_or_else(|| format!("css-order (Cargo.toml): `{n}` không có tệp CSS")))
                .collect::<Result<_, _>>()?
        };
        if ordered.is_empty() {
            return Ok(None);
        }
        let mut out = String::from("/* Generated by cargo xtask gen from sao/<group>/<Name>.css. Do not edit by hand. */\n");
        for shared in ["_fonts.css", "_tokens.css"] {
            if self.root.join("sao").join(shared).is_file() {
                out.push_str(&format!("@import './{shared}';\n"));
            }
        }
        for s in ordered {
            let css = fs::read_to_string(self.root.join(s.css())).map_err(|e| format!("{}: {e}", s.css()))?;
            out.push_str(&format!("\n/* {} */\n{}\n", s.name, css.trim_end()));
        }
        Ok(Some(out))
    }

    /// Bảng tra props/event/slot của mọi component, sinh từ spec: người viết view (và agent) đọc thay cho mã nguồn.
    pub fn reference(&self) -> String {
        let mut out = format!(
            "# {} components\n\nGenerated by `cargo xtask gen` from `spec/components`. Do not edit by hand.\nImport with `@use {}::{{ Name }}`; pass a prop as `name=\"text\"` or `:name=\"expression\"`, listen with `@event(...)` (`$event` is the value in parentheses).\n",
            self.crate_name, self.ui
        );
        let mut group = "";
        for s in &self.specs {
            let (g, name, v) = (s.group.as_str(), &s.name, &s.json);
            if g != group {
                group = g;
                out.push_str(&format!("\n## {g}\n\n| Component | Props (default; `*` required) | Events | Slots |\n|---|---|---|---|\n"));
            }
            let cell = |s: Vec<String>| if s.is_empty() { "—".to_string() } else { s.join(", ") };
            let props = v["props"].as_object().into_iter().flatten().map(|(n, p)| {
                if let Some(values) = p["values"].as_array() {
                    let list: Vec<&str> = values.iter().filter_map(Value::as_str).collect();
                    return format!("`{n}` ({})", list.join("\\|"));
                }
                if let Some(keys) = p["keys"].as_object() {
                    return format!("`{n}` {{{}}}", keys.keys().cloned().collect::<Vec<_>>().join(", "));
                }
                match &p["default"] {
                    Value::Null if p["optional"] != true && p["required"] != false => format!("`{n}`*"),
                    Value::Null => format!("`{n}`"),
                    Value::String(d) if d.is_empty() => format!("`{n}`"),
                    d => format!("`{n}` = {d}"),
                }
            }).collect();
            let events = v["events"].as_object().into_iter().flatten().map(|(n, e)| match e["payload"].as_str() {
                Some(t) => format!("`{n}` ({t})"),
                None => format!("`{n}`"),
            }).collect();
            let slots = v["slots"].as_object().into_iter().flatten().map(|(n, _)| format!("`{n}`")).collect();
            out.push_str(&format!("| `{name}` | {} | {} | {} |\n", cell(props), cell(events), cell(slots)));
        }
        out
    }

    /// Mỗi spec đủ bản cài trên mọi đích, khai báo web khớp spec, tên tệp đúng cả hoa/thường.
    pub fn check(&self) -> Result<(), String> {
        let mut bad = Vec::new();
        for s in &self.specs {
            let files = std::iter::once(s.sao()).chain(self.targets(s).into_iter().map(|(_, file, _)| file));
            bad.extend(files.filter(|rel| !exact_file(&self.root.join(rel))).map(|rel| format!("{}: thiếu {rel} (tên tệp phải đúng cả hoa/thường)", s.key())));
            if let Ok(source) = fs::read_to_string(self.root.join(s.sao())) {
                bad.extend(check_declarations(&source, &s.json).into_iter().map(|m| format!("{}: {m}", s.sao())));
            }
        }
        bad.extend(case_duplicates(&self.root).into_iter().map(|d| format!("tệp trong git chỉ khác nhau hoa/thường (macOS/Windows coi là một, Linux là hai): {d}")));
        if bad.is_empty() { Ok(()) } else { Err(format!("library does not follow docs/UI_LIBRARY_STANDARD.md:\n  {}", bad.join("\n  "))) }
    }
}

/// Khai báo của bản web so với spec: ở đầu file, ngoài `<script>`; `@props` cùng tên, cùng thứ tự và cùng mặc định.
fn check_declarations(source: &str, spec: &Value) -> Vec<String> {
    let mut bad = Vec::new();
    let script = source.split_once("<script").and_then(|(_, r)| r.split_once("</script>")).map_or("", |(s, _)| s);
    for line in script.lines().map(str::trim_start) {
        if line.starts_with("import ") || ["@props", "@vars", "@state", "@computed", "@const", "@let", "@use", "@import", "@asset"].iter().any(|d| line.starts_with(d)) {
            bad.push(format!("`{}` nằm trong <script>: chuyển lên đầu file", line.split(['(', ' ']).next().unwrap_or(line)));
        }
    }
    let head = source.split("<script").next().and_then(|h| h.split("<template").next()).unwrap_or_default();
    if head.contains("@vars") || head.contains("@viewtype") {
        bad.push("dùng `@props` thay `@vars`, không viết `@viewtype`".into());
    }
    let declared: Vec<(&str, Option<&str>)> = head
        .split_once("@props(")
        .and_then(|(_, r)| r.split_once("\n)"))
        .map_or("", |(b, _)| b)
        .lines()
        .filter_map(|l| l.trim().trim_end_matches(',').split_once(':'))
        .map(|(n, rest)| (n.trim(), rest.split_once('=').map(|(_, d)| d.trim())))
        .collect();
    let props = spec["props"].as_object();
    let mut expected: Vec<&str> = props.into_iter().flatten().map(|(n, _)| n.as_str()).collect();
    if spec["layoutProps"] != false {
        expected.extend(WEB_LAYOUT_PROPS);
    }
    let names: Vec<&str> = declared.iter().map(|(n, _)| *n).collect();
    if names != expected {
        bad.push(format!("@props là ({}), theo spec phải là ({})", names.join(", "), expected.join(", ")));
        return bad;
    }
    for (name, default) in declared {
        let Some(want) = props.and_then(|p| p.get(name)).and_then(|p| p.get("default")) else { continue };
        let same = match want {
            Value::String(s) => default.is_some_and(|d| d.trim_matches(['\'', '"']) == s),
            Value::Number(n) => default.and_then(|d| d.parse::<f64>().ok()) == n.as_f64(),
            Value::Bool(b) => default == Some(if *b { "true" } else { "false" }),
            _ => true,
        };
        if !same {
            bad.push(format!("`{name}` mặc định {}, spec là {want}", default.unwrap_or("(không có)")));
        }
    }
    bad
}

fn collect_specs(root: &Path, ui: &str) -> Result<Vec<Spec>, String> {
    let base = root.join("spec/components");
    let mut groups: Vec<PathBuf> = fs::read_dir(&base).map_err(|e| format!("{}: {e}", base.display()))?.flatten().map(|e| e.path()).filter(|p| p.is_dir()).collect();
    groups.sort();
    let mut out = Vec::new();
    for dir in groups {
        let group = dir.file_name().unwrap().to_string_lossy().to_string();
        for file in files(&dir, &["json"]) {
            let json = read_json(&dir.join(&file))?;
            let name = file.trim_end_matches(".json").to_string();
            let path = format!("{ui}::{group}::{name}");
            if json["name"] != name.as_str() || json["path"] != path.as_str() {
                return Err(format!("spec/components/{group}/{file}: phải có name \"{name}\" và path \"{path}\""));
            }
            out.push(Spec { group: group.clone(), name, json });
        }
    }
    Ok(out)
}

/// Tên tệp trong `dir` có một trong các đuôi, đã xếp; thư mục không có thì rỗng.
fn files(dir: &Path, extensions: &[&str]) -> Vec<String> {
    let mut out: Vec<String> = fs::read_dir(dir)
        .into_iter()
        .flatten()
        .flatten()
        .filter(|e| e.path().extension().and_then(|x| x.to_str()).is_some_and(|x| extensions.contains(&x)))
        .map(|e| e.file_name().to_string_lossy().to_string())
        .collect();
    out.sort();
    out
}

pub fn read_json(path: &Path) -> Result<Value, String> {
    let raw = fs::read_to_string(path).map_err(|e| format!("{}: {e}", path.display()))?;
    serde_json::from_str(&raw).map_err(|e| format!("{}: {e}", path.display()))
}

pub fn kebab(s: &str) -> String {
    let mut out = String::new();
    for (i, c) in s.chars().enumerate() {
        if c.is_ascii_uppercase() {
            if i > 0 {
                out.push('-');
            }
            out.push(c.to_ascii_lowercase());
        } else {
            out.push(c);
        }
    }
    out
}

fn snake(s: &str) -> String {
    kebab(s).replace('-', "_")
}

/// Tệp tồn tại với đúng tên này, kể cả hoa/thường: trên macOS/Windows `is_file()` vẫn đúng với `button.sao` khi tệp là
/// `Button.sao`, nên phải so với tên thật trong thư mục.
fn exact_file(path: &Path) -> bool {
    let (Some(dir), Some(name)) = (path.parent(), path.file_name()) else { return false };
    fs::read_dir(dir).is_ok_and(|rd| rd.flatten().any(|e| e.file_name() == name && e.path().is_file()))
}

/// Đường dẫn trong chỉ mục git trùng nhau khi bỏ qua hoa/thường. Đổi tên chỉ khác hoa/thường trên macOS hay để lại cả bản cũ
/// lẫn bản mới trong git; máy Linux checkout ra hai tệp. Không có git thì bỏ qua.
fn case_duplicates(root: &Path) -> Vec<String> {
    let Ok(out) = std::process::Command::new("git").arg("-C").arg(root).args(["ls-files", "-z"]).output() else { return Vec::new() };
    if !out.status.success() {
        return Vec::new();
    }
    let mut seen: BTreeMap<String, Vec<String>> = BTreeMap::new();
    for p in String::from_utf8_lossy(&out.stdout).split('\0').filter(|p| !p.is_empty()) {
        seen.entry(p.to_lowercase()).or_default().push(p.to_string());
    }
    seen.into_values().filter(|v| v.len() > 1).map(|v| v.join(" ↔ ")).collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn declarations_must_match_spec() {
        let spec = json!({ "props": { "label": { "default": "Lưu: x" }, "size": { "default": 1.0 } }, "layoutProps": false });
        let ok = "@props(\n    label: string = 'Lưu: x',\n    size: number = 1\n)\n\n<template></template>";
        assert!(check_declarations(ok, &spec).is_empty(), "{:?}", check_declarations(ok, &spec));
        assert!(check_declarations(&ok.replace("= 1\n", "= 2\n"), &spec)[0].contains("mặc định 2"));
        assert!(check_declarations(&ok.replace("label", "text"), &spec)[0].contains("theo spec phải là (label, size)"));
        assert!(check_declarations("<script setup>\n    @state(a: number = 0)\n</script>\n<template></template>", &json!({ "layoutProps": false }))[0].contains("đầu file"));
    }
}
