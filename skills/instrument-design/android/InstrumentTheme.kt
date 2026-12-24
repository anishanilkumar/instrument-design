// <Project>, in the Instrument language: a machined instrument, not a glowing
// screen. Colours, faces and the 2dp rule come from the instrument-design
// starter (v3), InstrumentTheme.kt; starter.css is the same thing for the web.
//
// Departures, on purpose: <none, or each one with its reason>.
package com.example.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.app.R

/** The tokens, by their names in starter.css. android/check.sh compares the two. */
@Immutable
data class Palette(
    val ground: Color = Color(0xFF0A0E14),
    val panel: Color = Color(0xFF111823),
    val panelLit: Color = Color(0xFF16202E),
    val arc: Color = Color(0xFF3DD6F5),
    val arcDim: Color = Color(0xFF1D7F96),
    val gold: Color = Color(0xFFE8A33D),
    val alert: Color = Color(0xFFFF4D4D),
    val engrave: Color = Color(0xFF2A3543),
    val ink: Color = Color(0xFFE8F1F8),
    val inkDim: Color = Color(0xFF7C8FA3),
    val slate: Color = Color(0xFF55647A),
    val slateDim: Color = Color(0xFF3A4657),
) {
    // Semantic aliases. A project adds its own here, never at the call site.
    val stale get() = slate
    val unsent get() = gold
    val invalid get() = gold

    /** Behind a sheet: the ground at 82%, not black. */
    val scrim get() = ground.copy(alpha = 0.82f)

    /** Offline is a look, not a set of conditionals: the tokens swap all at once. */
    fun offline() = copy(arc = slate, arcDim = slateDim, gold = Color(0xFF8A7350), ink = Color(0xFFB9C4D1))

    /** The colour of a value: its state's, or ink-dim once it may be old. */
    fun value(live: Color, isStale: Boolean) = if (isStale) inkDim else live
}

@OptIn(ExperimentalTextApi::class)
val Archivo = FontFamily(
    listOf(400, 500, 600, 700).map { w ->
        Font(R.font.archivo_var, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
    }
)
val PlexMono = FontFamily(
    Font(R.font.plexmono_400, FontWeight.Normal),
    Font(R.font.plexmono_500, FontWeight.Medium),
)

/** Type roles at the phone scale. sp, so they follow the phone's text size. Nothing below 12sp. */
object Type {
    private const val TNUM = "tnum"
    val hero = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 64.sp, lineHeight = 60.sp, letterSpacing = (-0.03).em, fontFeatureSettings = TNUM)
    val major = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 32.sp, letterSpacing = (-0.03).em, fontFeatureSettings = TNUM)
    val readout = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.Medium, fontSize = 26.sp, lineHeight = 28.sp, fontFeatureSettings = TNUM)
    val headline = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 22.sp, letterSpacing = (-0.02).em, fontFeatureSettings = TNUM)
    val rowTitle = TextStyle(fontFamily = Archivo, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp, letterSpacing = (-0.01).em, fontFeatureSettings = TNUM)
    val body = TextStyle(fontFamily = Archivo, fontSize = 16.sp, lineHeight = 23.sp, fontFeatureSettings = TNUM)
    val small = TextStyle(fontFamily = Archivo, fontSize = 14.sp, lineHeight = 20.sp, fontFeatureSettings = TNUM)
    val label = TextStyle(fontFamily = PlexMono, fontWeight = FontWeight.Medium, fontSize = 13.sp, letterSpacing = 0.16.em)
    val control = TextStyle(fontFamily = PlexMono, fontWeight = FontWeight.Medium, fontSize = 13.sp, letterSpacing = 0.08.em)
    val note = TextStyle(fontFamily = PlexMono, fontSize = 13.sp, lineHeight = 18.sp)
    val stamp = TextStyle(fontFamily = PlexMono, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.08.em)
    val wordmark = TextStyle(fontFamily = PlexMono, fontWeight = FontWeight.Medium, fontSize = 16.sp, letterSpacing = 0.3.em)
}

object Dim {
    val rule = 2.dp      // never thinner
    val gap = 16.dp
    val pad = 20.dp
    val bracket = 16.dp
    val radius = 2.dp    // or 0
    val target = 48.dp   // Android's own minimum, a little over the web's 44px
}

val LocalPalette = staticCompositionLocalOf { Palette() }

@Composable
fun InstrumentTheme(offline: Boolean = false, content: @Composable () -> Unit) {
    val p = if (offline) Palette().offline() else Palette()
    // Material 3 is here for Text, Icon and the sheet. It is mapped onto the
    // tokens and squared off, so nothing stock shows through.
    val scheme = darkColorScheme(
        primary = p.arc, onPrimary = p.ground,
        primaryContainer = p.arcDim, onPrimaryContainer = p.ink,
        secondary = p.arcDim, onSecondary = p.ink,
        tertiary = p.gold, onTertiary = p.ground,
        background = p.ground, onBackground = p.ink,
        surface = p.panel, onSurface = p.ink,
        surfaceVariant = p.panelLit, onSurfaceVariant = p.inkDim,
        surfaceContainerLowest = p.ground, surfaceContainerLow = p.panel, surfaceContainer = p.panel,
        surfaceContainerHigh = p.panelLit, surfaceContainerHighest = p.panelLit,
        outline = p.engrave, outlineVariant = p.engrave,
        error = p.alert, onError = p.ground,
        scrim = p.ground,
    )
    val square = RoundedCornerShape(Dim.radius)
    CompositionLocalProvider(LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, shapes = Shapes(square, square, square, square, square), content = content)
    }
}
