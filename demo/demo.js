/* The Instrument demo. Plain script, no build: open index.html. */
'use strict';
const $ = (id) => document.getElementById(id);
const root = document.documentElement;

function el(tag, props = {}, ...kids) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(props)) {
    if (k.startsWith('on')) node.addEventListener(k.slice(2), v);
    else if (k === 'class') node.className = v;
    else node.setAttribute(k, v);
  }
  node.append(...kids);
  return node;
}

/* A row of chips where one is on. Returns a function that moves the choice. */
function choice(host, options, onPick) {
  const buttons = Object.entries(options).map(([key, name]) =>
    el('button', { class: 'chip', type: 'button', 'data-key': key, onclick: () => onPick(key) }, name));
  host.replaceChildren(...buttons);
  return (key) => buttons.forEach((b) => b.setAttribute('aria-pressed', String(b.dataset.key === key)));
}

const clock = (ms) => new Date(ms).toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit' });

let toastTimer;
function toast(text, action, run) {
  const box = $('toast');
  const close = () => { box.hidden = true; clearTimeout(toastTimer); };
  box.hidden = true;
  void box.offsetWidth; // so a second toast arrives too, not only the first
  box.replaceChildren(
    el('span', { class: 'toast-text' }, text),
    el('button', { class: 'btn btn-quiet', type: 'button', onclick: () => { close(); if (run) run(); } }, action || 'Close'));
  box.hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(close, 6000);
}

async function copy(text, said) {
  try { await navigator.clipboard.writeText(text); toast(said); }
  catch { toast('The browser refused the copy'); }
}

/* ---- States -------------------------------------------------------------- */

const STATES = {
  live: ['Live', 'Arc means live. The countdown and the dial move because time does; nothing else on the panel does.'],
  late: ['Late', 'Gold asks for attention: still running, but not as planned. The count is to the new time.'],
  cancelled: ['Cancelled', 'The one worst state gets the one red. There is no number, because there is nothing to count to.'],
  stale: ['Stale', 'No fresh data. The last known value stays, loses its colour and stops counting, and its age is beside it.'],
  expired: ['Expired', 'The tram has left. The whole panel recedes, because nothing in it is meant to be read any more.'],
  offline: ['Offline', 'The accent tokens swap at the root, so the whole page changes and no component needs an offline rule of its own.'],
  loading: ['Loading', 'The shape of the page in slate. No spinner and no shimmer.'],
  empty: ['Empty', 'Says what is empty, and offers one action.'],
};
const HEADWAY = 600e3, OFFSET = 240e3, WALK = 3, DELAY = 4 * 60e3;
let state = 'live', offline = false, frozenAt = 0;
const connectionListeners = [];

const ticks = Array.from({ length: 60 }, (_, i) => {
  const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
  const attrs = { x1: 150, x2: 150, y1: 8, y2: i % 5 ? 20 : 26, transform: `rotate(${i * 6} 150 150)` };
  for (const k in attrs) line.setAttribute(k, attrs[k]);
  return line;
});
$('ticks').append(...ticks);

const markState = choice($('state-chips'), Object.fromEntries(Object.entries(STATES).map(([k, v]) => [k, v[0]])),
  (key) => { if (key !== 'offline') state = key; setOffline(key === 'offline'); });
$('empty-back').onclick = () => { state = 'live'; setOffline(false); };

function setOffline(on) {
  const changed = offline !== on;
  // Going offline keeps the last known departure, so there has to be one.
  if (on && ['expired', 'loading', 'empty'].includes(state)) state = 'live';
  offline = on;
  frozenAt = Date.now();
  if (on) root.dataset.connection = 'offline'; else delete root.dataset.connection;
  $('connection').lastElementChild.textContent = on ? 'Offline' : 'Connected';
  $('connection').title = on ? 'Reconnect' : 'Disconnect';
  $('connection').setAttribute('aria-pressed', String(on));
  $('connection').firstElementChild.className = on ? 'dot dot-offline' : 'dot';
  $('try-offline').setAttribute('aria-pressed', String(on));
  const now = on ? 'offline' : state;
  markState(now);
  $('state-note').textContent = STATES[now][1];
  tick();
  if (changed) connectionListeners.forEach((f) => f());
}
$('connection').onclick = $('try-offline').onclick = () => setOffline(!offline);

