package dev.saola.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

sealed interface SUIDimension {
    data object Hug : SUIDimension
    data object Fill : SUIDimension
    data class Px(val value: Float) : SUIDimension
    data class Percent(val pct: Float) : SUIDimension

    companion object {
        fun parse(raw: String): SUIDimension {
            val s = raw.trim()
            if (s.isEmpty() || s == "hug" || s == "auto") return Hug
            if (s == "fill" || s == "full") return Fill
            if (s.endsWith("%")) {
                val v = s.dropLast(1).toFloatOrNull()
                if (v != null) return Percent(v)
            }
            if (s.endsWith("px")) {
                val v = s.dropLast(2).toFloatOrNull()
                if (v != null) return Px(v)
            }
            s.toFloatOrNull()?.let { return Px(it) }
            val sp = SUISpace.parsePx(s)
            if (sp > 0f || s == "none" || s == "0") return Px(sp)
            return Hug
        }
    }
}

data class SUIEdgeInsetsPx(
    val top: Float = 0f,
    val end: Float = 0f,
    val bottom: Float = 0f,
    val start: Float = 0f,
) {
    companion object {
        fun uniform(v: Float) = SUIEdgeInsetsPx(v, v, v, v)
        fun parsePadding(raw: String): SUIEdgeInsetsPx {
            val parts = raw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { SUISpace.parsePx(it) }
            return when (parts.size) {
                0 -> SUIEdgeInsetsPx()
                1 -> uniform(parts[0])
                2 -> SUIEdgeInsetsPx(parts[0], parts[1], parts[0], parts[1])
                3 -> SUIEdgeInsetsPx(parts[0], parts[1], parts[2], parts[1])
                else -> SUIEdgeInsetsPx(parts[0], parts[1], parts[2], parts[3])
            }
        }
    }
}

enum class SUIAxis { HORIZONTAL, VERTICAL }
enum class SUIAlign { START, CENTER, END, STRETCH }
enum class SUIJustify { START, CENTER, END, BETWEEN, AROUND, EVENLY }

internal fun parseAlign(raw: String?, fallback: SUIAlign): SUIAlign = when (raw?.lowercase()) {
    "start" -> SUIAlign.START
    "center" -> SUIAlign.CENTER
    "end" -> SUIAlign.END
    "stretch" -> SUIAlign.STRETCH
    else -> fallback
}

internal fun parseJustify(raw: String?, fallback: SUIJustify = SUIJustify.START): SUIJustify = when (raw?.lowercase()) {
    "start" -> SUIJustify.START
    "center" -> SUIJustify.CENTER
    "end" -> SUIJustify.END
    "between" -> SUIJustify.BETWEEN
    "around" -> SUIJustify.AROUND
    "evenly" -> SUIJustify.EVENLY
    else -> fallback
}

