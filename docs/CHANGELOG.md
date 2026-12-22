# Changelog

## [0.10.0] — since 0.9.0 (2026-12-22)

41 commits since v0.9.0.

### Picture-in-Picture
- **Standard flow ported from Grayjay**: platform PiP params, auto-enter on Android 12+, and the video-only PiP layout rendered in place of the player instead of swapping the whole app tree; the custom recovery/self-heal hacks are gone.
- Pausing follows the window lifecycle: expanding back to full screen keeps playing, closing the PiP window pauses.
- App chrome hides instantly in the PiP window.
- The companion screen closes while in PiP and returns on expand/relaunch.

### Player
- **Storyboard preview during hold-to-seek**, drawn as its own overlay (it works with the control bar hidden) at the same height as the slider-drag bubble.
- The storyboard fallback fetch runs concurrently with source resolution.
- **Auto quality defaults to 720p** (source picker and ABR cap); an explicit resolution in Settings still overrides it.
- Plugin request modifiers (VisionOS UA + `rn`) now apply to media requests, snapshotted at resolve time to avoid a V8 lock deadlock.
- Transient YouTube player failures retry once with fresh attestation.
- Source errors keep the details screen, show on the surface, and the focused control has a visible focus ring.

### Subscriptions
- **RSS peek date fix**: the picker stops at the first cached entry and ignores `<updated>` dates YouTube bumps on edits, so old videos no longer look new or reorder the feed.
- Peek rows inherit live/short flags from the channel cache, so live streams and shorts no longer leak through the Videos filter.
- Load-more is explicit again (the bottom auto-trigger was reverted).

### Comments
- Auto-paginating comment list with thread replies: replies expand immediately and stream progressively, expand/collapse is animated, every reply page loads, expansion survives scrolling, and the reply toggle shares the like row.
- The pager's initial page is read again (top comments and replies restored).

### Auth
- Twitch login renders again on old WebViews (zero viewport height workaround), with the login URL loaded once.

### Controls & dual-screen
- D-pad/left-stick axes drive D-pad navigation with key repeat, and focus is visible.
- From 0.9.0 feedback: captions, queue next/previous, dual-screen brightness/volume sync and subs refresh.

## [Unreleased] — since 0.7.0 (2026-09-07)

143 commits; highlights grouped by area. `docs/BLUEJAY-VS-GRAYJAY.md` compares the fork against upstream Grayjay.

### Dual-screen
- **Swap screens** setting (Settings → Dual screen): moves the main video interface to the non-default display and the companion UI to the default one — for devices whose primary panel ordering differs (e.g. Anbernic RG DS vs AYN Thor). Toggling reacts immediately; a freeze-frame mask hides the relaunch flash.
- Companion UI gained a real activity host for the swapped layout (a `Presentation` cannot show on the default display by design), respects the status bar, and re-asserts itself on display add/change/remove events.
- Fixed: presentation-display races (`InvalidDisplayException`), companion stranded in front of the returning main UI, launch-loop guards.

### Player
- **Source-error recovery**: fresh-resolve recovery for expired/reset stream URLs (IO-class errors), parse-error recovery, expiry-aware resume refresh (re-resolves before the buffer drains when the source nears expiry after a long suspension), recovery telemetry counters.
- **Scrub preview**: storyboard thumbnails in a compact token-rounded frame (108 dp, secondary-colored, playhead-consistent) that no longer lifts the control bar.
- **Chapters**: the dedicated button on the bottom overlay was replaced by a clickable current-chapter title with a chevron.
- **Queue semantics**: closing the player empties the queue; videos passing the 95%-watched rule are evicted automatically (head included, with or without autoplay).
- **Watch-progress bleed fixed**: switching videos mid-resolve no longer writes the previous video's position into the new video's history (poisoned thumbnails and resume positions).
- Playhead flash on scrub release fixed; loading spinner in play/pause; dimmed surface on playback end; looping-surface fixes.