function age(ms) {
  const s = Math.max(0, Math.floor(ms / 1000));
  return s < 60 ? `${s} s old` : `${Math.floor(s / 60)} min old`;
}

function tick() {
  const panel = $('departure');
  const part = state === 'loading' || state === 'empty' ? state : 'data';
  panel.querySelectorAll('[data-part]').forEach((n) => { n.hidden = n.dataset.part !== part; });
  panel.dataset.expired = String(state === 'expired' && !offline);
  const frozen = offline || state === 'stale';
  panel.classList.toggle('is-stale', frozen);
  if (part !== 'data') { panel.dataset.tone = ''; return; }

  const now = frozen ? frozenAt : Date.now();
  const next = Math.ceil((now - OFFSET) / HEADWAY) * HEADWAY + OFFSET;
  const at = state === 'late' ? next + DELAY : state === 'expired' ? next - HEADWAY : next;
  const left = Math.max(0, at - now);
  const minutes = Math.floor(left / 60e3);
  let tone = '', status = `Leaves ${clock(at)}, on time`;

  if (state === 'late') { tone = 'late'; status = `Leaves ${clock(at)}, 4 min late`; }
  else if (state === 'cancelled') { tone = 'cancelled'; status = `${clock(at)} cancelled`; }
  else if (state === 'expired') status = `Left ${clock(at)}`;
  else if (minutes < WALK) { tone = 'late'; status = `Leaves ${clock(at)}, too soon to walk`; }
  if (frozen) tone = 'stale';

  panel.dataset.tone = tone;
  const counts = state !== 'cancelled' && state !== 'expired';
  $('d-hero').textContent = !counts ? '–' : minutes < 1 ? '<1' : minutes;
  $('d-unit').textContent = counts ? 'min' : state;
  $('d-status').textContent = status;
  $('d-stamp').textContent = frozen ? `Updated ${clock(frozenAt)}, ${age(Date.now() - frozenAt)}` : `${WALK} min walk to the stop`;
  const lit = counts ? Math.ceil(left / 15e3) : 0; // 60 ticks of 15 s
  ticks.forEach((t, i) => t.classList.toggle('lit', i < lit));
  $('d-next').replaceChildren(...[1, 2, 3].map((n) => el('li', { class: 'row' },
    el('span', { class: 'row-body' }, 'Harbour'),
    el('span', { class: 'row-meta' }, clock((state === 'expired' ? next - HEADWAY : next) + n * HEADWAY)))));
}
setInterval(tick, 1000);

/* ---- Packing list, sheet, toast ------------------------------------------ */

let items = [['Charger', true], ['Rain jacket', false], ['Notebook', false], ['Ticket', true]].map(([title, on]) => ({ title, on }));
let filter = 'all', editing = null;
const markFilter = choice($('pack-filter'), { all: 'All', open: 'To pack', done: 'Packed' }, (k) => { filter = k; drawItems(); });

function drawItems() {
  markFilter(filter);
  const shown = items.filter((i) => filter === 'all' || i.on === (filter === 'done'));
  $('pack-list').replaceChildren(...shown.map((item) => el('li', { class: 'row', 'data-on': String(item.on) },
    el('button', { class: 'tick-btn', type: 'button', role: 'checkbox', 'aria-checked': String(item.on), 'aria-label': `${item.title} packed`,
      onclick: () => {
        const at = shown.indexOf(item);
        item.on = !item.on; drawItems();
        const boxes = $('pack-list').querySelectorAll('.tick-btn'); // redrawing drops focus
        if (boxes.length) boxes[Math.min(at, boxes.length - 1)].focus();
      } },
      el('span', { class: 'tick', 'data-on': String(item.on) })),
    el('button', { class: 'open', type: 'button', onclick: () => openSheet(item) }, el('span', { class: 'row-title' }, item.title)))));
  $('pack-count').textContent = `${items.filter((i) => i.on).length} of ${items.length}`;
  $('pack-empty').hidden = shown.length > 0;
  $('pack-empty').firstElementChild.textContent = !items.length ? 'Nothing listed' : filter === 'open' ? 'All packed' : 'Nothing packed';
  $('pack-empty').lastElementChild.hidden = !items.length;
}
$('pack-empty').lastElementChild.onclick = () => { filter = 'all'; drawItems(); };
$('pack-add').onsubmit = (e) => {
  e.preventDefault();
  const input = e.target.elements.title, title = input.value.trim();
  if (!title) { input.focus(); return; }
  items.push({ title, on: false });
  if (filter === 'done') filter = 'all';
  input.value = ''; drawItems();
};
$('fab').onclick = () => { $('pack-add').elements.title.focus(); };

