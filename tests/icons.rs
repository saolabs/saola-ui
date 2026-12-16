use saola_ui::{manifest_path, resources_dir};
use serde_json::Value;
use std::fs;

#[test]
fn all_bundled_icons_and_fonts_exist() {
    let manifest: Value =
        serde_json::from_str(&fs::read_to_string(manifest_path()).unwrap()).unwrap();
    let icons = manifest["icons"].as_array().unwrap();
    assert_eq!(icons.len(), saola_ui::icons::ALL_ICONS.len());
    for icon in icons {
        let name = icon.as_str().unwrap();
        assert!(
            resources_dir().join(format!("icons/svg/{name}.svg")).exists(),
            "missing svg for {name}"
        );
        assert!(
            !saola_ui::icons::paths(name).is_empty(),
            "missing rust paths for {name}"
        );
    }
    let fonts = manifest["fonts"].as_array().unwrap();
    assert_eq!(fonts.len(), 8);
    for font in fonts {
        assert!(resources_dir().join(font.as_str().unwrap()).exists());
    }
}
