package com.example.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Tablets, foldables and landscape. layouts.md says which of these a screen
// should be. Each goes by the room it was given, not by the window, so it also
// works inside a pane.

object Measure {
    /** The content column, 54rem. */
    val column = 864.dp
    /** A page of reading, about 70 characters. */
    val reading = 680.dp
    /** Two small things side by side. */
    val medium = 600.dp
    /** A list beside its detail, each at a phone's width. */
    val expanded = 840.dp
    val listPane = 380.dp
}

/** Centred, and no wider than [max]. */
fun Modifier.measure(max: Dp = Measure.column): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max).fillMaxWidth()

/**
 * Side padding that holds a scrolling page to [max] while its whole width still
 * scrolls. For a LazyColumn's contentPadding.
 */
fun sidePadding(width: Dp, max: Dp = Measure.reading): Dp = maxOf(Dim.gap, (width - max) / 2)

/** Like things, as many across as fit at [min] each. For a short list; a long one wants LazyVerticalGrid with GridCells.Adaptive. */
@Composable
fun <T> Cells(items: List<T>, min: Dp, modifier: Modifier = Modifier, gap: Dp = Dim.gap, cell: @Composable (T, Modifier) -> Unit) {
    BoxWithConstraints(modifier) {
        val columns = ((maxWidth + gap) / (min + gap)).toInt().coerceAtLeast(1)
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            items.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { cell(it, Modifier.weight(1f).fillMaxHeight()) }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Two parts of one thing: side by side from [at] wide, else [first] above [second]. */
@Composable
fun Split(
    modifier: Modifier = Modifier,
    at: Dp = Measure.expanded,
    firstWeight: Float = 1f,
    secondWeight: Float = 1f,
    first: @Composable ColumnScope.() -> Unit,
    second: @Composable ColumnScope.() -> Unit,
) {
    val gap = Arrangement.spacedBy(Dim.gap)
    BoxWithConstraints(modifier) {
        if (maxWidth >= at) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dim.gap * 1.5f)) {
                Column(Modifier.weight(firstWeight), verticalArrangement = gap, content = first)
                Column(Modifier.weight(secondWeight), verticalArrangement = gap, content = second)
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = gap) { first(); second() }
        }
    }
}

/**
 * A list and the thing opened from it. With room, both, an engraved rule
 * between them; without, the detail covers the list and Back closes it. What is
 * open belongs to the caller (in rememberSaveable), so turning the device never
 * loses it. [detail] is told whether it needs its own way back.
 */
@Composable
fun ListDetail(
    open: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    empty: @Composable () -> Unit = {},
    detail: @Composable (needsBack: Boolean) -> Unit,
    list: @Composable () -> Unit,
) {
    val p = LocalPalette.current
    // Keeps the list's scroll position while the detail covers it.
    val saved = rememberSaveableStateHolder()
    BoxWithConstraints(modifier.fillMaxSize().background(p.ground)) {
        val wide = maxWidth >= Measure.expanded
        BackHandler(enabled = open && !wide, onBack = onClose)
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.width(Measure.listPane).fillMaxHeight()) { saved.SaveableStateProvider("list", list) }
                Box(Modifier.width(Dim.rule).fillMaxHeight().background(p.engrave))
                Box(Modifier.weight(1f).fillMaxHeight()) { if (open) detail(false) else empty() }
            }
        } else if (open) {
            detail(true)
        } else {
            saved.SaveableStateProvider("list", list)
        }
    }
}
