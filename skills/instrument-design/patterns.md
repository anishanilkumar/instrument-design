# Patterns: how things behave

The look says what state something is in. These rules say when it changes.

## Errors in a form

- Check when the person submits, not while they type. Once a field has been
  marked wrong, clear the mark as soon as it is edited.
- Keep the submit button enabled. A disabled button can't say what is missing.
- On a failed submit, put focus in the first field that is wrong. Set
  `aria-invalid="true"` and point `aria-describedby` at its `.field-error`.
- The message says what to do: "Enter grams, like 250", not "Invalid input".
- Errors are gold (`--invalid`). Red is for the state that can't be put right.
- Never clear what was typed.

## Saving

Four states, in one fixed place beside the form's title or in the top bar:

| State | Shown as |
|---|---|
| Changed here, not sent | `.unsent` "Unsent" |
| On its way | `.stamp` "Saving". Only if it takes longer than about 300 ms; the dot may blink |
| Saved | `.stamp` "Saved 21:22" |
| Failed | `.form-error` with the reason and what happens next, plus a "Try again" button |

- Say "Saved" only when the server has answered. Kept on the device is "Unsent".
- Where the app has a local copy, show the change at once and mark it unsent.
- Offline is not a failure. The change waits, says so, and goes when the
  connection is back, with no button to press.
- A save that failed keeps the form open and filled in.

## Removing things

- Remove at once and offer **Undo** in a toast. Undo puts it back in the same place.
- Ask first only when it can't be undone. The question names the thing and the
  button says the verb: "Delete 14 readings" and "Delete", never "Are you sure?"
  and "OK".
- `.btn-danger` is for the button that does it, not for every way in to it.

## Sheets

- One job per sheet, and never a sheet on a sheet.
- Use `<dialog>` with `showModal()`: focus moves in, stays in, returns to what
  opened it, and Escape closes it. A plain `div` does none of that.
- A tap on the backdrop closes it, unless something typed would be lost. Then it
  stays open.
- The main action is bottom right, "Cancel" beside it, a removal at the start.

## Focus and announcements

- If a redraw replaces the focused element, put focus back on its successor.
  After a removal, that is the next row, or the list if none is left.
- `role="status"` for things that went as expected (saved, removed),
  `role="alert"` for a failure. Never announce a countdown every second.
- Every state has a word as well as a colour: a dot has text beside it, a late
  train says "4 min late".
- An SVG that shows a value is `aria-hidden` when the value is in text beside it;
  otherwise it is `role="img"` with an `aria-label` that says the value.

## Lists and filters

- When a filter leaves nothing, say which nothing it is ("All packed", not "No
  results") and offer "Show all".
- After adding something, make sure it can be seen: if the filter would hide it,
  drop the filter. Clear the field and keep focus there for the next one.

## Loading, stale and offline

- Show the last known data first, marked stale, and swap in the fresh. The
  placeholder is only for when there is nothing yet.
- Freeze every countdown when its data stops refreshing, and show its age. If
  fresh data arrives, it goes straight to live, with no message.
- Disable an action offline only if it truly can't wait. Say why beside it.
