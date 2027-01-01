use saola_ui::library_dir;
use std::fs;

/// Nút ở sát mép trái màn hình thì danh sách `Menu` phải được đẩy vào trong. `Menu.sao` đo mép phải của nút lúc mở,
/// CSS dùng số đó; hai bên chỉ nối nhau qua tên biến, lệch một bên là danh sách tràn ra ngoài mà không báo lỗi.
#[test]
fn web_menu_list_is_kept_inside_the_screen() {
    let read = |file: &str| fs::read_to_string(library_dir().join("sao").join(file)).unwrap();
    let sao = read("overlays/Menu.sao");
    let triggers = sao.lines().filter(|l| l.contains("aria-haspopup=\"menu\"")).collect::<Vec<_>>();
    assert_eq!(triggers.len(), 2);
    assert!(triggers.iter().all(|l| l.contains("@click(toggle(event))")), "nút mở nào cũng phải đo vị trí trước khi mở");
    assert!(sao.contains(":style=\"'--sui-menu-edge: ' + edge + 'px; --sui-menu-top: ' + top + 'px; --sui-menu-bottom: ' + bottom + 'px'\""));

    let css = read("saola-ui.css");
    let list = css.lines().find(|l| l.starts_with(".sui-menu__list {")).unwrap();
    assert!(list.contains("right: 0; translate: max(0px, 100% + 8px - var(--sui-menu-edge, 100vw));"), "{list}");

    // trong Scaffold, khoảng trống tính từ mép cột nội dung: tính từ mép màn hình thì cột bên che phần trái của danh sách
    assert!(sao.contains("closest('.sui-scaffold__main')") && sao.contains("setEdge(at.right - (main ? main.getBoundingClientRect().left : 0));"));
}

/// `Text maxLines="2" ellipsis`: số dòng đi từ prop sang CSS qua một biến, và `display: block` trong style sẽ làm CSS cắt dòng mất tác dụng.
#[test]
fn web_text_is_cut_at_its_line_count() {
    let read = |file: &str| fs::read_to_string(library_dir().join("sao").join(file)).unwrap();
    assert!(read("foundation/Text.sao").contains("(ellipsis && maxLines > 1 ? '; --sui-text-lines: ' + maxLines + ';' : '; display: block;')"));
    let css = read("saola-ui.css");
    let (_, rule) = css.split_once(".sui-text--ellipsis {").unwrap();
    let rule = rule.split('}').next().unwrap();
    assert!(rule.contains("display: -webkit-box;") && rule.contains("-webkit-line-clamp: var(--sui-text-lines);"), "{rule}");
}

/// Menu của một dòng mở ra ngoài khung `ListGroup`: khung mà cắt phần tràn thì menu ở dòng cuối chỉ còn một vạch.
#[test]
fn web_menu_opened_from_a_list_row_is_not_cut_by_the_list() {
    let read = |file: &str| fs::read_to_string(library_dir().join("sao").join(file)).unwrap();
    let css = read("saola-ui.css");
    let body = css.lines().find(|l| l.starts_with(".sui-list-group__body {")).unwrap();
    assert!(!body.contains("overflow"), "{body}");
    assert!(css.contains(".sui-list-group__body > :last-child { border-end-start-radius"), "dòng cuối phải tự bo góc theo khung");
    let sao = read("overlays/Menu.sao");
    assert!(sao.contains("setUp(placement === 'top' || ") && sao.contains("'sui-menu__list--top': up"), "hết chỗ phía dưới thì mở lên");
}

/// View xoá `value` sau khi gửi thì ô phải trống: thuộc tính `value` của thẻ không đổi chữ người dùng đã gõ, `@bind` thì có.
#[test]
fn web_text_field_follows_its_value() {
    let sao = fs::read_to_string(library_dir().join("sao/inputs/TextField.sao")).unwrap();
    assert_eq!(sao.matches(" @bind(value) ").count(), 2, "cả ô một dòng lẫn nhiều dòng");
}

/// Danh sách dài hơn phần màn hình còn lại phải cuộn được, mở xuống hay mở lên cũng vậy; không thì mục ở đầu nằm ngoài màn hình.
#[test]
fn web_menu_list_scrolls_when_the_screen_is_too_short() {
    let css = fs::read_to_string(library_dir().join("sao/saola-ui.css")).unwrap();
    let rule = |start: &str| css.lines().find(|l| l.starts_with(start)).unwrap();
    let list = rule(".sui-menu__list {");
    assert!(list.contains("overflow-y: auto;") && list.contains("100dvh - var(--sui-menu-bottom, 0px)"), "{list}");
    let up = rule(".sui-menu__list--top {");
    assert!(up.contains("max-height: max(160px, var(--sui-menu-top, 100dvh) - 12px);"), "{up}");
}

/// `collapse`: ở màn hẹp nhãn chỉ ẩn khỏi mắt (`display: none` thì trình đọc màn hình không còn tên nút), và nút không có icon
/// thì không được thu, vì thu xong là nút trống.
#[test]
fn web_menu_collapses_to_its_icon_and_keeps_its_name() {
    let read = |file: &str| fs::read_to_string(library_dir().join("sao").join(file)).unwrap();
    assert!(read("overlays/Menu.sao").contains("'sui-menu__trigger--collapse': collapse && icon !== 'more-vertical'"));

    let css = read("saola-ui.css");
    let (_, narrow) = css.split_once("@media (max-width: 480px) {").unwrap();
    let label = narrow.lines().find(|l| l.contains("--collapse > .sui-menu__text {")).unwrap();
    assert!(label.contains("clip-path: inset(50%)") && !label.contains("display: none"), "{label}");
}

/// Nút có nhãn: icon, nhãn và mũi tên cách đều nhau 4px như bản iOS, Android và desktop.
#[test]
fn web_menu_button_spaces_its_icon_from_its_label() {
    let css = fs::read_to_string(library_dir().join("sao/saola-ui.css")).unwrap();
    let button = css.lines().find(|l| l.starts_with(".sui-menu__trigger--text {")).unwrap();
    assert!(button.contains("gap: 4px;"), "{button}");
}

/// Phím nổi từ nút hoặc mục đang focus lên khung menu: khung phải nghe phím, và bấm nút phải focus nút (Safari không tự làm).
#[test]
fn web_menu_closes_on_escape_and_returns_focus_to_its_button() {
    let sao = fs::read_to_string(library_dir().join("sao/overlays/Menu.sao")).unwrap();
    let root = sao.lines().find(|l| l.contains("<div class=\"sui-menu ")).unwrap();
    assert!(root.contains("@keydown(onKey(event))"), "{root}");
    assert!(sao.contains("(e.currentTarget as HTMLElement).focus();"));
    let (_, on_key) = sao.split_once("function onKey(").unwrap();
    assert!(on_key.contains("'Escape'") && on_key.contains("setOpen(false);") && on_key.contains("querySelector('.sui-menu__trigger') as HTMLElement).focus();"));
}

/// Bấm một mục của `Menu` trong hàng: mục đó đã rời trang khi sự kiện lên tới `ListItem`, nên hàng phải nhìn `composedPath`, không dò từ `target`.
#[test]
fn web_list_item_ignores_presses_on_the_controls_inside_it() {
    let sao = fs::read_to_string(library_dir().join("sao/data/ListItem.sao")).unwrap();
    assert!(sao.contains("@click(tapped(event))") && sao.contains("e.composedPath()"));
}
