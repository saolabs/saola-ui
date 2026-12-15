use std::path::PathBuf;

pub const SPEC_VERSION: u32 = 1;

pub mod icons;
pub mod layout_algo;
pub mod tokens;

#[cfg(feature = "desktop")]
pub mod desktop;

/// Returns the `resources/` directory shipped with this crate (both in workspace and from `.crate` cache).
pub fn resources_dir() -> PathBuf {
    let compiled = PathBuf::from(env!("CARGO_MANIFEST_DIR")).join("resources");
    if compiled.exists() {
        return compiled;
    }
    PathBuf::from("resources")
}

/// Returns the path to `resources/saola-ui.json`.
pub fn manifest_path() -> PathBuf {
    resources_dir().join("saola-ui.json")
}
