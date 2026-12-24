# Android: Jetpack Compose

The same instrument, in Kotlin. The rules in `SKILL.md`, `components.md`,
`patterns.md` and `layouts.md` all hold; this file is only what differs.

## Start a project

1. Copy `android/InstrumentTheme.kt`, `InstrumentParts.kt` and
   `InstrumentLayout.kt` into the app's `ui` package. Change `com.example.app`,
   fill in the header comment and rename `InstrumentTheme` for the project.
2. Copy `android/font/` into `res/font/`, and ship the licences from `fonts/`.
3. It needs Compose foundation, Material 3, ui and activity-compose. No others.
4. In the activity, before `setContent`:
   ```kotlin
   val dark = SystemBarStyle.dark(0xFF0A0E14.toInt())
   enableEdgeToEdge(statusBarStyle = dark, navigationBarStyle = dark)
   ```
   and set `android:windowBackground` to `#0A0E14`, so opening the app never
   flashes white.
5. `android/check.sh path/to/Theme.kt` compares the colours with `starter.css`.
   Run it when either changes.

## What is where

| Web | Compose |
|---|---|
| `var(--arc)` | `LocalPalette.current.arc` |
| `.instrument`, `.instrument-scroll` | `Modifier.instrument(p)`, placed before `verticalScroll` |
| `.hero`, `.readout`, `.label`, `.stamp` | `Type.hero`, `Type.readout`, `Label()`, `Stamp()` |
| `.live` with `.is-stale` | `p.value(p.arc, isStale)` |
| `data-connection="offline"` | `InstrumentTheme(offline = true)` |
| `data-expired` | `Modifier.expired(true)` |
| `.field-error`, `.form-error` | `Field(error = …)`, `ErrorNote()` |
| `<dialog class="sheet-backdrop">` | `Sheet()` |
| `.cells`, `.split`, `.list-detail` | `Cells()`, `Split()`, `ListDetail()` |

## What differs

- **Touch targets are 48dp**, Android's own minimum.
- **No ripple.** `Modifier.tap` fills with `engrave` while pressed and draws the
  arc ring for a keyboard or a remote. Never call `clickable` without it: with
  the ripple gone, nothing would show the press.
- **Material 3 is only underneath**, for `Text`, `Icon` and the sheet. Don't use
  its buttons, cards, chips, switches, app bars or snackbars. Its date and time
  pickers are fine: the theme already squares and colours them.
- **Type is in sp** and people do turn it up. Give rows a minimum height, never
  a fixed one, and look at each screen at 200% text. Put buttons, chips and tags
  in a `FlowRow`, never a `Row`, or the last ones are cut off.
- **Uppercase** labels with `uppercase()` where they are drawn, not in
  `strings.xml`, so a translation keeps its own case.
- **Fonts are TTF**: Android can't read woff2. Archivo is one variable file with
  a `Font` entry per weight. Another script gets its own face, or falls to the
  phone's; note which in the header.
- **Reduced motion** is the system's animator scale, which Compose follows.
  Don't drive motion with your own `delay` loops.
- **State**: say it to TalkBack too. `tap` takes the role; add `selected` or
  `toggleableState`, as `Chip` and `TickRow` do.
- **Back** closes the innermost thing: a sheet, then a detail, then the screen.
- **Insets**: pad with `safeDrawingPadding()` or the bars' own paddings, and let
  lists scroll under the bars with `contentPadding`.
- **Notifications** use the line icon, `arc` as the accent colour, and plain
  words. No emoji.

## Look at it without a phone

Robolectric with Roborazzi draws a screen on the JVM. Draw each screen live,
offline, empty and with an error, on a phone (`w360dp-h780dp`) and a tablet
(`w1280dp-h800dp`), and look at the pictures.
