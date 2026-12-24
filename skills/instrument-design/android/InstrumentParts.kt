package com.example.app.ui

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The shared components, as starter.css has them. components.md and
// patterns.md have the rules; they hold here too.

// ---- Surfaces ----------------------------------------------------------------

/**
 * A raised panel with two engraved corner brackets: brackets, not boxes. For a
 * panel that scrolls, put this before verticalScroll, so the brackets stay on
 * the visible corners.
 */
fun Modifier.instrument(p: Palette, lit: Boolean = false): Modifier = this
    .background(if (lit) p.panelLit else p.panel)
    .drawBehind {
        val r = Dim.rule.toPx()
        val b = Dim.bracket.toPx()
        drawRect(p.engrave, Offset.Zero, Size(b, r))
        drawRect(p.engrave, Offset.Zero, Size(r, b))
        drawRect(p.engrave, Offset(size.width - b, size.height - r), Size(b, r))
        drawRect(p.engrave, Offset(size.width - r, size.height - b), Size(r, b))
    }

/** An engraved rule above a list item. */
fun Modifier.ruleAbove(color: Color): Modifier = drawBehind { drawRect(color, size = Size(size.width, Dim.rule.toPx())) }

/** No longer true (a departed train): the whole surface recedes. Not for stale data, which stays readable. */
fun Modifier.expired(on: Boolean): Modifier = if (on) alpha(0.34f) else this

/** A callout: a 6dp edge in its state's colour. */
@Composable
fun Verdict(head: String, detail: String, color: Color, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Column(
        modifier.fillMaxWidth().background(p.panel)
            .drawBehind { drawRect(color, size = Size(6.dp.toPx(), size.height)) }
            .padding(start = 26.dp, end = Dim.pad, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(head, style = Type.rowTitle, color = p.ink)
        Text(detail, style = Type.body, color = p.inkDim)
    }
}

// ---- Touch -------------------------------------------------------------------

/**
 * Clickable without the ripple: an engraved fill while pressed, and the arc
 * ring when a keyboard or a remote has the focus. Use it for anything tappable.
 */
@Composable
fun Modifier.tap(role: Role? = Role.Button, enabled: Boolean = true, pressedFill: Boolean = true, onClick: () -> Unit): Modifier {
    val p = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    return this
        .drawBehind {
            if (pressed && pressedFill) drawRect(p.engrave)
            if (focused) {
                val off = 3.dp.toPx() // the ring sits 2dp outside, drawn from its own middle
                drawRect(p.arc, Offset(-off, -off), Size(size.width + 2 * off, size.height + 2 * off), style = Stroke(Dim.rule.toPx()))
            }
        }
        .clickable(interaction, indication = null, enabled = enabled, role = role, onClick = onClick)
}

enum class BtnKind { Default, Primary, Quiet, Danger, Add }

@Composable
fun Btn(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: BtnKind = BtnKind.Default, enabled: Boolean = true, icon: ImageVector? = null) {
    val p = LocalPalette.current
    val fg = when (kind) {
        BtnKind.Primary -> p.ground
        BtnKind.Danger -> p.alert
        BtnKind.Quiet -> p.inkDim
        BtnKind.Add -> p.arc
        BtnKind.Default -> p.ink
    }
    val edge = when (kind) {
        BtnKind.Primary -> p.arc
        BtnKind.Danger -> p.alert
        else -> p.engrave
    }
    Row(
        modifier
            .alpha(if (enabled) 1f else 0.35f)
            .defaultMinSize(minHeight = Dim.target)
            .then(if (kind == BtnKind.Primary) Modifier.background(p.arc) else Modifier)
            .drawBehind {
                val r = Dim.rule.toPx()
                val dash = if (kind == BtnKind.Add) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())) else null
                drawRect(edge, Offset(r / 2, r / 2), Size(size.width - r, size.height - r), style = Stroke(r, pathEffect = dash))
            }
            .tap(enabled = enabled, pressedFill = kind != BtnKind.Primary, onClick = onClick)
            .padding(horizontal = Dim.pad),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(20.dp), tint = fg)
        Text(text.uppercase(), style = Type.control, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** The one job of a screen. [says] is what it does, for TalkBack. */
@Composable
fun Fab(icon: ImageVector, says: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Box(modifier.size(60.dp).background(p.arc).tap(pressedFill = false, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, says, Modifier.size(26.dp), tint = p.ground)
    }
}

/** An outlined mono toggle, arc when on. */
@Composable
fun Chip(text: String, on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Box(
        modifier
            .heightIn(min = Dim.target)
            .then(if (on) Modifier.background(p.arc) else Modifier)
            .border(Dim.rule, if (on) p.arc else p.engrave)
            .tap(pressedFill = !on, onClick = onClick)
            .semantics { selected = on }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text.uppercase(), style = Type.stamp, color = if (on) p.ground else p.inkDim, maxLines = 1)
    }
}

