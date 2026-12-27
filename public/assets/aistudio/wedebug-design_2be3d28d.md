# WeDebug – Design Spec

Exact reference for the current WeDebug mockup (v1.0.14 UI): design tokens, components, where each is used, and how screens flow.
Style: modern minimal, ash grey surfaces, one blue accent, blue gradient only in the home hero.

---

## 1. Screens

| Screen | Element | Role |
|---|---|---|
| Home | `.app` | Hero, address bar, toolbar, sandbox card, recent sessions |
| Session view | `.sv` | Page preview + debug panel (split or float) |
| Settings | `.scr` | Full-page settings (slides up over everything) |

All screens are centered, `max-width: 430px`. Overlays (`.sv`, `.scr`) are `position: fixed; inset: 0` and slide in with `translateY(100% → 0)`.

---

## 2. Theme system

Theme is applied as `data-theme="light|dark"` on `<html>`.

- A tiny inline script in `<head>` sets the first value from `prefers-color-scheme` (no flash).
- Settings → Appearance: **System** (resolves via `matchMedia`, follows OS changes live), **Dark**, **Light**.
- Only `:root` and `:root[data-theme=dark]` define colors. Components never use raw hex except the hero text (`#fff`) and shadows.

### 2.1 Color tokens

| Token | Light | Dark | Used for |
|---|---|---|---|
| `--bg` | `#EDEDED` | `#1C1C1C` | Page background, input fill in storage editor |
| `--surface` | `#F8F8F8` | `#262626` | Address bar, session rows, debug panel, cards, toggle knob |
| `--ink` | `#1E1E1E` | `#EDEDED` | Primary text, toast background |
| `--muted` | `#666666` | `#9E9E9E` | Secondary text, inactive icons, URLs, timestamps |
| `--line` | `#DADADA` | `#383838` | Borders, dividers, skeleton bars, grab handle, toggle off-track |
| `--soft` | `#E2E2E2` | `#303030` | Icon tiles, hover fill, count badge, segmented track, active chips |
| `--blue` | `#2F6BFF` | `#6C98FF` | Accent: primary button, links, active tab, tags, focus ring, info logs |
| `--on` | `#FFFFFF` | `#141414` | Text/icon on `--blue` or on `--err`/`--warn` badges |
| `--warn` | `#A86A00` | `#E5B454` | Warn logs, 4xx status, warn badge |
| `--err` | `#D64550` | `#FF7A85` | Error logs, 5xx status, error badge, remove-hover |
| `--ok` (session view only) | `#1E8E5A` | `#4CC38A` | Secure lock, 2xx status, success badges, "No issues" |
| `--g1` | `#2F6BFF` | `#1B3796` | Hero gradient start |
| `--g2` | `#5C8DFF` | `#2A55CF` | Hero gradient end |
| `--g3` | `#9DBBFF` | `#4A78E6` | Hero top-right glow |
| `--gs1` | `#DCE6FF` | `#1F2A4D` | Sandbox card gradient start |
| `--gs2` | `#EDEDED` | `#262626` | Sandbox card gradient end |

Rules:
- Greys stay neutral (no blue tint). Blue appears only through `--blue`, `--g*`, `--gs*`.
- Blue gradient is **never** full-screen; it lives only in `.hero` (and a subtle tint in `.sbx`).
- Text on the hero is always white; hero chip is `rgba(255,255,255,.22)`.

### 2.2 Gradients

```css
/* Hero */
background:
  radial-gradient(110% 90% at 100% 0%, var(--g3) 0%, transparent 62%),
  linear-gradient(160deg, var(--g1), var(--g2));
border-radius: 0 0 32px 32px;

/* Sandbox card */
background: linear-gradient(135deg, var(--gs1), var(--gs2));
border: 1px solid var(--blue);
```

Hero also has a decorative ring (`::after`, 190px circle, 1px `rgba(255,255,255,.24)` border plus two soft rings via box-shadow 28px/56px).

---

## 3. Typography

| Role | Font | Size / weight |
|---|---|---|
| UI text | Plus Jakarta Sans | 16px / 400, line-height 1.5 |
| Home title `h1` | Plus Jakarta Sans | 34px / 700, letter-spacing -.03em |
| Settings title `h1` | Plus Jakarta Sans | 26px / 700 |
| Card title `.nm` | Plus Jakarta Sans | 17px / 600 |
| Section label (settings) | Plus Jakarta Sans | 14px / 600, blue |
| Helper text | Plus Jakarta Sans | 13–14px, `--muted` |
| URLs, input, logs, tags, version | JetBrains Mono | 11–15px / 400–500 |

Rule: anything a developer would copy (URLs, ports, keys, log lines, versions) is monospace.

---

## 4. Shape, spacing, elevation, motion

