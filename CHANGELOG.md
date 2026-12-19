# Changelog

## 0.2.1 - 2026-12-20

- Native: chữ gợi ý của `Composer` một dòng (Android), `Icon` không bị kéo giãn (Android), nhãn `Menu` không xuống dòng từng chữ (iOS).
- iOS: `NavBar` (cả `standard`) là viên kính lỏng không nền phía sau, kéo ngón tay để chọn tab; `Scaffold` cho nội dung cuộn luồn dưới thanh dưới.
- Web: ô nhập đổ bóng nhẹ khi rê chuột; khi đang chọn là viền 1px màu chính kèm quầng mờ thay cho viền đậm 2px.
- Ô nhập (`TextField`, `SearchField`, `Select`, `DatePicker`, `Composer`) nền trắng (`surfaceContainerLowest`) thay cho nền xám nhạt.
- Web: `CodeBlock` đổi được màu nền qua biến CSS `--sui-code-bg`.
- Component `Shortcut`; NavRail/NavItem `compact`; Avatar `shape`; ListItem `variant="outlined"`, `lines`; SectionHeader `actionLabel`; Composer slot `trailing` và prop `sendIcon`; Menu hiện `icon` cạnh chữ; icon mới (palette, briefcase, globe, gauge…).
- New components on all four targets (76 in total): `MediaCard`, `MiniPlayer`, `Table` / `TableRow` / `TableCell`, `Hero`, `Footer`, `CodeBlock`, `TypingIndicator`.
- New icons: `play`, `pause`, `skip-next`, `copy`.
- On desktop (GTK/WinUI) the new components are plain layouts: no artwork images, no progress line, no copy button, static typing dots.

## 0.2.0 - 2026-12-19

- Inputs (`TextField`, `SearchField`, `Select`, `DatePicker`, `Composer`) are outlined on a surface background instead of grey filled (they read as disabled), and focus draws a single ring even when the app styles `:focus-visible` globally.
- New components on all four targets: `Tabs`, `TabItem`, `Pagination`, `Banner`, `EmptyState`, `Stat` (67 in total).
- `resources/COMPONENTS.md`: generated reference of props, events and slots.

## 0.1.0 - 2026-12-19

- SwiftUI and Compose layout matches the web: no squeezed or clipped text, no overlapping navigation items, buttons do not wrap; Android NavBar and Segment crashes fixed.

- Initial Phase U0 foundation: design tokens, Be Vietnam Pro font bundle, SVG icons, component specs, `xtask` generator/checker, and multi-target implementations (`Theme`, `Text`, `Strong`, `Em`, `Icon`, `Image`, `Surface`, `Box`, `Stack`, `Row`, `Divider`, `Spacer`, `Button`, `Link`).
