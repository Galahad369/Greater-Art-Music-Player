# Greater Art Desktop — native Windows edition

Current source: **0.1.35/code36 — SOURCE_ONLY**. Windows CI pins CodeQL v4.39.7 and exercises local-only installer test extraction without overwriting an existing MSI. See [the handoff and verification limits](HANDOFF.md). The last verified preview remains **0.1.21/code22**: WinUI Nodes has final-position drag release, bounded large-library sampling, compact filters/groups/display/forces controls, zoom-aware labels, local focus, keyboard/pan access and separate WinUI preferences. Both final real 1080p and 4K runs passed all **16** exploration-control, **6** transform/ABI and **4** isolated preference checks each with **209 nodes / 895 edges**. Native self-tests passed **81/81**, bridge checks **15,378 assertions**, pure-model checks **85/85** and version tests **9/9**. Mini/fullscreen/repeat transfers retained original playback identity without quality caps; muted tests do not prove acoustic output. See [the verification receipt and exact hashes](winui/VERIFICATION_0.1.21.md), [the WinUI preview](winui/README.md), [research and design decisions](docs/WINUI_REBUILD.md) and [migration status](docs/WINUI_PARITY.md).

This preview uses the existing C++ playback and graph services. It does not replace the complete native edition and is not full parity or a production release. Physical-pointer, Narrator, signing and clean-machine checks remain open. The completed binary/capture evidence is in `desktop/winui/artifacts/nodes-0.1.21-delivery-check`; the bundle remained unchanged throughout both final runs and the captures were visually inspected. Delivery is a runnable publish folder, not a newly frozen ZIP or installer. Visual A/B captures also caught and confirmed the fix for a Grid clipping negative-world graph geometry before the camera transform: numeric projection passes alone were insufficient. Canvas-hosted world Paths now preserve all graph quadrants, and the radius floor keeps hubs larger at fit zoom. This desktop work does not modify Android; preserve concurrent Android edits from the other chat.

The last recorded native delivery in this checkout is **0.1.16/code17**. Its original C++/Win32 application has an activity rail, resizable Stack / Library / Nodes panes, collapsed Settings and a fixed dock. Older frozen artifacts are preserved, including consumed 0.1.17 and 0.1.18 identities.

## Install and run

[Artifact hashes and installed test receipt](RELEASE_0.1.16.md) · [Android-to-Windows source/control inventory](docs/ANDROID_WINDOWS_PARITY.md).

Use **GreaterArt-Desktop-Setup-0.1.16.exe** from the local desktop/releases directory. Double-click, leave **Create desktop shortcut** selected, then Install. The per-user setup also creates a Start menu entry. Installation and playback are offline. Add a local folder to populate Library.

Installed app: `%LOCALAPPDATA%/Programs/GreaterArtDesktop/GreaterArt.exe`.
Settings/cache: `%LOCALAPPDATA%/GreaterArtDesktopNative/`.
Uninstall through Windows Installed apps; original media and preferences are retained.

The portable edition is a **ZIP**, not an isolated EXE: extract the whole folder and run GreaterArt.exe beside its six codec DLLs. The previous 0.1.1 single-EXE build stays preserved; do not replace or relabel it.

## Original, offline playback

No VLC, external player, Java, Electron, browser shell, accounts, telemetry, updater or runtime download. Native Windows Media Foundation remains the primary video renderer. Approved FFmpeg 9.0.2 libraries are built from pinned source, dynamically linked in-process for audio decoding/analysis and WASAPI output. Compatible modified libraries are replaceable. Exact corresponding source and LGPL notices accompany the package; see [codec boundary](native/CODECS.md).

No source resolution, bitrate or FPS constraints, proxies, thumbnail-video substitution or transcoding. Unsupported native video remains an explicit limitation; bundled video rendering is not yet wired. Windows N still needs its system media components. Selected local folders only; UNC/network roots, URL playback, alternate streams and reparse traversal are rejected.

Build-time dependencies are not installed app dependencies: Visual Studio C++/Windows SDK, source-build vcpkg and WiX 3.

## Working scope