**Layout**
- `.app`: padding `14px 18px 40px`, column flex, `gap: 24px`.
- Hero bleeds to the screen edges (`margin: -14px -18px 0`, plus safe-area top inset).
- Hero padding: `34px 22px 76px`. Address bar overlaps the hero by 32px (`.ub` margin-top −56px with the 24px gap).

**Radius**

| Element | Radius |
|---|---|
| Address bar, sandbox card, session rows | 22px |
| Hero bottom corners | 32px |
| Debug panel (split top / float all corners) | 22px |
| Settings cards | 20px |
| Segmented control track / button | 14px / 10px |
| Icon tile `.mk` | 13px (42px square; 50px in sandbox card) |
| Toolbar icon button | 12px (44×42) |
| Chips, tags, badges, toggle | 99px |
| Send button `.go` | 50% (44px circle) |
| Storage inputs | 10px |

**Elevation**
- Address bar on hero: `0 10px 28px rgba(20,40,110,.22)`
- Split panel: `0 -6px 24px rgba(0,0,0,.08)`
- Float panel: `0 10px 36px rgba(0,0,0,.22)`
- Toggle knob: `0 1px 3px rgba(0,0,0,.3)`

**Motion**
- Overlays slide: `.25s ease` (`transform`).
- Toggle track/knob `.15s`, chevron rotate `.2s`, toast `.2s`.
- `prefers-reduced-motion`: all of the above are disabled.

**Z-index**: hero children 1 → `.ub` 2 → `.sv` 3 → `.scr` 4 → toast 9.

**Safe areas**: `:root` pads top/bottom with `env(safe-area-inset-*)`; overlays add their own insets. Viewport meta uses `viewport-fit=cover`.

---

## 5. Home screen

Order top to bottom:

1. **Hero** (`.hero`): title `WeDebug`, version chip `v1.0.14` (mono), subtitle "Inspect localhost & live web consoles".
2. **Address bar** (`.url`): code icon tile · mono input (`localhost:3000 or https://…`) · circular blue arrow button (`.go`). Focus: border → `--blue` + 4px `--soft` ring.
3. **Toolbar** (`.nav`, 7 icon buttons, `justify-content: space-between`):

| Id | Icon | Action | State |
|---|---|---|---|
| `bk` | arrow left | Previous opened session | Disabled if no history behind |
| `fw` | arrow right | Next opened session | Disabled if no history ahead |
| `rld` | reload | Reopen current session | Toast "Nothing to reload" if none |
| `hrd` | double arrows | Same as reload + toast "Cache cleared" | – |
| `hm` | home | Close session/settings, clear address bar | Always blue (`.on`) |
| `dv` | phone | Toggle Mobile and Desktop user agent | Blue + `.on` when Desktop |
| `set` | sliders | Open Settings | `.on` while open |

4. **Console Sandbox card** (`.sbx`): flask tile · "Console Sandbox" + `SANDBOX` tag · `sandbox://console` (mono) · "Test live log, warn, error & info output" · chevron. Opens a sandbox session.
5. **Recent sessions** (`#tg`, `#clr`, `#ses`):
   - Header: history icon · "Recent sessions" · count badge · chevron (rotates −90° when collapsed) on the left; trash + **Clear** (blue) on the right.
   - Tapping the header collapses/expands the list (`aria-expanded`).
   - Row: tile (globe for live, `</>` for local) · host (+ `LOCAL` tag for local) · full URL (mono, ellipsis) · ✕ remove button (turns `--err` on hover).
   - Empty state: "Addresses you open will appear here." and Clear is hidden.
   - Seeded with 3 sample items: `dev-miraz.vercel.app` (live), `10.0.2.2:5173` (local), `192.168.0.101:3000` (local).

### Address parsing
- Has `scheme://` → kept as typed.
- Host is `localhost` or an IPv4 address → `http://` + kind **local** (`LOCAL` tag, code icon).
- Anything else → `https://` + kind **live** (globe icon).
- Recent list: dedupe by URL, newest first, max 10.

---

## 6. Session view

Opened by: Open button / Enter, tapping a recent row, or the Sandbox card. Slides up over home (`.sv`, column flex).
The page area always renders as a light "website" (white, own fonts) so app UI and site content are visually distinct.

### 6.1 Top chrome (`.chrome`, surface background)

1. **Address bar**: security tile (green lock for `https`, amber open lock for `http`, blue `</>` for sandbox) · editable mono URL · clear (✕) · blue go button.
2. **Toolbar row**: back · forward · reload · home (left) · **View mode dropdown** · kebab menu (right).
3. **Status strip**: tappable `N ERR` (red) and `N WRN` (amber) pills that jump to Console filtered by that level; shows green "No issues" when both are 0.

**View mode dropdown** (`#vmenu`, current mode has a check mark):

