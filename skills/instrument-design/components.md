# Components

Everything here is in `starter.css`: copy it, don't re-derive it. How the parts
behave (errors, saving, undo, focus) is in `patterns.md`. The repository's
`demo/` shows most of them working.

- **Button `.btn`**: min-height 48px, padding 0 1.25rem, radius 2px, `--rule`
  border in `--engrave`, transparent fill, mono uppercase text, hover fill
  `--engrave`, disabled opacity 0.35.
  - `.btn-primary`: `--arc` fill, `--ground` text, hover goes to `--ink`.
  - `.btn-quiet`: `--ink-dim` text. `.btn-danger`: `--alert` border and text.
  - `.btn-add`: full width, **dashed** border, `--arc` text.
- **FAB `.fab`**: 60px square, radius 2px, `--arc` fill, `--ground` icon, for the
  one job of a screen. `.fab-corner` pins it bottom right. An icon alone needs an
  `aria-label`. The same treatment can go larger (Foodlog's camera button).
- **Top bar `.topbar`**: wordmark left, status right, an engraved rule under it.
- **Status control `.pill`**: borderless mono `--t-min` uppercase text with a
  `.dot`, `--ink-dim` going to `--ink` on hover, min-height 44px. The class is
  called pill; it has no pill shape.
- **Status dot `.dot`**: an 8px square in arc (ok), gold (error or attention),
  slate (offline, stale). "Syncing" blinks with `steps(2)`, not a smooth pulse.
  Colour is read before text, so the dot carries the state.
- **Tabs `.tabs`**: mono uppercase links on an engraved rule; the current one is
  arc with an arc underline (`aria-current="page"`).
- **Chip `.chip`**: an outlined mono toggle for filters; arc fill when
  `aria-pressed="true"`.
- **Inputs `.field`, `.input`**: `--panel` fill (`--ground` when on a panel),
  `--rule` `--engrave` border, min-height 48px, 1rem text, placeholder
  `--slate`. Focus shows as an `--arc-dim` border, not the ring.
  A placeholder is an example, never the label.
- **Field error `.field-error`**: gold, under the field, with `aria-invalid` on
  the input. `.field-hint` is the same place before anything is wrong.
  `.form-error` is for what no single field caused, above the actions.
  ```html
  <label class="field">
    <span>Weight</span>
    <input name="weight" aria-invalid="true" aria-describedby="weight-error">
  </label>
  <p class="field-error" id="weight-error">Enter grams, like 250.</p>
  ```
- **Focus ring**: `:focus-visible { outline: var(--rule) solid var(--arc); outline-offset: 2px; }`
- **Tick box `.tick`**: an engraved square (`--rule` `--arc-dim` outline). When
  checked, an inset solid `--arc` square fills it. No check glyph. Wrap it in
  `.tick-btn` for a 44px target:
  ```html
  <button class="tick-btn" role="checkbox" aria-checked="true" aria-label="Ticket packed">
    <span class="tick" data-on="true"></span>
  </button>
  ```
- **List rows `.row`**: min-height 64px, `--engrave` rule between rows, title
  Archivo 600 1.125rem that turns `--arc` on hover, mono meta right-aligned.
- **Table `.table`**: label-style headers, engraved rules between rows, numbers
  right-aligned in mono.
- **Verdict / callout `.verdict`**: `--panel` with a 6px left border in the
  semantic colour (`--c`).
- **Sheet `.sheet`**: rises from the bottom over a `--ground` backdrop at 82%,
  never black. The backdrop is a `<dialog>` opened with `showModal()`:
  ```html
  <dialog class="sheet-backdrop" aria-labelledby="edit-title">
    <form class="sheet form"><h3 id="edit-title">Edit item</h3> … </form>
  </dialog>
  ```
- **Toast `.toast`**: `--panel-lit`, engraved border, one line and one action.
  `role="status"`. Gone after 6 seconds, so never the only place something is said.
- **Stepper `.stepper`**: an engraved group with 44px arc buttons around an
  `<output>`. Each button has an `aria-label` ("One more serving") and is
  disabled at its limit.
- **Dial `.dial`** (SVG): index ticks in `--engrave`, lit ones in the state's colour
  (`--c`), every fifth tick longer. Elapsed or progress shows as lit ticks, the
  value sits in `.dial-face`. Inside `.is-stale` the lit ticks go slate and the
  ring breaks into dashes. Draw 60 ticks on a 300-unit viewBox:
  ```html
  <div class="dial" style="--c: var(--late)">
    <svg viewBox="0 0 300 300" aria-hidden="true">
      <circle cx="150" cy="150" r="118"/>
      <line class="lit" x1="150" y1="8" x2="150" y2="26" transform="rotate(0 150 150)"/>
      <line x1="150" y1="8" x2="150" y2="20" transform="rotate(6 150 150)"/>
    </svg>
    <div class="dial-face"><span class="hero">8</span><span class="stamp">min</span></div>
  </div>
  ```
  `--late` is a project's own alias. At icon size, use 24 ticks and wider strokes.
- **Tick bar `.ticks`**: progress in a row, `<i>` per share, `.lit` for done. Say
  the number in text beside it.
- **Back link `.back`**: mono uppercase `--ink-dim` with a `‹ ` prefix, `--arc` on hover.
- **Tag `.tag`**: `--arc-dim` mono with a `#` prefix, no border or fill.
- **Empty state `.empty`**: centred, `--ink-dim`, title in label style coloured `--slate`, one action.
- **Loading `.placeholder`**: the page's shape in slate. It does not shimmer.
