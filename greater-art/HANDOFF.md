# HANDOFF — Greater Art Android Media Player

Start here for current source, build status and the next checks. The [full earlier handoff](docs/archive/HANDOFF_2026-11-29.md) preserves older decisions, receipts and failed experiments.

## Workspace and output map

- [Repository layout](../docs/WORKSPACE_LAYOUT.md): Android, desktop, tooling, public site and docs.
- Build Android from `greater-art/`, with `app/` as the app module. Build Windows from `desktop/`.
- Use the local `App/output/README.md` to find exact APKs and receipts. Put new local evidence under `App/output/runs/<date>-<task>/`, outside this public checkout. Do not add private APKs, keys, media, raw logs or Android Studio state to Git.

## Current Android builds

- **1.22.78 / code 399 — SOURCE_ONLY.** A55 output proved that 1.22.77 could repeatedly seek past the beat and leave a companion silent. Do not distribute that candidate. Late entry now reads the native primary audio presentation time between sparse player updates, with a bounded running-clock fallback. No change to decoder quality, saved alignments, or channel routing. The two- and six-track capture gates still apply.
- **1.22.77 / code 398 — SOURCE_ONLY.** A companion that missed the start deadline cannot hold healthy tracks again for that same stall. Its rejoin uses the current mapped timeline; a stale position cannot start playback. Saved timing, stereo routes, the decoder and the video path are unchanged. The one-second and ±10 ms limits require captured audio; passing clock or host tests alone is not acceptance.
- **1.22.76 / code 397 — SOURCE_ONLY.** The Stack ticker and ready callbacks read the primary immediately before each companion. A read pair that spans more than 2 ms of media time is not a timing observation; stop any temporary speed trim and wait for a fresh pair. The old batch-wide reading could create or hide a 10 ms error under main-looper load. The signed source offset, rate fit, master speed, decoder quality and native stereo path are unchanged. Use two identical timing-marked files, pan them to opposite sides, and delay the companion's reads: compare recorded clicks, missing events and shared silences, not just player positions. Private APK, A55 recordings, and test limits belong in `App/output/runs/2026-12-10-stack-clock/`.
- **1.22.75 / code 396 — SOURCE_ONLY.** Expand a Stack track and select **Left**, **Stereo** or **Right**. Select the sides before or during playback. On a mono or stereo PCM track, either side carries the entire take; Stereo restores the original placement. Stack saves, file replacement and WAV exports retain the choice. Unsupported layouts keep their original channels. No Bluetooth permission, global volume factor, alignment or video change. Public release and physical stereo listening are separate checks.
  - The old scalar-volume proposal sent both sides the same signal. Check with two different tones placed on the *opposite* source channels: in the output, each must appear only on its assigned side. Listen with stereo headphones; Android's mono audio option can combine the channels after playback. Local candidate and test receipts: `App/output/runs/2026-12-09-stack-stereo/`. A host-generated stereo WAV is not a recording from the device.
- **1.22.74 / code 395 — SOURCE_ONLY.** On battery, do not decode future tracks to draw waveforms. Display requests still use the same cache and full waveform decoder. The dock and player timelines update on events while paused; the playing Stack keeps its 50 ms sync clock. A paused seek requests a resume save, and advancing playback keeps its five-second safety checkpoint. Local checks and build receipts belong in `output/runs/2026-12-08-battery/`. A timer test is not an energy measurement: compare the exact builds on an unplugged physical A55 before reporting savings. Do not change video, HDR, Ambient, or alignment to obtain a better battery result.

  - All 662 JVM tests passed (none skipped). Five timing/policy regressions failed with the old scheduling behavior and passed with the change. Release lint: zero errors, 53 warnings, six hints. Android instrumentation sources compiled; this is not a device run. The private task folder includes a read-only `measure_phone.py` for paired physical-phone runs. It rejects USB charging, simulated or missing readings, and an installed APK that differs from the reference file.

- **1.22.73 / code 394 — SOURCE_ONLY.** A companion's audio and visible Fit tile use separate players. Alignment Apply in 1.22.72 could move the audio by 100 ms but leave the tile at its old time; the ordinary background corrector ignores drift below 1.5 s. Explicit Apply now moves an attached selected tile to its mapped time even if the saved mapping already matches. Tile readiness does not hold the audio gate. Do not lower the periodic threshold to fix a missed user command. Device rendering, source-frame comparisons, and host transport tests are separate checks; the exact 1.22.72 APK remains intact. Local evidence belongs under `output/runs/2026-12-06-a55-picture-apply/` in the App workspace.

- **1.22.72 / code 393 — SOURCE_ONLY.** Stack picture Review distinguishes supported offsets, optional approximate timing, and no match. Approximate choices start unchecked and apply only to the currently reviewed scan. Keep sound separate. The matcher checks both sides of scene cuts in three windows and uses actual adjacent source timestamps. Matched images at different frame rates do not prove equal display timing, or aligned backing sound. Do not package private media or expected answers. Exact-build A55 Quick → Review → Apply and an app-only post-gain mix are separate acceptance checks; do not claim either from host tests.
  - The release-compiled matcher reproduced the frozen six-input picture key in both input orders and with two timestamp rounding rules. The former implementation failed the unchanged default-Apply check. All 657 JVM checks passed. These are host results; the Android smoke test and mixed-output check are still open.

