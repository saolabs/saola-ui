# Đặc tả thuật toán bố cục `Row` / `Stack` (§6.1)

Mọi nền tảng (Web CSS flex từ compiler/component, SwiftUI `SUIFlexLayout: Layout`, Jetpack Compose `SUIFlexLayout`, Rust `saola_ui::layout_algo`) cài đặt **cùng một thuật toán chia chỗ hai lượt**, sai số cho phép `<= 0.5 px/pt/dp`.

## 1. Dữ liệu đầu vào

Cha có:
- `axis`: `horizontal` (`Row`) hoặc `vertical` (`Stack`)
- `mainSize`: kích thước khả dụng dọc trục chính (có thể vô hạn khi nằm trong `ScrollView` theo trục đó)
- `crossSize`: kích thước khả dụng dọc trục phụ (có thể vô hạn)
- `padding`: `(top, end, bottom, start)`
- `gap`: khoảng cách giữa hai con liên tiếp (`>= 0`)
- `align`: `start | center | end | stretch` (trục phụ)
- `justify`: `start | center | end | between | around | evenly` (trục chính)

Mỗi con `i` (`0..n`) có:
- `margin`: `(top, end, bottom, start)`
- `mainSpec`: `Fixed(px) | Percent(p) | Hug | Fill`
- `crossSpec`: `Fixed(px) | Percent(p) | Hug | Fill`
- `minMain`, `maxMain` (mặc định `0` và `+∞`)
- `minCross`, `maxCross` (mặc định `0` và `+∞`)
- `grow` (`>= 0`; nếu `mainSpec == Fill` và `grow == 0`, dùng `grow = 1`)
- `shrink` (`>= 0`, mặc định `1`)
- `alignSelf`: `Option<start | center | end | stretch>`
- `order`: `i32` (mặc định `0`, sắp ổn định trước khi tính)
- `hidden`: `bool` (khi `true`: không chiếm chỗ, không tính `gap`)

## 2. Lượt 1: Đo kích thước cơ sở (basis)

1. Lọc các con có `hidden == false`, sắp ổn định theo `order`. Gọi số con hiển thị là `m`. Nếu `m == 0`, kích thước cha là `(paddingStart + paddingEnd, paddingTop + paddingBottom)`.
2. Trừ padding của cha để có `innerMain` và `innerCross`.
3. Với mỗi con `i`:
   - `basis_i`:
     - `Fixed(v)` → `v`
     - `Percent(p)` (khi `innerMain` hữu hạn) → `innerMain * p / 100.0`
     - `Fill` → `0.0` (chờ Lượt 2)
     - `Hug` → đo kích thước nội tại dọc trục chính với ràng buộc trục phụ (nếu `crossSpec` là `Fixed(c)` hoặc `stretch`, truyền `c` trừ margin).
   - Kẹp `basis_i` trong `[minMain_i, maxMain_i]`.
   - Phần chiếm trục chính của con `i` là `basis_i + marginMainStart_i + marginMainEnd_i`.

## 3. Lượt 2: Phân phối phần dư (grow) hoặc co lại (shrink)

Đặt `totalGap = gap * max(0, m - 1)`.
Đặt `usedMain = totalGap + sum(basis_i + marginMain_i)`.
Đặt `remaining = innerMain - usedMain` (khi `innerMain` hữu hạn).

### Trường hợp A: `remaining > 0` (còn dư chỗ)
1. Tập con linh hoạt `F = { i | grow_i > 0 }`.
2. Lặp cho tới khi không còn con nào bị chạm trần `maxMain_i`:
   - `totalWeight = sum_{i in F} grow_i`. Nếu `totalWeight <= 0` hoặc `remaining <= 0`, dừng.
   - Với mỗi `i in F`: `target = basis_i + remaining * (grow_i / totalWeight)`.
   - Nếu `target > maxMain_i`: cố định `final_i = maxMain_i`, trừ `(maxMain_i - basis_i)` khỏi `remaining`, loại `i` khỏi `F`, lặp lại.
   - Ngược lại: `final_i = target`.

### Trường hợp B: `remaining < 0` (thiếu chỗ)
1. Tập con co được `S = { i | shrink_i > 0 && basis_i > minMain_i }`.
2. Lặp cho tới khi không còn con nào chạm sàn `minMain_i`:
   - `deficit = -remaining`.
   - `weighted = sum_{i in S} shrink_i * basis_i` (nếu bằng `0`, dùng `sum shrink_i`).
   - Với mỗi `i in S`: `cut = deficit * (shrink_i * basis_i / weighted)`.
   - Nếu `basis_i - cut < minMain_i`: cố định `final_i = minMain_i`, giảm `deficit` đi `(basis_i - minMain_i)`, loại `i` khỏi `S`, lặp lại.
   - Ngược lại: `final_i = basis_i - cut`.

### Trục phụ (cross) và đo lại nội dung xuống dòng
- Sau khi có `finalMain_i`, đo lại con `Hug` theo trục phụ với bề rộng/cao `finalMain_i` cố định để chữ xuống dòng đúng trước khi tràn.
- Nếu `crossSpec == Fill` hoặc (`crossSpec == Hug` khi `effectiveAlign == stretch`), đặt `finalCross_i = innerCross - marginCross_i` (kẹp trong `[minCross_i, maxCross_i]`).

## 4. Đặt toạ độ (`x, y, w, h`)

- Khi `remaining > 0` và không còn con `grow` nào tiêu hết phần dư, tính `extraGap` và `leadOffset` theo `justify`:
  - `start`: `lead = 0`, `stepGap = gap`
  - `center`: `lead = remaining / 2`, `stepGap = gap`
  - `end`: `lead = remaining`, `stepGap = gap`
  - `between`: `lead = 0`, `stepGap = gap + (m > 1 ? remaining / (m - 1) : 0)`
  - `around`: `slot = remaining / m`, `lead = slot / 2`, `stepGap = gap + slot`
  - `evenly`: `slot = remaining / (m + 1)`, `lead = slot`, `stepGap = gap + slot`
- Trục phụ đặt theo `alignSelf_i.unwrap_or(parent.align)`:
  - `start` / `stretch`: `paddingCrossStart + marginCrossStart_i`
  - `center`: `paddingCrossStart + (innerCross - marginCross_i - finalCross_i) / 2 + marginCrossStart_i`
  - `end`: `paddingCrossStart + innerCross - marginCrossEnd_i - finalCross_i`
