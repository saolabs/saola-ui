# Changelog

## 0.4.3 - 2027-01-01

- Sửa (web): bấm nút, menu, ô bật tắt nằm trong `ListItem` không còn kích hoạt cả hàng, giống iOS và Android.
- Sửa (web): `subtitle` dài của `MenuItem` xuống dòng, không còn bị mép danh sách cắt mất.
- Sửa (Android): chữ đặt thẳng trong `<Theme>` giữ cỡ chữ, dãn dòng, giãn chữ, độ đậm của trang như web, chỉ đổi sang họ phông của thư viện. Trước đây nó về kiểu `bodyLarge` của Material (16sp, giãn 0,5sp), nên trông thưa hơn web. `fontScale` của `Theme` vì vậy không còn phóng loại chữ này, cũng như web.

## 0.4.2 - 2027-01-01

- Sửa (web): `Text` có `ellipsis` và `maxLines` từ 2 trở lên nay cắt đúng số dòng; trước đây chữ hiện hết vì thẻ luôn là `display: block`.
- Sửa (web): danh sách `Menu` nằm trong cột nội dung của `Scaffold` không còn bị cột bên che phần trái.
- Sửa (web): menu mở từ một dòng trong `ListGroup` không còn bị khung danh sách cắt mất; hết chỗ phía dưới nút thì menu tự mở lên trên.
- Sửa (web): đổi `value` của `TextField` từ view (ví dụ xoá ô sau khi gửi) nay đổi chữ trong ô, kể cả khi người dùng đã gõ.

## 0.4.1 - 2027-01-01

- Sửa (web SSR): bọc `@slot('trailing')` của `SectionHeader` trong phần tử `<span>` và thay `Math.min`/`Math.max`/`Math.round` ở `ProgressRing` bằng phép so sánh chuẩn để biên dịch sạch sang MiniJinja SSR.

## 0.4.0 - 2027-01-01

- Thêm (mọi nền tảng): `ListGroup` (khung danh sách nhóm inset bo góc không đệm kép, hỗ trợ thu gọn `collapsible`/`open` và slot `trailing`) và `ProgressRing` (vòng tiến độ theo tỷ lệ `0..1`, tùy chỉnh `size`, `thickness`, `tone`, `label`).
- Thêm (mọi nền tảng): biến thể kính lỏng `variant="glass"` cho `IconButton` và `Fab` (dùng `.glassEffect` gốc trên iOS/macOS 26+ cho cả `Button`, `IconButton`, `Fab`).
- Thêm (mọi nền tảng): `MenuItem` hỗ trợ `subtitle` (dòng phụ) và `divider` (vạch chia nhóm trong `Menu`).
- Thêm (mọi nền tảng): `SectionHeader` thêm `collapsible`, `open` và slot `trailing`; `SearchField` thêm `shape` (`pill` | `rounded`) và slot `trailing`; `TopAppBar` thêm `subtitle`; `Card` thêm `tone` và slot `header`/`footer`; `MediaCard` thêm `variant` (`vertical` | `hero` | `horizontal`), `eyebrow` và slot `footer`; `Banner` thêm prop `icon`.

## 0.3.19 - 2026-12-31

- Thêm (iOS 26+): `NavBar` và `NavItem` đẩy danh sách mục (kèm icon `UIImage` template 24pt) lên `UITabBarController` gốc của `saola-native` (0.4.16+) để dùng hiệu ứng giọt nước kính lỏng hệ thống; `Scaffold` ẩn `bottomBar` khi mở ngăn kéo trái.
- Sửa (web): danh sách `Menu` tự cuộn khi dài hơn phần màn hình còn lại (cả khi mở xuống lẫn mở lên).

## 0.3.18 - 2026-12-31

- Sửa (web): phím Escape đóng `Menu` và trả focus về nút mở. Menu nằm trong hộp thoại thì Escape chỉ đóng menu.

## 0.3.17 - 2026-12-31

- Thêm: spec của prop nhận object khai được `keys`; `Theme` khai các khoá của `colors`. Với saola-compiler 0.0.26, gõ sai khoá (`sidebr`) là lỗi khi `saola check` và khi biên dịch; trước đây màu lặng lẽ giữ mặc định.

## 0.3.16 - 2026-12-31

