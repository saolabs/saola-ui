#![recursion_limit = "256"]
//! `cargo xtask <gen|check> [thư mục thư viện]`: sinh hoặc kiểm các tệp dẫn xuất của một thư viện UI Saola.
//! Không có thư mục: chính repo này. Chuẩn cấu trúc: `docs/UI_LIBRARY_STANDARD.md`.

mod hct;
mod icons;
mod library;
mod tokens;

use std::collections::BTreeMap;
use std::fs;
use std::path::{Path, PathBuf};

use serde_json::Value;

use library::{Library, read_json};

fn main() {
    let args: Vec<String> = std::env::args().skip(1).collect();
    let cmd = args.first().map_or("check", String::as_str);
    if !matches!(cmd, "gen" | "check") || args.len() > 2 {
        eprintln!("usage: cargo xtask <gen|check> [library dir]");
        std::process::exit(2);
    }
    let root = args.get(1).map_or_else(|| Path::new(env!("CARGO_MANIFEST_DIR")).parent().expect("library root").to_path_buf(), PathBuf::from);
    if let Err(e) = run(&root, cmd == "gen") {
        eprintln!("xtask {cmd} failed: {e}");
        std::process::exit(1);
    }
}

/// Tệp sinh ra: `gen` ghi, `check` gom tên những tệp lệch nguồn.
struct Output<'a> {
    root: &'a Path,
    write: bool,
    stale: Vec<String>,
}

impl Output<'_> {
    fn put(&mut self, rel: &str, content: &str) -> Result<(), String> {
        let path = self.root.join(rel);
        if self.write {
            if let Some(p) = path.parent() {
                fs::create_dir_all(p).map_err(|e| e.to_string())?;
            }
            fs::write(&path, content).map_err(|e| format!("{}: {e}", path.display()))?;
        } else if fs::read_to_string(&path).unwrap_or_default() != content {
            self.stale.push(rel.to_string());
        }
        Ok(())
    }
}

fn run(root: &Path, write: bool) -> Result<(), String> {
    let lib = Library::open(root)?;
    let mut out = Output { root, write, stale: Vec::new() };

    // bộ token và icon riêng: thư viện dựng trên token của saola-ui thì không có hai phần này
    if root.join("spec/tokens/color.json").is_file() {
        design_tokens(&lib, &mut out)?;
    }
    let icons = if root.join("assets/icons/svg").is_dir() { icons::load_icons(root)? } else { Vec::new() };
    if !icons.is_empty() {
        out.put("sao/foundation/Icon.sao", &icons::gen_icon_sao(&icons))?;
        out.put("assets/icons/sprite.svg", &icons::gen_sprite_svg(&icons))?;
        if let Some(dir) = lib.swift_dir() {
            out.put(&format!("{dir}/Icons.swift"), &icons::gen_icons_swift(&icons))?;
        }
        if let Some(dir) = lib.kotlin_dir() {
            out.put(&format!("{dir}/Icons.kt"), &icons::gen_icons_kotlin(&icons))?;
        }
        if lib.desktop {
            out.put("src/icons.rs", &icons::gen_icons_rust(&icons))?;
        }
    }

    if let Some(css) = lib.css()? {
        out.put(&format!("sao/{}.css", lib.crate_name), &css)?;
    }
    let names: Vec<&str> = icons.iter().map(|i| i.name.as_str()).collect();
    out.put("saola-ui.json", &(serde_json::to_string_pretty(&lib.manifest(&names)?).map_err(|e| e.to_string())? + "\n"))?;
    out.put("COMPONENTS.md", &lib.reference())?;

    if !out.stale.is_empty() {
        return Err(format!("generated files out of sync (run `cargo xtask gen`):\n  {}", out.stale.join("\n  ")));
    }
    if write { Ok(()) } else { lib.check() }
}

fn design_tokens(lib: &Library, out: &mut Output) -> Result<(), String> {
    let root = out.root;
    let mut tokens: BTreeMap<String, Value> = BTreeMap::new();
    for entry in fs::read_dir(root.join("spec/tokens")).map_err(|e| e.to_string())? {
        let p = entry.map_err(|e| e.to_string())?.path();
        if p.extension().and_then(|s| s.to_str()) == Some("json") {
            tokens.insert(p.file_stem().unwrap().to_string_lossy().to_string(), read_json(&p)?);
        }
    }
    let mut color = tokens.get("color").cloned().ok_or("missing color.json")?;
    let schemes = tokens::build_schemes_from_seed(&color)?;
    // `Theme.sao` (viết tay) so seed với seed mặc định để chọn bảng sinh sẵn hay bảng theo seed: phải cùng giá trị
    let default_seed = color["seed"].as_str().unwrap_or_default();
    let theme_sao = fs::read_to_string(root.join("sao/foundation/Theme.sao")).map_err(|e| format!("Theme.sao: {e}"))?;
    if theme_sao.matches(&format!("'{default_seed}'")).count() < 3 {
        return Err(format!("sao/foundation/Theme.sao phải dùng seed mặc định '{default_seed}' của color.json (mặc định prop + hai phép so)"));
    }
    tokens::verify_contrast(&schemes)?;
    color["schemes"] = schemes;
    if out.write {
        out.put("spec/tokens/color.json", &(serde_json::to_string_pretty(&color).map_err(|e| e.to_string())? + "\n"))?;
    }
    tokens.insert("color".into(), color);

    out.put("sao/_tokens.css", &tokens::gen_tokens_css(&tokens))?;
    if let Some(dir) = lib.swift_dir() {
        out.put(&format!("{dir}/Tokens.swift"), &tokens::gen_tokens_swift(&tokens)?)?;
    }
    if let Some(dir) = lib.kotlin_dir() {
        out.put(&format!("{dir}/Tokens.kt"), &tokens::gen_tokens_kotlin(&tokens)?)?;
    }
    if lib.desktop {
        out.put("src/tokens.rs", &tokens::gen_tokens_rust(&tokens))?;
    }
    Ok(())
}