/* Redrawing drops focus; put it back on the item, or on the field to add one. */
function focusItem(item) {
  const row = item && [...$('pack-list').children].find((li) => li.textContent === item.title);
  (row ? row.querySelector('.open') : $('pack-add').elements.title).focus();
}

function openSheet(item) {
  editing = item;
  $('sheet-form').elements.title.value = item.title;
  $('sheet').showModal();
}
// A tap outside closes it, unless that would lose an edit.
$('sheet').onclick = (e) => { if (e.target === $('sheet') && $('sheet-form').elements.title.value === editing.title) $('sheet').close(); };
$('sheet-cancel').onclick = () => $('sheet').close();
$('sheet-form').onsubmit = (e) => {
  e.preventDefault();
  editing.title = e.target.elements.title.value.trim() || editing.title;
  $('sheet').close(); drawItems(); focusItem(editing);
};
$('sheet-remove').onclick = () => {
  const item = editing, at = items.indexOf(item);
  items.splice(at, 1);
  $('sheet').close(); drawItems(); focusItem(items[at] || items[at - 1]);
  toast(`Removed ${item.title}`, 'Undo', () => { items.splice(at, 0, item); drawItems(); focusItem(item); });
};

/* ---- Note: unsent until it lands ----------------------------------------- */

let noteTimer, noteWaiting = false, failNext = false;
const noteText = $('note').elements.text;
function noteState(text, cls = 'stamp') { $('note-state').className = cls; $('note-state').textContent = text; }
function noteError(text) {
  $('note-error').textContent = text; $('note-error').hidden = !text;
  if (text) noteText.setAttribute('aria-invalid', 'true'); else noteText.removeAttribute('aria-invalid');
}
function noteFailed(text) {
  $('note-failed').textContent = text; $('note-failed').hidden = !text;
  $('note-save').textContent = text ? 'Try again' : 'Save';
}
function armFailure(on) { failNext = on; $('note-fail').setAttribute('aria-pressed', String(on)); }
$('note-fail').onclick = () => armFailure(!failNext);
function sendNote() {
  clearTimeout(noteTimer);
  noteFailed('');
  if (offline) { noteWaiting = true; noteState('Unsent, waits for a connection', 'unsent'); return; }
  noteWaiting = false;
  noteState('Saving');
  noteTimer = setTimeout(() => {
    if (offline) return sendNote();
    if (failNext) {
      armFailure(false);
      noteState('Unsent', 'unsent');
      return noteFailed('The server did not answer. The note is still here.');
    }
    noteState(`Saved ${clock(Date.now())}`);
  }, 900);
}
function noteIdle(text, cls) { clearTimeout(noteTimer); noteWaiting = false; noteError(''); noteFailed(''); noteState(text, cls); }
$('note').oninput = () => noteIdle('Unsent', 'unsent');
$('note').onsubmit = (e) => {
  e.preventDefault();
  if (!noteText.value.trim()) { noteError('Write something to save.'); noteText.focus(); return; }
  sendNote();
};
$('note').onreset = () => noteIdle('Nothing written');
connectionListeners.push(() => { if (!offline && noteWaiting) sendNote(); });

/* ---- Actions ------------------------------------------------------------- */

document.querySelectorAll('[data-toast]').forEach((b) => { b.onclick = () => toast(b.dataset.toast); });
let syncTimer;
function syncState(cls, text) { $('sync-state').firstElementChild.className = `dot ${cls}`; $('sync-state').lastElementChild.textContent = text; }
$('sync').onclick = () => {
  clearTimeout(syncTimer);
  if (offline) { syncState('dot-offline', 'Offline, not synced'); return; }
  syncState('dot-syncing', 'Syncing');
  syncTimer = setTimeout(() => (offline ? syncState('dot-offline', 'Offline, not synced') : syncState('', `Synced ${clock(Date.now())}`)), 2000);
};

/* ---- Chart --------------------------------------------------------------- */