/** One number, up or down. [label] is the value with its unit; a side is null at its limit. */
@Composable
fun Stepper(label: String, onLess: (() -> Unit)?, onMore: (() -> Unit)?, modifier: Modifier = Modifier, less: String = "Less", more: String = "More") {
    val p = LocalPalette.current
    Row(modifier.border(Dim.rule, p.engrave), verticalAlignment = Alignment.CenterVertically) {
        StepperKey("−", less, onLess)
        // The minimum width keeps the keys still while the number changes.
        Text(label, Modifier.widthIn(min = 64.dp).padding(horizontal = 8.dp), style = Type.note, color = p.ink, textAlign = TextAlign.Center)
        StepperKey("+", more, onMore)
    }
}

@Composable
private fun StepperKey(glyph: String, says: String, onClick: (() -> Unit)?) {
    Box(
        Modifier.size(Dim.target).alpha(if (onClick == null) 0.35f else 1f)
            .tap(enabled = onClick != null) { onClick?.invoke() }
            .semantics { contentDescription = says },
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, Modifier.clearAndSetSemantics {}, style = Type.headline.copy(fontFamily = PlexMono), color = LocalPalette.current.arc)
    }
}

/** An engraved square; when on, an inset solid square fills it. No check glyph. */
@Composable
fun TickBox(on: Boolean, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Box(modifier.size(20.dp).border(Dim.rule, p.arcDim), contentAlignment = Alignment.Center) {
        if (on) Box(Modifier.size(10.dp).background(p.arc))
    }
}

/** A list row that is ticked by tapping anywhere on it. */
@Composable
fun TickRow(title: String, on: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, meta: String? = null) {
    val p = LocalPalette.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp)
            .tap(Role.Checkbox, onClick = onToggle)
            .semantics { toggleableState = ToggleableState(on) },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TickBox(on)
        Text(title, Modifier.weight(1f), style = Type.rowTitle, color = if (on) p.inkDim else p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (meta != null) Stamp(meta)
    }
}

/** "‹ All stops": the way back, mono and quiet. */
@Composable
fun BackLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.heightIn(min = Dim.target).tap(onClick = onClick), contentAlignment = Alignment.CenterStart) {
        Text("‹ ${text.uppercase()}", style = Type.control, color = LocalPalette.current.inkDim)
    }
}

// ---- Text --------------------------------------------------------------------

/** A short uppercase noun. Falls under 2:1 offline, so nothing that must be read. */
@Composable
fun Label(text: String, modifier: Modifier = Modifier, color: Color = LocalPalette.current.arcDim) {
    Text(text.uppercase(), modifier, style = Type.label, color = color)
}

/** Times and meta. */
@Composable
fun Stamp(text: String, modifier: Modifier = Modifier, color: Color = LocalPalette.current.inkDim) {
    Text(text, modifier, style = Type.stamp, color = color)
}

@Composable
fun Tag(text: String, modifier: Modifier = Modifier) {
    Text("#$text", modifier, style = Type.control.copy(letterSpacing = Type.note.letterSpacing), color = LocalPalette.current.arcDim)
}

/** Changes that are only on this phone. */
@Composable
fun Unsent(modifier: Modifier = Modifier, text: String = "Unsent") = Stamp(text.uppercase(), modifier, LocalPalette.current.unsent)

/** What went wrong and what to do about it. TalkBack reads it when it appears. */
@Composable
fun ErrorNote(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = Type.note, color = LocalPalette.current.invalid)
}

// ---- Status ------------------------------------------------------------------

/** A square dot and its word. [busy] blinks the dot, mechanically. */
@Composable
fun Status(text: String, dot: Color, modifier: Modifier = Modifier, busy: Boolean = false) {
    Row(modifier.heightIn(min = Dim.target), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).alpha(if (busy) blinkAlpha() else 1f).background(dot))
        Stamp(text.uppercase())
    }
}

/** On or off, never a smooth pulse. */
@Composable
fun blinkAlpha(): Float {
    val v by rememberInfiniteTransition(label = "blink").animateFloat(
        1f, 0.2f,
        infiniteRepeatable(keyframes { durationMillis = 900; 1f at 0; 1f at 449; 0.2f at 450; 0.2f at 899 }),
        label = "blink",
    )
    return v
}