| Mode | Behavior |
|---|---|
| Split screen | Page on top, panel docked below (resizable) |
| Float | Panel floats over the full page (movable, minimizable) |
| Web only | Panel hidden, page full height |
| Debug only | Panel fills the screen, page hidden |

**Kebab menu** (`#kmenu`): Copy URL · Clear cache & reload · Desktop site (toggle, synced with Settings) · Settings · Close session.

### 6.2 Panel layouts

| | Split (default) | Float |
|---|---|---|
| Class on `.sv` | `m-split` | `m-float` |
| Position | Docked below page | Absolute, 10px inset, bottom 10px, height 64%, radius 22, big shadow |
| Move / resize | Drag the grab pill to resize (140px min); tap pill toggles 46% ↔ 84% | Drag the pill or the grip header to move |
| Header | Grab pill only | Grip + "Float" + warn badge · dock-to-split · minimize |
| Minimized | – | Pill button bottom-right: terminal icon + "Float" + warn badge; tap to restore |

`Web only` → class `m-web`, `Debug only` → `m-debug`. Settings → Debug panel layout sets the default (Split/Float) and stays in sync with the dropdown.

### 6.3 Panel structure

1. **Tab bar** (segmented, scrolls horizontally): Console · Network · Storage · Elements, each with an icon and a count badge. Network badge turns red when any request failed.
2. **Tab header**: title + badges (left), icon actions (right).
3. **Filter row**: search field (Console, Network, Storage) + chips.
4. **Output list**.
5. **JavaScript runner** (Console tab only).

### 6.4 Console

- Header actions: auto-scroll toggle · pause/resume stream · copy logs · clear.
- Search "Filter logs"; chips All · Log · Info · Warn · Error with counts (warn/error chips tint when active).
- Entry: level label (`LOG/INF/WRN/ERR`), timestamp with milliseconds, source, message below. Warn/error rows have a colored left border and tinted background.
- Seed on open: info "Connected to <url>" and three warnings (two `HTTP 404`, one deprecated API). A new entry streams in every 2.8s (paused by the pause button).
- Reload clears logs and requests unless "Preserve logs on reload" is on.
- **Run JavaScript** field with `›` prompt and send button. Simulated support: `console.log/info/warn/error(...)`, `localStorage|sessionStorage .getItem/.setItem/.removeItem/.clear`, `document.title`, `document.cookie`, `location.href`, `navigator.userAgent`, `window.innerWidth`, plain numbers. Anything else prints a `ReferenceError`.

### 6.5 Network

- Header: request count (green) and `N ERR` (red) badges · pause · clear.
- Search "Filter requests"; chips All · Fetch · XHR · Res · Errors.
- Entry: status pill (green 2xx, amber 3xx, red 4xx/5xx) · method · type (`FETCH/XHR/RES`) · duration (right); path below, host muted. Left border and tint follow status.
- Test buttons "fetch 200" / "fetch 404" on the page add rows (404 also logs a warning).

### 6.6 Storage

Data model: `STOR = { local: [{k, v}], session: [{k, v}], cookie: [{k, v, m}] }` (`m` = attributes).

- Header: store name · entry count · size in bytes · copy as JSON · refresh · add (+) · clear all.
- Chips: localStorage (n) · sessionStorage (n) · Cookies (n); search "Search storage".
- Row: key (blue, mono) + size · value wrapped below (cookies also show attributes) · delete icon. Tap row to edit.
- Editor: Key, Value, (Cookies: Attributes, default `Path=/`), Save / Cancel. Saving an existing key updates it.
- Every change logs an info line to Console. Settings → DOM storage off blocks Local/Session writes with `SecurityError: DOM storage is disabled`; cookies are unaffected.
- The live stream never re-renders this tab while editing.

### 6.7 Elements

- Header: "Elements" + `Auto` badge · tap-to-inspect picker toggle · show-outlines toggle · refresh.
- Chips: **Overview** · **Tree (220)** · **Inspect** · **Meta (12)**.
- Overview: *Viewport Size Preset* card (Responsive / Phone 390 / Tablet 768, badge shows "Full pane" or the width) with live `W × H px · DPR` line; *Tap-to-Inspect Picker* switch card.
- Picker on: page elements get a dashed outline; tapping one selects it (solid outline) and opens Inspect (tag, class, size, text, font, color). Picker turns off automatically when leaving the Elements tab.
- Tree: indented HTML lines. Meta: 12 meta tag rows.

### 6.8 Page preview test buttons

`console.log/info/warn/error`, `localStorage.setItem`, `sessionStorage.setItem`, `document.cookie`, `fetch 200`, `fetch 404`.

---

## 7. Settings screen

Header "Settings" + close (✕). Sections (blue 14px label, card):

