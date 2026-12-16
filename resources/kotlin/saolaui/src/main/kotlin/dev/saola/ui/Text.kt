package dev.saola.ui

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import dev.saola.kit.SaolaRouter
import dev.saola.kit.SaolaValue

sealed interface SUITextSpan {
    data class Plain(val text: String) : SUITextSpan
    data class Strong(val text: String) : SUITextSpan
    data class Em(val text: String) : SUITextSpan
    data class Link(
        val label: String,
        val to: String,
        val params: SaolaValue = SaolaValue.Null,
        val external: Boolean = false,
    ) : SUITextSpan
}

@Composable
fun SUIText(
    text: String? = null,
    spans: List<SUITextSpan>? = null,
    variant: String = "bodyMedium",
    color: String = "onSurface",
    weight: String = "",
    align: String = "start",
    maxLines: Double = 0.0,
    ellipsis: Boolean = false,
    selectable: Boolean = false,
    tabularNums: Boolean = false,
    layout: SUILayoutProps = SUILayoutProps.Default,
    modifier: Modifier = Modifier,
) {
    val theme = LocalSUITheme.current
    val family = SUIFont.rememberFamily()
    val spec = SUITypography.role(variant)
    val resolvedWeight = SUIFont.composeWeight(SUIFont.weightFromName(weight, spec.weight))
    val fg = theme.resolveColor(color, fallback = LocalContentColor.current)
    val uriHandler = LocalUriHandler.current

    val style = TextStyle(
        color = fg,
        fontSize = (spec.size * theme.fontScale).sp,
        lineHeight = (spec.lineHeight * theme.fontScale).sp,
        fontWeight = resolvedWeight,
        fontFamily = family,
        letterSpacing = spec.tracking.sp,
        fontFeatureSettings = if (tabularNums) "tnum" else null,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None,
        ),
    )

    val textAlign = when (align) {
        "center" -> TextAlign.Center
        "end" -> TextAlign.End
        else -> TextAlign.Start
    }
    val resolvedMaxLines = if (maxLines > 0) maxLines.toInt() else Int.MAX_VALUE
    val resolvedOverflow = if (ellipsis || maxLines > 0) TextOverflow.Ellipsis else TextOverflow.Clip
    val inFlex = LocalSUIInFlexLayout.current
    // như Swift (frame maxWidth .infinity): căn giữa/cuối cần cả bề ngang; trong khung flex thì bộ giải đã kéo giãn
    val mod = modifier.suiComponentLayout(layout).let { if (!inFlex && align != "start") it.fillMaxWidth() else it }

    val draw: @Composable () -> Unit = {
        if (spans != null) {
            val annotated: AnnotatedString = buildAnnotatedString {
                for (span in spans) {
                    when (span) {
                        is SUITextSpan.Plain -> append(span.text)
                        is SUITextSpan.Strong -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(span.text) }
                        is SUITextSpan.Em -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(span.text) }
                        is SUITextSpan.Link -> {
                            val link = LinkAnnotation.Clickable(
                                tag = span.to,
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = theme.colors.primary,
                                        textDecoration = TextDecoration.Underline,
                                        fontWeight = FontWeight.Medium,
                                    )
                                ),
                                linkInteractionListener = {
                                    if (span.external) {
                                        runCatching { uriHandler.openUri(span.to) }
                                    } else {
                                        SaolaRouter.go(span.to, span.params)
                                    }
                                },
                            )
                            withLink(link) { append(span.label) }
                        }
                    }
                }
            }
            Text(
                text = annotated,
                style = style,
                textAlign = textAlign,
                maxLines = resolvedMaxLines,
                overflow = resolvedOverflow,
                modifier = mod,
            )
        } else {
            Text(
                text = text ?: "",
                style = style,
                textAlign = textAlign,
                maxLines = resolvedMaxLines,
                overflow = resolvedOverflow,
                modifier = mod,
            )
        }
    }

    if (selectable) {
        SelectionContainer { draw() }
    } else {
        draw()
    }
}

@Composable
fun SUIStrong(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontWeight = FontWeight.Bold,
        fontFamily = SUIFont.rememberFamily(),
        modifier = modifier,
    )
}

@Composable
fun SUIEm(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontStyle = FontStyle.Italic,
        fontFamily = SUIFont.rememberFamily(),
        modifier = modifier,
    )
}
