package dev.saola.ui

import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object SUISvgPathParser {
    private data class Token(val isCmd: Boolean, val cmd: Char, val num: Float)

    private fun tokenize(s: String): List<Token> {
        val out = ArrayList<Token>()
        var i = 0
        val n = s.length
        while (i < n) {
            val c = s[i]
            if (c.isWhitespace() || c == ',') {
                i++
                continue
            }
            if (c.isLetter() && c != 'e' && c != 'E') {
                out.add(Token(true, c, 0f))
                i++
                continue
            }
            var j = i
            if (s[j] == '-' || s[j] == '+') j++
            var sawDot = false
            while (j < n) {
                val ch = s[j]
                if (ch.isDigit()) j++
                else if (ch == '.' && !sawDot) { sawDot = true; j++ }
                else if ((ch == 'e' || ch == 'E') && j + 1 < n) {
                    j++
                    if (s[j] == '-' || s[j] == '+') j++
                } else break
            }
            val num = if (j > i) s.substring(i, j).toFloatOrNull() else null
            if (num != null) {
                out.add(Token(false, ' ', num))
                i = j
            } else {
                i++
            }
        }
        return out
    }

    fun parseToSegments(d: String, onOp: (op: String, args: FloatArray) -> Unit): Int {
        val tokens = tokenize(d)
        var i = 0
        var cmd = 'M'
        var cx = 0f
        var cy = 0f
        var sx = 0f
        var sy = 0f
        var lastCtrlX: Float? = null
        var lastCtrlY: Float? = null
        var count = 0

        fun next(): Float? {
            if (i >= tokens.size || tokens[i].isCmd) return null
            return tokens[i++].num
        }

        while (i < tokens.size) {
            if (tokens[i].isCmd) {
                cmd = tokens[i].cmd
                i++
            }
            when (cmd) {
                'M', 'm' -> {
                    val x = next() ?: break
                    val y = next() ?: break
                    val nx = if (cmd == 'm') cx + x else x
                    val ny = if (cmd == 'm') cy + y else y
                    onOp("M", floatArrayOf(nx, ny))
                    cx = nx; cy = ny; sx = nx; sy = ny
                    lastCtrlX = null; lastCtrlY = null
                    cmd = if (cmd == 'm') 'l' else 'L'
                    count++
                }
                'L', 'l' -> {
                    val x = next() ?: break
                    val y = next() ?: break
                    val nx = if (cmd == 'l') cx + x else x
                    val ny = if (cmd == 'l') cy + y else y
                    onOp("L", floatArrayOf(nx, ny))
                    cx = nx; cy = ny
                    lastCtrlX = null; lastCtrlY = null
                    count++
                }
                'H', 'h' -> {
                    val x = next() ?: break
                    val nx = if (cmd == 'h') cx + x else x
                    onOp("L", floatArrayOf(nx, cy))
                    cx = nx
                    lastCtrlX = null; lastCtrlY = null
                    count++
                }
                'V', 'v' -> {
                    val y = next() ?: break
                    val ny = if (cmd == 'v') cy + y else y
                    onOp("L", floatArrayOf(cx, ny))
                    cy = ny
                    lastCtrlX = null; lastCtrlY = null
                    count++
                }
                'C', 'c' -> {
                    val x1 = next() ?: break; val y1 = next() ?: break
                    val x2 = next() ?: break; val y2 = next() ?: break
                    val x = next() ?: break; val y = next() ?: break
                    val rel = cmd == 'c'
                    val ax1 = if (rel) cx + x1 else x1; val ay1 = if (rel) cy + y1 else y1
                    val ax2 = if (rel) cx + x2 else x2; val ay2 = if (rel) cy + y2 else y2
                    val ax = if (rel) cx + x else x; val ay = if (rel) cy + y else y
                    onOp("C", floatArrayOf(ax1, ay1, ax2, ay2, ax, ay))
                    lastCtrlX = ax2; lastCtrlY = ay2; cx = ax; cy = ay
                    count++
                }
                'S', 's' -> {
                    val x2 = next() ?: break; val y2 = next() ?: break
                    val x = next() ?: break; val y = next() ?: break
                    val rel = cmd == 's'
                    val ax1 = lastCtrlX?.let { 2 * cx - it } ?: cx
                    val ay1 = lastCtrlY?.let { 2 * cy - it } ?: cy
                    val ax2 = if (rel) cx + x2 else x2; val ay2 = if (rel) cy + y2 else y2
                    val ax = if (rel) cx + x else x; val ay = if (rel) cy + y else y
                    onOp("C", floatArrayOf(ax1, ay1, ax2, ay2, ax, ay))
                    lastCtrlX = ax2; lastCtrlY = ay2; cx = ax; cy = ay
                    count++
                }
                'Q', 'q' -> {
                    val x1 = next() ?: break; val y1 = next() ?: break
                    val x = next() ?: break; val y = next() ?: break
                    val rel = cmd == 'q'
                    val ax1 = if (rel) cx + x1 else x1; val ay1 = if (rel) cy + y1 else y1
                    val ax = if (rel) cx + x else x; val ay = if (rel) cy + y else y
                    onOp("Q", floatArrayOf(ax1, ay1, ax, ay))
                    lastCtrlX = ax1; lastCtrlY = ay1; cx = ax; cy = ay
                    count++
                }
                'T', 't' -> {
                    val x = next() ?: break; val y = next() ?: break
                    val rel = cmd == 't'
                    val ax1 = lastCtrlX?.let { 2 * cx - it } ?: cx
                    val ay1 = lastCtrlY?.let { 2 * cy - it } ?: cy
                    val ax = if (rel) cx + x else x; val ay = if (rel) cy + y else y
                    onOp("Q", floatArrayOf(ax1, ay1, ax, ay))
                    lastCtrlX = ax1; lastCtrlY = ay1; cx = ax; cy = ay
                    count++
                }
                'A', 'a' -> {
                    val rx = next() ?: break; val ry = next() ?: break
                    val rot = next() ?: break
                    val large = (next() ?: break) != 0f
                    val sweep = (next() ?: break) != 0f
                    val x = next() ?: break; val y = next() ?: break
                    val ax = if (cmd == 'a') cx + x else x
                    val ay = if (cmd == 'a') cy + y else y
                    arcToBeziers(cx, cy, ax, ay, rx, ry, rot, large, sweep) { c1x, c1y, c2x, c2y, px, py ->
                        onOp("C", floatArrayOf(c1x, c1y, c2x, c2y, px, py))
                    }
                    cx = ax; cy = ay; lastCtrlX = null; lastCtrlY = null
                    count++
                }
                'Z', 'z' -> {
                    onOp("Z", floatArrayOf())
                    cx = sx; cy = sy; lastCtrlX = null; lastCtrlY = null
                    count++
                }
                else -> i++
            }
        }
        return count
    }

    fun buildComposePath(d: String): Path {
        val path = Path()
        parseToSegments(d) { op, args ->
            when (op) {
                "M" -> path.moveTo(args[0], args[1])
                "L" -> path.lineTo(args[0], args[1])
                "C" -> path.cubicTo(args[0], args[1], args[2], args[3], args[4], args[5])
                "Q" -> path.quadraticTo(args[0], args[1], args[2], args[3])
                "Z" -> path.close()
            }
        }
        return path
    }

    private fun arcToBeziers(
        x1: Float, y1: Float, x2: Float, y2: Float,
        rawRx: Float, rawRy: Float, rotDeg: Float, largeArc: Boolean, sweep: Boolean,
        emitCubic: (Float, Float, Float, Float, Float, Float) -> Unit,
    ) {
        if (x1 == x2 && y1 == y2) return
        var rx = abs(rawRx).toDouble()
        var ry = abs(rawRy).toDouble()
        if (rx < 1e-6 || ry < 1e-6) {
            emitCubic(x1, y1, x2, y2, x2, y2)
            return
        }
        val phi = rotDeg * PI / 180.0
        val cosPhi = cos(phi)
        val sinPhi = sin(phi)
        val dx2 = (x1 - x2) / 2.0
        val dy2 = (y1 - y2) / 2.0
        val x1p = cosPhi * dx2 + sinPhi * dy2
        val y1p = -sinPhi * dx2 + cosPhi * dy2

        val lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry)
        if (lambda > 1.0) {
            val s = sqrt(lambda)
            rx *= s; ry *= s
        }
        val rx2 = rx * rx; val ry2 = ry * ry
        val x1p2 = x1p * x1p; val y1p2 = y1p * y1p
        val num = max(0.0, rx2 * ry2 - rx2 * y1p2 - ry2 * x1p2)
        val den = rx2 * y1p2 + ry2 * x1p2
        val coef = (if (largeArc == sweep) -1.0 else 1.0) * if (den > 1e-9) sqrt(num / den) else 0.0
        val cxp = coef * (rx * y1p / ry)
        val cyp = coef * (-(ry * x1p / rx))
        val cx = cosPhi * cxp - sinPhi * cyp + (x1 + x2) / 2.0
        val cy = sinPhi * cxp + cosPhi * cyp + (y1 + y2) / 2.0

        fun vecAngle(ux: Double, uy: Double, vx: Double, vy: Double): Double {
            val dot = ux * vx + uy * vy
            val len = max(1e-9, sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy))
            var ang = acos(max(-1.0, min(1.0, dot / len)))
            if (ux * vy - uy * vx < 0) ang = -ang
            return ang
        }

        val theta1 = vecAngle(1.0, 0.0, (x1p - cxp) / rx, (y1p - cyp) / ry)
        var dTheta = vecAngle((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry)
        if (!sweep && dTheta > 0) dTheta -= 2.0 * PI
        if (sweep && dTheta < 0) dTheta += 2.0 * PI

        val segs = max(1, ceil(abs(dTheta) / (PI / 4.0)).toInt())
        val delta = dTheta / segs
        for (seg in 0 until segs) {
            val t1 = theta1 + seg * delta
            val t2 = t1 + delta
            val alpha = (4.0 / 3.0) * tan((t2 - t1) / 4.0)
            val pAx = cos(t1); val pAy = sin(t1)
            val pBx = cos(t2); val pBy = sin(t2)
            fun mapX(x: Double, y: Double) = (cosPhi * (x * rx) - sinPhi * (y * ry) + cx).toFloat()
            fun mapY(x: Double, y: Double) = (sinPhi * (x * rx) + cosPhi * (y * ry) + cy).toFloat()
            emitCubic(
                mapX(pAx - alpha * pAy, pAy + alpha * pAx),
                mapY(pAx - alpha * pAy, pAy + alpha * pAx),
                mapX(pBx + alpha * pBy, pBy - alpha * pBx),
                mapY(pBx + alpha * pBy, pBy - alpha * pBx),
                mapX(pBx, pBy),
                mapY(pBx, pBy),
            )
        }
    }
}

@Composable
fun SUIIcon(
    name: String,
    size: Double = 24.0,
    color: String = "inherit",
    filled: Boolean = false,
    weight: Double = 2.0,
    label: String = "",
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val theme = LocalSUITheme.current
    val resolvedColor = theme.resolveColor(color, fallback = LocalContentColor.current)
    val rawPaths = SUIIconCatalog.paths[name].orEmpty()
    val a11yMod = if (label.isNotEmpty()) Modifier.semantics { contentDescription = label } else Modifier

    Canvas(
        modifier = modifier
            .suiComponentLayout(layout)
            // cha kéo giãn (Stack) không được bóp méo icon
            .wrapContentSize(androidx.compose.ui.Alignment.TopStart)
            .size(size.dp)
            .then(a11yMod)
    ) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        scale(scaleX = sx, scaleY = sy, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            for (d in rawPaths) {
                val p = SUISvgPathParser.buildComposePath(d)
                if (filled) {
                    drawPath(p, color = resolvedColor, style = Fill)
                }
                if (weight > 0.0) {
                    drawPath(
                        p,
                        color = resolvedColor,
                        style = Stroke(
                            width = weight.toFloat(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                }
            }
        }
    }
}
