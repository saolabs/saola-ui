# saola-ui

Cross-platform UI component library for the Saola ecosystem (`@use saolaui::…`).

One spec (`spec/`), four native/web implementations:
- Web (`.sao` SSR + SPA hydration)
- iOS & macOS (SwiftUI, `SaolaUI`)
- Android (Jetpack Compose, `dev.saola.ui`)
- Linux & Windows (GTK 4 / WinUI 3 via `saola-native`)

Props, events and slots of every component: [`COMPONENTS.md`](COMPONENTS.md).

Design rules that use these components (language picker as `Menu caret` + `MenuItem href selected`, one adaptive `Scaffold` per context): `saola-ecosystem/docs/UI_DESIGN_RULES.md`.

## Layout

`assets/` holds fonts and icons only; code lives in `spec/`, `sao/`, `swift/`, `kotlin/` and `src/`. Generated files (`saola-ui.json`, `COMPONENTS.md`, `sao/saola-ui.css`, tokens, icons) come from `cargo xtask gen`; `cargo xtask check` verifies them and the declarations.

To publish your own UI library, follow [`docs/UI_LIBRARY_STANDARD.md`](docs/UI_LIBRARY_STANDARD.md).