const HOURS = [['Mon', 6.5], ['Tue', 7.25], ['Wed', 4], ['Thu', 8], ['Fri', 5.5]];
const TODAY = 4;
let target = 6;
function drawChart() {
  const W = 500, H = 180, y = (h) => H - (h / 10) * H, slot = W / HOURS.length;
  const bars = HOURS.map(([day, h], i) => `<g tabindex="0" role="img" aria-label="${day}, ${h} hours" data-i="${i}">
    <rect class="hit" x="${i * slot}" y="0" width="${slot}" height="${H}"/>
    <rect class="${i === TODAY ? 'bar-now' : 'bar-rest'}" x="${i * slot + slot * 0.2}" y="${y(h)}" width="${slot * 0.6}" height="${H - y(h)}"/></g>`).join('');
  $('chart').innerHTML = `<svg viewBox="0 0 ${W} ${H}">
    <line class="gridline" x1="0" x2="${W}" y1="${y(5)}" y2="${y(5)}"/>${bars}
    <line class="plan" x1="0" x2="${W}" y1="${y(target)}" y2="${y(target)}" pointer-events="none"/>
    <line class="baseline" x1="0" x2="${W}" y1="${H}" y2="${H}"/></svg>
    <div class="chart-axis">${HOURS.map(([d], i) => `<span class="${i === TODAY ? 'now' : ''}" style="left:${(i + 0.5) * 100 / HOURS.length}%">${d}</span>`).join('')}</div>
    <div class="tip" hidden></div>`;
  const tip = $('chart').querySelector('.tip');
  $('chart').querySelectorAll('g').forEach((g) => {
    const [day, h] = HOURS[g.dataset.i];
    const show = () => {
      tip.textContent = `${day} ${h} h`;
      tip.style.left = `${(+g.dataset.i + 0.5) * 100 / HOURS.length}%`;
      tip.style.top = `${$('chart').querySelector('svg').getBoundingClientRect().height * y(h) / H}px`;
      tip.hidden = false;
    };
    const hide = () => { tip.hidden = true; };
    g.addEventListener('pointerenter', show); g.addEventListener('focus', show);
    g.addEventListener('pointerleave', hide); g.addEventListener('blur', hide);
  });
  document.querySelector('[data-step="-1"]').disabled = target === 1;
  document.querySelector('[data-step="1"]').disabled = target === 10;
  $('target').textContent = `${target} h/day`;
  $('hours-total').textContent = `${HOURS.reduce((s, [, h]) => s + h, 0)} h`;
  $('hours-of').textContent = `of ${target * HOURS.length} h, example data`;
}
document.querySelectorAll('[data-step]').forEach((b) => {
  b.onclick = () => { target = Math.min(10, Math.max(1, target + Number(b.dataset.step))); drawChart(); };
});

/* ---- List and detail ----------------------------------------------------- */

const STOPS = [
  ['Harbour', 'The end of the line. Boats leave from the pier across the road.', { Zone: 'B', Lift: 'Yes', Lines: '2, 5' }],
  ['Fish Market', 'Open early. The stop is on the square, not on the main road.', { Zone: 'A', Lift: 'No', Lines: '2' }],
  ['Old Mill', 'The quiet stop, five minutes from the river path.', { Zone: 'A', Lift: 'No', Lines: '2, 7' }],
];
let stop = 0;
const stopRows = STOPS.map(([name, , facts], i) => el('button', { class: 'row', type: 'button', onclick: () => openStop(i) },
  el('span', { class: 'row-body' }, el('span', { class: 'row-title' }, name)), el('span', { class: 'row-meta' }, `Zone ${facts.Zone}`)));
$('stop-list').replaceChildren(...stopRows.map((r) => el('li', {}, r)));
function drawStop() {
  const [name, about, facts] = STOPS[stop];
  stopRows.forEach((r, i) => r.setAttribute('aria-current', String(i === stop)));
  $('stop-name').textContent = name;
  $('stop-about').textContent = about;
  $('stop-facts').replaceChildren(...Object.entries(facts).map(([k, v]) => el('div', {}, el('span', { class: 'stamp' }, k), el('span', { class: 'readout' }, v))));
}
function openStop(i) {
  stop = i; drawStop();
  $('stops').dataset.open = 'true';
  // Only where the detail replaced the list does focus have to follow.
  if (!stopRows[i].offsetParent) $('stop-detail').focus();
}
$('stop-back').onclick = (e) => { e.preventDefault(); delete $('stops').dataset.open; stopRows[stop].focus(); };

/* ---- Tokens -------------------------------------------------------------- */