| Section | Controls | Default |
|---|---|---|
| Appearance | System / Dark / Light (segmented) | System |
| Debug panel layout | Split screen / Float | Split screen |
| WebView engine | JavaScript execution | On |
| | DOM storage (localStorage) | On |
| | Desktop user agent | Off |
| | Pinch-to-zoom | On |
| | Chrome remote debugging | On |
| | Disable cache | Off |
| Console capture | Preserve logs on reload | Off |
| | Auto-scroll to latest | On (mockup default) |
| | Max buffer chips: 200 / 500 / 1000 / 2000 | 500 |
| Data and cache | Clear recent URLs (empties Recent) · Clear WebView cache (toast) | – |
| About | WeDebug · Version 1.0.14 (build 15) · "Free, local-only Android WebView inspector. No tracking, no cloud required." | – |

Behavior wired in the mockup: Appearance, Layout, Desktop user agent (also drives toolbar `dv` and the preview label), DOM storage, Preserve logs, Auto-scroll, Max buffer, Clear recent URLs. Other toggles only change their own state.

Toggle spec: 46×28 track (`--line` off, `--blue` on), 22px knob (`--surface`) travelling 18px, `role="switch"` with `aria-checked`.

---

## 8. Core flows

```
Home
 ├─ type address + Open/Enter ─┐
 ├─ tap Recent row ────────────┼─► Session view (default mode: Split)
 └─ tap Console Sandbox ───────┘        │
                                        ├─ view mode: Split · Float · Web only · Debug only
                                        ├─ tabs: Console · Network · Storage · Elements
                                        ├─ test buttons / JS runner → Console, Network, Storage
                                        ├─ ERR / WRN pills → Console filtered
                                        ├─ kebab: copy URL · clear cache · desktop site · settings · close
                                        └─ home icon → Home
Home ─ Settings icon ─► Settings (slides up) ─ ✕ / Esc ─► previous screen
Esc: closes Settings first, otherwise closes the session.
```

State kept in memory only (no browser storage): recent list, history (`hist`/`hi`), current session, logs, active tab/filter, panel state, layout, user-agent mode, toggles, storage data.

---

## 9. Component → token cheat sheet

| Component | Background | Border | Text / icon |
|---|---|---|---|
| Hero | gradient `--g*` | – | `#fff` |
| Address bar | `--surface` | `--line` (focus `--blue`) | `--ink`, placeholder `--muted` |
| Send button | `--blue` | – | `--on` |
| Toolbar icon | none (hover `--soft`) | – | `--muted` (active `--blue`) |
| Sandbox card | `--gs1 → --gs2` | `--blue` | `--ink`, `--muted` |
| Icon tile `.mk` | `--soft` (`--surface` in sandbox) | – | `--blue` |
| Tag (`LOCAL`, `SANDBOX`) | none | `--blue` | `--blue` |
| Count badge | `--soft` | `--line` | `--muted` |
| Session row | `--surface` | `--line` | `--ink`, URL `--muted` |
| Debug panel | `--surface` | `--line` | `--ink` |
| View mode button | `--soft` | `--line` | `--blue` |
| Console warn / error row | tint of `--warn` / `--err` (10%) | 3px left border | `--ink` (level label colored) |
| Network row | tint on errors | 3px left border `--ok` / `--warn` / `--err` | `--ink`, host `--muted` |
| Status pill (ERR / WRN) | none | same color | `--err` / `--warn` |
| Active tab | – | 2px `--blue` underline | `--blue` |
| Active chip | `--soft` | `--blue` | `--blue` |
| Primary small button (Save/Add) | `--blue` | `--blue` | `--on` |
| Secondary small button | none | `--line` | `--ink` |
| Error / warn badge | `--err` / `--warn` | – | `--on` |
| Toast | `--ink` | – | `--bg` |

---

## 10. Accessibility

- Every icon-only button has `aria-label`.
- Toggles: `role="switch"` + `aria-checked`; chips/segments: `aria-pressed`; tabs: `role="tab"` + `aria-selected`.
- Overlays: `role="dialog"`, `aria-hidden` toggled; hidden overlays use `visibility: hidden`.
- Focus moves into an overlay on open (handle in session, ✕ in settings); visible 2px `--blue` focus outline everywhere.
- Collapsible Recent uses `aria-expanded` / `aria-controls`.
- Color is never the only signal: log level also reads in the message, status codes are printed.

---

## 11. Implementation notes

- Single file, no storage APIs, fonts from Google Fonts with system fallbacks.
- Ids used by the script: `u go bk fw rld hrd hm dv set tg clr cnt ses sbx sv ci cx cg sbk sfw srl shm vm vmenu km kmenu cs bd page site vpw pt vw tb pnl gr fh dr fd fm tabs th fl out rp ri rs2 fab fb fb2 scr sx eng con mb cu cc toast`.
- Mockup-only behaviors (simulated): log stream, network/elements data, WebView toggles, cache clearing. Replace with real WebView bridge data in the Android app.