/**
 * Sixty index ticks round a ring, [lit] of them on. The value goes in [face].
 * Stale: the lit ticks go slate and the ring breaks into dashes.
 */
@Composable
fun Dial(lit: Int, color: Color, modifier: Modifier = Modifier, stale: Boolean = false, face: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    val on = if (stale) p.stale else color
    Box(
        // The cap comes first, so a caller's fillMaxWidth fills up to it, not past it.
        Modifier.widthIn(max = 288.dp).then(modifier).aspectRatio(1f).drawBehind {
            val u = size.width / 300f // drawn on 300 units, as on the web
            for (i in 0 until 60) rotate(i * 6f) {
                drawLine(if (i < lit) on else p.engrave, Offset(150 * u, 8 * u), Offset(150 * u, (if (i % 5 == 0) 26 else 20) * u), 3 * u)
            }
            val dash = if (stale) PathEffect.dashPathEffect(floatArrayOf(10 * u, 8 * u)) else null
            drawCircle(p.engrave, 118 * u, style = Stroke(Dim.rule.toPx(), pathEffect = dash))
        },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), content = face)
    }
}

/** Progress as a row of ticks. Say the number in text beside it. */
@Composable
fun Ticks(done: Int, of: Int, modifier: Modifier = Modifier, color: Color = LocalPalette.current.arc) {
    val p = LocalPalette.current
    Row(modifier.fillMaxWidth().height(20.dp).clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(of) { Box(Modifier.weight(1f).height(20.dp).background(if (it < done) color else p.engrave)) }
    }
}

// ---- Input -------------------------------------------------------------------

/** A labelled input. [error] turns it gold and says what to do; [hint] is the same place before that. */
@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    hint: String? = null,
    error: String? = null,
    minLines: Int = 1,
    /** On a panel the field sinks to the ground, so it still reads as a recess. */
    onPanel: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val p = LocalPalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    // Focused and wrong: thicker, drawn inward, so nothing moves.
    val width: Dp = if (error != null && focused) Dim.rule * 2 else Dim.rule
    val edge = when { error != null -> p.invalid; focused -> p.arcDim; else -> p.engrave }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Stamp(label.uppercase(), Modifier.clearAndSetSemantics {})
        BasicTextField(
            value, onChange,
            Modifier.fillMaxWidth().semantics {
                contentDescription = label
                if (error != null) error(error)
            },
            textStyle = Type.body.copy(color = p.ink),
            cursorBrush = SolidColor(p.arc),
            singleLine = minLines == 1,
            minLines = minLines,
            interactionSource = interaction,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { inner ->
                Box(
                    Modifier.fillMaxWidth().heightIn(min = Dim.target)
                        .background(if (onPanel) p.ground else p.panel).border(width, edge)
                        .padding(12.dp),
                    contentAlignment = if (minLines == 1) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty()) Text(placeholder, style = Type.body, color = p.slate, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    inner()
                }
            },
        )
        when {
            error != null -> ErrorNote(error)
            hint != null -> Text(hint, style = Type.small, color = p.inkDim)
        }
    }
}

// ---- Coming and going ----------------------------------------------------------

/** Rises from the bottom over the ground. [onDismiss] covers Back, a swipe and a tap outside. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = Measure.column,
        shape = RectangleShape,
        containerColor = p.panel,
        contentColor = p.ink,
        tonalElevation = 0.dp,
        scrimColor = p.scrim,
        dragHandle = null,
    ) {
        Column(Modifier.ruleAbove(p.engrave).padding(Dim.pad), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(title, style = Type.headline, color = p.ink)
            content()
        }
    }
}

/** What just happened, and the way back. The caller takes it away after 6 seconds. */
@Composable
fun Toast(text: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Row(
        modifier.widthIn(max = 480.dp).fillMaxWidth().background(p.panelLit).border(Dim.rule, p.engrave)
            .padding(start = Dim.pad, end = 4.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, style = Type.body, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Btn(action, onAction, kind = BtnKind.Quiet)
    }
}

/** Says what is empty, with at most one action. */
@Composable
fun Empty(title: String, modifier: Modifier = Modifier, detail: String? = null, action: (@Composable () -> Unit)? = null) {
    val p = LocalPalette.current
    Column(
        modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = Dim.pad),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Label(title, color = p.slate)
        if (detail != null) Text(detail, style = Type.body, color = p.inkDim, textAlign = TextAlign.Center)
        action?.invoke()
    }
}

/** Loading: the shape of a line of text, in slate. It does not shimmer. */
@Composable
fun PlaceholderLine(fraction: Float, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(fraction).height(20.dp).background(LocalPalette.current.slateDim))
}
