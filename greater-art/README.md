# Greater Art — Offline Android Media Player

Greater Art is a native Kotlin/Jetpack Compose player for local music and video. It scans supported media under Android's `Download` folder and is intentionally local-first: **no Internet permission, ads, accounts, analytics, telemetry, or cloud playback dependency**.

## Current Android builds

- Latest source: **1.22.70 / code 391 — SOURCE_ONLY** in the public release ledger. This commit changes only repository sync tooling and version metadata; it does not change app behavior. The most recent local A55-tested candidate is 1.22.69, signed with a private maintenance key and stored outside this public repository. It is not a public release. The approved public 1.21.93 download is unchanged. See [HANDOFF.md](HANDOFF.md) for acceptance limits.

In **Stack → Saved Stacks**, open an incomplete mix and choose **Locate file** for the missing take. Its slot, levels, timing and primary role stay in place. Use **Save Stack** for an editable preset or **Export mix as WAV** for an audio file. Android Files can also open a single audio or video file in Greater Art without importing its folder. In Library, use **Browse by** for artists, albums or folders. Long videos have separate continue points. In fullscreen, **Audio and subtitles** selects an embedded track or opens a local SRT/WebVTT caption file.
- The retained [1.22.33 disabled PCM experiment](docs/STACK_PCM_KERNEL_1.22.33.md) and its incomplete backing/output/parity gates remain unchanged. No production engine replacement, public release, push or merge.
- [Later acceptance checkpoint](docs/STACK_ALIGNMENT_ACCEPTANCE_1.22.33.md): current A55 picture Quick/Wide regressions pass. A different clean-reference sound experiment passes 18 known numeric controls but fails a stronger independent-region check and the six-original target. Earlier actual-mix gain failures remain. No production adoption, full backing or release acceptance.
- Verified repository download: [GreaterArt-1.21.93.apk](releases/GreaterArt-1.21.93.apk), code 316. See the [release receipt](docs/RELEASE_1.21.93.md) for signing and test limits.

Normal Now Playing toolbar buttons and transport controls sit directly on Ambient without rounded backplates. Inactive queue rows are transparent; the current track stays highlighted. Compatible SDR video extends a coherent light streak in its sampled color. Uncertain directions keep the soft glow. HDR and Power saving keep native video with automatic sampled glow. Stack picture alignment starts with a quick ±2-second search across three sections. The historical 1.22.26 APK passed the frozen six-take A55 picture Quick/Wide dispositions. This is picture evidence only; it does not prove backing-music sound alignment or the current mixed-output goal. **Wider search (±30 s)** checks more of the video. Picture estimates remain frame-limited; sound estimates can still be affected by vocals. Review offsets before applying. Uncertain tracks stay unchanged and retain manual controls. Applying a suggestion is not proof of output sync. Playback quality is unchanged.

The 1.21.93 maintenance APK includes compact controls, reflected Ambient, the subtle Library current-track dot, and a keyboard-safe dock. Shared output remains disabled; its [high-resolution and function-parity gates](docs/STACK_SHARED_OUTPUT_REFINEMENT_2026-10-28.md) are incomplete. [Physical performance measurements](../docs/LIBRARY_AUDIT_2026-10-24.md), full rotation, and acoustic Stack validation remain unresolved. The independent [safe sync workflow](../docs/SAFE_SYNC.md) remains available. Adaptive Dynamic combines
Classic/Aurora/Bloom/Flow; Classic remains available. See
[implementation/evidence](docs/ADAPTIVE_AMBIENT_2.md).

This release also integrates Mini/Android PiP/No Floating, queue Locate, bounded
PiP startup readiness and an independent High Contrast palette. Complete evidence
and remaining acceptance: [engineering report](docs/QUALITY_PASS_2026-10-12.md).

Source settings: collapsed sections, readable palette swatches, independent
Small/Medium/Large Mini sizing and working Library artwork sizing. Ambient is an
optional video-colour gradient, with no extra decoder. See the
[branch/issue review](docs/BRANCH_AND_ISSUE_REVIEW_2026-10-10.md) for integration,
historical APK dispositions and unresolved physical/admin acceptance gates.