data class SUILayoutProps(
    val margin: Float? = null,
    val marginX: Float? = null,
    val marginY: Float? = null,
    val marginTop: Float? = null,
    val marginBottom: Float? = null,
    val marginStart: Float? = null,
    val marginEnd: Float? = null,
    val width: SUIDimension? = null,
    val height: SUIDimension? = null,
    val minWidth: Float? = null,
    val maxWidth: Float? = null,
    val minHeight: Float? = null,
    val maxHeight: Float? = null,
    val fill: Boolean = false,
    val grow: Float = 0f,
    val shrink: Float = 1f,
    val alignSelf: SUIAlign? = null,
    val span: Int? = null,
    val anchor: String? = null,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val hidden: Boolean = false,
    val order: Int = 0,
    /** Thành phần tự giãn hết bề ngang (`Select`) nhưng trong hàng ngang ôm nội dung, như web. */
    internal val hugsInRow: Boolean = false,
) {
    companion object {
        val Default = SUILayoutProps()

        fun create(
            margin: String? = null,
            marginX: String? = null,
            marginY: String? = null,
            marginTop: String? = null,
            marginBottom: String? = null,
            marginStart: String? = null,
            marginEnd: String? = null,
            width: String? = null,
            height: String? = null,
            minWidth: Double? = null,
            maxWidth: Double? = null,
            minHeight: Double? = null,
            maxHeight: Double? = null,
            fill: Boolean = false,
            grow: Double? = null,
            shrink: Double? = null,
            alignSelf: String? = null,
            span: Int? = null,
            anchor: String? = null,
            offsetX: Double = 0.0,
            offsetY: Double = 0.0,
            hidden: Boolean = false,
            order: Int = 0,
        ): SUILayoutProps = SUILayoutProps(
            margin = margin?.let { SUISpace.parsePx(it) },
            marginX = marginX?.let { SUISpace.parsePx(it) },
            marginY = marginY?.let { SUISpace.parsePx(it) },
            marginTop = marginTop?.let { SUISpace.parsePx(it) },
            marginBottom = marginBottom?.let { SUISpace.parsePx(it) },
            marginStart = marginStart?.let { SUISpace.parsePx(it) },
            marginEnd = marginEnd?.let { SUISpace.parsePx(it) },
            width = width?.let { SUIDimension.parse(it) },
            height = height?.let { SUIDimension.parse(it) },
            minWidth = minWidth?.toFloat(),
            maxWidth = maxWidth?.toFloat(),
            minHeight = minHeight?.toFloat(),
            maxHeight = maxHeight?.toFloat(),
            fill = fill,
            grow = grow?.toFloat() ?: if (fill) 1f else 0f,
            shrink = shrink?.toFloat() ?: 1f,
            alignSelf = alignSelf?.let { parseAlign(it, SUIAlign.START) },
            span = span,
            anchor = anchor,
            offsetX = offsetX.toFloat(),
            offsetY = offsetY.toFloat(),
            hidden = hidden,
            order = order,
        )
    }

    fun resolvedMargins(scale: Float = 1f): SUIEdgeInsetsPx {
        val base = margin ?: 0f
        val mx = marginX ?: base
        val my = marginY ?: base
        return SUIEdgeInsetsPx(
            top = (marginTop ?: my) * scale,
            end = (marginEnd ?: mx) * scale,
            bottom = (marginBottom ?: my) * scale,
            start = (marginStart ?: mx) * scale,
        )
    }

    fun scaled(dpScale: Float): SUILayoutProps {
        fun SUIDimension.scaledDim(): SUIDimension = when (this) {
            is SUIDimension.Px -> SUIDimension.Px(value * dpScale)
            else -> this
        }
        return copy(
            margin = margin?.times(dpScale),
            marginX = marginX?.times(dpScale),
            marginY = marginY?.times(dpScale),
            marginTop = marginTop?.times(dpScale),
            marginBottom = marginBottom?.times(dpScale),
            marginStart = marginStart?.times(dpScale),
            marginEnd = marginEnd?.times(dpScale),
            width = width?.scaledDim(),
            height = height?.scaledDim(),
            minWidth = minWidth?.times(dpScale),
            maxWidth = maxWidth?.times(dpScale),
            minHeight = minHeight?.times(dpScale),
            maxHeight = maxHeight?.times(dpScale),
            offsetX = offsetX * dpScale,
            offsetY = offsetY * dpScale,
        )
    }

    fun effectiveWidthSpec(): SUIDimension = width ?: if (fill) SUIDimension.Fill else SUIDimension.Hug
    fun effectiveHeightSpec(): SUIDimension = height ?: SUIDimension.Hug
}

val LocalSUIInFlexLayout = compositionLocalOf { false }

internal class SUILayoutParentDataModifier(val props: SUILayoutProps) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = props
}

fun Modifier.suiLayout(props: SUILayoutProps): Modifier =
    if (props == SUILayoutProps.Default) this else this.then(SUILayoutParentDataModifier(props))

@Composable
fun Modifier.suiComponentLayout(props: SUILayoutProps): Modifier {
    if (props == SUILayoutProps.Default) return this
    // hidden: bộ giải flex bỏ qua (không tính gap) nhờ parent data
    // vẫn được đặt (0×0, cắt nội dung) để Popup/Dialog neo bên trong có vị trí
    if (props.hidden) return this.size(0.dp).clipToBounds().suiLayout(props)
    if (LocalSUIInFlexLayout.current) {
        return this.suiLayout(props)
    }
    val m = props.resolvedMargins()
    var mod = this.padding(start = m.start.dp, top = m.top.dp, end = m.end.dp, bottom = m.bottom.dp)
    if (props.fill || props.width is SUIDimension.Fill) {
        mod = mod.fillMaxWidth()
    } else if (props.width is SUIDimension.Px) {
        mod = mod.width(props.width.value.dp)
    }
    if (props.height is SUIDimension.Px) {
        mod = mod.height(props.height.value.dp)
    }
    if (props.minWidth != null || props.minHeight != null || props.maxWidth != null || props.maxHeight != null) {
        mod = mod.sizeIn(
            minWidth = props.minWidth?.dp ?: Dp.Unspecified,
            minHeight = props.minHeight?.dp ?: Dp.Unspecified,
            maxWidth = props.maxWidth?.dp ?: Dp.Unspecified,
            maxHeight = props.maxHeight?.dp ?: Dp.Unspecified,
        )
    }
    if (props.offsetX != 0f || props.offsetY != 0f) {
        mod = mod.offset(x = props.offsetX.dp, y = props.offsetY.dp)
    }
    return mod
}