- Thêm (web, iOS, macOS, Android): prop `colors` của `Theme` để dự án đặt màu riêng cho nền trang (`surface`), cột bên của `Scaffold` (`sidebar`) và `NavRail` (`rail`); nền tối đặt trong `dark`. Không truyền thì mọi thứ như cũ. Thẻ, menu, hộp thoại không đổi theo.
- Thêm (mọi nền tảng): hai vai màu `sidebar` và `rail`, mặc định bằng `surfaceContainerLow`. Dự án web đang ghi đè `--sui-color-surface-container-low` để đổi màu cột bên hoặc rail thì chuyển sang `--sui-color-sidebar`, `--sui-color-rail`.
- Thêm (iOS, Android): màu hex ba chữ số (`#fff`) như web.
- Sửa (iPad, Android màn rộng): nền cột bên của `Scaffold` (và `NavRail` trên Android) phủ cả dưới thanh trạng thái và thanh home; trước đây hở một vệt màu nền trang ở hai đầu.

## 0.3.15 - 2026-12-31

- Sửa (Android): `Select` đặt trong `Row` rộng theo nội dung như web và iOS. Trước đây nó giãn hết hàng, nên với `shrink="0"` các ô bên cạnh mất chỗ hoặc tràn khỏi màn hình.
- Sửa (Android): `Link external` với đường dẫn của site (`href('web.home.terms')`) nay mở được; trước đây bấm vào không có gì xảy ra. Cần saola-native 0.4.15 để trang đó mở bằng trình duyệt.

## 0.3.14 - 2026-12-31

- Đổi (mọi nền tảng): `Theme surface="neutral"` dùng đúng thang slate cho cả nền sáng và tối, để màn vẽ bằng saola-ui khớp màn viết tay cùng app. Nền sáng: trang `#f8fafc`; rail, cột bên, thẻ, ô nhập, menu và hộp thoại trắng; viền và vạch chia `#e2e8f0`; chữ `#0f172a`/`#475569`. Nền tối: trang `#0b1120`, thẻ `#111827`, viền `#1e293b`.
- Đổi (mọi nền tảng): `NavRail` và `NavBar` dùng nền `surfaceContainerLow` như cột bên của `Scaffold`; vạch chia lấy trọn `outlineVariant` (0.3.13 pha nhạt một nửa).
- Đổi (web, iOS, Android): `Menu`, `Modal`, `Alert`, `Loading`, danh sách của `Select` (Android) dùng nền `surfaceContainerLow`; `Card outlined` và mục đang chọn của `Segment` dùng `surfaceContainerLowest`.
- Đổi (web, iOS, Android, nền sáng có `seed`): nền mục đang chọn (`secondaryContainer`) nhạt hơn, vẫn mang màu của seed.

## 0.3.13 - 2026-12-30

- Đổi (mọi nền tảng): `Theme surface="neutral"` nền sáng có nền trang (`surface`) màu trắng, không còn ngả xám xanh.
- Đổi (web, iOS, Android): vạch chia giữa cột bên của `Scaffold` và trang nhạt đi một nửa; `NavRail` có vạch cùng độ đậm ở mép trong, vì rail, cột bên và trang nay cùng màu trắng. Viền thẻ và ô nhập giữ nguyên.
- Đổi (mọi nền tảng): `NavBar` dùng nền `surface` thay cho `surfaceContainer`; thanh thường trên web, Android và macOS có vạch chia mảnh ở mép trên. iOS vẫn là kính nổi.

## 0.3.12 - 2026-12-30

- Đổi (web, iOS, Android, nền sáng có `seed`): nền mục đang chọn (`secondaryContainer`: `NavItem`, `ListItem`, `Chip`, `TableRow`, nút `tonal`) mang rõ màu của seed. Trước đây gần như không màu, đặt trên rail xám trông như một ô xám.
- Đổi (mọi nền tảng): `Theme surface="neutral"` nền sáng có `surfaceContainerLow` màu trắng, nên cột bên của `Scaffold`, sheet, `Footer` và khối mã không còn xám.
- Đổi (mọi nền tảng): `NavRail` dùng nền `surface` như nền trang, thay cho `surfaceContainer`.

## 0.3.11 - 2026-12-29