The historical **1.21.39 / code262 sideload APK** remains [preserved here](releases/GreaterArt-1.21.39.apk), not the current download. Physical-phone and production signing acceptance remain pending. A selected SAF folder can supply Library playback, metadata, embedded artwork, waveforms and Stack readers. Clearing the folder returns to recursive Download discovery. URI sidecar reading, sharing/deletion and the final storage-permission migration are not complete. Adaptive Stack drift control
is model-backed; audible improvement still requires physical listening.
Calibrated internal-output probes now demonstrate remaining independent-player
drift on the emulator; shared-clock output fixes the generated probe only in the
default-off prototype. See [actual measurements and unresolved work](docs/STACK_BACKING_ALIGNMENT_1.21.27.md).
Stack v8 weights shared instrumental attacks and harmonic progression, accepts only
distributed confident timing maps, and preserves uncertain/manual offsets.
Local repeated-beat alternatives are resolved across the song rather than discarded;
complete timing decisions are cached separately from bounded instrument features.
Saved Stacks retain fractional offsets and linear scale; existing companions apply these
with pitch preserved. Nonuniform tempo/ambiguous arrangements abstain.
Main's fullscreen-lock and Void OLED changes are preserved. The foreground
Library/Settings, expanded Now Playing overlay and landscape fullscreen keep the
display awake whether or not audio/video is playing. Detached Mini Window and PiP
do not keep the display awake. These existing behaviors are retained in the current maintenance build; the release receipt defines the tested scope.

The previous **1.21.18 / code 241** stage introduced the shared thumbnail scheduler and cache-pressure improvements:
immediate RAM hits during fling; bounded, deduplicated viewport-priority misses;
cooperative cancellation; two-entry idle disk-only prefetch; sampled disk decoding;
playback-aware allocation-byte budget; and verified-byte embedded/folder-cover reuse.
The previous per-row fling delay is replaced, not stacked on top. Source playback
quality is unchanged. No new permissions or dependencies.

[Implementation and remaining Stack stages](docs/PERFORMANCE_AND_STACK_UPGRADE_PLAN.md)
· [verification and inherited release-metadata problems](HANDOFF.md).
Bounded HPSS-weighted analysis and linear timing maps are implemented in source;
HPSS is not vocal removal. Shared-clock output is implemented only as a separate
debug/test prototype; physical output performance and production adoption are pending.

Latest verified local maintenance sideload: **1.21.93/code316** (see the [receipt](docs/RELEASE_1.21.93.md) for bounded emulator QA, artifact hash and provenance limits). Historical 1.21.37/code260 and 1.21.39/code262 artifacts remain immutable. Last owner-confirmed physical release remains 1.21.18/code241.

Earlier verified build: **1.15.77/code207**, exact app source `bc1c645a3be77a0b64c4c0c523b85ccd242e292d`. It preserves the reviewed Stack alignment/readiness work and adds guarded decoder-pressure recovery so stale recovery coroutines cannot pause or publish into a replacement Stack. The API 36 verification boundary in HANDOFF covers build/lint/tests, package/version/signature checks, local media playback, Stack transitions, Mini/fullscreen/return flows and zero fatal exceptions in the tested session. This is not real-phone acoustic synchronization proof, and fixed offsets do not time-warp different arrangements or tempos.

