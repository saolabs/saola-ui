use std::path::PathBuf;

pub const SPEC_VERSION: u32 = 1;

pub mod icons;
pub mod layout_algo;
pub mod tokens;

#[cfg(feature = "desktop")]
pub mod desktop;

/// The library directory: holds `saola-ui.json`, `spec/`, `sao/`, `swift/`, `kotlin/` and `assets/` (workspace and `.crate` cache alike).
pub fn library_dir() -> PathBuf {
    let compiled = PathBuf::from(env!("CARGO_MANIFEST_DIR"));
    if compiled.exists() { compiled } else { PathBuf::from(".") }
}

/// Path to the generated manifest `saola-ui.json`.
pub fn manifest_path() -> PathBuf {
    library_dir().join("saola-ui.json")
}