// MARK: - Pure Kotlin Two-Pass Solver (§6.1)

data class SUILayoutRect(val x: Float, val y: Float, val w: Float, val h: Float)

data class SUILayoutChildInput(
    val props: SUILayoutProps,
    val measure: (Float?, Float?) -> Pair<Float, Float>,
)

data class SUILayoutSolution(
    val width: Float,
    val height: Float,
    val frames: List<SUILayoutRect>,
)

fun suiSolveFlexLayout(
    axis: SUIAxis,
    availableMain: Float?,
    availableCross: Float?,
    padding: SUIEdgeInsetsPx,
    gap: Float,
    align: SUIAlign,
    justify: SUIJustify,
    children: List<SUILayoutChildInput>,
    // cỡ tối thiểu của khung (gồm padding). Mặc định = chỗ được cấp: khung lấp đầy như cỡ xác định.
    // SUIFlexLayout truyền minWidth/minHeight của Compose: khung ôm nội dung như CSS, chỉ nở khi cha ép.
    minMain: Float? = availableMain,
    minCross: Float? = availableCross,
): SUILayoutSolution {
    val padMain = if (axis == SUIAxis.HORIZONTAL) padding.start + padding.end else padding.top + padding.bottom
    val padCross = if (axis == SUIAxis.HORIZONTAL) padding.top + padding.bottom else padding.start + padding.end
    val padMainStart = if (axis == SUIAxis.HORIZONTAL) padding.start else padding.top
    val padCrossStart = if (axis == SUIAxis.HORIZONTAL) padding.top else padding.start

    val indexed = children.withIndex().filter { !it.value.props.hidden }
    val sorted = indexed.sortedWith(compareBy<IndexedValue<SUILayoutChildInput>> { it.value.props.order }.thenBy { it.index })

    val frames = MutableList(children.size) { SUILayoutRect(0f, 0f, 0f, 0f) }
    val m = sorted.size
    if (m == 0) {
        val w = if (axis == SUIAxis.HORIZONTAL) padMain else padCross
        val h = if (axis == SUIAxis.HORIZONTAL) padCross else padMain
        return SUILayoutSolution(w, h, frames)
    }

    val innerMain = availableMain?.let { max(0f, it - padMain) }
    val innerCross = availableCross?.let { max(0f, it - padCross) }

    class Item(
        val origIdx: Int,
        val props: SUILayoutProps,
        val mStart: Float,
        val mEnd: Float,
        val cStart: Float,
        val cEnd: Float,
        val crossSpec: SUIDimension,
        val minMain: Float,
        val maxMain: Float,
        val minCross: Float,
        val maxCross: Float,
        val grow: Float,
        val shrink: Float,
        val basis: Float,
        var finalMain: Float,
        var finalCross: Float,
    )

    val items = ArrayList<Item>(m)
    for (entry in sorted) {
        val p = entry.value.props
        val margin = p.resolvedMargins()
        val mStart = if (axis == SUIAxis.HORIZONTAL) margin.start else margin.top
        val mEnd = if (axis == SUIAxis.HORIZONTAL) margin.end else margin.bottom
        val cStart = if (axis == SUIAxis.HORIZONTAL) margin.top else margin.start
        val cEnd = if (axis == SUIAxis.HORIZONTAL) margin.bottom else margin.end
        val mainSpec = if (axis == SUIAxis.HORIZONTAL) p.effectiveWidthSpec() else p.effectiveHeightSpec()
        val crossSpec = if (axis == SUIAxis.HORIZONTAL) p.effectiveHeightSpec() else p.effectiveWidthSpec()
        val minMain = (if (axis == SUIAxis.HORIZONTAL) p.minWidth else p.minHeight) ?: 0f
        val maxMain = (if (axis == SUIAxis.HORIZONTAL) p.maxWidth else p.maxHeight) ?: Float.POSITIVE_INFINITY
        val minCross = (if (axis == SUIAxis.HORIZONTAL) p.minHeight else p.minWidth) ?: 0f
        val maxCross = (if (axis == SUIAxis.HORIZONTAL) p.maxHeight else p.maxWidth) ?: Float.POSITIVE_INFINITY
        val effAlign = p.alignSelf ?: align

        val crossConstraint: Float? = when (crossSpec) {
            is SUIDimension.Px -> crossSpec.value
            is SUIDimension.Percent -> innerCross?.let { it * crossSpec.pct / 100f }
            is SUIDimension.Fill -> innerCross?.let { max(0f, it - cStart - cEnd) }
            is SUIDimension.Hug -> if (effAlign == SUIAlign.STRETCH) innerCross?.let { max(0f, it - cStart - cEnd) } else null
        }

        fun measureChild(mainLimit: Float?, crossLimit: Float?): Pair<Float, Float> {
            val s = if (axis == SUIAxis.HORIZONTAL) entry.value.measure(mainLimit, crossLimit)
            else entry.value.measure(crossLimit, mainLimit)
            return if (axis == SUIAxis.HORIZONTAL) s.first to s.second else s.second to s.first
        }

        val rawBasis: Float
        val measuredCross: Float
        when (mainSpec) {
            is SUIDimension.Px -> {
                rawBasis = mainSpec.value
                measuredCross = measureChild(mainSpec.value, crossConstraint).second
            }
            is SUIDimension.Percent -> {
                if (innerMain != null) {
                    val v = innerMain * mainSpec.pct / 100f
                    rawBasis = v
                    measuredCross = measureChild(v, crossConstraint).second
                } else {
                    val s = measureChild(null, crossConstraint)
                    rawBasis = s.first
                    measuredCross = s.second
                }
            }
            is SUIDimension.Fill -> {
                rawBasis = 0f
                measuredCross = measureChild(null, crossConstraint).second
            }
            is SUIDimension.Hug -> {
                val s = measureChild(null, crossConstraint)
                rawBasis = s.first
                measuredCross = s.second
            }
        }

        val basis = rawBasis.coerceIn(minMain, maxMain)
        val effGrow = if (mainSpec == SUIDimension.Fill && p.grow == 0f) 1f else p.grow
        items.add(
            Item(
                origIdx = entry.index,
                props = p,
                mStart = mStart,
                mEnd = mEnd,
                cStart = cStart,
                cEnd = cEnd,
                crossSpec = crossSpec,
                minMain = minMain,
                maxMain = maxMain,
                minCross = minCross,
                maxCross = maxCross,
                grow = effGrow,
                shrink = p.shrink,
                basis = basis,
                finalMain = basis,
                finalCross = measuredCross,
            )
        )
    }

    val totalGap = gap * max(0, m - 1)
    val usedMain = totalGap + items.sumOf { (it.basis + it.mStart + it.mEnd).toDouble() }.toFloat()
    var remaining = (innerMain ?: usedMain) - usedMain

    if (innerMain != null && remaining > 0.0001f) {
        var active = items.indices.filter { items[it].grow > 0f && items[it].basis < items[it].maxMain }
        var rem = remaining
        while (active.isNotEmpty() && rem > 0.0001f) {
            val totalW = active.sumOf { items[it].grow.toDouble() }.toFloat()
            if (totalW <= 0f) break
            var frozeAny = false
            val nextActive = ArrayList<Int>()
            for (idx in active) {
                val item = items[idx]
                val target = item.basis + rem * (item.grow / totalW)
                if (target >= item.maxMain - 0.0001f) {
                    item.finalMain = item.maxMain
                    rem -= (item.maxMain - item.basis)
                    frozeAny = true
                } else {
                    item.finalMain = target
                    nextActive.add(idx)
                }
            }
            if (!frozeAny) {
                rem = 0f
                break
            }
            active = nextActive
        }
        remaining = max(0f, rem)
    } else if (innerMain != null && remaining < -0.0001f) {
        var deficit = -remaining
        var active = items.indices.filter { items[it].shrink > 0f && items[it].basis > items[it].minMain }
        while (active.isNotEmpty() && deficit > 0.0001f) {
            var weighted = active.sumOf { (items[it].shrink * items[it].basis).toDouble() }.toFloat()
            val useRaw = weighted <= 0.0001f
            if (useRaw) weighted = active.sumOf { items[it].shrink.toDouble() }.toFloat()
            if (weighted <= 0f) break
            var frozeAny = false
            val nextActive = ArrayList<Int>()
            for (idx in active) {
                val item = items[idx]
                val w = if (useRaw) item.shrink else item.shrink * item.basis
                val cut = deficit * (w / weighted)
                if (item.basis - cut <= item.minMain + 0.0001f) {
                    item.finalMain = item.minMain
                    deficit -= (item.basis - item.minMain)
                    frozeAny = true
                } else {
                    item.finalMain = item.basis - cut
                    nextActive.add(idx)
                }
            }
            if (!frozeAny) {
                deficit = 0f
                break
            }
            active = nextActive
        }
        remaining = 0f
    }

    var maxMeasuredCross = 0f
    for (i in items.indices) {
        val item = items[i]
        val effAlign = item.props.alignSelf ?: align
        val crossAvail = innerCross?.let { max(0f, it - item.cStart - item.cEnd) }
        val measured = if (axis == SUIAxis.HORIZONTAL) sorted[i].value.measure(item.finalMain, crossAvail)
        else sorted[i].value.measure(crossAvail, item.finalMain)
        var fc = if (axis == SUIAxis.HORIZONTAL) measured.second else measured.first
        when (val cs = item.crossSpec) {
            is SUIDimension.Px -> fc = cs.value
            is SUIDimension.Percent -> if (innerCross != null) fc = innerCross * cs.pct / 100f
            is SUIDimension.Fill -> if (innerCross != null) fc = max(0f, innerCross - item.cStart - item.cEnd)
            is SUIDimension.Hug -> if (effAlign == SUIAlign.STRETCH && innerCross != null) {
                fc = max(0f, innerCross - item.cStart - item.cEnd)
            }
        }
        fc = fc.coerceIn(item.minCross, item.maxCross)
        item.finalCross = fc
        maxMeasuredCross = max(maxMeasuredCross, fc + item.cStart + item.cEnd)
    }

    val minInnerCross = max(0f, (minCross ?: 0f) - padCross)
    val resolvedInnerCross = innerCross?.let { max(minInnerCross, min(maxMeasuredCross, it)) } ?: maxMeasuredCross
    val contentMain = totalGap + items.sumOf { (it.finalMain + it.mStart + it.mEnd).toDouble() }.toFloat()
    val minInnerMain = max(0f, (minMain ?: 0f) - padMain)
    val finalInnerMain = innerMain?.let { max(min(minInnerMain, it), min(contentMain, it)) } ?: contentMain

    val free = max(0f, finalInnerMain - contentMain)
    val lead: Float
    val stepGap: Float
    when (justify) {
        SUIJustify.START -> { lead = 0f; stepGap = gap }
        SUIJustify.CENTER -> { lead = free / 2f; stepGap = gap }
        SUIJustify.END -> { lead = free; stepGap = gap }
        SUIJustify.BETWEEN -> { lead = 0f; stepGap = gap + if (m > 1) free / (m - 1) else 0f }
        SUIJustify.AROUND -> { val slot = free / m; lead = slot / 2f; stepGap = gap + slot }
        SUIJustify.EVENLY -> { val slot = free / (m + 1); lead = slot; stepGap = gap + slot }
    }

    var cursor = padMainStart + lead
    for ((pos, item) in items.withIndex()) {
        cursor += item.mStart
        val effAlign = item.props.alignSelf ?: align
        val crossPos = when (effAlign) {
            SUIAlign.START, SUIAlign.STRETCH -> padCrossStart + item.cStart
            SUIAlign.CENTER -> padCrossStart + (resolvedInnerCross - item.cStart - item.cEnd - item.finalCross) / 2f + item.cStart
            SUIAlign.END -> padCrossStart + resolvedInnerCross - item.cEnd - item.finalCross
        }
        val rect = if (axis == SUIAxis.HORIZONTAL) {
            SUILayoutRect(cursor, crossPos, item.finalMain, item.finalCross)
        } else {
            SUILayoutRect(crossPos, cursor, item.finalCross, item.finalMain)
        }
        frames[item.origIdx] = rect
        cursor += item.finalMain + item.mEnd
        if (pos + 1 < m) cursor += stepGap
    }

    val totalW = if (axis == SUIAxis.HORIZONTAL) finalInnerMain + padMain else resolvedInnerCross + padCross
    val totalH = if (axis == SUIAxis.HORIZONTAL) resolvedInnerCross + padCross else finalInnerMain + padMain
    return SUILayoutSolution(totalW, totalH, frames)
}

