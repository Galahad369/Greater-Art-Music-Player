# HANDOFF — Greater Art Android Media Player

Start here for current source, build status and the next checks. The [full earlier handoff](docs/archive/HANDOFF_2026-11-29.md) preserves older decisions, receipts and failed experiments.

## Workspace and output map

- [Repository layout](../docs/WORKSPACE_LAYOUT.md): Android, desktop, tooling, public site and docs.
- Build Android from `greater-art/`, with `app/` as the app module. Build Windows from `desktop/`.
- Use the local `App/output/README.md` to find exact APKs and receipts. Put new local evidence under `App/output/runs/<date>-<task>/`, outside this public checkout. Do not add private APKs, keys, media, raw logs or Android Studio state to Git.

## Current Android builds

- **0.23.84 / code 502 — Android beta, SOURCE_ONLY.** On a fresh hosted API 36 emulator, open Android Files from Settings → Media folders and cancel with Back. Check the foreground picker, the return to Settings and the absence of new grants. Reject a parent path, save a relative folder exclusion, reopen the section and switch the exclusion off. These opt-in tests do not confirm grants, playback or a scan. No personal files, clearing data, broad access or signed release are needed for the folder checks. Hosted b83008a8 reported 59/66: all seven compact player checks failed. The audio controls had no region tag; video regions did not leave a reference gutter. Identify the inner content without changing the 16 dp insets, and have the fake Play action update both requested and playing state. Keep the real layout and all visibility, transparency, touch and callback checks. Log synthetic bounds on visibility failure; short landscape still needs runtime evidence.

- **0.23.83 / code 501 — Android beta, SOURCE_ONLY.** Hosted API 36 passed all 35 earlier checks at 2cba3d12. Add actual pager reversal, swipes to both neighbors and both directions through Playback settings. Compare the tab pixels after three returns to Library. Read the nine underline centers followed by three changed-pixel counts. The runner exports measurements only, not screen captures. Include the existing compact transport, history, marker, timeline, portrait Stack drag and short-landscape strip tests. These are sampled UI checks on synthetic inputs, not continuous frame pacing, audio, or release proof.

- **0.23.82 / code 500 — Android beta, SOURCE_ONLY.** The hosted API 36 run on 23941ec2 passed all 34 cases including both Library replacements. Require the real Settings screen to save independent row and Mini sizes, switches, wallpaper, fit and system theme. Compare visible choices with persisted values and open a fresh activity in the same process. Not a cold restart or playback quality check. Restore the initial choices. No changes to production player or settings logic.

- **0.23.81 / code 499 — Android beta, SOURCE_ONLY.** Both replacement cases failed on hosted Android 36 at e3f17414: Continue retained an old position and Share retained confirmation after a file at the same path changed. Revalidate the selected revisions before rendering either dialog. Compare ID, source, size and timestamp. Preserve album order and CUE entries; deduplicate only for sharing originals. This check depends on a Library refresh and does not detect identical metadata or replace provider checks. Run the same 34 cases; a debug pass is not a personal APK.

- **0.23.80 / code 498 — Android beta, SOURCE_ONLY.** Two additional UI checks: replace a synthetic file at the same path while its Share or Continue dialog is open. Neither uses a real file or sends a share. The runner now checks installed hashes even after failed test assertions. No change to player behavior. Baseline cf8a0c31 passed 32/32 on hosted API 36; the additional cases are unverified.

- **0.23.79 / code 497 — Android beta, SOURCE_ONLY.** The hosted API 36 runner now requires 32 tests: toolbar, fullscreen, Settings controls and navigation, Library browsing and the real dock. Each group must report both installed package hashes. Navigation runs before the dock permissions. A passing debug run cannot qualify a signed release.

- **0.23.78 / code 496 — Android beta, SOURCE_ONLY.** Browse the full authorized Library independently of the current playlist or filter. Keep the browser open during a same-source refresh, close actions for replaced files, and reject Download deletion on changed size or timestamp. This metadata check does not prove byte identity. Verify with synthetic originals only.
- Test narrow and large-text Library, Settings, Now Playing readouts, Stack drag/undo and the short landscape card strip. Moving cards must not change the primary track or saved mix order. Compare ordinary repeat choices and active Stack loop separately. Verify exclusion of one folder leaves a similarly named sibling, including after restart and revocation. No player engine changes or verified APK in this entry.

- **0.23.66 / code 484 — Android beta, SOURCE_ONLY.** Use the exact paused position for audio and video. Rounding a paused seek down to a half-second moved the thumb after release. Keep the existing 500 ms buckets while playing. Compare the visible thumb with the paused media session at a non-round time. The separate 0.23.65 test is not included.