- Historical verified build: **1.15.77**, code **207**; not the current download.
- Application ID: `com.local.listentomusic`
- APK: `releases/GreaterArt-1.15.77.apk`
- APK SHA-256: `2d1d5edb67013a1ecc39daa3f83903ac1a9d127ef0d69a2db414f500d841024f`
- Signing certificate SHA-256: `9e28eb45b3b171c3ea47d7da942d28d88b16538885e392a6971a80906d612fbf`
- Library, Nodes and Stack share one header. Stack's fixed transport replaces the duplicate dock; Now Playing uses its flexible list for Stack tracks so seek/repeat/previous/play/next/speed remain visible.
- **Background:** Now-playing video is the default mode, with **Cut to screen size (Crop)** as default scale. **Fit** preserves the whole frame and tiles two or more Stack videos behind the three browsing pages. Stretch is removed; legacy Stretch settings migrate to Crop. Companion tiles are silent video-only previews following the original audio clocks; hiding them releases their decoders, and tile errors do not stop singers. Full-quality multi-video rendering depends on hardware capacity. No source resolution, frame-rate or bitrate caps are added.
- **Surface boundary:** docked service registration no longer blocks wallpaper ownership. One primary decoder/surface is reused across wallpaper, Now Playing, fullscreen and Mini. While wallpaper owns it, the dock shows artwork rather than an empty black view or another primary decoder.
- **Ambient/cache/diagnostics:** gradients use representative colors read from the existing video surface; interpolation runs during drawing, not whole-player recomposition. Shared repositories use bounded, atomic disk caches with malformed-file recovery. Private bounded failure records and Android exit reasons are available locally in DEV, without uploading paths or logs.
- v1.13.20 keeps detached Mini hidden over Settings and other in-app pages while preserving Library's dock and Android Home's detached presentation.
- v1.13.19 guards delayed session restore from replacing a newly selected song, moves final playback saving off the main thread, fits detached Mini to the media aspect without an opaque edge, and keeps theme updates from restoring its background. Metal highlights are now static and the audio cover no longer pulses continuously; long Now Playing titles make one restrained reveal. No media quality limit or new permission was added.
- v1.13.10 closes Now Playing directly to detached Mini, adds a reversible control lock and scrolling long-title marquee, keeps single video taps inert, replaces the bulky jump cue with a compact three-chevron animation, and raises the center play/pause control slightly. The 1.13.9 mini-window stroke removal remains in place. No new file-copy cache or media quality cap was added.
- v1.13.8 gives video fullscreen a landscape Activity so Android can rotate the whole frame; the normal expanded player remains a floating overlay. It restores expanded safe-area insets after the dock/mini state, lets taps reach video controls above the native surface, and disables bulk thumbnail preloading to avoid competing with playback. The A55-sized API 36 emulator showed a fitted portrait player and an uncropped landscape video; real Samsung A55 transition testing is still required.
- v1.13.7 fixes the 1.13.6 Library song-tap crash in the unified floating player and checks floating-window permission at launch and in Dev Mode. An emulator smoke test covered song selection and expanded Now Playing; Samsung phone verification remains important.
- v1.13.6 uses one persistent WindowManager player for Library-docked,
  detached Mini, and expanded Now Playing. The dock keeps a single play/pause
  control and a media preview sized exactly like detached Mini. Expanded mode
  reuses the same PlayerView; fullscreen changes the overlay window itself.
  Subtle title/control shadows clarify boundaries, and the red quit target is
  four physical pixels higher. Phone-level transition checks are still needed.
- v1.13.5 docks the actual persistent Mini Window overlay at Library's bottom,
  then resizes that same window and PlayerView into a draggable media-only player
  on Home. The separate Compose mini-player is gone. Dropping Mini on the red X
  stops playback and removes the existing task without launching Library; the X
  sits four physical pixels higher. No media-quality cap was added. Device
  transition checks remain pending because no Android device was connected.
- v1.13.4 uses one compact-player view and shared playback connection inside
  Library and outside the app. Both have a 61.5 dp content height with title,
  preview, progress and controls. Only the current Library track has green bars;
  taps use a brief directional nudge. Repeat-one no longer erases valid frame
  evidence. Mini reveal is readiness-gated; real-device Home transitions still
  require verification. No source-quality reduction was introduced.
- v1.13.3 makes the Library mini-player edge-to-edge and rectangular, using the
  same preview dimensions as Mini Window. Detached Mini is hidden and untouchable
  whenever Library or expanded Now Playing is visible. Leaving Library or closing
  expanded Now Playing hands playback to Mini; the player's Home/pull-down returns
  to Library instead. The original DEV button, report, copy, inspection and technical
  controls are restored, including diagnostics inside the expanded player.
  Search sits beside Favourite and Share; the redundant Queue heading is removed,
  leaving more room for the scrollable list without moving the fixed controls.