### Theming
- **Free-form color picker** (7 curated presets, saturation/value square, hue band, hex input, live swatch) for palette slots, surface styles, and thumbnail tint — no Material color picker exists in M3 1.5, so it's built in-house on Canvas + gestures.
- **Live draft preview**: the app behind the theme editor re-themes instantly while editing; draft cleared on dismiss/save.
- **Three font classes per theme**: Body is the base, Headings and Small text inherit it unless overridden, so one custom font applies everywhere by default.
- **Tall custom fonts no longer break layouts**: the navigation rail measures at its natural height (labels no longer collide with the next icon), and menu rows grow with their label instead of clipping it, so dropdown labels stay vertically centered.
- **Variable icons**: app icons render from the bundled Material Symbols variable font instead of static vectors, so selected/unselected (FILL) and the new per-theme **icon thickness** slider (wght 100–700) are real axis changes. Icons without a font glyph fall back to their vector; an icon pack that reports no weight support disables the slider and keeps the stored value for later.
- **Bundled icon packs**: each theme can pick Material Symbols (variable font) or the stroke-based **Lucide**, **Phosphor** and **Iconoir** sets; the thickness slider scales their stroke width. See `docs/ICON-PACKS.md`.
- **Theme export/import**: share any custom theme as a self-contained ZIP (`bluejay-theme-*.zip`) with a versioned manifest, colors, per-class fonts and per-surface textures; import validates type/version, dedups ids and re-links assets.
- **Thumbnail contrast** setting after Desaturate; thumbnails tinted with strength + blend mode; per-theme surface skins/textures, fonts, and video-card text colors follow the theme's Text slot.
- The theme editor's Custom (per-surface overrides) tab is hidden pending maturity.

### Feeds & content
- **Tighter video-card title leading** (18 sp at the default size) that still scales with the font-size preference.
- **Subs caching**: no spinner flash on revisits (in-memory pager reuse), load-more pages persisted, stale-while-revalidate file cache (no more blank spinner on old caches); 10-channel batched global feed fetch.
- **Bottom overdrag load-more** on Home, Subscriptions, and channel tabs.
- **Homebrew recommendations**: weighted interleave of platform home + unwatched subs + top creators, with spawn-probability sliders, recency window, and hidden-content probability tiers.
- Subscription date corruption repair + R8 keep rules (Room `_Impl` stripping made "All subs" empty).

### Watch states & library
- Watch-later **auto-cleanup** toggle (Settings → Content → Library): removes videos that pass the 95%-watched rule.
- Unified watch-state policy module (`WatchState`), continue-watching pool size, history-based Started/Watched filters on subs.

### Plugins & login
- **YouTube login auto-selects the profile**: after the password/2FA step the channel switcher no longer stops the flow when the account has a single profile; with several profiles it falls back to the manual chooser.

### Platform & infrastructure
- **Demo mode** (Settings → About): simulated content from 18 bundled public-domain artworks, no network fetch. The feed, library (saved sections + playlists), Dash stats/top creators, notifications and search history all become deterministic placeholders; each video plays its own thumbnail as the image, with lorem-ipsum descriptions. Demo data never touches history, caches or the real library.
- **Updates from GitHub releases**: check/download/install with confirm-before-download.
- **Dependency version catalog** (`gradle/libs.versions.toml`), Compose BOM 2026.08 / Material3 1.5.0-beta02, protobuf/ffmpeg vendoring, R8 keep rules for Javet/V8 and protobuf-lite.
- **12-locale i18n** (ar, de, es, fr, it, ja, ko, pt, ru, tr, zh) after extracting 333 strings into `core/ui`.
- **Backup hardening**: WAL checkpoint + integrity check before export/import, automatic pre-migration DB snapshots (last 2 kept), write-verify-swap for auto-backups, per-store row-count summary logged.
- Refactor waves: PlayerRepositoryImpl (1349→757), PlayerViewModel/PlayerView, SettingsScreen (2974→798), StatePlatform (1157→653), SabrSession, CompanionPages; legacy `GlobalScope`/`runBlocking` cleanup; instrumented lock/unlock regression test; jank profiling script + macrobenchmarks.
- Housekeeping: `.gitmodules` repaired, About links and plugin-docs URL corrected, 16 stale branches deleted, history squashed.
