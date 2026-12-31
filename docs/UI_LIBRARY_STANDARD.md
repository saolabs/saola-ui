# Chuẩn thư viện UI Saola

Thư viện UI là một cargo crate. Dự án thêm crate vào `Cargo.toml` rồi viết `@use <tiền tố>::Tên`; saola-kit, builder và compiler tìm nó qua `cargo metadata` và dùng tại chỗ, không chép tệp vào dự án. saola-ui là thư viện mẫu của chuẩn này; `cargo xtask check` kiểm các luật bên dưới.

## 1. Thư mục

Gốc crate là gốc thư viện. Mỗi thư mục gốc chỉ chứa một loại:

```
acme-ui/
  Cargo.toml          danh tính thư viện (§2)
  saola-ui.json       manifest, SINH RA; tên tệp cố định cho mọi thư viện
  COMPONENTS.md       bảng tra props/sự kiện/slot, SINH RA
  assets/             tài nguyên tĩnh, không có mã
    fonts/            *.ttf, *.otf
    icons/svg/        SVG nguồn (chỉ khi có bộ icon riêng)
  spec/
    components/<nhóm>/<Tên>.json   nguồn chuẩn của từng component
    tokens/           chỉ khi có bộ token riêng
  sao/                bản web
    <nhóm>/<Tên>.sao + <Tên>.css
    <crate>.css       CSS gộp, SINH RA
  swift/Sources/<Module>/<Tên>.swift              (nếu có bản iOS/macOS)
  kotlin/<tiền tố>/src/main/kotlin/…/<Tên>.kt     (nếu có bản Android)
  src/                crate Rust; src/desktop/<Tên>.rs là bản GTK/WinUI (nếu có)
```

- `<nhóm>` viết thường, `<Tên>` PascalCase. Một component dùng đúng một tên ở mọi đích, kể cả hoa/thường.
- Font, ảnh, icon chỉ nằm trong `assets/`. CSS trỏ tới bằng đường dẫn tương đối (`../assets/fonts/…`).
- Tệp ghi SINH RA không sửa tay: sửa nguồn rồi chạy `cargo xtask gen`.

## 2. Danh tính trong `Cargo.toml`

```toml
[package]
name = "acme-ui"
version = "0.1.0"
include = ["src/**", "assets/**", "sao/**", "spec/**", "swift/**", "kotlin/**", "saola-ui.json", "COMPONENTS.md", "README.md", "LICENSE*", "!**/.build/**", "!**/.gradle/**", "!kotlin/**/build/**"]

[package.metadata.saola]
ui = "acmeui"                # tiền tố: @use acmeui::Tag
resources = "."              # cố định
manifest = "saola-ui.json"   # cố định

[package.metadata.saola.library]
symbol-prefix = "Acme"            # AcmeTag trong Swift/Kotlin
swift-module = "AcmeUI"           # bỏ dòng này nếu không có bản SwiftUI
kotlin-package = "dev.acme.ui"    # bỏ dòng này nếu không có bản Compose
# css-order = ["Tag", "Panel"]    # chỉ khi thứ tự cascade quan trọng; đã khai thì phải đủ
```

Đích nào đã khai thì **mọi** component phải có bản cài cho đích đó. Thư viện chỉ có web là hợp lệ: dùng component của nó trong app native thì compiler báo lỗi ngay lúc build.

Hai thư viện trùng tiền tố: dự án đổi tên một bên bằng `sao.config.json` `{ "ui": { "kit": "acme-ui" } }`. View bên trong thư viện vẫn dùng tiền tố gốc.

## 3. Spec

`spec/components/<nhóm>/<Tên>.json`, theo `spec/schema/component.schema.json` của saola-ui:

```json
{
  "name": "Tag",
  "path": "acmeui::data::Tag",
  "exportRoot": true,
  "role": "text",
  "layoutProps": true,
  "props": {
    "label": { "type": "string" },
    "tone": { "type": "enum", "values": ["info", "danger"], "default": "info" }
  },
  "events": { "remove": { "payload": null } },
  "slots": {},
  "states": ["enabled"],
  "tokens": {},
  "a11y": {}
}
```

- Prop không có `default` và không `optional: true` là bắt buộc.
- Prop `object` có tập khoá cố định thì khai `keys`: `{ "surface": "color", "dark": { "surface": "color" } }`. Khoá lạ là lỗi khi `saola check` và khi biên dịch. Không khai `keys` thì nhận mọi khoá.
- `exportRoot: true` cho phép `@use acmeui::Tag` thay vì `@use acmeui::data::Tag`.
- `layoutProps: true` nhận `margin`, `width`, `fill`… Bản Swift/Kotlin khi đó có tham số `layout: SUILayoutProps`, nên crate phải phụ thuộc `saola-ui`.
- Thứ tự prop trong spec là thứ tự tham số `init` của Swift và thứ tự trong `@props`.

## 4. Khai báo trong `.sao`

```sao
@use saolaui::foundation::Icon

@props(
    label: string,
    tone: string = 'info',
    suiLayoutStyle: string = '',
    suiHidden: boolean = false,
    suiClass: string = '',
    suiStyle: string = ''
)
@state(open: boolean = false)

<script setup lang="ts">
    function remove() {
        emit('remove');
    }
</script>

<template>
    <span class="acme-tag acme-tag--{{ tone }} {{ suiClass }}" @class({ 'sui-hidden': suiHidden }) :style="suiLayoutStyle + suiStyle">{{ label }}</span>
</template>
```

- Thứ tự: `@use` → `@import` → `@props` → `@state`/`@computed` → `@const`/`@let`. Tất cả ở đầu file; `<script setup>` chỉ có hàm. Không cần hàm thì bỏ `<script>`.
- `@props` viết mỗi prop một dòng, cùng tên, thứ tự và mặc định với spec. Component có `layoutProps` thêm đúng bốn prop `sui*` ở cuối; compiler truyền chúng, người dùng không viết.
- Lớp CSS dùng tiền tố riêng (`acme-`). Màu, chữ, khoảng cách lấy từ biến `--sui-*` để theo `Theme`.
- Dùng component của thư viện khác thì khai crate đó trong `[dependencies]`.

## 5. Sinh, kiểm và phát hành

Bộ sinh nằm trong repo saola-ui và nhận thư mục của thư viện bất kỳ:

```bash
cargo xtask gen ../acme-ui
```

```bash
cargo xtask check ../acme-ui
```

`check` báo: tệp sinh ra lệch nguồn, thiếu bản cài, `@props` lệch spec, khai báo sai chỗ, tên tệp lệch hoa/thường. Đổi `version` thì chạy lại `gen` vì manifest ghi phiên bản. Khi `check` sạch:

```bash
cargo publish --dry-run
```

Dự án dùng thư viện: thêm crate vào `Cargo.toml` và nạp CSS trong `app.css`:

```css
@import '@acmeui/acme-ui.css';
```

`@use` chỉ thấy component có trong manifest, nên quên chạy `gen` thì component mới chưa dùng được.