- v1.13.2 fills the usable screen with Now Playing: no side/bottom percentage
  margins and no duplicate system-bar padding. The top grab handle follows a
  downward drag; a short pull springs back, a completed pull returns to Library
  without stopping playback. Android Home/Recents requests Mini Window instead.
  Library media rows and thumbnails are rectangular. Action icons are larger
  inside their unchanged buttons. DEV now selects elements immediately on tap;
  hold DEV to view/copy the local report. No video-quality limit was added.
- v1.12.7 introduced Now Playing in a focusable system overlay. Its single Share button
  offers the current original media file or an M3U8 export of the queue; a
  transient internal Activity lets Android's share sheet receive input above the
  overlay. The queue header now keeps Search without a duplicate Share control.
  Library rows reserve a stable artwork/title alignment slot and respond subtly
  to press and active-track changes. Developer Mode shows a short status first,
  with the full report behind Technical details. The overlay's presentation-only
  ViewModel no longer triggers a second library scan, thumbnail/waveform warmup,
  or duplicate play-history recording.
- v1.12.6 moves Now Playing into a system overlay rather than an in-Activity
  sheet. Mini Window can expand directly back to that overlay.
- v1.12.5 makes the Now Playing ↔ Mini Window surface handoff symmetric and
  readiness-gated. The working source surface stays alive until the destination owns
  the player and renders its first frame; audio transitions do not wait on a video
  frame. Mini Window returns directly to Now Playing without a task animation.
- The release also adds a repository version-consistency gate so the Gradle version,
  READMEs, handoff, landing-page link, release APK and APK SHA-256 cannot silently
  drift apart again. See the
  [ChatGPT → Hermes build playbook](docs/CHATGPT_TO_HERMES_BUILD_PLAYBOOK.md).
- v1.12.3 fixes Favorites for filenames whose persisted path uses URL-safe Base64,
  including affected CJK paths. The reader accepts both legacy standard Base64 and
  the current URL-safe format. Favorites can now be played and shared as a real list.
  Now Playing also places the title, Favorite and current-file Share actions in one
  compact row, with Queue/Search/queue export grouped directly above the queue.
- v1.12.2 keeps the playback journey library-first: tapping a Library row starts playback in
  place, while tapping the live Library mini-player deliberately opens Now Playing.
  The list now draws behind that player instead of reserving a permanent blank band;
  only its scroll-end inset keeps the final row reachable.
- Hold an actively playing video for 700 ms for temporary 2× playback. Releasing
  restores the exact prior speed without changing the saved preference. Queue search,
  local Favorites, original-file sharing, multi-file sharing and portable M3U8 list
  sharing are available without adding network access.
- Video surface ownership now keeps the same PlayerView through media transitions and
  cross-checks Media3's current-media first-frame signal. This removes the unnecessary
  surface recreation behind misleading `READY_VIDEO_NO_FRAME` warnings; see
  [the 1.12.2 surface note](docs/SURFACE_DEBUG_1.12.2.md).
- The mini-window preserves the established visible `103×56dp` widescreen footprint,
  switches to `56×56dp` for square art/video, reaches screen edges without a hidden
  gutter, shows embedded audio artwork, and applies a strong transparent red tint
  only while it overlaps the real close target. The target is another three physical
  pixels higher than 1.11.7.
- Library search now uses a focused liquid-metal treatment and a clear action; the
  top bar uses denser controls. Initial loading uses the real app mark. Now Playing
  keeps side-only double-tap seeking with one restrained YouTube-style cue, adds an
  optional pause-aware black-disc presentation for audio, and leaves the center
  double-tap zone inert.
- Optional play history is disabled by default. When enabled, successful playback
  transitions are stored locally (up to 500 entries), never included in settings
  backups, and can be permanently burned from the Library. Resetting app settings
  also clears it. Developer inspection can cycle through overlapping tagged elements.
