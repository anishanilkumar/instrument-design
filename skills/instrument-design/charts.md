# Charts

`charts.css` has the classes. If a data-visualisation skill is available, use it
for choosing the chart form and for checking a palette; these rules replace its
colours.

- **The number first.** A hero or readout states the answer; the chart supports it.
- **Colour keeps its meaning.** Arc is the live or primary series, gold the warm
  or second one, slate is missing or off, alert is not a series colour. A dashed
  gold line is a plan or target. "Today" is arc (`.bar-now`); the other
  days are `--arc-dim` (`.bar-rest`).
- **Fills step down, lines don't.** Bars and areas use `--c-1` / `--c-2` (the
  accents one step deeper), because a block of full-brightness arc glares on a
  panel. A single `.bar-now` is the exception: one bright bar is the point. Lines, ticks and text use the full tokens.
- **A third series** needs a new colour under the "adding a colour" rule
  (violet `#b39cff` is the precedent). Check any new set for colour-vision
  separation and 3:1 against `--panel` before using it. Past three, use small
  multiples or direct labels instead of more hues.
- **Gridlines** are `--c-grid` and may be 1 unit thick, the only hairline in the
  system. The baseline is a 2px engraved rule. Few gridlines, no chart border.
- **Axis and legend text** is mono at `--t-min` or larger, in `--ink-dim`. An
  SVG that scales with its container scales its text too, so put axis labels in
  HTML (`.chart-axis`) or size the SVG text for the smallest width.
- **Tooltip** `.tip`: `--ground` fill, engraved border, mono. **Legend** keys are
  10px squares.
- No smoothing splines, drop shadows, area gradients or entrance animations.
- **Reading a value** must work without a mouse: make each mark focusable with an
  `aria-label` that says the value ("Monday, 6.5 hours"), and show the tooltip on
  focus as well as hover.