- **1.22.71 / code 392 — SOURCE_ONLY.** The public audit reads hidden files from Git's existing filename inventory. Real read errors still fail the check and report only an opaque path ID and exception type. This is a repository-tooling and documentation change, not a playback change or an APK release.
- **1.22.70 / code 391 — SOURCE_ONLY, PR #254.** The safe-sync helper requires review of the exact PR head before merge. Local release preflight stopped because JDK 21 was unavailable. No 1.22.70 APK was built.
- **1.22.69 / code 390 — private A55 candidate.** The exact file passed saved-Stack relink and cancel, opening a single Android Files item, artist/album/folder browsing, long-video resume, two-source WAV export, and fullscreen audio/subtitle selection on the `GreaterArt_A55_API36` emulator. Its maintenance signer does not match the approved public signer. The full JVM suite was not rerun after the Library folder-browse test repair. Emulator smoke and WAV export do not prove phone behavior or six-take acoustic sync.

The following fields are for the original public release, not the newer source or maintenance candidate.

**Current version:** `1.21.93 (code 316)`
**Latest APK:** `releases/GreaterArt-1.21.93.apk` (5,478,717 bytes; SHA-256 `cee3f50632cdf186a1b58304c195378c1917284f20ce04d354c3549ab180f6cc`). [Download](releases/GreaterArt-1.21.93.apk) · [Exact release receipt](docs/RELEASE_1.21.93.md).

## Repository state

- [PR #254](https://github.com/Galahad369/Greater-Art-Music-Player/pull/254) records the convergence. The earlier Linux privacy job reported five working-file read failures; the checkout had five dotfiles. PowerShell's `Test-Path` saw them, but `Get-Item` needed `-Force` to read their metadata. The synthetic regression must pass on a clean hidden file and flag a path in a hidden file without printing it. The [PR checks](https://github.com/Galahad369/Greater-Art-Music-Player/pull/254/checks) are the record of hosted verification. No history rewrite or private evidence upload is part of this change.
- [Safe sync and recovery](../docs/SAFE_SYNC.md) describes what the sync tool can do automatically and when a reviewed head is needed.

## Next verification

- **Stack picture Quick:** The [overnight picture-alignment goal](docs/STACK_PICTURE_OVERNIGHT_GOAL.md) resumes the six-second cut/fade experiment on generated media. It defines frame accuracy, timing, playback, and landing checks. It is a test plan, not a change to the app or a verified result.
- **Stack:** Read the [experiment notebook](docs/STACK_ALIGNMENT_LAB_NOTEBOOK.md) and the [capture diagnosis](docs/STACK_PCM_CAPTURE_DIAGNOSIS_2026-11-13.md) before repeating a method. Align the backing music, not the vocals. Preserve original negative controls, timing tolerances, and manual offsets. Keep sound and picture separate. Six-take audible output on the exact A55 build is not accepted yet. Keep the shared-output experiment off until it passes quality and function parity.
- **Playback surfaces:** Check [physical A55 playback and transitions](https://github.com/Galahad369/Greater-Art-Music-Player/issues/147) on the exact APK. Preserve native HDR, Battery Saver behavior, and Fit/Crop without stretch. Median timings or emulator screenshots cannot establish phone HDR or exclude every black frame.
- **Privacy:** Keep private audit receipts outside Git. Follow [the storage migration](docs/STORAGE_MIGRATION.md) and [security plans](../security/README.md). File access, release signing, and old-history remediation are separate checks; passing one does not clear the others.

## Keep optimized builds and smooth scrolling

**APK size.** The archived 1.10.4 debug build was 26,008,568 bytes; the optimized 1.22.18 candidate was 5,546,768 bytes (about 79% smaller). Compiled DEX went from 23,287,618 bytes to 2,806,836 bytes. Resources stayed near 2.46 MB. R8 code optimization accounts for most of the difference; source media quality did not change.

- Keep release code optimization and targeted keep rules. Resource shrinking is deliberately off. Use the [optimized APK gate](docs/ANDROID_RELEASE_GATE.md) after Android app or build changes. Record assembly, signing, exact-file identity, and device smoke separately. Publishing is separate.
- Keep thumbnail RAM hits synchronous. Allow bounded disk hits while scrolling, but defer new thumbnails until the list settles. Keep viewport priority, cancellation, and the 50 ms coalescing interval.
- Keep playback-position updates out of the app shell and row paint reads in the draw phase. Do not restart the main player or lower media quality to compensate for list work.
- The owner reported smoother scrolling. The [Library audit](../docs/LIBRARY_AUDIT_2026-10-24.md) records source changes and focused tests, not a controlled physical-device performance comparison.

Before a change, read [VERSION_RULES.md](VERSION_RULES.md). The source ledger and APK release records are distinct; preserve both.