const TOKENS = {
  ground: 'Page background, never black', panel: 'The raised face', 'panel-lit': 'Focused or hovered face', engrave: 'Rules and brackets',
  ink: 'Primary text', 'ink-dim': 'Secondary text', arc: 'Live, links, the primary action', 'arc-dim': 'Labels, inactive ticks',
  gold: 'Attention, warm data, unsent', alert: 'The one worst state', slate: 'Offline, placeholders', 'slate-dim': 'Offline labels, marks',
};
function luminance(hex) {
  const [r, g, b] = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255).map((c) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4));
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}
function contrast(a, b) { const [x, y] = [luminance(a), luminance(b)].sort((p, q) => q - p); return (x + 0.05) / (y + 0.05); }
function drawTokens() {
  const css = getComputedStyle(root), value = (n) => css.getPropertyValue(`--${n}`).trim();
  $('swatches').replaceChildren(...Object.entries(TOKENS).map(([name, job]) => {
    const hex = value(name);
    return el('button', { class: 'swatch', type: 'button', onclick: () => copy(hex, `Copied ${hex}`) },
      el('i', { style: `background:${hex}` }),
      el('span', {}, el('b', {}, `--${name}`), el('span', { class: 'stamp' }, `${hex}  ${contrast(hex, value('panel')).toFixed(1)}:1`), el('span', { class: 'muted' }, job)));
  }));
}
connectionListeners.push(drawTokens);

$('type').replaceChildren(...[
  ['hero', '21:24', 'The one number a surface exists to show'],
  ['readout', '14 min to Harbour', 'Other values that matter'],
  ['label', 'Tonight', 'Section names, short nouns'],
  ['stamp', 'Updated 21:22', 'Times and meta, at the 12px floor'],
  ['wordmark', 'Departures', 'The name of the thing'],
  ['estimated', '14 min', 'Scheduled, not measured'],
].map(([cls, text, job]) => el('li', { class: 'specimen' }, el('div', {}, el('span', { class: cls }, text)), el('span', { class: 'stamp' }, `.${cls}  ${job}`))),
el('li', { class: 'specimen' }, el('div', {}, el('code', {}, 'if (age > limit) freeze();')), el('span', { class: 'stamp' }, 'code  Monaspace Neon, for code only')));

/* ---- Tryout -------------------------------------------------------------- */

