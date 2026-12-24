# Layouts: wider windows

Everything is drawn for a phone first. A wider window is a reason to show more
at once, never to make things bigger or lines longer. The type scale stays the
phone's; only a wall display changes it (`wall.css`).

The classes are in `wide.css`. The Android version is `InstrumentLayout.kt`
(see `android.md`) and makes the same choices.

## Choose by what the screen is

| The screen is | Do | Class |
|---|---|---|
| A form, settings, one reading | Stay one centred column, 54rem. This is the default | `.page` |
| Prose | One column of about 70 characters | `.reading` |
| Many like things (recipes, tiles, colours) | A grid, as many as fit | `.cells` |
| Two parts of one thing (ingredients and method, editor and preview) | Side by side. The one people refer back to may stay in view | `.split`, `.stay` |
| A list you open things from | List and detail together | `.list-detail` |
| A tool used at a desk, all of it wanted at once | One screen, no page scroll | `.page-screen` |

If none of these gains anything, leave the column alone. Empty space at the
sides is fine; a form stretched to 1100px is worse than a narrow one.

## Steps

| Window | Web | Android |
|---|---|---|
| One column | below 56rem | below 840dp |
| Two things side by side | 56rem | 840dp; 600dp if both are small |
| One screen | 64rem wide **and** 40rem high | not used |

- These are the only steps. Don't tune one per component.
- A part that can sit inside a pane goes by the room it was given, not by the
  window: `.cells` on the web, `BoxWithConstraints` in Compose.
- Source order is the phone's order. Never use `order` to fix a wide layout:
  the keyboard and a screen reader still follow the source.

## List and detail

```html
<div class="list-detail" id="stops" data-open="false">
  <div class="list-pane"> <ul class="list"> … rows … </ul> </div>
  <article class="detail-pane" tabindex="-1">
    <p class="back detail-back"><a href="#stops">All stops</a></p>
    …
  </article>
</div>
```

- The open row has `aria-current="true"`.
- On a wide window something is always in the detail: the first item, or a line
  that says what goes there ("Choose a stop").
- On a narrow one, opening sets `data-open="true"` and moves focus into the
  detail. Back returns focus to the row it came from. The browser's own Back
  must do the same, so give an open item its own URL in a real app.
- On a wide one, focus stays in the list, so the arrow or Tab keys carry on.
- Resizing never loses which item is open.

## One screen

- Only when everything on it is wanted at once. A page of reading should scroll.
- Give the main thing the room and the others a fixed range:
  `--split: minmax(18rem, 24rem) minmax(0, 1fr)`.
- Each panel that may overflow is `.instrument-scroll`, which keeps its brackets
  on the visible corners.
- Check it at 1366 × 650, a small laptop with the browser's bars showing. If
  the longest real content doesn't fit there, tighten the spacing for short
  windows before anything else.
- Keep the bottom of a scrolling panel clear of a `.fab-corner`.
