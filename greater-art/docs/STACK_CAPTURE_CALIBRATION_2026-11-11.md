# Stack recording calibration — 11 November 2026

Status: diagnostic evidence only. The original checkpoint used Android
1.22.21/code342. The November13 follow-up below uses exact local1.22.27/code348;
see HANDOFF for current source. No recording diagnostic below changes a matcher,
player, source quality, signing pin or public release.

## Important correction

In this A55 test, app-only `AudioPlaybackCapture` retained both native
**MODE_STATIC** test tracks at unchanged amplitude across the commanded gains.
The recording did not reproduce those tracks' speaker-mixer gain state.
Equivalent behavior for Media3 streaming playback has not been calibrated.
Earlier raw-capture lag and voice-presence results therefore remain insufficient
to establish what the phone speaker emits.

This does not disprove the user's synchronization problem. It identifies a
measurement limit that must be corrected before diagnosing audible errors from
these recordings. Do not loosen matching gates or invent file offsets to fit an
unqualified capture path.

## Reproducible native test

Private instrumentation ran inside Greater Art's UID10216 on
`GreaterArt_A55_API36`, API36. It created two ordinary native AudioTracks:

- Stereo PCM16,44.1kHz, one-second static loops.
- Frequencies441Hz and733Hz, each0.15 full-scale amplitude.
- Normal media usage and explicit capture-by-all policy.
- No real music, microphone, whole-device capture, hidden Android API or change
  to production code. Android single-app consent and the fixed target-UID filter
  limited the recording to Greater Art.

Five12-second phases set the track gains to `(0,0)`, `(0.1,0)`, `(0,0.1)`,
`(0.1,0.1)`, then `(0,0)`. The0.1 playback gain keeps the audible test quiet.
Analysis used settled six-second windows and a two-frequency least-squares fit.
Controls correctly distinguish gain-honoring capture, gain-bypassing capture and
no signal. The actual normalized amplitudes were:

| Commanded gains |441Hz amplitude |733Hz amplitude |
|---|---:|---:|
|0,0 |0.149993789 |0.149995438 |
|0.1,0 |0.149993789 |0.149995438 |
|0,0.1 |0.149993789 |0.149995438 |
|0.1,0.1 |0.149993789 |0.149995438 |
|0,0 |0.149993789 |0.149995438 |

All gain commands returned success. During the last muted phase, the native
AudioFlinger speaker mixer listed the two active Greater Art tracks with
`G db`, `L dB` and `R dB` all `-inf`. The recording nevertheless retained both
tones at full amplitude. Observed result: `TRACK_GAIN_BYPASSED_BY_CAPTURE`.
Do not generalize this measured routing behavior to every Android device.

The instrumentation runner completed `OK (1 test)` before permission restoration.
The initial harness failed before playback because it checked a static track for
`STATE_INITIALIZED` before its first write. Static tracks begin in
`STATE_NO_STATIC_DATA`; the corrected test checks initialization after loading.
That failed setup is retained and is not a playback defect or a successful
negative control.

## Earlier rate-only experiment

On the retained development1.22.20 APK, a private main-thread probe held only each
actual companion's `lastRateMs` beyond its test deadline. It preserved normal
entry, start gates, drift measurement, hard resync, Apply, selected timing,
pitch, media and native quality. Any escaped trim would fail the test instead of
being reset. The reference was explicitly Miku; normal sound review proposed the
same Riona map, +0.650085ms and scale1.0000031311324713.

The previous approximately70-second trace had340 companion parameter changes.
The held-rate run had one, for the selected scale, but four additional hard seeks
besides live Apply and three primary audio-underrun events. It is not a safe
production fix. One raw-capture group measured approximately-102.3ms with strong
local support, but the full diagnostic was below its distributed-support gate.
The subsequent capture calibration further limits that number: it is **not an
audible-output offset**. Emulator scheduling, capture timing and physical output
latency are not isolated here. Do not implement a guessed compensation.

A normal Solo-primary recording on the exact optimized1.22.21 APK also failed a
single-track reference model. Both-channel checks and the original fixture hash
were verified. The independent tone calibration shows a possible capture-path
explanation. It does not establish the actual Media3 companion gain during that
Solo recording, or prove that Solo fails at the speaker. All original failed
diagnostics are retained, not relabeled as passes.

## Evidence identities

Private evidence root: `App/output/stack-alignment-audit-20261111/native-rate-hold/`.

- Final tone test APK: SHA-256
  `bdd2c355a0dc5f40fcb68ef5104c3327b2580603b2e33c22d426040ed8dc8210`.
  Same existing maintenance signer as the local candidates; no new key.
- `volume-observer-02.log`, `volume-driver-02.log`,
  `capture-volume-events-01.log`, `volume-audioflinger-02.txt`,
  `capture-volume-analysis-01.log` record the actual runner, consent, phases,
  mixer state and controlled measurement.
