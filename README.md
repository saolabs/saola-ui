# saola-ui

Cross-platform UI component library for the Saola ecosystem (`@use saolaui::…`).

One spec (`resources/spec/`), four native/web implementations:
- Web (`.sao` SSR + SPA hydration)
- iOS & macOS (SwiftUI, `SaolaUI`)
- Android (Jetpack Compose, `dev.saola.ui`)
- Linux & Windows (GTK 4 / WinUI 3 via `saola-native`)

Props, events and slots of every component: [`resources/COMPONENTS.md`](resources/COMPONENTS.md).

Design rules that use these components (language picker as `Menu caret` + `MenuItem href selected`, one adaptive `Scaffold` per context): `saola-ecosystem/docs/UI_DESIGN_RULES.md`.