@Composable
fun SUIFlexLayout(
    axis: SUIAxis,
    gapDp: Float = 0f,
    paddingDp: SUIEdgeInsetsPx = SUIEdgeInsetsPx(),
    align: SUIAlign = SUIAlign.START,
    justify: SUIJustify = SUIJustify.START,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // bộ giải flex đo mỗi con nhiều lần (dò cỡ rồi đặt cỡ cuối, như CSS flex); Layout thường ném lỗi
    // "measure() may not be called multiple times" khi cha không giới hạn trục chính (trong verticalScroll)
    @Suppress("DEPRECATION")
    androidx.compose.ui.layout.MultiMeasureLayout(content = content, modifier = modifier) { measurables, constraints ->
        val d = density
        val paddingPx = SUIEdgeInsetsPx(
            top = paddingDp.top * d,
            end = paddingDp.end * d,
            bottom = paddingDp.bottom * d,
            start = paddingDp.start * d,
        )
        val gapPx = gapDp * d
        val availMain = if (axis == SUIAxis.HORIZONTAL) {
            if (constraints.hasBoundedWidth) constraints.maxWidth.toFloat() else null
        } else {
            if (constraints.hasBoundedHeight) constraints.maxHeight.toFloat() else null
        }
        val availCross = if (axis == SUIAxis.HORIZONTAL) {
            if (constraints.hasBoundedHeight) constraints.maxHeight.toFloat() else null
        } else {
            if (constraints.hasBoundedWidth) constraints.maxWidth.toFloat() else null
        }

        val propsList = measurables.map { ((it.parentData as? SUILayoutProps) ?: SUILayoutProps.Default).scaled(d) }
        val inputs = measurables.indices.map { i ->
            SUILayoutChildInput(propsList[i]) { w, h ->
                // dò cỡ trong khung của cha khi có (vùng cuộn con không chịu chiều cao vô hạn)
                val mw = w?.roundToInt() ?: if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
                val mh = h?.roundToInt() ?: if (constraints.hasBoundedHeight) constraints.maxHeight else Int.MAX_VALUE
                // con tự giãn hết bề ngang thì đo thử ra cả hàng: lấy bề rộng nội dung
                if (axis == SUIAxis.HORIZONTAL && w == null && propsList[i].hugsInRow) {
                    val hug = min(mw, measurables[i].maxIntrinsicWidth(mh))
                    return@SUILayoutChildInput hug.toFloat() to measurables[i].measure(Constraints(hug, hug, 0, mh)).height.toFloat()
                }
                val placeable = measurables[i].measure(Constraints(0, mw, 0, mh))
                placeable.width.toFloat() to placeable.height.toFloat()
            }
        }

        val sol = suiSolveFlexLayout(
            axis = axis,
            availableMain = availMain,
            availableCross = availCross,
            padding = paddingPx,
            gap = gapPx,
            align = align,
            justify = justify,
            children = inputs,
            minMain = (if (axis == SUIAxis.HORIZONTAL) constraints.minWidth else constraints.minHeight).toFloat(),
            minCross = (if (axis == SUIAxis.HORIZONTAL) constraints.minHeight else constraints.minWidth).toFloat(),
        )

        val placeables = measurables.indices.map { i ->
            val r = sol.frames[i]
            val p = propsList[i]
            if (p.hidden) {
                measurables[i].measure(Constraints.fixed(0, 0))
            } else {
                val pw = max(0, r.w.roundToInt())
                val ph = max(0, r.h.roundToInt())
                // Không đo cố định chiều dọc: con trả Constraints.fixed thì đổi nội dung (Accordion mở/đóng) vẫn ra cỡ cũ
                // và Compose không đo lại cha. Chỉ ép khi bộ giải đã kéo giãn/co con so với chiều cao tự nhiên.
                val maxH = if (constraints.hasBoundedHeight) constraints.maxHeight else Constraints.Infinity
                val natH = measurables[i].measure(Constraints(pw, pw, 0, maxH)).height
                measurables[i].measure(Constraints(pw, pw, if (ph > natH) ph else 0, if (ph < natH) ph else maxH))
            }
        }

        val totalW = sol.width.roundToInt().coerceIn(constraints.minWidth, constraints.maxWidth)
        val totalH = sol.height.roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(totalW, totalH) {
            for (i in placeables.indices) {
                val p = propsList[i]
                if (p.hidden) placeables[i].placeRelative(0, 0)
                else {
                    val r = sol.frames[i]
                    placeables[i].placeRelative(
                        (r.x + p.offsetX).roundToInt(),
                        (r.y + p.offsetY).roundToInt(),
                    )
                }
            }
        }
    }
}