- Two standalone phone films document the exact journey: the
  [user film](../greater-art-user-demo.html) and the
  [technical journey](../greater-art-technical-demo.html).

Versioned APKs are never overwritten.

## Core experience

### Library and playback

- Recursive local media discovery under `Download`.
- Media3 playback through a `MediaLibraryService` with background/system media controls.
- Library search, sorting, playlists, custom ordering, M3U/M3U8 import/export, and local metadata overrides.
- Tapping a Library row starts playback in place; tapping the live Library mini-player opens Now Playing.
- Repeat Off / One / All / Random, playback speed, seek, next/previous, optional A–B practice, and optional sleep controls.
- Local Favorites and queue-only search without rebuilding playback order.
- Optional local play history is off by default and remains device-local.
- Bluetooth output removal pauses playback before audio can spill to the phone speaker.

### Video and floating playback

- Full local video playback, rotation, fullscreen, and Android picture-in-picture.
- Hold an actively playing foreground video for 700 ms for temporary 2× playback; release/cancel restores the exact prior speed.
- Three floating modes:
  - `COMPACT` — Android-controlled compact PiP.
  - `FOLLOW_VIDEO` — PiP following video aspect ratio.
  - `MINI_WINDOW` — tiny draggable system overlay.
- Shared video-surface ownership coordinates Library, Now Playing, fullscreen/PiP, and the mini-window without intentionally lowering source resolution or frame rate.

### Local text, waveform, and library tools

- Matching local LRC plus embedded lyric fallback.
- CUE virtual tracks and local SRT/TTML support where applicable.
- Cached decoded waveform peaks with playback coloring and a precise playhead; the waveform does not fabricate equalizer motion.
- Filename-similarity **Nodes** graph with pan, pinch, drag, find, and tap-to-play.
- Natural sorting, multi-selection, rule playlists, duplicate tools, and local title/cover overrides.

### Sharing

- Share an original media file through Android's system Sharesheet.
- Explicit multi-file sharing without loading the files into RAM.
- Portable M3U8 sharing for the current Library, playlist, or queue.
- Temporary share access is URI-based; raw private filesystem paths are not the sharing API.

### Appearance

- Dark/light liquid-metal backgrounds.
- User-selected image or muted looping video background.
- Current-video background mode.
- Multiple text styles and bundled open-licensed fonts.
- English, Traditional Chinese, Japanese, German, French, and Cantonese interface options.

### Developer mode

Developer Mode is optional and local. It exposes playback state, cache/waveform facts, surface ownership/generation diagnostics, and tagged UI regions for troubleshooting. Diagnostics are evidence about application events; they are not a substitute for observing pixels on a real device.

## Privacy

The packaged manifest intentionally contains **no `INTERNET` permission** and removes Media3's transitive network-state permission.

Media files, preferences, playlists, Favorites, optional history, thumbnails, waveform cache, and selected backgrounds remain on-device unless the user explicitly invokes an Android share/export action.

This personal sideload build uses `MANAGE_EXTERNAL_STORAGE` to scan media under `Download`. A Play Store distribution would need a different storage strategy such as a persisted Storage Access Framework folder grant.

## Build

Requirements:

- JDK 21
- Android SDK / API 37

From the repository root, run the [optimized APK gate](docs/ANDROID_RELEASE_GATE.md):

```powershell
python -B scripts/greater-art-android-gate.py build --out ../output/android-release-1.22.19-next-check
```