- Sửa (iOS, Android): `Menu collapse` ở màn hẹp giữ icon cỡ 18 như web; trước đây icon to thành 24 và lấn các nút bên cạnh.
- Sửa (Android): nút `Menu` chỉ có icon rộng 48dp như web và iOS; trước đây là 40dp nên lệch hàng với nội dung cạnh nó.

## 0.3.10 - 2026-12-29

- Đổi (web, iOS, Android): `SearchField` bo tròn hẳn như `Button`, lề ngang 16px (trước là bo 12px, lề 12px), nên ô tìm đặt cạnh nút trông cùng một bộ. Cao 44px như cũ. Desktop giữ nguyên vì `Button` ở đó bo 12px.
- Sửa (web): `TopAppBar` luôn cao 64px như iOS, Android và desktop. Trước đây nội dung dài hơn cửa sổ là thanh bị ép thấp dần, tới 40px, nên các nút trên thanh nhảy chỗ theo chiều cao cửa sổ.

## 0.3.9 - 2026-12-29

- Sửa (web): `Image` không khai `placeholder` thì nền trong suốt như iOS, Android và desktop. Trước đây ảnh nền trong (logo PNG/SVG) hiện một ô xám phía sau. Cần màu nền khi ảnh đang tải thì đặt `placeholder`.
- Sửa (web): liên kết mang lớp `sui-btn` (`<a class="sui-btn sui-btn--outlined">`) cao bằng `Button` cỡ `md`. Trước đây nó chỉ cao bằng dòng chữ. `Button` giữ nguyên.

## 0.3.8 - 2026-12-29

- Sửa (Android): `Scaffold` ở màn rộng (≥ 900dp, máy tính bảng) không còn để trống cột bên và nội dung khi `rail` là một component của app: component đó giãn hết bề ngang nên phần còn lại rộng 0. `rail` nay chỉ rộng theo nội dung của nó.
- Sửa (iOS/macOS): dòng phụ của `ListItem` dài hai dòng không còn giãn cách theo khoảng dòng của trang.

## 0.3.7 - 2026-12-29

- Sửa (web): nút mở của `Menu` có cả `icon` và `label` thì biểu tượng không còn dính vào chữ: cách 4px như iOS, Android và desktop. Bề rộng nút không đổi.

## 0.3.6 - 2026-12-28

- Mới: `Menu` có prop `collapse`: ở màn hẹp (≤ 480px) nút mở chỉ còn biểu tượng, trình đọc màn hình vẫn đọc đủ nhãn. Dùng cho hàng nút không đủ chỗ cho mọi nhãn, như ô chat trên điện thoại. Có trên web, iOS và Android; desktop bỏ qua. Mặc định tắt, menu đang có giữ nguyên.
- Sửa (iOS): mục của `Menu` hiện biểu tượng `icon` như web và Android, trước đây chỉ có chữ. Mục đang chọn (`selected`) dùng dấu tích của hệ thống nên vẫn giữ được biểu tượng.

## 0.3.5 - 2026-12-28

- Sửa (web): danh sách của `Menu` không còn tràn ra ngoài mép trái màn hình khi nút mở nằm sát mép đó (nút «+» của ô chat trên điện thoại): danh sách được đẩy vào, cách mép 8px. Menu đủ chỗ giữ nguyên vị trí; iOS, Android và desktop không đổi.
- Sửa (iOS): `Scaffold`: thanh bên dài hơn màn hình không còn kéo giãn cả trang. Trước đây lịch sử đủ dài thì mở bàn phím là ô chat bị che, dù ngăn kéo đang đóng.

## 0.3.4 - 2026-12-27

- Sửa (iOS): `Scaffold`: bàn phím mở thì `bottomBar` ẩn đi như bị bàn phím phủ trên web, thay vì theo bàn phím lên che nội dung (nút gửi của ô chat). Kéo nội dung xuống thì đóng bàn phím.

## 0.3.3 - 2026-12-26

- Sửa (iOS): `TextField`, `SearchField`, `Composer` còn có thể mất một chữ ở giữa khi gõ rất nhanh lúc máy bận. Ba ô nay dùng chung `SaolaTextInput` của saola-native thay cho lớp vá riêng. Cần `saola-native` 0.4.6.

