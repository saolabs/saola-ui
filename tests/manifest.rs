use saola_ui::{SPEC_VERSION, manifest_path, resources_dir};
use serde_json::Value;
use std::collections::BTreeSet;
use std::fs;
use std::path::PathBuf;

fn root() -> PathBuf {
    PathBuf::from(env!("CARGO_MANIFEST_DIR"))
}

#[test]
fn manifest_and_four_targets_stay_in_sync() {
    assert_eq!(SPEC_VERSION, 1);
    let mpath = manifest_path();
    assert!(mpath.exists(), "manifest missing: {}", mpath.display());
    let manifest: Value = serde_json::from_str(&fs::read_to_string(&mpath).unwrap()).unwrap();
    assert_eq!(manifest["specVersion"], 1);
    assert_eq!(manifest["library"], "saolaui");

    let components = manifest["components"].as_object().unwrap();
    let spec_dir = resources_dir().join("spec/components");
    let mut spec_names = BTreeSet::new();
    for group_entry in fs::read_dir(&spec_dir).unwrap() {
        let group = group_entry.unwrap().path();
        if !group.is_dir() {
            continue;
        }
        let gname = group.file_name().unwrap().to_str().unwrap().to_string();
        for comp_entry in fs::read_dir(&group).unwrap() {
            let p = comp_entry.unwrap().path();
            if p.extension().and_then(|s| s.to_str()) != Some("json") {
                continue;
            }
            let cname = p.file_stem().unwrap().to_str().unwrap().to_string();
            let qual = format!("{gname}::{cname}");
            spec_names.insert(qual.clone());
            let entry = &components[&qual];
            assert!(
                entry.is_object(),
                "component `{qual}` missing from resources/saola-ui.json"
            );
            let web_sao = resources_dir().join(entry["targets"]["web"]["sao"].as_str().unwrap());
            let swift_file = resources_dir().join(entry["targets"]["swift"]["file"].as_str().unwrap());
            let kotlin_file = resources_dir().join(entry["targets"]["kotlin"]["file"].as_str().unwrap());
            let rust_file = root().join(entry["targets"]["rust"]["file"].as_str().unwrap());
            assert!(web_sao.exists(), "missing web impl {}", web_sao.display());
            assert!(swift_file.exists(), "missing swift impl {}", swift_file.display());
            assert!(kotlin_file.exists(), "missing kotlin impl {}", kotlin_file.display());
            assert!(rust_file.exists(), "missing rust impl {}", rust_file.display());
        }
    }
    assert!(spec_names.len() >= 14, "expected >=14 specs, found {}", spec_names.len());
}

/// Mã Swift sinh ra truyền tham số theo thứ tự prop trong spec; Swift bắt buộc đúng thứ tự khai báo của `init`.
#[test]
fn swift_init_order_follows_spec_prop_order() {
    let manifest: Value = serde_json::from_str(&fs::read_to_string(manifest_path()).unwrap()).unwrap();
    for (name, entry) in manifest["components"].as_object().unwrap() {
        let (group, component) = name.split_once("::").unwrap();
        let spec = resources_dir().join(format!("spec/components/{group}/{component}.json"));
        let spec: Value = serde_json::from_str(&fs::read_to_string(spec).unwrap()).unwrap();
        let swift = fs::read_to_string(resources_dir().join(entry["targets"]["swift"]["file"].as_str().unwrap())).unwrap();
        let symbol = entry["targets"]["swift"]["symbol"].as_str().unwrap();
        let Some(start) = swift.find(&format!("struct {symbol}")) else { continue };
        let Some(init) = swift[start..].find("public init(") else { continue };
        let params = &swift[start + init..];
        let params = &params[..params.find(") {").unwrap_or(params.len())];
        let Some(props) = spec["props"].as_object() else { continue };
        let found: Vec<usize> = props.keys().filter_map(|p| params.find(&format!("{p}: "))).collect();
        assert!(found.is_sorted(), "{name}: thứ tự prop trong spec khác thứ tự `init` Swift ({symbol})");
    }
}