const PRESETS = {
  readout: ['Readout', `<section class="instrument">
  <span class="label">Line 2 · Harbour</span>
  <div class="hero live">3 min</div>
  <span class="stamp">Updated 21:22</span>
</section>

<!-- Add class="is-stale" to the section above:
     the number loses its colour. -->`],
  list: ['List', `<header class="topbar">
  <span class="wordmark">Pantry</span>
  <span class="pill"><i class="dot"></i>Synced</span>
</header>

<ul class="list">
  <li class="row">
    <span class="tick" data-on="true"></span>
    <div class="row-body">
      <span class="row-title">Red lentils</span>
      <span class="row-why">Shelf 2</span>
    </div>
    <span class="row-meta">900 g</span>
  </li>
  <li class="row">
    <span class="tick"></span>
    <div class="row-body">
      <span class="row-title">Coconut milk</span>
      <span class="row-why">Shelf 1</span>
    </div>
    <span class="row-meta">2 tins</span>
  </li>
</ul>

<button class="btn btn-add">Add an item</button>`],
  form: ['Form', `<form class="instrument form">
  <span class="label">New reading</span>
  <label class="field">
    <span>Meter</span>
    <select><option>Water</option><option>Power</option></select>
  </label>
  <label class="field">
    <span>Value</span>
    <input inputmode="decimal" placeholder="1042.5">
  </label>
  <div class="form-actions">
    <button class="btn btn-quiet" type="button">Cancel</button>
    <button class="btn btn-primary" type="button">Save</button>
  </div>
</form>`],
  desktop: ['Desktop page', `<!-- See it at Desktop, then at Phone. -->
<div class="page page-screen">
  <header class="topbar">
    <span class="wordmark">Recipes</span>
    <span class="pill"><i class="dot"></i>Synced</span>
  </header>
  <div class="split" style="--split: minmax(18rem, 24rem) minmax(0, 1fr)">
    <section class="instrument-scroll">
      <span class="label">Ingredients</span>
      <ul class="list">
        <li class="row"><span class="row-body">Red lentils</span><span class="row-meta">200 g</span></li>
        <li class="row"><span class="row-body">Coconut milk</span><span class="row-meta">1 tin</span></li>
        <li class="row"><span class="row-body">Curry leaves</span><span class="row-meta">12</span></li>
      </ul>
    </section>
    <section class="instrument-scroll">
      <div class="section-head"><span class="label">Method</span></div>
      <p class="reading">Rinse the lentils until the water runs clear.
      Simmer them in the coconut milk for 20 minutes, then fry the
      curry leaves and pour them over.</p>
    </section>
  </div>
</div>`],
  own: ['New component', `<style>
  /* A new part, built from the tokens. */
  .gauge { display: flex; gap: 4px; margin: 1rem 0; }
  .gauge i {
    flex: 1;
    height: 2.5rem;
    background: var(--engrave);
  }
  .gauge .lit { background: var(--c); }
</style>

<section class="instrument" style="--c: var(--gold)">
  <span class="label">Water tank</span>
  <div class="gauge">
    <i class="lit"></i><i class="lit"></i><i class="lit"></i>
    <i></i><i></i><i></i><i></i><i></i><i></i><i></i>
  </div>
  <div class="readout">30 %</div>
  <span class="stamp">Refill soon · read 21:22</span>
</section>`],
  broken: ['Break the rules', `<style>
  /* Every line here is a slip. Fix them one by one
     and watch the check go quiet. */
  .card {
    padding: 20px;
    background: #000;
    border: 1px solid #444;
    border-radius: 16px;
    box-shadow: 0 8px 32px #3dd6f5;
  }
  .card small { font-size: 9px; }
</style>

<div class="card">
  <h2>Harbour</h2>
  <p>3 min</p>
  <small>Updated 21:22</small>
</div>`],
};
const drafts = Object.fromEntries(Object.entries(PRESETS).map(([k, v]) => [k, v[1]]));
const SIZES = { page: 'Page', phone: 'Phone 375', desktop: 'Desktop 1280', wall: 'Wall 1920' };
let preset = 'readout', size = 'page', previewReady = false;
const editor = $('editor'), preview = $('preview');

const markPreset = choice($('presets'), Object.fromEntries(Object.entries(PRESETS).map(([k, v]) => [k, v[0]])), pickPreset);
const markSize = choice($('sizes'), SIZES, (k) => { size = k; markSize(k); layout(); });

function pickPreset(key) {
  preset = key; markPreset(key);
  editor.value = drafts[key]; editor.scrollTop = 0;
  if (key === 'desktop' && size === 'page') { size = 'desktop'; markSize(size); layout(); }
  show();
}

function show() {
  if (previewReady) preview.contentDocument.querySelector('main').innerHTML = editor.value;
  check(editor.value);
}

function layout() {
  const width = $('stage').clientWidth;
  const [w, h] = size === 'wall' ? [1920, 1200] : size === 'desktop' ? [1280, 800] : [size === 'phone' ? Math.min(375, width) : width, 560];
  const scale = Math.min(1, width / w);
  Object.assign(preview.style, { width: `${w}px`, height: `${h}px`, transform: `scale(${scale})`, marginLeft: `${Math.max(0, (width - w * scale) / 2)}px` });
  $('stage').style.height = `${Math.round(h * scale) + 4}px`; // + the stage's two rules
  const shown = scale < 1 ? `, shown at ${Math.round(scale * 100)} %` : '';
  $('stage-note').textContent = size === 'wall' ? `1920 × 1200 with wall.css${shown}` : `${w} × ${h}${shown}`;
  if (previewReady) preview.contentDocument.getElementById('wall').media = size === 'wall' ? 'all' : 'not all';
}
new ResizeObserver(layout).observe($('stage'));

function previewConnection() {
  if (!previewReady) return;
  const r = preview.contentDocument.documentElement;
  if (offline) r.dataset.connection = 'offline'; else delete r.dataset.connection;
}
connectionListeners.push(previewConnection);

/* Same-origin so the fonts load and the page can write into it; no
   allow-scripts, so nothing typed or pasted here can run. */