This runs preflight then `:app:assembleRelease` with R8 code optimization. The exact APK and device smoke must pass before completion. The debug builder is for development only; publishing remains separate. See [the size comparison and scroll fixes to preserve](HANDOFF.md#keep-optimized-builds-and-smooth-scrolling).

Verified repository release artifact:

```text
releases/GreaterArt-1.21.93.apk
```

Versioned APKs are never overwritten. The optimized 1.21.93 sideload uses the
existing pinned personal certificate to preserve update compatibility. Release
builds require explicit signing configuration; see the [receipt](docs/RELEASE_1.21.93.md).

The repository does not contain the personal release keystore.

## Architecture

```text
app/src/main/java/com/local/listentomusic/
├── MainActivity.kt
├── MainViewModel.kt
├── data/
│   ├── AppPreferences.kt
│   ├── MediaScanner.kt
│   ├── MetadataIndex.kt
│   ├── ThumbnailRepository.kt
│   └── WaveformRepository.kt
├── graph/
│   ├── FilenameSimilarity.kt
│   ├── GraphBuilder.kt
│   └── GraphLayout.kt
├── model/
├── playback/
│   ├── PlaybackService.kt
│   ├── ParallelPlayback.kt
│   ├── MiniWindowOverlayService.kt
│   └── NowPlayingOverlayService.kt
└── ui/
    ├── GreaterArtApp.kt
    ├── LibraryScreen.kt
    ├── NowPlayingScreen.kt
    ├── ShareProxyActivity.kt
    ├── SettingsScreen.kt
    └── components/
```

## Important engineering invariants

- Playback/audio and the visible primary video have priority over decorative effects.
- Do not cap source video resolution, bitrate, or frame rate to hide rendering problems.
- A stale video view must never clear a newer owner's active output.
- Same-owner/same-view/same-player reconciliation must remain a no-op.
- Hidden/completely covered UI should not continue expensive decorative rendering.
- Do not rebuild playback queues merely because search/filter presentation changes.
- Keep the application ID and signing certificate stable for install/update continuity.
- No network, account, analytics, or telemetry dependency should be introduced casually.

## Verification boundary

For **1.21.93/code316**, exact source
`58048b54e4119c3aad50ca99d4595afe479653c3` passed 473 JVM tests,
lint with 0 errors/47 warnings/4 hints, and 23 focused debug-instrumentation cases.
The optimized, non-debuggable APK is a separate artifact; its signing, manifest,
hash, alignment and native emulator smoke evidence are recorded in the
[release receipt](docs/RELEASE_1.21.93.md). Debug instrumentation is not proof
of R8 behavior, physical frame pacing, acoustic synchronization or universal
crash freedom. Complete fullscreen-rotation acceptance remains open.

### Historical 1.12.7 record — not the current release

For 1.12.7 (code 88): 105 unit tests passed; lint reports 0 errors, 18 warnings and 1 hint;
the debug build, APK v2 signature and 16 KiB alignment checks passed. The application
ID and pinned signing certificate are unchanged, and the packaged manifest has no
INTERNET permission. No Android device was connected for this review build.

APK: `releases/GreaterArt-1.12.7.apk` (26,852,621 bytes)

SHA-256: `ba584647e7f742ddf16ad1f736f610ca532b18e63dbeebaaff26928ba79923a4`.

Real-device checks remain required for visible surface output, overlay geometry, Sharesheet receivers, Bluetooth behavior, hold-to-2× cancellation, and device-specific performance.

## Current technical notes

- [HANDOFF.md](HANDOFF.md) — concise continuation state and non-negotiable invariants.
- [docs/CHATGPT_TO_HERMES_BUILD_PLAYBOOK.md](docs/CHATGPT_TO_HERMES_BUILD_PLAYBOOK.md) — exact recovery and release procedure when ChatGPT/GitHub work must be pulled and built by Hermes.
- [docs/NODES.md](docs/NODES.md) — filename graph behavior and limits.
- [docs/SURFACE_DEBUG_1.12.2.md](docs/SURFACE_DEBUG_1.12.2.md) — current surface-warning diagnosis.
- [docs/LOCAL-FUTURES-1.12.2.md](docs/LOCAL-FUTURES-1.12.2.md) — architecture-only future possibilities.

Public demonstrations:

- [User demonstration](../greater-art-user-demo.html)
- [Technical demonstration](../greater-art-technical-demo.html)

Historical drafts and superseded release briefs are intentionally left to Git history rather than kept in the active documentation tree.