## 0.3.2 - 2026-12-26

- iOS/macOS: `TextField`, `SearchField`, `Composer` không còn mất ký tự cuối khi gõ nhanh. SwiftUI bỏ sót phím tới giữa lúc đang vẽ: `onInput` nay gọi ngay lúc gõ thay vì qua `onChange` (và không gọi khi `value` được đặt từ ngoài); trên iOS ô còn đối chiếu với chữ thật trong ô.

## 0.3.1 - 2026-12-26

- Web: nhãn `NavItem` giữ một dòng (quá dài thì «…») như iOS/Android; trong `NavBar` ô bỏ lề ngang để nhãn vừa màn 320px.
- Web: `ListItem` bo góc cỡ `md` thay vì tròn hẳn, để nền khi rê chuột khớp với khung.

## 0.3.0 - 2026-12-24

- **Đổi cấu trúc:** bỏ `resources/`. Font và icon ở `assets/`; `spec/`, `sao/`, `swift/`, `kotlin/`, `saola-ui.json`, `COMPONENTS.md` ở gốc crate (`[package.metadata.saola] resources = "."`). Script tự ghép `<crate>/resources` phải đọc khoá `resources` trong metadata. `@import '@saolaui/saola-ui.css'` không đổi.
- `saola_ui::resources_dir()` đổi thành `library_dir()`.
- Chuẩn thư viện UI cho bên thứ ba: `docs/UI_LIBRARY_STANDARD.md`; `cargo xtask gen|check [thư mục]` chạy được cho thư viện khác, tên module/package/tiền tố và thứ tự CSS khai trong `Cargo.toml`.
- `cargo xtask check` so `@props` với spec (tên, thứ tự, mặc định) và bắt khai báo nằm trong `<script>`; chín component đã chuyển khai báo lên đầu file.
- Android: `Theme` đưa font của thư viện và `fontScale` vào bảng chữ Material3, nên chữ trong `Button`, hộp chọn ngày/giờ và chữ trần trong view dùng Be Vietnam Pro thay vì font hệ thống.
- Android: `Composer` không còn bị vùng cuộn phía trên ép thấp lại, làm cắt chữ gợi ý và méo nút gửi.
- Manifest ghi đúng phiên bản của crate (trước đây luôn là 0.1.0).

## 0.2.2 - 2026-12-22

- `WebView` (`url`, `title`; sự kiện `load`, `error`): hiện một trang web trong màn (WKWebView / Android WebView / iframe; desktop chưa có). Dùng cho trang của chính site (đăng nhập đã chuyển sang vé một lần), không dùng cho đăng nhập Google vì Google chặn WebView nhúng.
- `Banner tone="success"` (nền sáng): màu nền xanh nhạt `#d4eedd` thay xanh lá gắt `#b1ffcc`/`#92f7b8`.
- Android: nút bị khoá (`disabled`) hiện chữ mờ ở mọi biến thể (trước đây `variant="text"` vẫn giữ màu nhấn như bấm được).
- Android: `Menu` — nhãn nút giữ một dòng (cắt bằng «…»), không đẩy mất mũi tên; `TextField` không còn ghi đè chữ đang gõ bằng giá trị cũ (con trỏ nhảy).
- `Chip closable` (+ `closeLabel`, sự kiện `close`): chip gỡ được cho tệp đính kèm, bộ lọc (web, iOS, Android; desktop chưa có nút ✕).
- Web: `TextField multiline` cao dần theo nội dung như iOS/Android (`rows` là chiều cao tối thiểu, tối đa 40vh; trình duyệt chưa hỗ trợ `field-sizing` giữ nguyên).
- `Theme gradient="…"`: dải màu 135° cho `Button`/`IconButton` kiểu filled (web, iOS, Android).
- `Theme surface="neutral"`: xám ánh xanh (slate) thay cho xám không sắc độ.
- `Shortcut`: `tone="plain"` (icon không vòng tròn, cho menu lưới).
- `Banner`: `compact` (một dòng nhỏ), `closable` + `closeLabel` + sự kiện `close`.
- `Menu`: `ariaLabel` cho nút chỉ có icon.
- Native `TextField` tên đăng nhập / email: không tự sửa chữ, bàn phím Latinh/email.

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