- **0.23.64 / code 482 — Android beta, SOURCE_ONLY.** Keep the audio waveform, practice markers and time labels in separate rows. The previous overlay placed both timestamps on the bars. Check the actual seek thumb and the readout after tap, drag and release, including a narrow screen. No change to audio processing.

- **0.23.63 / code 481 — Android beta, SOURCE_ONLY.** Keep the Compose BOM and slider update. Retain Kotlin Compose plugin 2.4.21 until the required CodeQL extractor supports 2.5.0. Never skip Kotlin analysis to land the update. Test video and waveform seeking, including touching the thumb without moving it.

- **0.23.62 / code 480 — Android beta, SOURCE_ONLY.** Carry the Kotlin Compose plugin 2.5.0 and Compose BOM 2026.12.00 from #277. The build requires the Android 37.1 platform; target 37 and minimum 26 are unchanged. Waveform and compact seek bars use the current player position except during user scrubbing. Check tap, drag, release and ongoing progress on the actual candidate. Does not include the separate audio draft.

- **0.23.61 / code 479 — Android beta, SOURCE_ONLY.** Keep the current Library row tied to the same document after a folder change. Limit file actions to eligible rows. Undo restores just the original saved Stack record, keeping newer edits to other presets. Check the folder-only APK separately from ordinary Android CI, including an in-place upgrade and cold restart. No change to playback clocks or alignment.
- **0.23.60 / code 478 — Android beta, SOURCE_ONLY.** Folder-only Play build and scoped storage continuity (#148). Match exact document identities and keep missing entries, original queue positions and Stack settings. The sideload variant retains optional Downloads access. Check in-place upgrades on a disposable device before recommending migration. This does not enable private playback features or publish an APK.
- **0.23.59 / code 477 — Android beta, SOURCE_ONLY.** Split the AGP 9.5.3 and AndroidX Core 1.20.0 patches from #273. Keep the existing Kotlin plugin, Compose BOM, SDK and playback timeline. Check launcher cold start, folder selection, timeline seeking and Play/Pause on the exact candidate. This does not include other beta branches.
- **0.23.58 / code 476 — Android beta, SOURCE_ONLY.** Use the application context when the launcher widget connects to Media3 after process death. Show feedback on widget titles and transport controls. In Now Playing, animate the Play/Pause icon only, use a stationary tint with reduced motion and outline keyboard focus. Check cold start with a widget present, hold/cancel and rapid taps. This focused update does not import the separate Stack draft or later private storage formats. Do not use it as an upgrade over another beta line.
- **0.23.52 / code 470 — Android beta, SOURCE_ONLY.** An immediate pull after starting a video in a cold process exposed the flat, empty Ambient palette in 0.23.51. Show the selected video's cached artwork or a themed backdrop until the mirror presents a frame. Recheck the first pull after process restart as well as the return from Settings.

- **0.23.51 / code 469 — Android beta, SOURCE_ONLY.** A Library pull keeps the dock surface reserved and preserves the wallpaper crop until a page change. The video mirror covers its startup shutter and waits for a first frame before correcting drift. Recheck cold and warm pulls, reversals and a long Alignment Review list. No audio alignment change or public APK.

- **0.23.41 / code 459 — Android beta, SOURCE_ONLY.** Public tooling and tests only. The two unversioned dependency commits cannot pass the per-commit guard. Carry their exact files together, with independent desktop metadata. Run the API 36 dock test only on an isolated GitHub emulator. Require fresh results for all 15 tests, including focus, touchability and playback after both cancellations. The earlier dock failure is not a pass. This check does not verify device audio or a release APK.

- **0.23.6 / code 424 — Android beta, SOURCE_ONLY.** A Stack used to replace the visible queue and Previous restarted the primary. Keep the primary at its place in the source list; indent companions and exclude them from transport. Keep the current group available when navigating away and back. The normal player has flat controls, a playing indicator and no panel shadows. Keep fullscreen contrast and the selected theme.
- Integration: adapt only the queue and layout from the isolated UI commit 2d6d8a2 to the playback interfaces on main. The parallel audio branch also consumed 0.23.4 / 422 and has reached 0.23.5 / 423. Do not reuse those identities or publish a 0.23.4 build. When reconciling the audio branch, retain its channel routing and shared clock settings in the group snapshot. No device or mixed-audio acceptance is claimed here. The verified public APK is unchanged.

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