- `../capture-volume-01.wav`: SHA-256
  `3592901f043529ec368f4bb759958c73e47f15e286f3b000b7bccdf710cd7f09`.
- Held-rate trace: SHA-256
  `3d2bed87c0ccce964a3fe5998fd9b2ac3f20059ef0643732cc9dd63278173edc`.
- `../riona-rate-held-20-12220.wav`: SHA-256
  `10f0d42bdcc67590cd929ec4f4f07925ab57844a95eedec7583bcb45a0dc9947`.
- `../miku-primary-calibration-21.wav`: SHA-256
  `babb9f5137640259078a9162edd56a376f92095ac60e5516ee546eb71614bf6a`.

Private harnesses and recordings remain outside the app repository. They are not
production features or public artifacts. Their builds do not create a new app
release identity. This report is a source/evidence self-review, not independent
release approval.

## Restoration and remaining work

The exact optimized1.22.21 APK was restored after the private tests: SHA-256
`439c3b87ccf0cf2db6c1db9c5f41a1fa974aaf553fd5b7588ce62dcf2b777cb2`.
The standard test package was restored too. Test recording permission is denied,
all-files/overlay app-ops are default, no projection remains, and Power saving
remains unchanged. Solo was explicitly turned off after the primary calibration.
Previous APKs, app data and the owner's untracked CodeGraph file are preserved.

At the original checkpoint, sound abstained on three companions and Quick picture
missed45seconds. The later1.22.26 picture repair passes the frozen six-take
Quick/Wide dispositions; see `PICTURE_TIMING_1.22.26.md`. Actual audible Stack
synchronization, full quality/function parity of shared output, physical-phone
tests and historical-original-signing acceptance remain open. No push, merge,
publication or production workaround is implied by these diagnostics.

## November13 — exact1.22.27 capture recheck

The existing owned A55 profile and helper4 were reused. Greater Art remained the
exact optimized1.22.27 APK, SHA-256
`d29be1d8eb9dfab75f5d1889724e6a386962bd6680ee7a5ddda270a61b88e733`.
Only the host adapter's expected-APK identity was rebound; original fixtures,
scorers and2ms/.90-positive/.45-negative timing limits stayed unchanged.

- All four original timing cases pass in this fresh run. Expected0,+37.0068 and
  -73.0159ms measure-0.0510,+37.0419 and-73.4025ms, respectively. The unrelated
  case rejects at.1490 correlation. The retained earlier-73ms failure remains
  evidence; a fresh pass does not erase it or establish recording reliability.
- The original five-phase gain gate still fails. False absent-band ratios are
  .002779 and.005607 against the unchanged.001 limit; combined/solo ratios are
  .747785 and1.096950 against the unchanged5% tolerance.
- Physically constructing only one tone also produces false absent-band ratios
  .003290 and.004581. Therefore a nonzero estimate at an absent tone's frequency
  is not proof that a muted singer remains audible or that another process leaked.
- A one-variable trial raised the A55's media volume from5/15 to15/15 through
  the actual Settings SeekBar, then restored5/15. The original gate still fails;
  absent-band ratios remain.002277/.004464, combined/solo.918739/.817990. The
  997Hz exclusion assertion also fails at that level. Low output level alone is
  not a sufficient explanation; no threshold was relaxed to get a pass.
- The first volume harness stopped before playback because the shell command
  returned success without changing the level; its separate preservation-code
  error is retained too. Neither is an application failure or capture acceptance.
  The later trial verifies the real slider and exact restored index. Do not trust
  a successful command exit without state readback.
- Private complex-demodulation diagnostics pass their known shared/differential
  phase controls. In the old failed-73ms capture, about14.6% of energy lies
  outside both intended80Hz carrier bands, versus about.94% in the fresh passing
  case. Differential phase residuals are similar, about.102ms. This weakens a
  pure shared-clock-warp explanation but does not identify the faulty component.
  No PCM repair, altered scorer or new qualification gate was adopted.

Private evidence under `App/output/stack-backing-repair-20261113/`:
`capture-logger-01/a55-full-timing-native27-01/`,
`capture-logger-01/a55-full-gain-native27-01/`,
`capture-logger-01/a55-full-absence-native27-01/`,
`volume-headroom-native27-01/` (harness failure),
`volume-headroom-native27-02/`, `capture-phase-diagnostic-01/` and
`capture-phase-native27-01/`. Driver bindings, raw WAVs and packet metadata are
retained. The exact APK/helper/profile hashes and both default app-ops are
unchanged; test recording permission remains denied. No microphone, desktop
mix, unrelated-process capture, app install, model adoption or push occurred.

This closes neither the gain qualification nor the six-real-song mixed-output
gate. Do not substitute player positions, the passing timing subset or a
high-resolution math test for that missing evidence. The existing shared-output
prototype remains disabled and has its retained192kHz underrun/parity gates.