- Rectangular Library rows, current-only playing marker/tap nudge, search/reset, favorites, chosen folders, Unicode, sort; local M3U8 import/export and separate playlists.
- Up to eight sources mixed on one sample clock and WASAPI output, fractional-sample offsets, gain/mute/solo, primary-bounded group loop and fine nudges. Calibrated process-specific output tests detect a one-sample error. Automatic musical matching remains simpler, confidence-gated RMS/onset alignment—not a guarantee that different performances align perfectly.
- Filename-similarity Nodes graph with live damped springs, node-size collision spacing and weighted hubs. Middle mouse or Space+drag pans over nodes; empty-space drag also pans. Wheel zoom stays under the cursor, dragged nodes pull their neighbors, hover highlights links, and physics settles at idle. The gear exposes center/repel/link force and link distance. Wand reveal, neighbor/link threshold controls and versioned cache remain available. See [physics and verification](docs/NODES_PHYSICS.md).
- Fixed seek/transport, first-class speed, lock, whole-frame monitor fullscreen, borderless Mini, direct Mini↔expanded transfer.
- Selected-media metadata/artwork, bounded waveform disk cache, local synchronized LRC, A–B repeat, sleep timer, resume, opt-in history/burn, optional spinning audio disc.
- Live-video/artwork Classic and Adaptive Ambient, using the original decoder with no second video player. Aspect-preserving custom image Crop(default)/Fit; no Stretch. Complete Android Adaptive controls and tiled Stack video wallpaper remain pending.
- One native Share button offers current original file, queue M3U8 or queue files. Windows Share/media keys are implemented; full target-application acceptance remains pending.
- Native accessible button names/roles/bounds and keyboard transport/slider navigation; high contrast, fonts, partial six-language UI. Ctrl+click inspects a drawn control when Developer mode is enabled.
- Original antialiased vector icons at physical DPI, multi-size application icon, compositor-paced marquee/control presentation and reused paint buffers. [Render checks and 180 Hz acceptance boundary](docs/HIGH_DPI_ICONS.md).

## Planned one-click playback preset

Save a named preset with several independent local queues and their levels. One click in the Windows app should start the preset through the existing Stack mixer. The first use case has four local lanes, including one that cycles a two-file queue. Keep each lane's play, pause, level and mute controls available. Clicking the preset again should reuse active lanes and show any missing sources.

A preset can include optional video links. Open those in the user's browser as part of the same click and show when the browser still needs a Play click. Keep local playback offline. Keep the preset's start as a deliberate user action.

Before delivery, test the exact Windows build with the full preset, an already active lane, a missing source and a second click. Compare memory use and audible playback with the separate-player setup. Check that regular playback and source quality still work.

## Build and verify

```powershell
./desktop/native/build-codecs.ps1 -VcpkgExe 'C:/path/to/vcpkg.exe'
./desktop/native/build.ps1 -RequireCodecs
./desktop/native/package.ps1 -WixPath 'C:/path/to/wix3'
python desktop/packaging/validate_version.py
python desktop/packaging/test_version.py
./desktop/native/build/GreaterArt.exe --self-test 'C:/owned/test-output'
./desktop/native/build/GreaterArt.exe --verify-audio 'C:/owned/audio-fixture.wav' 'C:/owned/audio-output'
./desktop/native/build/GreaterArt.exe --verify-stack-audio 'C:/owned/video-fixture.mp4' 'C:/owned/stack-output'
./desktop/native/build/GreaterArt.exe --verify-stack-output 'C:/owned/calibrated-output'
./desktop/native/build/GreaterArt.exe --verify-ambient 'C:/owned/red-blue-green.mp4' 'C:/owned/ambient-output'
./desktop/native/build/GreaterArt.exe --verify 'C:/owned/video-fixture.mp4' 'C:/owned/probe-output'
./desktop/native/build/GreaterArt.exe --verify-graph 'C:/owned/local-video.mp4' 'C:/owned/graph-output'
```

`--self-test` accepts an ordinary local absolute or relative path for a new output directory. Use an existing parent that you control and keep stable throughout the test. Network drives, device paths and linked parent folders are rejected. It returns exit code 2 if it cannot create the directory or write the reports. Use a new path for each run.

`--verify-stack-output` uses the same fresh local output-directory rule. Existing directories are preserved, and report or WAV write failures return exit code 2.

`--verify-audio`, `--verify-stack-audio` and `--verify-routing` use the same output rule. They require an existing ordinary local media file. Linked files and linked parent folders are rejected.

GUI probes also require an ordinary local fixture and a fresh output directory. An optional adjacent lyrics file is read only when its path stays on a local drive and contains no linked components.

The native build writes its icon in a fresh working directory before replacing the generated `build/app.ico`. For a direct check, run `--write-icon app.ico` with an empty local working directory that you control. Other destination names and existing outputs return exit code 2.

Recognized native diagnostic commands with missing or extra arguments return exit code 2 before the normal app starts.

Tests isolate all generated settings. The video probe captures **only owned HWNDs**, checks real rendering, six voices, fullscreen bounds and renderer handoffs. The audio probe checks actual WASAPI timeline behavior; neither proves what six real covers sound like.

## Remaining gates

Not full Android parity or production release. Bundled video-renderer coverage, instrumental/time-warp matching, all translations, full queue editing/smart playlists/recommendations, ReplayGain/EQ, URI-platform equivalents, full Adaptive controls/tiled backgrounds, touch/gesture parity, Narrator, endpoint changes, clean-machine, mixed-DPI and physical 180 Hz acceptance remain open.

Unsigned: embedded payload hashes detect corruption, not publisher identity. Never disable Windows protections. See [handoff](HANDOFF.md), [parity matrix](PARITY.md), [version policy](VERSION_DESKTOP.md) and the versioned artifact receipt. Android source/APKs are independent and unchanged by this desktop checkpoint.