preview.addEventListener('load', () => {
  const doc = preview.contentDocument;
  if (!doc.getElementById('wall')) return; // the first about:blank
  previewReady = true;
  // A relative link would load this page inside itself.
  doc.addEventListener('click', (e) => { if (e.target.closest && e.target.closest('a')) e.preventDefault(); });
  previewConnection(); layout(); show();
});
const skill = '../skills/instrument-design/';
preview.srcdoc = `<!doctype html><html lang="en"><head><meta charset="utf-8">
<link rel="stylesheet" href="${skill}starter.css"><link rel="stylesheet" href="${skill}charts.css">
<link rel="stylesheet" href="${skill}wide.css"><link rel="stylesheet" href="${skill}wall.css" id="wall" media="not all"><link rel="stylesheet" href="fonts.css">
<style>main { padding: var(--pad); display: flex; flex-direction: column; gap: var(--gap); } main:has(> .page) { padding: 0; display: block; } body { cursor: auto; }</style>
</head><body><main></main></body></html>`;

/* A short version of lint.sh, which stays the authority. Change a rule there
   first, then here. */
const RULES = [
  [/(^|[^0-9.])1px +(solid|dashed|dotted)/, 'FAIL', 'Rules never drop below 2px. Use var(--rule).'],
  [/box-shadow *:(?! *(none|inset 0 0 0 ))/, 'FAIL', 'No shadows or glows. A flat inset outline is fine.'],
  [/text-shadow *:(?! *none)/, 'FAIL', 'No glow on text.'],
  [/filter *:[^;]*blur\(/, 'FAIL', 'No blur or glass.'],
  [/#000(000)?([^0-9a-f]|$)|: *black *[;}]/, 'FAIL', 'Pure black reads as a dead panel. Use var(--ground).'],
  [/fonts\.(googleapis|gstatic)\.com|fonts\.bunny\.net|use\.typekit\.net/, 'FAIL', 'No font CDN. Self-host the fonts.'],
  [/(linear|radial|conic)-gradient\(/, 'WARN', 'A gradient may draw flat colour, not show as a fade.'],
];
function check(source) {
  const found = [];
  // Blank out comments but keep their line breaks, so line numbers hold.
  const code = source.replace(/\/\*[\s\S]*?\*\/|<!--[\s\S]*?-->/g, (c) => (/instrument-lint: *ok/.test(c) ? '\u0000' : '') + c.replace(/[^\n]/g, ''));
  code.split('\n').forEach((raw, i) => {
    if (raw.includes('\u0000')) return;
    const line = raw.toLowerCase(), add = (level, text) => found.push([level, i + 1, text]);
    let black = false;
    for (const [re, level, text] of RULES) if (re.test(line)) { add(level, text); if (text.startsWith('Pure')) black = true; }
    const radius = line.match(/border(?:-[a-z]+)*-radius *:([^;}"]*)/);
    if (radius && radius[1].trim().split(/[ /]+/).some((v) => !/^(0|[012]px|50%|inherit|initial|unset|!important)$/.test(v))) add('FAIL', 'Radius is 0 or 2px. 50% is only for dials.');
    const font = line.match(/font-size *: *([0-9.]+)(px|rem)/);
    if (font && font[1] * (font[2] === 'rem' ? 16 : 1) < 12) add('FAIL', 'Below the 12px floor. Use var(--t-min).');
    if (!black && /#[0-9a-f]{3,8}([^0-9a-z_-]|$)/.test(line.replace(/--[a-z0-9-]+ *:[^;}]*/g, '').replace(/href="[^"]*"/g, ''))) add('WARN', 'Raw colour. Use a token, or give it one.');
  });
  const fails = found.filter((f) => f[0] === 'FAIL').length;
  $('check-count').textContent = found.length ? `${fails} failed, ${found.length - fails} to look at` : 'Nothing found';
  $('findings').replaceChildren(...found.map(([level, line, text]) => el('li', { class: 'finding' },
    el('b', { class: level.toLowerCase() }, level), el('span', {}, `Line ${line}`), text)));
}

editor.oninput = () => { drafts[preset] = editor.value; show(); };
$('copy').onclick = () => copy(editor.value, 'Copied the markup');
$('reset').onclick = () => {
  const before = editor.value, key = preset;
  if (before === PRESETS[key][1]) { toast('Already the original'); return; }
  drafts[key] = PRESETS[key][1]; pickPreset(key);
  toast('Example reset', 'Undo', () => { drafts[key] = before; pickPreset(key); });
};

/* ---- Start --------------------------------------------------------------- */

setOffline(false);
drawItems();
drawChart();
drawTokens();
markSize(size);
pickPreset(preset);
