# Stack alignment experiment notebook

This is the single experiment index for the current mobile Stack investigation.
Use it before repeating an experiment. Keep failed evidence. Append a dated entry
when a result changes a decision; correct a mistaken claim explicitly instead of
silently replacing it. Detailed logs and raw media remain in their existing local
evidence folders, not in Git.

## Target and rules

- Align the shared **backing music**, not the singers' phrasing, for all six
  original 孤独毒毒 takes. Keep picture alignment a separate method.
- Preserve primary playback quality, manual/saved timing and existing functions.
- Player positions, a plausible offset or a successful build are not proof of
  the emitted mix. Keep the existing 2 ms output and false-match gates unchanged.
- No push, merge, production engine replacement or release until the relevant
  acceptance checks pass. The shared-output prototype remains disabled.
- Record the source/artifact, hypothesis, unchanged check, observation, decision
  and next test. Distinguish a harness error from an app failure.

## Current decision board — 14–15 November 2026

| Question | Evidence-backed status | Decision |
| --- | --- | --- |
| Does sound alignment work for all six takes? | **No.** Exact1.22.27 and1.22.30 reviews propose Riona+0.650ms and unc+83.216ms; Forte, Yoshino and Morisray remain unchanged. E53's exact optimized33normal sound action still shows2/5proposals. | Do not describe two accepted estimates or three rejected valid takes as a six-take success. |
| Is picture alignment usable on this corpus? | The 1.22.26 A55 Quick/Wide runs preserve the frozen dispositions; Riona still rejects. | Keep this separate from backing/audio accuracy. |
| Is the capture instrument qualified? | **Yes, for the raw A55 device-output route in E21.** Original timing, gain/isolation and physical-absence suites pass twice. Old speaker/gRPC failures remain failed. | Use the qualified route and fixed prospective interval; do not claim physical-speaker or high-bit-depth fidelity. |
| Do six independent players meet emitted timing? | **No.** Exact1.22.27 quiet output reaches17.501ms; premix passes0.0906ms. E23 unity restores code shape but leaves177.414ms offsets; static scheduling still fails2ms and startup correlation. | Keep default backend/correction unchanged; do not infer missing singers from ambiguous codes or tune gates. |
| Are focused transport defects repaired? | Source1.22.28 has real red/green cancellation, composed endpoint, short-primary seek and decoder-wait regressions;560 JVM and eight focused A55 checks pass. | Build and smoke the exact optimized file separately; do not call these full backing/output acceptance. |
| Is shared output ready? | No. Full transport/quality parity and the retained high-resolution underrun gate remain open. | Keep it disabled; do not lower quality to pass. |
| Is the raw mixer loop the proven bottleneck? | No. Warmed actual-source math fits the synthetic A55 block budget; the full engine still has an unexplained large peak. | Profile preparation, startup and full transport before a mixer rewrite. |
| Can an existing tool replace the matcher now? | **Not with the tested configurations.** All 74 cases ran with correlation, fingerprint and chroma/onset DTW; a separate key-change variant also ran. Raw matching still follows the singer in the controlled late-vocal case. | Keep the matcher unchanged. Reuse these tools as independent coarse references, not automatic production decisions. |
| Does an independent instrumental reference help? | **Coarse identity: promising, not adopted.** E31 passes controlled backing/vocal discrimination and36/36host/A55 coarse key/offset comparisons; that is parity, not independent truth for the originals. Native primary/key-shift timing remains unqualified. E32 fine variants fail. | Keep the clean reference outside audible Stack slots and private media outside Git. Do not turn a coarse pass into an automatic2ms map. |
| Is the new full-song actual mix accepted? | **No.** E33 retains210s of real output but disproves single-primary global clock registration even on a perfect six-mix control. The joint clock passes that control but fails on real output. | Keep actual gain/presence/drift and whole-song output conclusions open; never infer absent singers from an unqualified clock. |
| Is later shared-output interval evidence accepted? | **No.** E52 retains a new raw six-source capture. Both held-out mixture and all12source correlations pass, but every original absolute-gain check fails. E55 finds a separate default-device5/speaker15policy counterexample, not an active-route proof. | Keep failed gains and full-song/backing limits. No PCM scaling, changed expected gains or renewed recorder-route matrix. |
| Do normal manual/save/primary controls work? | E48/E50 actual six-file optimized33journeys pass fractional manual/cancel, process-restart save/reload, pause/resume and primary rebasing. E53 misses analysis cancellation because analysis already completed. | Separate these observed function passes from unverified live cancellation, complete-song loop and actual output after each action. |
| Is automatic Sound Apply/save fully checked? | **Partial.** E58 reads all five review rows and Apply sets the inspected Riona0.65ms/unc83.216ms; Forte stays0. A private scroll-area ambiguity stops the remaining checks before saved automatic-map reload. | Keep the failed aggregate result. Correctly copying a proposal is not backing accuracy, and the unobserved values/reload remain unverified. |
| Does reference-conditioned separation solve backing? | **No.** E67 passes 18 known numeric controls, but E69 disproves strict within-clip holdout independence and the frozen cross-region transfer fails a true positive. E68 observes all six originals but only unc/Morisray get candidate reference maps; Miku remains unqualified. | No production adoption, uncertain-primary subtraction, key rescue or threshold tuning. Reference-prediction NCC alone can hallucinate music; retain raw independent-region checks. |
| Is the final A55 state preserved? | E54 read-only cold start verifies exact optimized33APK/appId/inode and normal Library entry. E65 later restores the exact APK/preferences/access/volume 5/test absence, then guest shutdown passes at 21:52:08 UTC. | Keep the earlier E53 forced-shutdown failure. No root, wipe or GPU/profile change is a repair here. |

## Evidence locations and artifact

Local roots below are relative to the user's `App` folder:

- `output/stack-alignment-audit-20261111/`: original-media ownership manifest,
  existing backing/vocal controls, separation trials and coded capture fixtures.
- `output/stack-picture-sampling-20261113/`: preserved picture candidate and tests.
- `output/stack-backing-repair-20261113/`: current sound, capture and CPU probes.
- `output/stack-backing-repair-20261113/external-benchmark-01/`: approved external
  benchmark, isolated environment, dependencies, inputs and results.
- `output/overnight-alignment-20261114-0049/`: E21 qualified raw capture,
  E22 independent-player output failures and preserved source-fix challenges.
- `output/stack-resume-20261114-2235/`: source33 disabled kernel, native failures,
  E39–E55 backing/model/UI/output and preservation evidence. Latest coverage is
  [the33acceptance checkpoint](STACK_ALIGNMENT_ACCEPTANCE_1.22.33.md).

Preserved production baseline is `7749357c803a54b39ac54e08139990721b356fab`,
Android **1.22.27 / code348**. Current source is1.22.33/code354;28through32
repairs/checks are retained below. Optimized current-file acceptance is recorded
separately from backing/output and public-signing acceptance.
Exact retained prior candidate:
`output/stack-backing-repair-20261113/optimized-local-27/GreaterArt-1.22.27.apk`.
SHA-256: `d29be1d8eb9dfab75f5d1889724e6a386962bd6680ee7a5ddda270a61b88e733`.
It has focused A55 checks, not completed backing/output acceptance. Preserve it
and all previous artifacts. The original-signer release gate remains separate.
Retained private optimized30 is
`output/overnight-alignment-20261114-0049/optimized-local-30/GreaterArt-1.22.30.apk`,
SHA-256`2929ef6f567db1af5c614986aa60b8f91947b3da8959a31f1f7f08f8a1d80c05`.
It uses the existing maintenance certificate, not the unavailable original signer.
Current private optimized33is
`output/stack-resume-20261114-2235/optimized33-01/GreaterArt-1.22.33.apk`, SHA-256
`79cc0106017f814e9bbaa7fa5912e4fea0f9a0b1fc7df73d1922fb33fde191d3`.
It remains SOURCE_ONLY; shared output stays default-off. This is not a completed
backing fix or public release.

## Experiment ledger

### E01 — Full-mix and separation controls, 12–13 November

**Question:** Will the existing matcher follow shared music when the voice changes?

**Observed:** Full-mix matching can reject identical backing with changed vocals
and accept different backing with a shared loud voice. Analysis-only separation
finds the correct 700 ms music peak in a controlled late-singer case, but the
unchanged regional gate accepts only 4/6 anchors and correctly remains red.
Direct-drum estimates do not cure all cases; a designated vocal-stem-only control
also passes despite no added backing. Stem bleed has not been ruled out.

**Decision:** A plausible separated peak is insufficient. Do not loosen support,
add a positive rescue, or integrate either separator as-is. The owner selected
the rejection-only repair. Mobile model cost is also material: the measured A55
model core took 31.754 s cold / 8.031 s warm, about 1.20 GiB peak RSS.

**Evidence:** [Backing controls and limits](STACK_BACKING_MUSIC_EVIDENCE_2026-11-12.md).

### E02 — Picture sampling and mixed cadence, 13 November

**Observed:** Bounded nearest-frame sampling and unbiased tied-peak centering
repair the original translation error. Isolated A55 Quick runs take
33.813 / 33.895 s; Wide takes 256.345 s. Exact optimized 1.22.26 normal-UI reviews
take 40.325 / 285.770 s. Frozen corpus dispositions remain intact; Riona rejects.

**Decision:** Keep the fix and the rejection. This does not establish sample-level
audio timing, and these times must not be mislabeled as fully cold runs.

**Evidence:** [Picture candidate and normal-entry checks](PICTURE_TIMING_1.22.26.md).

### E03 — Missing native-region support, 13 November

**Observed:** The baseline can accept a timing map after missing native
measurements shrink its support denominator. The frozen challenge catches the
defect. Version 1.22.27 retains all planned regions in that denominator and
invalidates old pair decisions. The same focused checks and all 555 JVM tests
pass after the repair; lint, optimized assembly and exact-file checks pass.
Normal A55 review, coordinated live Apply and manual Earlier/Later/Apply/reopen/
restore pass. The 8.875 s sound review uses retained features, not a cold cache.

**Decision:** Keep the stricter rejection fix. It does not recover the three
uncertain takes or prove backing identity. No new positive rescue was approved.

**Evidence:** [Exact source, challenge and A55 checks](STACK_NATIVE_SUPPORT_1.22.27.md).

### E04 — Capture qualification, 13 November

**Observed:** A fresh unchanged coded-timing suite passes zero, +37 ms, -73 ms and
unrelated-code rejection (4/4). Keep the earlier failed -73 ms run as well.
The original gain test still fails, as does a physically absent-track control:
the classifier reports a false absent-band ratio even with no second source.
Android UID capture previously retained muted static-track tones and therefore
does not establish post-gain speaker output.

**Decision:** Do not infer a production gain defect from this unqualified
instrument. Do not replace emitted-audio acceptance with player clocks, the
passing timing subset or a new estimator chosen after seeing the failures.

**Evidence:** [Capture recheck and exact gates](STACK_CAPTURE_CALIBRATION_2026-11-11.md#november13--exact12227-capture-recheck).
Private runs: `capture-logger-01/a55-full-{timing,gain,absence}-native27-01/`.

### E05 — Volume/headroom hypothesis, 13 November

**Hypothesis:** Low guest media volume causes the failed gain qualification.

**Observed:** The first attempt stops before playback: the shell volume setter
returns success without changing the index; a preservation helper also receives
the wrong Path type. Preserve this harness error, not as an app failure.
The retained v2 trial changes the real Settings Media volume from 5/15 to 15/15,
verifies it, reruns the original gain test and restores 5/15. The gate still
fails (absent-band ratios 0.002277 / 0.004464; combined/solo 0.9187 / 0.8180).

**Decision:** Low level alone is not a sufficient explanation. Do not repeat
volume-only fixes or disable Android safety/audio policy.

**Evidence:** `volume-headroom-native27-01/` and `volume-headroom-native27-02/`
under the current sound root; same [capture report](STACK_CAPTURE_CALIBRATION_2026-11-11.md).

### E06 — Common-clock phase hypothesis, 13 November

**Observed:** A diagnostic with known shared-warp and single-source-warp controls
passes those synthetic checks and reproduces the original scorer results.
The old failed -73 ms capture has about 14.6% out-of-band energy versus 0.94% in
the fresh passing capture. Differential phase RMS is almost unchanged at about
0.102 ms. The precise source of the distortion is not established.

**Decision:** Pure common-clock warp alone is not supported as the explanation.
No PCM repair or replacement acceptance gate was adopted.

**Evidence:** `capture-phase-diagnostic-01/report.json` and
`capture-phase-native27-01/report.json` under the current sound root.

### E07 — Callback boxing and actual mixer CPU, 13 November

**Hypothesis:** Per-sample lambda boxing or the 32-tap interpolation loop explains
the high-resolution shared-output underrun.

**Observed:** Production `mixPcmBlockInto` is inline. The actual compiled render
coroutine has no `Function3.invoke`, `Float.valueOf` or `Long.valueOf` sample
calls. A standalone A55 DEX uses the unchanged production math and full 32 taps;
six fresh processes compare cold and warmed synthetic blocks. At 192 kHz,
eight fractional-offset voices have warm median 610–612 microseconds and p95
737–801 microseconds per 1024-frame block, below the 4267 microsecond block
budget at 1.25×. Cold blocks take about 10.2–10.5 ms. Six mixed-rate voices have
warm median 1189–1198 microseconds. The test excludes decoder, Sonic,
AudioTrack and production scheduling; it is not output acceptance.

**Decision:** Do not rewrite a nonexistent boxed callback or reduce filter
quality. The original full-engine peaks (mix 178302 / prepare 300224 / render
456367 microseconds) remain unexplained and are not timestamp-bound to the
underrun. Investigate full-path startup/preparation before assigning causality.

**Evidence:** `pcm-hot-loop-device-01/report.json`; production math SHA-256
`5dd32cd8363396245e0c5dbcbc89b565220deaf4ce49079a1c2856329b8515d2`.

### E08 — Audalign + Sync Toolbox setup, 13 November

**Authority:** The owner approved an isolated local benchmark of Audalign 1.3.2
and Sync Toolbox 1.4.2 on all six originals plus difficult false-match controls.
No media upload, app adoption or engine replacement is authorized by this trial.

**Observed:** A separate Python 3.11 environment was created. It protects the
existing NumPy 1.26 calibration environment from Sync Toolbox's NumPy 2
requirement. The first package request fails TLS certificate verification before
download; this is not evidence that the packages are unavailable. The documented
pip 24.0 `--use-feature=truststore` option successfully reaches PyPI using
Windows' existing trusted certificates. All 65 wheels (168,878,594 bytes) were
then hash-pinned and installed offline with `--require-hashes`; `pip check`
passes. Both top-level wheel hashes match official PyPI metadata; both tools
have MIT licenses. HTTPS checking stayed enabled; no system certificates or
global Python packages were changed.

**Harness errors retained:** Metadata inspection first encountered an email
Header serialization error. The first Sync feature call omitted the required
normalization threshold. Its first path scorer then used integral-valued float
coordinates as NumPy indices. The retained v2/v3 scripts supply the documented
0.001 normalization value and validate zero fractional remainder before an exact
integer cast. Original failed receipts/logs remain intact. These are harness
errors, not matching failures or library compatibility failures.

**Evidence:** `external-benchmark-01/README.md` and its retained setup/results.
Primary setup reference: [pip system certificate documentation](https://pip.pypa.io/en/stable/topics/https-certificates/).

### E09 — External baseline: all 74 cases, 13 November

**Method:** Five full-original companion comparisons against Miku; five retained
bounded instrumental-estimate comparisons; two sign controls; unrelated and
repeated-section controls; 60 raw/separated backing/vocal controls across six
regions. Original source hashes match before and after. No model reran, no media
was uploaded, and no app source, APK, playback or saved offset changed.

**Observed:** All three modes complete all 74 cases. Correlation gets the known
+700/-700 ms sign controls right. In every raw late-vocal region, correlation
and basic chroma/onset DTW follow **980 ms**, not the backing's **700 ms**.
Fingerprint follows about **975 ms** in those raw regions. Separated features
help some cases, but do not make the complete backing-presence problem pass.

| Mode | Positive cases returning a result /26 | Negative cases returning a result /38 | Known estimates within the existing 2 ms numerical limit /26 |
| --- | ---: | ---: | ---: |
| Audalign correlation | 26 | 38 | 14 |
| Audalign default fingerprint | 24 | 34 | 0 |
| Sync Toolbox basic chroma/onset DTW | 26 | 38 | 18 |

These are raw returned matches/paths, **not calibrated acceptance decisions**.
DTW always returns a path; it even produces a perfectly straight path for the
unrelated control. Path smoothness alone is not evidence of shared backing.
The last column is only constructed-offset arithmetic: it is not a complete
regional, native-output or six-original acceptance pass. The fingerprint and DTW
grids are about 46.44 ms and 20 ms, respectively.

Full-song correlation estimates are Riona +1.000 ms, unc +82.375 ms,
Forte -7624.875 ms, Yoshino +13.125 ms and Morisray +29.500 ms. Default fingerprint
also picks implausibly different sections for Forte/Yoshino. No independent
sample-accurate whole-song labels exist here; do not promote these numbers to
truth or apply them to saved Stacks.

**Cost on this Windows host, not A55:** Correlation wall time 14.345 s, fingerprint
67.031 s, Sync feature phase 77.751 s and basic DTW phase 5.747 s. Separate summed
pair work is 4.030 / 63.741 / 1.016 s; do not omit feature/import/preflight cost.
Recorded process peak working sets are about 303 / 789 / 464 / 267 MiB,
respectively, excluding child FFmpeg memory.

**Decision:** Neither tested baseline is a safe drop-in backing-only replacement.
Retain useful coarse/reference observations; do not turn a high rank, low path
residual or easy same-file success into proof of backing identity.

**Evidence:** `external-benchmark-01/REPORT.md`, `summary.json`, `trial-01/`
and `trial-sync-02/` / `trial-sync-03/`. Exact dependency hashes and source-bound
phase receipts remain in that one private folder. Tools:
[Audalign](https://github.com/benfmiller/audalign),
[Sync Toolbox](https://github.com/groupmm/synctoolbox).

### E10 — Documented key-change variant, 13 November

**Question:** Is Forte's poor coarse match explained by comparing different keys?

**Method:** Separate sensitivity trial using the author's documented chroma
quantization, automatic semitone shift and step weights on the same retained
zero-tuning features. This is not the complete author pipeline, which also
estimates tuning. Analysis feature transposition never changes playback pitch.
All 74 cases rerun; original baseline results remain intact.

**Observed:** The trial selects a +3-semitone feature shift for Forte and moves
its coarse full-song median from -1000 ms to +60 ms. Yoshino selects +9 (equivalent
to -3) and a +20 ms median. The other medians are Riona 0, unc +80 and Morisray
+40 ms. Full-song linear-map residual p95 remains about 37–69 ms. All six raw
late-vocal controls still follow 980 ms, and all negatives still receive paths.
Completion takes 8.444 s in the warmed host environment, plus the previously
measured feature cost; it is not a cold phone measurement.

**Decision:** Key-aware chroma is useful coarse evidence, not a backing-only or
2 ms solution. Do not replace the engine or add a positive rescue based on this
result. A low residual also occurs for wrong backing sharing a voice.

**Evidence:** `external-benchmark-01/trial-sync-recipe-01/results.json` and
`sync-recipe-01.log`;
[author's full audio-synchronization example](https://github.com/groupmm/synctoolbox/blob/master/sync_audio_audio_full.ipynb).

### E11 — Regional support and score meaning, 13 November

**Question:** Can higher confidence or a smooth path reliably select the backing?

**Method:** Read the retained 74-case results and inspect the exact Audalign wheel
source. No matcher rerun, fitted threshold, changed fixture or app change.

**Observed:** Correlation selects the correct backing in 0/6 delayed-vocal
regions, for both raw and separated inputs. The separated
correlation results do contain the correct 700 ms candidate somewhere in their
returned peaks in all six regions, but always rank the 980 ms voice first.
Basic separated DTW has 4/6 correct medians; the key-aware variant has 3/6 within
the unchanged 2 ms numerical limit. Both miss the necessary 5/6 count. Pure
backing-only correlation and both DTW variants get all six 700 ms medians right.
Fingerprint's 696.6 ms bin is 3.4 ms off even on the pure-backing controls; do not
relax the tolerance to call that sample-accurate.

Audalign correlation divides peak values by their own maximum absolute peak.
Its top score is therefore not normalized cross-correlation or a probability;
the observed wrong-backing controls can also score 1.0. Fingerprint confidence
is a count. The highest separated negative count is 239; the only six positive
scores above it are the easy backing-without-voice cases, not delayed-vocal
cases. Wrong-backing/shared-voice DTW paths can be just as straight as true ones.

**Decision:** A score-only cutoff, path smoothness or selecting the largest peak
does not solve this dataset. The five-of-six count is necessary, not proof of
the full native gate. Multi-peak presence is useful diagnostic evidence, not
permission to recover a rejected production map.

**Evidence:** `external-benchmark-01/regional-evidence-01/REPORT.md` and
`report.json`; [Audalign peak normalization source](https://github.com/benfmiller/audalign/blob/main/audalign/recognizers/correcognize/correcognize.py).

### E12 — Quantify what the retained separator removes, 13 November

**Question:** Is the remaining failure consistent with voice leakage, or has the
separator already removed the known vocal component completely?

**Method:** An oracle-only diagnostic uses the separately retained backing and
voice inputs that constructed the six mixtures. First verify that their sum
reconstructs the actual primary and delayed-vocal companion. Then fit coherent
backing/voice components to each retained estimated instrumental. Test the fit
on a known synthetic mixture and a no-voice control. No new inference, download,
audio capture, production matcher or timing map is involved.

**Observed:** All 12 raw-mixture reconstructions match within about 5.4e-8
relative RMS. Both synthetic checks pass. Relative to the backing component,
the separator suppresses coherent voice by about 16.7–19.7 dB. Nevertheless,
the remaining coherent voice is only about 4.2–7.6 dB below the coherent backing.
Unexplained RMS is about 42–57% of the estimated output, so the linear model
does not account for all transformed/removed content.

**Decision:** The separator helps materially but is not a clean backing oracle.
Do not describe its output as vocal-free or respond by weakening match guards.
These known component inputs do not exist for arbitrary user files; this
diagnostic is not a deployable backing-presence detector. Recording bleed and
nonlinear residual remain unclassified, not declared pure voice or music.

**Evidence:** `external-benchmark-01/separation-components-01/report.json` and
`Measure-RetainedSeparation.py`. Original inputs and the exact 1.22.27 APK remain
unchanged. Alignment/output acceptance is still incomplete.

## Next queue

### E13 — Fixed frequency-band ablation, 13 November

**Method:** Freeze seven bands before execution: unfiltered, 40–180, 180–500,
500–1500, 1500–4000, 4000–8000 and 8000–14000 Hz. Run all 60 retained raw/stem
control pairs (420 observations) with energy-normalized waveform correlation.
Use the same fixed four-second interior and all fully overlapping placements.
The synthetic +700 ms sign/normalization control passes. This diagnostic is not
the production search, which must still consider the full competing-offset range.

**Observed:** The separated 40–180 Hz band selects the correct 700 ms backing
timing in all six delayed-vocal regions. Its weakest positive NCC is 0.983040;
the largest negative is 0.980189. The raw bass band also selects the correct
timing in 6/6, but its vocal-only negatives can score essentially 1.0. No other
tested individual band has all six difficult positives above every negative.
The separated unfiltered four-second diagnostic gets 6/6 timings right, unlike
the external full-span high-pass correlation; the window/filter/search difference
prevents treating those as interchangeable results. Completion takes 24.901 s
on the host. Original sources are unchanged.

**Decision:** A promising low-band timing signal exists, but its approximately
0.003 score gap is a selection-set observation, not a reliable threshold.
Do not apply it to real Stacks or change the native support rule.

**Evidence:** `external-benchmark-01/instrument-bands-01/protocol.json`,
`report.json`, `instrument-bands-01.log` and `Probe-InstrumentBands.py`.

### E14 — Different retained singer, frozen bass boundary, 13 November

**Method:** Before execution, freeze E13's band and largest negative score
(0.9801886008). Use Gospel vocals instead of the Lushlife vocals used for band
selection, and Lushlife backing for the wrong-music controls. Keep the same
pinned separator and 700 ms backing / 980 ms delayed-vocal construction. Run
six regions: delayed voice with shared backing, wrong backing with a shared
voice, and a no-added-backing voice pair. These vocal excerpts overlap and are
not six independent singers. This is new relative to band selection, not a
claim of a new artist unseen by the model or all prior project work.

**Observed:** All six positives select exactly 700 ms and exceed the frozen
boundary. All six wrong-backing controls fall below it. However, all six
no-added-backing voice pairs also exceed it, with NCC about 0.980196–0.989517.
The frozen candidate therefore fails its negative controls. Completion takes
83.683 s on the host with about 1.25 GB peak working set. The 30 new inferences
use existing local weights and private noncommercial fixtures; no new download,
media upload, playback change or source-media modification occurs.

**Decision:** Do not raise the boundary after seeing this failure or present
correct positive timing as a backing-presence pass. Recording bleed in the
vocal inputs remains possible, so “no added backing” is not a claim of acoustic
purity. Low-band correlation finds timing but does not independently establish
that the intended instrumental is present. A future proposal needs explicit
backing evidence and separate negative validation before any production change.

**Evidence:** `external-benchmark-01/different-singer-bass-01/protocol.json`,
`report.json`, `different-singer-bass-01.log` and `Test-DifferentSingerBass.py`.

### E15 — Emulator-native speaker stream, frozen controls, 13 November

**Hypothesis:** Windows process-loopback or host resampling may cause the
remaining capture failures. Test the emulator's own speaker stream without
changing the app, fixtures, gain assertions or timing thresholds. The owner
limits this repair window to90minutes and two new candidate experiments.

**Method:** One new candidate uses the owned A55's existing authenticated local
gRPC streamAudio endpoint. Existing Node HTTP/2 and the installed SDK schema
suffice; no package, model or tool is installed. Auth stays enabled, tokens
remain in memory, and an unauthenticated request must fail. Record native
48kHz stereo S16, then convert its representation exactly to float32 for the
frozen scorer: no resampling, time-warp, dropped samples, gap fill or PCM repair.
Keep raw audio, packet timestamps and fixtures. S16 capture cannot establish
24-bit source fidelity. No microphone, desktop endpoint or other app is captured.

**Observed:** Anonymous access returns gRPC16 and zero audio. Four coded timing
cases pass on the first A55 boot and again after one unchanged-profile restart.
The second run measures+0.050915ms,+37.102777ms,-73.203014ms and rejects the
unrelated code at correlation0.145792 under the unchanged2ms/.90/.45 gates.
However, the original gain check fails: missing-tone ratios0.002234/0.008699
exceed0.001, and combined/solo0.914700 misses the5% gain criterion. Physically
absent-track ratios0.005686/0.006238 also fail the original estimator criterion.
The absence diagnostic completes with exit0 but explicitly does NOT qualify
capture. The owned Windows997Hz tone remains excluded. The exact1.22.27 APK,
helper, A55 profile and original permission states are unchanged.

**Decision:** A Windows-only fault is not a sufficient explanation. Timing pass
does not qualify gain or actual Stack output. Do not call the absent-tone scores
a proven app leak or assign them to quantization without a distinguishing test.
No real six-song recording is accepted, no production engine/matcher changes,
and no thresholds are relaxed. The new capture candidate fails its frozen gate.

**Normal-entry baseline:** The exact installed1.22.27 APK again shows Riona
+0.650ms and unc+83.216ms; Forte, Yoshino and Morisray remain unchanged. The
2.135s review uses retained feature caches, not a cold scan. Live Apply regroups
6/6, and manual Earlier/Later/Apply/reopen/restore passes. This checks application
and UI behavior, not the correctness of the backing estimate or emitted mix.

**Evidence:** Private App/output/stack-backing-repair-20261113/
repair-window-20261113-1718/: WINDOW.md, EXPERIMENT_1.md,
normal-six-baseline-01/report.json, speaker-timing-01/report.json,
speaker-timing-02/report.json, speaker-gain-02/report.json and
speaker-absence-02/report.json. Preserve the first boot's exit and the silence
capture deadline as diagnostic limitations, not manufactured app failures.

**Picture regression and visual correction:** Rebind only the existing private
1.22.26 UI adapter's APK identity to the exact1.22.27 bytes; leave numerical
assertions, deadlines, source helpers and rejection tests unchanged. Quick
reaches review in39.263s and Wider in248.245s, normal-UI intervals rather than
cold backend benchmarks. Both preserve four proposals: Forte/unc/Morisray0ms;
Yoshino+12.5ms Quick and+20.5ms Wider, inside the frozen+12..28ms range. Riona
stays unchanged. Picture Apply and6/6 resume/pause pass. The adapter then fails
to locate Yoshino because it confuses the horizontal pager and nested vertical
list; preserve that complete-run failure. A separate focused manual check uses
the already tested leaf-list locator, not weaker offset assertions. That check
passes Earlier/Later1ms, Apply/reopen and restoration to its original0ms. Its
log and actual screenshot are in yoshino-manual27-01; this does not turn the
earlier full sequence into a pass or establish saved-Stack reload behavior.

Actual Quick review screenshots were inspected: method, reference, current →
proposed values, manual actions and fixed footer are clear, but the rows are
tall. This is not final layout acceptance. Independent hash-pinned source-frame
inspection at45/90/135s shows corresponding scenes and lyric phrases in Miku
and Riona despite different character illustrations, framing and lighting.
The old helper's phrase "different Riona artwork" must NOT be read as proof
that visual correspondence is absent or that alignment is impossible. Existing
luma/fingerprint rejection alone does not settle that question. No precise
picture map or full-song visual acceptance follows from three frame pairs.
One FFmpeg Riona90s reference warning is retained in picture-pair-visual-01.log;
both original media hashes remain unchanged. No picture result is audio proof.

### E16 — Exact PCM and existing helper paths, 13 November

**Owner scope:** A new bounded synthetic-PCM diagnosis; no matcher change,
weaker check, quality reduction, push or merge. Two experiments only. See
[the full diagnosis](STACK_PCM_CAPTURE_DIAGNOSIS_2026-11-13.md).

**Host result:** Exact equal-gain tones with a0.125Hz combined-only frequency
shift produce0.848828 peak gain ratios under the unchanged Hann/FFT scorer.
Clean S16 and standard-resampling controls still pass the0.001 absence floor
(largest ratios0.000131/0.000073). Quantization or that resampler alone does
not explain the actual failures. Retained failure remains caught unchanged.

**A55 result:** Fixed PCM-file/static441/733Hz cases fail absent-source ratios
at0.002669/0.006163, just as streaming441 fails at0.003171. Later streaming733
passes that single floor at0.000100. Thus the streaming producer is not the
sole cause; the output problem varies during the run. Raw S16/float conversion
and source/device hashes are exact. Static peak gain ratios0.960200/1.458998
still fail. Integrated-band1.031380/1.022544 and combined-RMS1.004180 ratios
explain why a changing peak is not reliable gain evidence; they do not replace
the gate or qualify the recorder. Android mixing versus emulator output remains
unresolved. Low host RAM and a1123ms blocked AudioFlinger write are confounds,
not proven causes. No app code or test threshold changes.

**Workflow corrections:** Preserve the pre-boot wrong-registration failure,
missing-gRPC preflight, and actual-uppercase-button locator failure. Same-boot
adapter recipes retain the completed first stream and all original assertions.
The planned device cutoff was missed by about33s; use an in-worker absolute
deadline next time. Do not claim it was enforced by manual polling. Original
permissions/volume5 are restored/unchanged and only the owned A55 is stopped.

**Decision:** No third experiment or production adoption in this allocation.
Recommend one separately approved quiet-host cold/warm run of the unchanged
controls before any matcher work. A later guest-side output probe may need
additional setup; the standard image's tee feature is not proved available.
No root/property change or additional installation is performed.

**Evidence:** Private App/output/stack-backing-repair-20261113/
pcm-diagnosis-20261113-1853/: protocol, host/device reports, source/audio/packet
hashes, exact adapter recipes and analysis.json. Real six-song output remains
unqualified. The existing1.22.27 APK is not rebuilt or promoted.

### E17 — Quiet-host repeat stopped at preflight, 13 November

The owner approved a new30-minute quiet-host PCM recheck with original checks,
matcher and quality unchanged, no push/merge. Native Windows memory still shows
2401MiB available at20:14Taipei, below the agreed5GiB before boot; no emulator
is running. The owner explicitly chooses "Stop at preflight if still short."
Honor that condition: no A55 launch, qualification suite, new recording, app
change, APK build or artifact reverification. This is not another experiment
or a passing quiet-host result. E16's failures and unresolved boundary remain.

Receipt: private App/output/stack-backing-repair-20261113/
repair-window-20261113-1718/quiet-host-20261113-2004/preflight.json.

### E18 — Owner-directed3GiB attempt completes all original suites

The owner directs an actual attempt, without the prior5GiB host-free gate.
Use only a temporary `-memory3072` CLI override; preserve the stored4GiB A55
profile, original1.22.27 APK, matcher, media quality and every original check.
The A55 boots (guest MemTotal3047468kB) and all six initial/warm suites complete.
Timing passes4/4 twice. Gain and physically absent-source checks fail in both
rounds. Initial/warm maximum off/solo is0.003003/0.007017 against0.001; absence
ratios0.004223/0.005480 and0.002914/0.006189 all exceed the original floor.
Original scorers reproduce every stored result on the exact raw samples.

The3GiB configuration can run the workload; conservative host headroom is not
an absolute SDK requirement. This is not quiet-host or real-song acceptance:
host free RAM is665MiB–about1.9GiB and the recorder remains unqualified. All
runtime tests/shutdown request finish around20:47Taipei, before the21:06:31
cutoff. Read-only verification/closeout is late and is not claimed to meet the
whole-session30-minute bound. No third round or PCM repair follows.

The owned emulator exits, volume5/default app-ops and profile are preserved,
and no app code, APK, signer, matcher, quality, branch or remote changes occur.
See the [updated diagnosis](STACK_PCM_CAPTURE_DIAGNOSIS_2026-11-13.md) and private
App/output/stack-backing-repair-20261113/repair-window-20261113-1718/
attempt-3g-20261113-2036/. Keep every failed recording and exact prior APK.

**Read-only follow-up, not E19:** Public AOSP capture glue registers a QEMU
audio-capture callback, rather than directly exposing the app's submitted PCM.
The available source commit is35.6.3 Canary, not installed37.2.13; it cannot
prove an installed-version defect. Official release notes do not establish a
Windows fix for these failures. No additional recording, SDK change, root,
tool/model installation, matcher edit, build, push or merge follows this check.
See the diagnosis's bounded upstream follow-up for exact source links and limits.

**Offline client audit, not another audio trial:** The frozen client agrees
with the installed SDK's48 kHz/stereo/S16 protobuf contract. Delivery mode is
input-only, and timestamps are wall-clock values, not sample positions. The
actual parser/data callback preserves saved PCM through four reconstructed
wire-fragmentation layouts; a deliberate dropped stereo frame is caught.
This uses canonical generated messages, not captured server wire data, so it
does not qualify the recorder or isolate Android from the emulator. No A55,
audio, matcher, original-client or app change follows. Keep gain/absence red.
See the diagnosis and private `client-wire-audit.json` in E18's folder.

### E19 — Owner-directed repeat of the original3GiB controls

The owner explicitly directs the new run. Do it without another RAM approval
gate. One A55 launch uses temporary3072MiB and the exact1.22.27/code348 APK.
All six unchanged initial/warm suites finish23:28–23:34Taipei, before the
23:54:47 hard cutoff. Timing passes4/4 twice. Gain and physical absence fail
both times, reproduced by the original scorers on the saved audio bytes.

Off-to-solo maximum is0.005889/0.006225; absence is0.003438/0.003468 and
0.003572/0.006270, all above the frozen0.001 floor. No new matcher, separator,
numeric tolerance, player, source-quality limit or production experiment is
introduced. This repeat does not repair or qualify the recorder.

The run preserves all629 source entries, HEAD, input hashes, APK, registration,
stored4GiB profile, volume5 and default app-ops. The owned A55 is confirmed
exited. No new APK, push or merge. Private evidence:
`repair-window-20261113-1718/retry-3g-20261113-2324/` in the existing output.
See the diagnosis for full numbers, verifier recipe and runtime bounds.

**E19 saved-data follow-up:** The failed raw captures contain short sample
disturbances absent from the retained clean733 Hz stream. Local sine fits show
roughly-34-sample-equivalent phase slips;733 Hz wraps to+31.48 samples. Known
clean/quarter-cycle controls check that diagnostic. This is modulo phase, not
an absolute clock or a proved faulty layer. Earlier static-file output has the
same signature, so an app streaming producer alone cannot explain it. Original
gain/absence remain failed; no samples, matcher or checks change. Proposed
private48 kHz source comparison requires owner approval and must not replace
the original44.1 kHz acceptance. See the diagnosis and E19's three saved-data
reports. No new audio or helper installation occurs in this follow-up.

**E19 synthetic check:** With the14 initial441 Hz disturbance positions fixed,
34-sample insertion models fail the original absence floor at0.004232 for441
and0.003327 for733 Hz; clean controls pass at0.000131/0.000052. No other source
exists, and the733 Hz test reuses441 Hz positions unchanged. This establishes
sufficiency of a modeled disturbance, not an actual Android/QEMU cause or a
qualified recorder. Real samples and original checks are untouched. See E19's
`synthetic-slip-model-01/report.json`; no new helper/audio/install occurs.

### E20 — Approved private48 kHz diagnostic,13–14November

Build one separate permission-free helper; preserve original helper4 and the
exact Greater Art1.22.27 APK. A cold AudioTrack-creation failure and then an
incomplete48000 stream interrupt the planned eight-case matrix. One terminal
48000 reproduction completes five seconds. Completed441Hz cases fail the old
absence floor at both44100 (0.006420) and48000 (0.003094), with the approximate
34-sample phase-slip signature. Track underrun counters are zero. A source-rate
switch is not a demonstrated fix; downstream conversion remains unisolated.

The full two-frequency/reverse-order matrix is NOT complete. The stalled
stream averages34 frames per packet, not every packet; the post-verifier catches
that mistaken inference, and its failed source plus corrected histogram are
retained. Partial raw PCM from that failure was not saved by the old client.
The diagnostic retention repair's error branch is not exercised in the final
successful collection. Do not turn these limitations into passing acceptance.

Three launches exceed the initial one-launch/recovery limits; record that
procedural deviation. The original30-minute cutoff is not reset. No fourth
trial follows. Completed bytes remeasure exactly, original checks stay red,
the new package is removed, owned emulators exit, and existing app/helper,
source/profile/registration/volume/app-ops and prior APKs are preserved.
No Greater Art build, matcher/rate policy, quality reduction, push or merge.

Evidence: private `rate-diagnostic-20261113-2355/` in the backing-repair output.
See the diagnosis for build identity, signer limits, exact outcomes and the
index of failed/complete runs. This is not a completed six-song or release gate.

### E21 — Official raw device output qualifies,14November

**Hypothesis:** Direct guest-side output can avoid the previously observed
speaker/gRPC disturbance without changing original fixtures or numerical gates.
Use the official scrcpy5.0.1 Windows portable distribution, raw48kHz stereoS16
`output`/REMOTE_SUBMIX, no video, host playback, microphone or duplication mode.
The11,264,634-byte archive matches the official release/checksum SHA-256
`b12a2c4ee8be317422451fc7dcf8ee20a71b5ea7ef9ad73ddd825a25316227a5`.
Publisher GPG signature is not verified; do not conflate checksum with that check.

**Initial failure and one repair:** Wall-clock5s capture produces variable
233472/234496-frame WAVs. Both gain rounds fail the frozen5% combined/solo gate.
The exact unchanged scorer also reports0.885627 on newly generated clean,
equal-amplitude tones at those counts, close to the real0.883814 result.
This is nearest-bin FFT scalloping, not proof of real gain loss. Preserve all
initial failures; do not substitute band power or change the scorer.

Before new acquisition, fix the measured interval to the FIRST240000 contiguous
native frames, the originally requested five seconds. Retain every upstream
byte and the complete native WAV, including explicitly unscored overrun. No
start/count search, silence skip, resampling, phase repair, gap fill or discarded
failure is allowed. Lossless S16→float32 conversion is checked exactly. This is
one prospective transport-harness repair, not retrospective trimming to pass.

**Observed:** All original suites pass initially and again: timing4/4 each,
maximum positive error0.023978ms, minimum positive correlation0.999914 and
unrelated correlation0.136147. Combined/solo ratios are0.99780–0.99806; maximum
zero-gain ratio0.00007704. Physical-absence ratios are0.00003103–0.00003797,
below the original0.001 floor. The owned997Hz desktop tone remains excluded.
Before/after app/helper/profile/app-ops/test permission match. Stored GPU and
4GiB profile remain unchanged; this launch uses temporary3072MiB RAM.

Diagnosis closes01:19:50Taipei,30m43s after the fixed00:49:07 start, inside the
45-minute cap. No third route or second harness repair follows. Upstream scrcpy
can synthesize/clamp packet PTS; PTS is NOT used as sample-clock proof. WAV
readback counts are not native packet telemetry. This qualifies these synthetic
output measurements, not a physical speaker, high-resolution output or six-song
backing acceptance. No app quality or source rate changes are involved.

**Evidence:** E21's private `fixed-capture-qualification-matrix.json`,
`capture-qualified-summary.json`, `FIXED_WINDOW_PROTOCOL.md`, original failed
matrix and all raw/native/float WAVs under the overnight root. Original driver,
scorer, fixture and transport hashes are retained. Official primary references:
[scrcpy5.0.1 release](https://github.com/Genymobile/scrcpy/releases/tag/v5.0.1),
[raw reader](https://github.com/Genymobile/scrcpy/blob/v5.0.1/server/src/main/java/com/genymobile/scrcpy/audio/AudioRawRecorder.java).

### E22 — Qualified capture exposes independent-player output failure

**Frozen test:** Exact optimized1.22.27, original six independent carrier/code
files, inspected100%/unmuted/non-solo/zero-offset rows, normal start→pause→seek0
→resume, then20s of contiguous raw output. Keep the original scorer SHA-256
`0bd569ba5490669370260e98f1f61f30767b7fb1cfdd8d2cadc12ebcb92d1f9d`,
all2ms/.90/.45 limits and original source templates. The output measurement
uses a prospectively fixed first960000 frames; retain all native overrun.

**Observed:** The first independent-player run fails (a unit compilation
overlaps it). A second run with no compilation also fails: valid pairs reach
17.501ms and codes3/6 remain ambiguous in every window. Ambiguous codes are
not measured missing voices, nor valid timing values. The matching premixed
control, one file containing all six codes plus five silent Stack sources,
passes all24 source/window checks and60 pairs; maximum error0.0906ms.
Concurrent compilation is therefore not necessary for the failure, and the
instrument can recover all codes when they share one audible lane.

This supports a multi-lane playback-path problem, but does not identify rate
correction, AudioTrack clocks/latency or buffering as its cause. Do not change
deadbands or replace the engine before tracing decisions against output.
Position telemetry and a shared-clock prototype remain separate evidence.

**Normal original-song entry:** Six original media hashes match. Warm sound
review takes2.129s and retains Riona+0.650ms/unc+83.216ms, with the other three
unchanged. Normal live Apply→pause→seek0→resume produces a retained20s real-song
capture through the qualified route. It is not a six-source presence or
backing-accuracy pass: common backing/vocals make the old whole-mix correlation
diagnostic incapable of proving that contract. Full-song acceptance remains open.

**Harness failures retained:** The first coded UI adapter sends Escape and
dismisses the picker. The next taps an accessibility-exposed confirm button
behind the visible keyboard. A dedicated screenshot/IME inspection proves
that obstruction. Use normal Android Back only after confirming IME is shown,
then verify the picker remains open. These are not production audio failures.
Both failed receipts/adapters and the actual screenshot remain private.

**Evidence:** `coded-stack-original27-03/`,
`coded-stack-original27-quiet-01/`, `coded-premix-original27-01/`,
`actual-six-original27-01/` and earlier failed UI runs in the overnight root.

### E23 — Real transport repairs and rate-actuation split

**Source1.22.28/code349, not a verified release:** A cancelled-but-incomplete
analysis must retain state ownership until decoder cleanup completes. A real
coroutine regression fails the old isActive guard and passes isCompleted.
Stereo mono/side timing decisions must also agree at the composed song-end
offset; separate30ms offset/rate differences can otherwise add to60ms. Both
signs are tested without relaxing the original40ms individual guards. Map
revision11 invalidates the older decisions.

**Real A55 transport failure and fix:** With a10-second primary and20-second
companion, seeking to15seconds while playing or paused first clamps the old
primary to9.999seconds. Promote a healthy take covering the requested time
before that clamp, retaining the requested master position during rebasing.
Both actual Media3 cases fail before the fix and pass afterward. The test
checks the first ready survivor, not whether wrong10s playback eventually
reaches15s. The five existing review UI cases pass after updating two stale
copy assertions to the already-shipped caution text. These are transport/UI
checks, not backing or emitted-audio acceptance.

Review finds a second concrete boundary: offsets0/-20s/+20s can make the
entered companion's rebase unsupported. The first fix returns even when that
promotion rejects, leaving a paused seek at0. A real three-take regression
fails before correction and passes after returning only on successful
promotion. All three transport and five review cases pass. Unsupported
rebases retain the old bounded fallback without clamping saved maps; this
does not claim that every15s target is reachable under mutually unsupported
rebased offsets. `transport-device-red-02/`, `transport-device-green-02/`
and `TAIL_REBASE_REVIEW_PROTOCOL.md` retain the exact evidence.

**Unchanged default rate trace:** A production-configured primary and five
production-factory companions use the frozen six codes and zero/unit maps.
The trace completes but output fails: valid pairs reach12.697ms. There are
515 companion speed changes,0.95–1.05x, with no post-readiness seek, observed
buffering or reported underrun. All270 sampled gates are open. Position
readings plateau and jump; they are not evidence that emitted audio stalls.

**One isolated native-rate comparison:** Media3's pinned1.11.1 factory offers
native AudioTrack rate parameters. Official documentation warns the path is
device-dependent despite lower rate-command latency. Change only test player
factories, not production. The same raw-output/scorer gates fail more severely
(companion correlations roughly0.21–0.67 in the early windows). Therefore do
not adopt that backend or tune sync thresholds on this result.

**Unity-actuation split:** The private zero-map run has zero actual rate
callbacks and137 wanted-rate records. All24 source/window correlations exceed
.999, but stable offsets reach177.414ms. It fails the original2ms timing gate.
Three underrun callbacks occur, at ready+1.400s/+1.405s/+23.092s. Internal
voiceDiagnostics.trim is WANTED here; actual callbacks and the explicit
applied1.0 record prove actuation. This is not a production correction policy.

**Clock freshness split:** Pinned Media3 enables dynamic scheduling by default;
ExoPlayerImpl returns the snapshot position except for sleeping offload. A
test-only static-scheduling run removes observed100ms-sampled main plateaus
(legacy110runs, unity111, static0) and reduces rate events515→160. First two
capture windows still fail correlation; the later windows pass correlation
but pairs reach2.4029/2.3920ms, still FAIL2ms. Three late underrun callbacks
cannot explain the earlier failures by count alone. No backend, scheduling
default, rate constants or acceptance thresholds change in production.

**Measurement feasibility only:** A separate fixed4s/60s-section oracle uses
known-time source PCM and nuisance projection. Constructed all-six and each
omission pass unchanged .90/.45/5%/.001 controls; duplicated-source columns
are rejected. This is one constructed section with oracle timing, NOT a
blind matcher, backing detector, actual capture or whole-song acceptance.

**Evidence:** `transport-device-red-01/`, `transport-device-green-01/`,
`lifecycle-red.xml`, `stereo-endpoint-red.xml`, `focused-green.log`,
`legacy-clock-trace-01/`, `native-rate-trace-01/`, `NATIVE_RATE_ABLATION.md`
`unity-rate-trace-01/`, `static-scheduling-trace-01/`,
`source-identifiability-01/`, `UNITY_RATE_PROTOCOL.md` and
`STATIC_SCHEDULING_PROTOCOL.md` under E21's private overnight root. Existing
signing identity, native quality, matcher/scorer gates and disabled shared
output remain unchanged. No push, merge or release promotion.

### E24 — Disabled shared-output wait boundary

The actual PcmLane receive policy waits200ms before calling the output-pause
callback, while the sink holds100ms. A150ms producer delay can therefore
underrun without appearing in decoderWaits. This is a source-proven ordering
exposure, not proof of the old192k stress failure's cause.

Extract that exact boundary without changing the first run's policy. An
undispatched coroutine with an empty controlled channel suspends with no
protection callback; the new test fails before the fix. Replace the timeout
probe with tryReceive; protect before a real missing-block suspension, retaining
the2s timeout, cancellation, failure and exact sample/block identity. Buffered
and closed channels do not request a pause. All560 JVM tests pass afterward.

No source-rate, float precision, resampler, buffer quality or enablement change.
This does not prove uninterrupted output or full prototype parity; pausing
before starvation is not permission to conceal stalls or weaken the original
zero-underrun/performance checks. Evidence: `PCM_WAIT_PROTOCOL.md`,
`pcm-wait-red.xml`, `pcm-wait-red.log`, `pcm-wait-green-full-jvm.log`.

### E25 — Exact28 normal-entry and saved timing

Local commit975a0f2 preserves the E23/E24 repairs as1.22.28/code349.
Its optimized maintenance-signed APK is5,579,536bytes, SHA-256
`834626430c0a89816e6be94d9440090b48d19620694e771f4d96f5f9c20df78c`.
Exact installed bytes pass Library→Now Playing, play/pause/seek/resume/Home
and inspected video/control geometry. Earlier/Later preserves fractional
milliseconds; saving/reloading retains Riona1.625ms and Miku primary, then
Reset restores0. Only the newly owned test preset is removed.

Retain the failed driver receipts. One assumed an Activity survived restoring
MANAGE_EXTERNAL_STORAGE, but Android's exit record identifies KILL_UID on that
permission change. Another searched the wrong visible list/scroll position.
A bounded180px scroll exposes the clipped primary and the complete normal
sequence passes. Long downward overscroll can activate the intentional
wallpaper-reveal gesture; do not call that state a proven app crash or remove
the gesture to make a driver pass. The earlier background-only observation
is retained, not retrospectively declared a confirmed cause.

Evidence: `presentation-optimized28-01/`, `manual-saved-optimized28-01/`,
`manual-saved-optimized28-finish-01..04/`, release28 receipts and exact APK
under E21's private root. Original public signer is unavailable; this is not
an update-compatible public release or full backing acceptance.

### E26 — Native precision, full-path CPU and bounded copy trials

The unchanged enabled-private28 suite passes ordinary eight-lane48/192k
continuity, slow prefill/EOF and pause/seek/loop/solo, but fractional192k at
1.25×/pitch1.5 fails with14underruns and no decoder waits. Thus E24's missing-
data ordering protection does not explain this particular failure.

The native24 test's initial fail-on-wait callback fires before any sample
comparison and without an AudioTrack. It conflates asynchronous cold acquisition
with active playback starvation. In29, count initial waits and retain the2s
bound and every exact0f native24/channel/clip/seek assertion. The actual
zero-underrun/cadence tests are not changed. Cold acquisition and float/native24
precision checks pass; this is not a performance pass.

An opt-in observer retains bounded per-block stage CPU/wall/headroom/counter
data in memory and writes after pause, not during output. Initial active mean
render5454.86us/CPU5264.75us exceeds the4266.67us block budget. Prepare is
1661.21us, mix1445.20us and tempo2348.45us; mean off-CPU190.11us. At frame45056,
sampled queued time5.021ms becomes a12.821ms render interval, an empty queue
and underrun0→1. TSV213 within-row increments are not the full ending217counter.

Exact contiguous windows, cached-overlap ownership, mono expansion and float
bulk IO preserve sample bits. The independent old-adapter comparison preserves
every Sonic output byte across18 native-rate/speed/pitch cases. A review catches
the first copier's overlap-history discrepancy before commit; a repeated-halo
regression now compares actual scalar current-block history. A separate
non-suspending boundary retains the identical window kernel, gains and samples.

These bounded trials do NOT pass the original stress gate:18,10and19underruns
in the recorded successive candidates. Traced render means5054.30,5269.67and
5015.07us still exceed the same4266.67us deadline. Independent peaks/counts
must not be sold as an improvement or regression. No compiler/GC/Sonic cause
is established by those totals; do not cycle more copy/backend/buffer changes
under the same assumptions. Production route, source precision, filter length,
rate/pitch, buffers, numerical gates and default-off status stay unchanged.

Evidence: `prototype28-device-01/`, `prototype29-device-02/04/08/`,
`prototype29-trace-01/02/04/08/`, their frozen protocols and analysis reports.
See [29 pipeline scope and limits](STACK_PCM_PIPELINE_1.22.29.md).

### E27 — Shared output, original waveforms and picture regression

The private default-off common output passes the SAME frozen six-coded-source
scorer that independent players failed:24source/windows,60pairs, maximum
0.110726ms and minimum NCC0.999412; zero reported underruns. A repeat on the
final isolated-kernel revision also passes all24windows/60pairs at maximum
0.093078ms/minimum NCC0.999372. Keep both exact APK/source bindings; do not
select the better run or imply they are the optimized default-off artifact. This is actual
recorded output, not only positions, but it is synthetic unit/zero timing and
not production-host/backing/full-parity acceptance.

An additional private capture uses all six original files at60s and only the
already observed sound maps0,+650,+83216,0,0,0us. No new content estimate or
picture map. Source-waveform projection has predeclared synthetic omission,
wrong-sign, gain-error and duplicate-source controls; they pass unchanged
.90/.45/5%/.001 gates. All six original waveforms correlate0.980893–0.991268
in fixed held-out2..6s and10..14s windows. However, nominal absolute gains
fail by a common factor0.0232–0.0236. Existing media volume is5/15; its contribution
is not independently calibrated here. No after-the-fact gain normalization or
recorder repair is performed. This is not a proven app gain bug, full-gain pass,
backing detector, whole-song result or permission to enable the prototype.

The unchanged picture corpus initially fails its file-access precondition:
the QA child directory belongs to shell UID2000 while the app is UID10216.
run-as cannot provision that external-storage context. Preserve the original
six files, then explicitly copy the same hash-verified public QA originals from
inside instrumentation's actual app UID. No root/chmod/assertion relaxation.
Quick then passes35.439s within45s; Wider passes247.988s. Expected offsets in
companion order are Quick[null,0,0,12500,0]us and Wider[null,0,0,20500,0]us.
All old ranges/rejections remain. The shell-owned copy is retained on the A55.

Viewed fixed30/90/150s source scenes: Riona shares MV structure/lyric ideas but
has different character art, framing and sometimes scene content. This explains
why similar-looking material is not guaranteed a safe luma-patch match; it does
not prove every scene differs. Riona remains unchanged, not silently aligned
using sound. An optional free-model consultation stops before any model call
because no usable existing credential is available; no paid fallback/config edit.

Evidence: `shared-coded-output29-01/`, `shared-coded-output29-final/`, `shared-original-six29-01/`,
`original-source-output-projection-01/`, `picture-corpus29-01..03/`,
`riona-picture-scenes-01/` and `free-backing-consult-01/`. All media/captures
stay local. Original scorer files, source files and prior APKs remain intact.

### E28 — Exact29 artifact and a compilation-state falsification

Commit3c8615f retains29 as SOURCE_ONLY/default-off. The default-flag suite
passes576JVM tests with0failures/errors/skips; lint reports0errors,54warnings
and6hints. Preflight and optimized assembly pass from committed app inputs
`28c0e9807130af5b93caa45c59fde60714fd1acaf3da8c0e488e261b1a6148db`.
The private maintenance-signed APK is5,579,536bytes, SHA-256
`1e48a37028302e2d4b91a1892df2c12e2aea65b5af7fa5892bf9eec67143be12`.
Original public signing remains BLOCKED, not repaired by using another key.

The exact installed29 file passes normal Library→Now Playing play/pause,
seek/resume and Home return. Actual video and fixed controls are visible in
the inspected playing/paused screenshots. Temporary access settings restore.
No acoustic/backing/full-app/physical-HDR claim follows that smoke test.

The exact29 normal manual/saved sequence retains fractional1.625ms after
Apply/reopen and saved reload, preserves Miku as primary and removes only the
new fixture after restoring its zero/unit map. Actual screenshots inspected.
Two failed primary locators are retained: the same native XML yields0Miku
matches under a fresh worker'sIBM437 decode, and1after explicit UTF-8. This
disproves the assumption that the saved primary was lost. Fix private worker
encoding, not app selection or assertions; the unchanged card/value checks
then pass. Do not declare a UIAutomator freeze from a long driver loop alone.

Before more PCM edits, directly test the compilation-cost assumption with
the SAME private debug29/test bytes: one installed-default condition and one
forced Android `speed` condition. The original fractional192k assertion fails
at13and12underruns respectively. Corresponding active render means are4849.22
and4818.96us; CPU4509.78and4524.09us, both above4266.67us/block. Tempo is
bursty: its p95 is9838/9729us. Diagnostic trace completion is not acceptance.
One pair of conditions cannot prove a performance difference or that ART is
irrelevant, but full compilation alone does not fix this observed gate. Do
not repeat warm-up/compiler variations or waive the cold/install-state gate.

Preferences restore byte-for-byte, app-ops default and optimized29 file is
restored with a successful normal compilation reset. Source, filters, source
rate/precision, GPU, buffers, matcher and numerical gates are unchanged.
Evidence: `optimized-local-29/identity.json`, `release29-build/build.json`,
`optimized29-smoke-01/`, `ART_COMPILE_COMPARISON_PROTOCOL.md` and
`art-compile-comparison29-01/` under the same private overnight evidence root.
Manual closeout: `manual-saved-optimized29-finish-03/`; retain the first partial
sequence, both failed locators and `ui-unicode-proof.json` as well.
All original failures and prior APKs remain. No push, merge or publication.

### E29 — Bounded parallel preparation, failed cadence and safe disposition

Hypothesis: parallel prepare/mix and Sonic/output could avoid the measured
serial stage sum without lowering source quality. One producer, one ready
block and three reusable arrays retain exact FIFO/sample ownership. Lower-rate
or slow runs stay serial; extra premixing is capped at25ms. Pure tests cover
raw bits/final partial blocks, ownership/reuse/backpressure, level snapshot
boundaries, cancellation/join, failed closure and protected waits.

The source review finds an existing deadline defect: withTimeout2000 throws
TimeoutCancellationException into the run's owner-cancel path, bypassing
failure/legacy restoration. The new check fails against the old helper.
withTimeoutOrNull2000 converts only its own data deadline into IOException;
explicit owner cancel and an outer timeout remain cancellation. Buffered and
closed channels still take the nonblocking path. All old sample/timeout gates
remain; no production engine is enabled.

The first actual candidate reports0underruns over six fractional half-second
samples but advances only0.8004185requested media time and adds195ready pauses.
Its later2× check fails42underruns. This directly falsifies treating every
short empty-ready wait as an output starvation event or calling zero underruns
alone continuity. Keep the failure, not a cherry-picked initial green interval.

The revised candidate atomically waits only within observed queued headroom,
leaving half the unchanged output buffer as guard, then pauses before the
same2s wait. It still fails the original fractional gate at3underruns. The
new cadence/no-extra-pauses check reports0.8544304requested progress,
17underruns and461extra output pauses in6.003s. The other six original tests
pass, not full parity. Stop pipeline performance variations here.

One trace retains1127rows and ending28underruns; its stats snapshot reports27
because publication is periodic. Producer mean wall3169.60us/CPU2582.81us,
tempo wall2683.20us/CPU2598.87us, tempo p95wall11811us. Stage work overlaps;
the sum is not serial latency or a causal/throughput proof. A new hypothesis
would need direct producer-block/burst evidence, not another guessed buffer,
backend, compiler or quality variation.

The added high-rate EOF check initially reads inactive before asynchronous
rendering starts, failing at432000seek frames. Require active advancing output
before awaiting completion; exact576000frames/3000ms restore and0underruns
then pass. This is a corrected test precondition, not a stress-gate repair.
The original assertions remain intact.

Disposition: preserve the experimental source behind separate default-off
`stackPcmParallel=true`, also still requiring the debug shared-output opt-in.
Ordinary prototype/release behavior does not adopt the failed pipeline. Both
flags must be absent/false for normal delivery. Revised private-source JVM:
591tests,0failures/errors/skips; lint0errors/54warnings/6hints. Final default
source/build/identity/smoke stages are separate in the30 receipt.

Evidence: `BOUNDED_PCM_PIPELINE_PROTOCOL.md`, `pipeline30-timeout-red.log/xml`,
`prototype30-device-01/02/`, their exact identities and cadence observations,
`prototype30-trace-02/` and `prototype30-eof-03/`. Preferences restore exactly
per runner; default app-ops, microphone denial and exact optimized29 restore
are checked. No push, merge, production enablement or source-quality reduction.

Final30 default-source verification passes591JVM tests,0failures/errors/skips;
lint0errors/54warnings/6hints and debug/test assembly pass. Committed source
75ae3c6 also passes optimized assembly and private maintenance exact identity.
The exact1.22.30/code351 APK is5,579,536bytes, SHA-256
2929ef6f567db1af5c614986aa60b8f91947b3da8959a31f1f7f08f8a1d80c05.
Actual A55 normal play/pause/seek67s/resume/Home passes with inspected screenshots,
not a six-song/high-rate acceptance. Both experimental flags remainfalse.
Original test package, access defaults, microphone denial, volume5 and stored
profile hashes are restored; owned A55 exits06:51:16Taipei. Original public
signer remains unavailable. See the30 receipt; do not rebuild/replace these
bytes for documentation or call maintenance signing a public update.

### E30 — Retained energy helps one control, but fails the actual-six target

Distinct hypothesis: normalized correlation can hide weak coherent voice
leakage. The existing separator returns input minus estimated vocals without
output gain normalization; absolute full-mono instrumental/input RMS might
add backing-presence evidence. Freeze0.20 BEFORE reading retention values,
retain the old E13 bass-NCC boundary0.9801886008056108,40–180Hz filter and2ms
synthetic timing check. This is a proposed amplitude heuristic, not semantic
instrument identification, a calibrated confidence bound or an app change.

The retained-data selection pass reports12/12 positives and18/18 negatives
correct in0.649s. Importantly, all18 negatives
already fail the old strict NCC boundary; this selection result alone proves
no added discrimination. A fresh construction with the previously examined
Gospel vocal stem provides the useful incremental check: all6 voice-only pairs
have NCC0.980196–0.989517, above that old boundary, but RMS retention about
0.067–0.073 rejects them. All6 delayed-vocal/shared-backing positives retain
about0.226–0.249 and recover the known700ms. All6 wrong-backing negatives also
reject.30 new separator calls complete18cases in113.781s; no model download.

This is not a blind six-singer validation. The vocal excerpts overlap, use one
backing and fixed synthetic gains, and the singer appeared in earlier work.
"Voice-only" means no ADDED backing, not physically instrument-free ground
truth. The floor may reject quiet genuine music. The held-out report's field
`startedUtc` is mistakenly completion time; its monotonic113.781s is measured.
Keep that original receipt and the reviewer caveat, not a fabricated start.

Next use the exact cached original-six517120-frame stereo estimates from
69.823s, verified against their original manifest/source hashes. Stereo-float
interleaving and native44100Hz source windows are checked; no inference or
resampling. The SAME fixed floor/NCC/filter rejects all5 target companions:

| Companion | Best bass NCC | Candidate offset, not verified timing |
| --- | ---: | ---: |
| Riona |0.698631|+6.009ms|
| unc |0.709939|+76.145ms|
| Forte |0.109277|+5739.184ms|
| Yoshino |0.515319|+19.025ms|
| Morisray |0.677350|+21.927ms|

All6 retention ratios pass0.20, approximately0.66–0.85, so the new energy
floor does not repair actual-song similarity. The0.844s real-data check has
no independent sample-accurate offset ground truth, searches only valid
placements of one interior1–5s query and is NOT distributed/full-song or
emitted-output proof. Forte's large weak peak is not an applied offset.
The inherited helper fields `music700Ncc` and `voice980Ncc` sample fixed lags;
their names do not establish music/vocal timing ground truth in the originals.

STOP this candidate. Do not tune a new cutoff/band/model on these failures or
enable separation in the app. Preserve the controlled improvement AND actual
failure. A new material production approach needs a concrete reviewable plan
and owner confirmation. No threshold/matcher/source-quality change, media
upload, engine enablement, push or merge follows.

Evidence under the private overnight root: `RETAINED_ENERGY_PROTOCOL.md`,
`retained-energy-01/`, `retention-heldout-01/`, `REAL_RETENTION_PROTOCOL.md`,
`retention-real-six-01/report.json` and their runners/input hashes. Independent
read-only review confirms the controlled result's narrow scope, not runtime
acceptance. Private licensed fixtures/models/captures stay outside Git.

## Next actions

E11/E12 rule out two shortcuts: treating a relative library score as backing
confidence, and assuming an estimated instrumental is voice-free. Use the
per-region and known-component evidence before another model or matcher trial.

1. E31's independent-reference coarse identity is promising, but E32's fine
   candidates are STOPPED at their frozen failures. Establish independently
   falsifiable backing-event/transfer evidence before another fine architecture;
   do not tune a failed NCC/floor/band/model to these five originals.
2. Present the concrete proposal and obtain owner confirmation before a material
   production change. Keep sound and picture estimates separate.
3. Use E21's qualified raw route; preserve its original failed variable-length
   recordings and all old failed speaker paths. E33's actual full-song clock is
   not qualified: synthetic conditional projection is insufficient. E39/E52
   independently qualify a shared clock only in short shared-output intervals;
   their original absolute gains FAIL. Keep E55's native-policy consistency
   separate from active-route causality and leave complete-song output open.
   The recorder diagnosis budget is CLOSED; no new route/helper/volume matrix.
4. E29's pipeline performance variations are STOPPED. Any new investigation
   needs a directly testable cause beyond summed overlapping stage times;
   preserve all original cadence/high-rate/function gates and keep both flags
   off. A math microbenchmark or zero-underrun paused output is not acceptance.

No experiment in this notebook establishes universal or “1000%” accuracy.

### E31 — Independent instrumental time/key reference, resumed14November

**New hypothesis:** compare each raw cover with an independent backing reference,
not another foreground singer. The known retained syudou instrumental is used
only for private analysis; it is not bundled, redistributed or hardcoded in the
app. No new model or media download. The [Unisoner paper](https://staff.aist.go.jp/m.goto/PAPER/ICMCSMC2014tsuzuki.pdf) supports joint time/key
spectral registration, but its reported34.6ms median error is NOT our2ms proof.

Use16kHz analysis copies,2048Hann FFT,100ms hop and95absolute-MIDI bins24–118,
preserving octaves. Search13key shifts[-6,+6]. Source playback remains unchanged.
The first30controlled cases have12/12correct700ms backing offsets rather than
the980ms voice delay, with minimum positive score0.233357 and maximum negative
0.128504 in1.063s. A selection-calibrated0.20coarse reference floor then passes
all18retained Gospel cases and six actual-song estimated-vocal challenges in
2.922s. Those estimated-vocal challenges may contain backing bleed: they are NOT
physically instrument-free ground truth or a fresh independent corpus.

All6originals have six distributed coarse observations. Miku/Riona/Morisray
have key0 and coarse100ms; unc alternates100/200ms. Yoshino is+3semitones.
Forte is mainly-3 with inconsistent late/outro estimates, including a-4key
outro. These are analysis-reference-relative candidates, not applied offsets
or a license to call the final two covers accurately timed.

The standalone Java A55 core runs the same exact copied16kF32 inputs for all6
sources:6.219s process wall, all36coarse keys/offsets match the host. This does
NOT include decoding/resampling, SAF/native app entry, cancellation, media
operations, native timing, or mixed-output acceptance. The actual Android
decoder uses different analysis resampling, so parity cannot be assumed.
No APK installed/removed, player ownership changed, or production route enabled.

**Fine-stage failures led to a direct information check:** the original24
short-query waveform test fails two late-voice cases; both failed queries have
negligible known backing/mix RMS,0.0000469 and0.0002389. Do not force timing from
them. Choose between the SAME100ms and5100ms0.8s queries using ONLY clean-reference
RMS, before candidate loading; never retry a candidate-selected alternative.
Preserve the old24-window failures, all6planned regions and at least5/6support.

With that frozen selector, the known Gospel native map has6/6unique, correctly
timed anchors; this qualifier does NOT require the full native0.45amplitude gate.
Do not relabel it unchanged native acceptance. Its scale is
0.9999999991803834, offset699.999855ms, max residual0.0010225ms. Periodic ambiguity,
sign,4/6vs5/6and actual-anchor-center tests pass. A counterfactual coordinate
regression uses region-center reference coordinates but selected-query candidate
coordinates and creates3077.269ms endpoint error in its known-affine construction.
This is not an observed old production defect. This geometry test does NOT
prove actual time-stretch audio behavior or1%rate accuracy.

Native original observations keep the existing0.45score and0.02distinct-lag
gap, with every alternative more than2ms away considered. Only unc and Morisray
have6/6reference-relative maps: offsets152.962813ms and99.239443ms, respectively;
fit residuals0.008912ms and0.009844ms. **Fit residual is not independent timing
truth.** Miku and Riona each have only two eligible regions and no qualified
primary map. Do not subtract an uncertain primary map to publish a plausible
companion offset. Forte/Yoshino native key-shift timing remains unqualified.

Potential general product seam is an OPTIONAL local instrumental reference,
outside audible Stack slots, with URI permission/provenance/cancel/stale-result
handling. It is NOT implemented or approved as a production replacement here.
The owner-declined broad native-fit rescue remains excluded.

**Evidence:** private child
`reference-spectrum-followup-20261114-1243/`: `PROTOCOL.md`, `control-report.json`,
`holdout-02/`, `a55-core-01/`, `fine-01/`, `native-phase-01/`,
`reference-information-01/` and `selected-native-01/`, with frozen runners and
input hashes. Retain the initial metadata-field harness failure too.

### E32 — Fine alternatives stopped at their frozen failures

**Existing attack representation:** apply the app's unchanged positive
abs-difference0.8ms-fast/8ms-slow envelope against the independent reference,
with the same selected queries. Analytic different-carrier +/-3semitone events
pass, and Gospel timing lands near700ms in all6regions, but only4/6have strict
0.45eligibility. No original-six candidate adoption follows.

**One phase-whitened test:** the inspected LCAV GCC-PHAT equation is tested on
that SAME attack representation. It preserves sign/off-seed controls, but the
analytic key-change controls choose the550/850ms search boundaries rather than
700ms. All6Gospel delay values remain accurate, but their phase-domain scores
do not meet the separately declared0.45observation gate. A PHAT peak is NOT
amplitude NCC; do not silently relabel the metric or lower the guard to rescue
the test. Stop this candidate, with no actual-six phase-whitened adoption.

**Reusing the original fine spectrum after the information falsification:**
keep its FFT/bins/1ms hop/radius unchanged and change ONLY to the already-frozen
reference-only selector. One of6Gospel selected delays is697.816988ms, outside
the unchanged2ms bound; all primary scores are below0.45. This stops before
original-six observations. Do not relax2ms because the miss is only0.183ms past
the boundary. This is selection-informed regression, not a fresh blind corpus.

These failures do not justify another post-hoc band, threshold, query, model or
backend variation. The coarse identity improvement does not solve native
primary/key-shift timing. Before a new fine architecture, specify independently
falsifiable backing-event/transfer assumptions and retain every negative control.

**Evidence:** same private child: `reference-attack-01/`, `GCC_PROTOCOL.md`,
`gcc-01/`, `SELECTED_SPECTRUM_PROTOCOL.md`, `selected-spectrum-01/`. No app,
playback-quality, production matcher, new artifact, push or merge change.

### E33 — Full-song actual output and clock-registration falsification

The exact optimized1.22.30 default build, SHA2929ef6f…80c05, runs the real6
originals through normal UI: Miku primary, sound Review/live Apply of the existing
two proposals, pause, seek0, resume. Review is2.142s with warm retained data,
not cold matcher timing. The qualified raw device-output route retains
10,243,072native48k stereoS16 frames; the prospectively selected first210s has
10,080,000frames, with every native tail frame preserved. Float measurement is
EXACTLY nativeS16/32768. No resampling, repair, normalization, deletion or retiming
of the actual recording. Capture completion does NOT establish synchronization.

**Source-output measurement needs its own challenge.** The first fixed4..8s
Miku-only training correlation is only0.1325, with another placement about0.12.
Its conditional six-present/omission/wrong-sign/gain/duplicate controls pass,
but those are constructed FROM the chosen source columns: they do not prove
that the global source registration is correct. Therefore low real conditional
coefficients do NOT establish absent singers, a gain bug, or per-player drift.
Independent read-only review identified this circular-registration limitation.

The raw prefix independently has65,536exact-zero frames already at readiness,
and the first nonzero is frame215,040, capture4.48s. First nonzero is NOT source
zero truth: the source can have its own silent intro. But the old valid search
source0..12s with capture4..8s can only return origin[-4,+4]s, excluding a known
-4.48s construction. Keep that original failure and do not trim the real capture.

A prospectively declared8..12s registration corrects the search support. Its
single-Miku clock STILL fails a perfect nominal six-source synthetic mix:
-4.511854s instead of-4.48s,31.854ms wrong. This directly disproves the shared
assumption that a single voice's waveform gives the global clock of this mixture.
No real-output scoring follows that failed repair.

A separately frozen joint-template clock uses the SUM of all6known sources at
the existing UI offsets/gains, never per-voice lag/rate/gain fitting. It recovers
the constructed-4.48s origin exactly, NCC0.999999996, and passes the unchanged
synthetic held-out checks. However real joint training has NCC0.094879, below
the frozen0.90gate, so real held-out presence/gain/drift/loop conclusions remain
UNINTERPRETED. No post-hoc gain compensation or claim of a second recorder fault.
The output clock/processing model needs independent evidence before another
actual-song waveform acceptance claim. Original2ms/.90/.45/5%/.001gates remain.

The reference-run cleanup receipt initially stops after an unexpected test-package
query failure; it does not prove all restoration steps ran. Do not erase that
failure. The later separately authorized fullscreen check snapshots the package
query as already missing, verifies it unchanged, restores both temporary app-ops
toDEFAULT, retains music volume5/15 and original profile hashes, and stops the
owned A55 at07:57:26UTC. No package installed/removed in either resumed run.
This does not invent an earlier package-restore success or physical-phone QA.

**Evidence:** same private child: `actual-six30-fullsong-01/`,
`FULL_MIX_PROTOCOL.md`, `full-mix-score-01/INTERPRETATION.md`,
`capture-prefix-01/`, `PREFIX_REGISTRATION_PROTOCOL.md`, `full-mix-prefix-02/`,
`JOINT_REGISTRATION_PROTOCOL.md`, `full-mix-joint-03/`. Later restoration is in
`App/output/fullscreen-diagnosis-20261114/restoration.json`; that task's UI
findings are separate from Stack acceptance. No full-goal pass or new APK.

## E34 — post-DSP observation tracer remains incomplete; separate requested UI work

A private debug-only byte-copy tracer reproduces then passes buffer-lifetime and
partial/zero-write assertions. Its new flush-generation assertion is STILL RED;
it is not qualified or integrated. The four source/test files are preserved
byte-for-byte with failed receipts under the private E31 child
`post-dsp-observer-01/paused-src/` and `PARKED.md`. Do not mistake submitted bytes
for emitted samples or restart recorder-route qualification.

The owner then explicitly adds bottom/smaller speed hints, reverse upward unlock,
a clear expanded pull-handle gap, and app-themed useful diagnostics. Android31
is this separate UI scope, not a backing-engine change.595JVM checks and27A55
component checks pass after retained touch-target/test-fixture failures. Native
optimized delivery is separate. The original six-take backing/output acceptance,
primary/key-shift reference maps, shared-output high-resolution parity and
original public signer remain incomplete. No push, merge or full-goal pass.

**31UI delivery evidence, separate from alignment:** local source commitf6959b3
has the same355ba93d…e93d2fd app-input fingerprint as the27passing component tests.
Optimized assembly passes. Exact maintenance-signed APK SHA19658f77…fe26039
passes normal A55 native video advancement, seek/pause/resume/Home, bottom hint,
upward2x unlock, center handle spacing and the actual Developer report/picker.
Screenshots were visually inspected. One additional fullscreen round trip passes;
the later Mini check remains interrupted/unaccepted after all164QEMU threads
are observed suspended in Windows. One owned-process resume is recorded, then
the emulator exits. Do not relabel it an app crash or a Mini pass. Cleanup-only
same-profile boot restores original DEFAULT app-ops, volume5/15 and test-package
absence, verifies stored profile hashes and stops11:44:19UTC. Original signing
and the full backing/output goal remain open. Private receipts are under
`App/output/now-playing-controls-20261114/`.

## E35 — private post-DSP trace accounting, not native output acceptance

After the requested31UI work and its cleanup, the parked four Java files are
reused ONLY in a new private `post-dsp-flush-01/` child of E31's evidence folder.
No app source, package, playback path, matcher, threshold, format or APK changes.
The existing Media3 1.11.1/JUnit class files and JDK21 run a bounded JVM check.

The original THREE assertions reproduce exactly the original flush-generation
failure, then pass unchanged after per-record epoch metadata and a zero-byte
flush event recorded only AFTER successful delegation. Existing accepted bytes
remain retained and discardable; no output timestamp is invented. Six added
format/capacity/failure checks expose three genuine accounting failures: a writer,
audio write or flush exception can leave the trace marked healthy. All NINE pass
after invalidation while preserving original exception and buffer behavior.

The independent read-only source review identifies that the first concurrency
fixture never wraps its ring. The revised fixture reuses16slots for1001records
and checks owned-byte publication and epoch order. Only the TEST caller paces its
batches; the queue does not wait on the audio thread. A false write result that
still accepts bytes, followed by an empty retry, also preserves original PTS and
does not duplicate data. All ELEVEN checks pass. Original red receipts and all
earlier sources remain intact; this is not native performance evidence.

Important limits remain: `isComplete()` is only a no-recorded-failure predicate,
not producer sealing, writer drain, file integrity or emitted audio. Final counts
need producer quiescence/happens-before and persisted ordinal reconciliation.
Native configuration/encoding/rate/channels/offload and serialized write/flush
ownership are not proved. Audio-thread copy overhead is not measured. The next
test-only native instrument must predict a known premix with observer on/off on
the SAME qualified raw device-output route under unchanged2ms/.90/.45/5%/.001
checks. No new recorder route/budget, per-voice fitting or repaired media follows.
Do not copy this incomplete diagnostic into production or claim actual-six sync.

Independent source reviewer: existing `pipeline_readonly_review`; no builds or
device operations by the reviewer. Evidence: `post-dsp-flush-01/RESULT.md`, the
original/same-three red-green logs, added-control failures and
`eleven-pass-through-green-03/receipt.json`. Final private source SHA-256:

- `AcceptedPcmTraceQueue.java`: `b91932166244a8a4967c018a29107c49e4f7746c3ae45e97339e50be924e3a58`
- `AcceptedPcmTraceQueueTest.java`: `40ecf5068543e095976a83854b576419d9ad304d96ffcedcd86b4f763b364c56`
- `ObservedAudioOutput.java`: `b54c8f10ffcfe9981717893cc35abbc17f84bda79b9c53f53961ae7023935a0b`
- `ObservedAudioOutputTest.java`: `9d71323b951c62dc01e1bf56ec48f18e3aeba7c64291ff6567363f145c3ce134`

The committed app-input fingerprint stays355ba93d…e93d2fd and exact31APK remains
SHA19658f77…fe26039. No new APK, app version, branch, worktree, push, merge or
production adoption. The full original backing/output goal remains incomplete.

## E36 — existing Media3 provider compatibility and retained source-binding scope

No new provider implementation or app integration. The pinned Media3 1.11.1
`ForwardingAudioOutputProvider` is tested with its real configuration objects and
fake outputs. Sixteen PCM encoding/rate combinations through192k float retain
support/config/output identity, as do offload/tunneling requests. Buffer/session/
virtual-device/playback-parameter flags and original exception identity remain.
A deliberately48k/S16-coercing fixture fails the SAME check specifically for
encoding. This embedded negative control cannot pass from a missing-class error.

The first run does have missing-class failures: the selected transformed Guava
JAR contains only Maven metadata. Substitute the existing full pinned cached JAR
and failureaccess dependency, without changing assertions or versions. All FIVE
methods pass. The independent read-only reviewer finds no assertion false-pass,
but catches the copied runner's unused red-mode branch expecting the old flush
test. Remove that unsupported branch and bind the runner hash. All FIVE pass
again. No separate provider red launch, native negotiation/cadence or emitted-
sample qualification is claimed. This supports reusing the existing maintained
forwarder rather than rebuilding configs or forcing a lower-quality PCM route.

The native instrument remains incomplete and outside production. Evidence:
E31 child `post-dsp-provider-api-01/RESULT.md`, initial class-loading failures,
`full-cached-guava-02/receipt.json`, `provider-runner-fixed-03/receipt.json`.
Test SHA-256:`76d5d508605bcaab6fface0db043e05d97ae4e6938a945c318b608deed9066da`.
Independent read-only reviewer: existing `overnight_alignment_review`, not a
native tester. No app/source-quality, matcher, capture-route, APK, device, push,
merge or production change follows this isolated check.

A bounded read of E33's retained provenance finds no demonstrated wrong-file
cause: its adapter checks all6QA MP4 SHA-256 values against the six-entry media
manifest before normal UI selection. Its source-scoring scripts also bind all
6host PCM hashes to the earlier identifiability receipt. Those facts prove file
presence/retained measurement inputs, NOT which decoded samples each native
lane actually emits. No new decode, waveform fit or scorer follows. Future
post-DSP observation still needs an output-instance-to-source/config binding;
do not reinterpret E33's unqualified coefficients as missing singers or a gain
bug. Full original-six backing/output and native high-resolution parity remain
incomplete; unchanged app31 and private artifacts remain preserved.

**Final31UI Mini retry, separate from Stack:** the same optimized APK
SHA19658f77…fe26039 passes a clean targeted expanded → Mini → expanded flow.
PID1781stays alive; position advances12,988→31,268ms over18.281seconds with an
empty crash buffer. Actual Mini/returned-expanded screenshots are inspected.
DEFAULT access app-ops, volume5/15, baseline test-package absence and profile
hashes are preserved; the owned A55 stops12:32:14UTC. The earlier host-suspended
attempt stays recorded. This is not a fullscreen-shake repair, native tracer
qualification or actual-six backing pass. Exact receipt:
`App/output/now-playing-controls-20261114/a55-mini-retry-01/report.json`.

## E37 — resumed private journal, native qualification not reached

The owner explicitly resumed the goal14November14:35:17UTC. The new absolute
8hour cutoff is22:35:17UTC/15November06:35:17Taipei. Do not reset it on retries.
All original six-backing/output, quality, transport and rejection gates remain.

The copied private SPSC trace adds an out-of-ring producer seal, exact drain,
successful close and independent persisted ordinal/generation/digest/EOF checks.
Original11plus11new JVM tests pass. An interrupt-ignoring blocked writer remains
owner-held until a separate termination acknowledgement; timeout is not cleanup
permission. Review still requires sticky owned-file verification failure and a
deterministic initial-empty test before native adoption. Media3 output release/
recreation also needs source/output/config binding beyond the flush hook.
No native observer was built or adopted before this stage's16:00UTC stop. Accepted
bytes are not emitted PCM. Do not reopen the qualified-recorder budget.

## E38 — exact contiguous PCM windows, native parity still required

New hypothesis: remove repeated long/indirect stereo addressing from same-rate
32-tap mixing without changing filter/precision/order.900private Float-bit cases
and all9original math tests pass on host and A55. A deliberate missing last tap
fails at the intended exact-sample comparison. Mixed rates retain the old kernel.
Desktop mean time is worse, so no cross-platform performance claim is made.

Two same-process, alternating A55 kernel-only comparisons have old/new mean
618.321/479.149us and425.516/346.060us; p95 values1220.8/1063.0us and777.9/746.7us.
These are no-decoder/no-Sonic/no-AudioTrack arithmetic measurements, not the
original zero-underrun/cadence or actual-music acceptance. A55 settings/profile,
installed optimized32hash, test-package absence and volume are preserved; the
owned A55 stops17:00:59UTC. No GPU override or package installation.

1.22.33/code354 tries that exact kernel only inside the existing disabled
shared-output experiment. All original native stress/quality/function gates stay
unchanged. Optimized assembly and exact artifact/native checks remain separate.
Both prototype flags stay off by default. No matcher or production engine change,
push, merge or publication. Private stage cutoff18:00UTC; original goal cutoff
22:35:17UTC remains. Evidence: `App/output/stack-resume-20261114-2235/`.

**E38 native/final outcome:**604JVM tests pass; lint0errors/54warnings/6hints.
The unchanged9native checks have6passes/3failures: fractional cadence14underruns
with205output waits despite0.9733requested progress, fractional tempo2underruns,
and partial-block EOF1underrun. Faster kernel arithmetic alone does not fix the
real path. Stop these performance variants; both engine flags remain off.
Optimized assembly and exact-file Miku video/pause/fullscreen smoke pass, not
full Stack acceptance. The existing maintenance-signed33APK is5,595,920bytes,
SHA79cc0106…de191d3; source d70bc830, app-input ccfd3a35…58fae1d. Original-public
signing still fails. Full identities and failed native logs are linked in
[the33receipt](STACK_PCM_KERNEL_1.22.33.md); previous APKs are untouched.

Three failed cold-boot checks establish `pkg=null`with installed metadata but
missing APK code, not a proven app crash or merely slow readiness. Before the
recovery install, the retained Android Signature hash8954724ais independently
matched to the verified maintenance certificate's public DER bytes. Same-file
non-incremental/non-streaming install-r preserves app ID10216and data inode565714;
the exact79cc… APK survives a guest reboot and normal entry. No wipe/uninstall,
data migration, root, key replacement or GPU change. Prior install transport is
not logged, so incremental-install causality remains a hypothesis. Preserve the
failed evidence; record future full-file install stdout and cold-boot identity.
Preferences restore exactly, original access/volume/test-package state and profile
hashes remain. Owned A55 stops17:49:03UTC. Actual screenshots were inspected.

## E39 — joint predictor qualifies on saved shared output, absolute gain fails

E33's corrected joint-source clock was only tested against the LEGACY full-song
mix; E29's saved actual SHARED six-source capture had only the disproved single-
Miku registration. Reuse that untouched20s capture and independent6PCM references
with the recorded offsets, one common4s training interval[8,12]and disjoint
[2,6]/[14,18]held-outs. A known61.234567s origin, omissions, wrong sign,10%gain
fault and duplicate-source controls pass before actual interpretation. No new
recording, matcher, recorder/scorer change or per-voice retiming/gain rescue.

The common origin61.64325s has training NCC0.997500with competing0.176688. Held-out
whole-mix NCCs are0.997229/0.997478; all12individual source correlations are
0.980893–0.990089. This is useful evidence that the six-source common-clock path
can predict these real inputs, NOT proof that the selected offsets align backing,
meet an independently measured2ms rule, work for the whole song, or pass parity.

ALL original absolute gain checks remain failed: coefficients have nearly the
same0.023206–0.023614factor rather than expected unity. A separate READ-ONLY native
audio-policy dump shows media volume5/15and the current AOSP curve predicts
-32.525dB/amplitude0.02364558without fitting audio. All12coefficients lie within
the original5%of that independent current-policy prediction; adjacent index4/6
controls do not. This supports a missing common-volume term in the diagnostic
model, not individual muted singers. Historical capture fader/route was not
contemporaneously bound, so do NOT retroactively change its gain gates or claim
historical physical-gain acceptance. The failed scorer, capture and thresholds
are unchanged. A future prospective output test must bind route/system fader
before acquisition and retain original gain/omission controls. No recording
qualification budget is reopened. Evidence: `shared-prediction-01/report.json`
and `policy-gain-diagnostic.json` in the same private resumed-goal folder.

## E40 — licensed RoFormer comparison blocked before model execution

One different analysis-only model was researched: KimberleyJensen's explicitly
MIT-licensed Mel-Band RoFormer, in a hash-pinned 931,054,408-byte FP32 ONNX release.
The small code/license/manifest files are pinned and read. Sequential and bounded
range acquisitions time out; a binary-runtime transfer also fails. Preserve the
partial files, including the preallocated apparent-full-size file. No successful
model hash receipt, driver unit run, model session, stem or app change exists.
This is NOT a failed quality benchmark and does not justify integration.

A fresh current-source baseline of the old bounded mono regional controls shows
the raw positive confidently following 980 ms vocals instead of 700 ms backing, and
accepting shared-vocal/wrong-backing raw input. Old estimated stems reject wrong
backing but fail to admit the distributed true music. Earlier harness attempts
fail from stale host classes, then a missing StackSlot dependency. The final
private harness compiles the actual current matcher, includes only current DTO
types, retains the original gate byte-for-byte and records its genuine failed
assertion. No native/capture/matcher threshold is changed. Evidence:
`baseline40-regional-current-03/`; source/model/driver receipts and failed download
files are in the same resumed-goal folder. Stage closed; no download/model loop.

## E41 — prospective volume test blocked before capture; cold start still fails

The independently predicted common gain factor motivates one prospective check:
use 15/15 (0 dB) on the A55 and keep the ORIGINAL unity-gain/scorer checks, rather
than fit or scale saved audio. Both initial attempts stop before capture: first
the APK is unresolved, then the requested volume still reads 5/15. No new PCM or
gain/absence pass is produced. The closed recorder diagnosis budget stays closed.

A read-only cold boot plus 30 s wait confirms retained version 354/appId 10216/inode
565714 but `pkg=null`/ENOENT at its APK directory. The hardware-generated config
resolves `<temp>` to the existing userdata image, so a template setting is not
proof of disposable data. No disk corrupt/dirty flag is reported by metadata;
that is not a complete filesystem check. The last missing codePath belongs to
the final restore install, after the guest reboot tested an EARLIER codePath.
QEMU arguments use cache=unsafe; durability remains a hypothesis, not a repair.

Same-file, same-maintenance-certificate recovery preserves the app ID/data inode.
The six original MP4 hashes are verified. Preferences restore exactly, original
app-ops/test-package absence and the exact optimized33hash are restored before a
later guest reboot/control hang. Standard ADB and console stop requests time out.
Only the PID/start-time/path-verified owned QEMU process is stopped at 18:57:26 UTC;
both profile hashes remain unchanged. Desktop apps and the physical phone stay
untouched. Current cold-start/final-runtime restoration is NOT verified. Earlier
smoke receipts remain historical; do not erase them or claim a new pass.

Host checks show severe memory pressure. Resolve alone has about 10.6 GiB private
commit/2.5 GiB resident memory. No unrelated process is stopped and no new 5 GiB
waiting/question loop is started. No new app code, engine enablement, quality
reduction, push, merge, release or cleanup follows. Read the
[acceptance coverage checkpoint](STACK_ALIGNMENT_ACCEPTANCE_1.22.33.md) before
resuming. Non-unit timing-scale and production-host parity are also unfinished,
so even 9 green native tests would not establish a complete engine replacement.

## E42 — direct instrument heads find backing, but fail unchanged admission

An existing local Torch2.7.1 runtime is verified and reused READ-ONLY, avoiding
another runtime install. The official Open-Unmix HQ publisher API explicitly
licenses the weights under MIT. Four35,637,796-byte author files download in
25.25s and match published MD5 and filename SHA-256 prefixes; full SHA receipts
are retained. Source is pinned to fb672c9584997c2b05e148eeaa65b4c23ed4693b.
No model, package or environment change enters the app or another application.

This tests a distinct hypothesis: sum directly estimated drums/bass/other,
rather than subtract estimated vocals. Author defaults remain:44.1k stereo
Float32,4096FFT/1024hop, all four heads, one Wiener iteration and300-frame
filter blocks. The existing mono controls are duplicated into two channels;
this is analysis only, not replacement playback or a stereo/mobile quality test.

The initial strict load catches three legacy preprocessing entries. Their
scalar44,100 and exact4096-point Hann windows are verified, then only those
duplicate metadata entries are excluded; every learned weight still loads
strictly. No arbitrary key suppression, model/filter change or unsafe pickle
loading. The unused torchaudio import alone is omitted by the private adapter.
Three exact-length transform round trips have max error1.49e-7 or less.

The SHA-bound Gospel controls, original2ms tolerance,40–180Hz filter,NCC boundary
0.9801886008056108 and retention floor0.20 remain unchanged. Both tested positive
regions correctly find700ms backing, not980ms vocals, with NCC0.999559/0.999084.
All four tested wrong-music/voice-only negatives are rejected. However, the second
positive's retention is0.1997119974, below0.20, so that REQUIRED case FAILS.
The run stops after6of18 checks in9.125s. Do not round this to a pass or lower
the floor. Later regions, the production regional gate and six original takes
are deliberately NOT run after that stop. This is promising limited timing
evidence, not a qualified separator or completed backing alignment.

Evidence:`App/output/stack-resume-20261114-2235/E42-PROTOCOL.md`,
`unmix42-model-01/`, failed`unmix42-worker.log`, corrected
`unmix42-controls-02/report.json` and`unmix42-worker-02-receipt.json`.
All30 raw controls and the frozen scorer remain byte-identical. No app source,
matcher, threshold, quality, recorder, engine flag, APK, push or merge changes.
Stage closed: no cutoff, precision, head, band or model tuning after failure.

## E43 — exact APK survives two cold starts; use the actual launcher

The existing A55 is booted at temporary3072MiB with unchanged GPU/profile. The
previously restored optimized33APK is already present with its exact79cc… hash,
appId10216 and data inode565714. No recovery install, wipe or key change is needed.
The first private harness mistakenly targets non-exported MainActivity. Keep the
failed attempt: ordinary external entry must use the resolved MAIN/LAUNCHER
component, LauncherActivity, not bypass that existing security boundary.

With only that harness correction, two cold boots both resolve and launch the
exported component, reach Library and retain exact APK/data identity. Screenshots
are inspected: the first shows Library; the second is still dimmed during entry,
so no broad appearance/animation acceptance is claimed. Android sync and guest
power shutdown finish on both runs with launcher exit0, without forced stopping.
This is persistence/normal-entry evidence, not proof of the earlier disk cause.

The aggregate harness report remains FALSE: an overbroad final process query sees
the emulator's automatic `-kill <oldPid> -sleep20` shutdown watchdog beyond a5s
poll. Preserve that report. Independent later process inspection and E44's
preflight confirm no emulator remains and both stored profile hashes are
unchanged. No desktop app is stopped. Future cleanup checks must distinguish
that owned shutdown watchdog from a running AVD and allow its documented wait.
Evidence:`a55-guest-shutdown43-01/` and`a55-guest-shutdown43-02/` under the resumed
goal folder. No app, matcher, permissions, output route or scorer changes.

## E44 — volume wait hypothesis disproved before any capture

The same optimized33file/data identity again survives cold start. A prospective
unity-volume observation retains the actual legacy volume command's stdout and
stderr: exit0 says it will set15, but nine reads over5s all remain5/15. This is
not just an immediate asynchronous read. Stop BEFORE installing diagnostics or
recording audio. No new PCM, original-six trace or output-gate pass is produced.

The requested5/15 restoration is observed; exact APK/data, app-ops and original
test-package absence are checked. Android sync/shutdown completes, profile
hashes remain and the shutdown watchdog finishes within the longer final wait.
No owned emulator remains at20:00:25UTC. The failed requested15is not treated as
applied and no saved audio is rescaled. Evidence:`actual-six33-unity-volume44-01/`.
Before another command attempt, test the caller/package or fixed-volume-policy
assumption from native service evidence. Do not repeat an unobserved set request.

## E45 — caller hypothesis remains unproved; preserve the failed wrapper

The legacy shell package/UID explanation is a hypothesis from the inspected
Android16 source, not an observed cause. The E45 native-log precondition does
not identify that cause, so the planned alternative public audio command is
NEVER tried. No diagnostic install, setting change or capture follows. A private
restoration wrapper also asserts the wrong expected15 when restoring5; retain
that failure. Actual reads remain5 throughout. E46's subsequent complete
restoration evidence is independent, not a rewrite of this failed report.
Evidence:`actual-six33-unity-volume45-01/` and`E45-PROTOCOL.md`.

## E46 — unchanged manual/review/transport checks pass on the A55

The exact source-bound diagnostic33/test pair runs the existing manual dialog,
alignment review and three non-recording transport clock tests. All11 pass,
0skips, in31.63s. These are callback/fixture checks, not the complete real-six
normal-UI journey or emitted-audio verification. Preferences restore byte-for-
byte, access app-ops, original volume5, test-package absence and exact optimized
APK/appId/data inode restore. Guest shutdown completes and no emulator remains
20:14:06UTC. Evidence:`alignment-controls46-01/`, unchanged test source hashes
and`E46-PROTOCOL.md`. No app, matcher, scorer or release change.

## E47 — retained-model evidence confirms actual backing loss

No new inference or cutoff search. In the SAME frozen synthetic controls,
raw primary minus its separately retained exact voice contribution establishes
the known music, with only the original Float representation error. Its second
positive backing/input RMS is.233756, above the unchanged.20 floor, whereas the
rejected model estimate/input is.199712. Model/truth RMS.854361, unshifted truth
NCC.897136 and direct error/truth RMS.443821 expose real evidence loss. The first
region has model/truth.955113 and truth NCC.965686. No gain fit, lag rescue,
rescaling or gate change follows. E42 remains failed, not a rounding casualty.
Evidence:`retention47-diagnosis.json`, `Diagnose-Retention47.py` and its protocol.

## E48 — actual optimized manual/save/primary flow passes, with a counterexample

Normal exported LauncherActivity and accessibility-resolved taps on the EXACT
optimized33APK, without session injection or instrumentation. Verify all six
original MP4 SHA-256s; choose them in the real picker. Miku starts primary.
Apply Riona+17.375ms, edit999thenCancel, reopen and confirm17.375. Save, force-stop,
normal relaunch and reload: six files and the fractional map persist. Play,
pause/resume, choose Riona primary: Miku rebases to−17.375ms. A second save and
process-restart reload preserves that map. The207.656s function flow passes.

Visually inspect all five actual screenshots. The playing screenshot shows3/6
after the prior XML6/6check. That is a counterexample to treating a one-point
label as continuous six-source acceptance; keep it. Do not call this acoustic,
backing or complete-song acceptance. Exact preferences/settings/APK/data restore,
guest shutdown completes and no emulator remains20:24:26UTC. Evidence:
`stack-normal-ui48-01/normal-ui-report.json`, XML/screenshots and`E48-PROTOCOL.md`.

## E50 — stronger quiet observation narrows the transient, not acoustic timing

Repeat the same exact optimized real-six function flow. After the first6/6,
perform NO UIAutomator polling for15s; take native AudioFlinger/media-session
snapshots at2/5/10/15s. Each contains six active app44.1k stereo tracks with
0per-track underruns and advancing server frames. The next nine UI samples,
17.516–36.891s after ready, all show6/6. The rest of the manual/save/rebase flow
also passes. This does not prove why E48 showed3/6: startup timing, display delay
and an actual transient remain distinct possibilities. No speculative app race
or decoder fix is made. Track counts/positions still cannot prove mixed audio.
Preferences, settings, exact APK/data/profile restore; no emulator remains
20:32:32UTC. Evidence:`stack-sustain50-01/`, native text and`E50-PROTOCOL.md`.

## E51/E52 — complete new six-source capture; original absolute gains still fail

The normal Android Sound Media volume slider, identified by its actual label/
SeekBar ancestry and bounds, reaches15 immediately. The same UI restores5.
Native AudioService/getter agree, with no hardening, DND, sound-dose, shell
app-op or root-policy changes. Do not claim the earlier no-op command's cause.

E51 completes actual native raw recording but fails its private receipt writer:
the isolated capture context omitted `hashlib`. Preserve raw files and failed
report. E52 first challenges that old context, detects the EXACT dependency and
validates every corrected global before device work. The frozen capture-function
body is unchanged (ed42470c…bd666). This is not another qualification route or
helper matrix; the closed45-minute recorder budget is not reset.

E52 observes volume15 before AND after the original-six shared-output trace.
The original trace test passes1test/33.357s with maps[0,650,83216,0,0,0]us. Those
selected offsets are not newly qualified backing maps. The raw48k S16 stereo
recording has995,328frames. Its first960,000frames are represented losslessly as
Float20s; ALL35,328tail frames remain in the native file. No resampling, repair,
gap filling, time warp or gain normalization. Native WAV SHA-256
`a33bb127b2465be6e0aa05f5da882b2457ace9cea602355cc220e59f3fb06807`;
measurement SHA-256
`8f1b88b04e94573e9856fde904c65dc1021d1182b48b6ff52ae66c176a3e387f`.

The original joint predictor/scorers, gates and source bindings remain unchanged.
A private adapter substitutes ONLY the new capture/receipt/output paths and
this observation's start deadline; old E39reports remain immutable. Known-clock,
all omission, wrong-sign,10%-gain-fault and duplicate-column controls pass before
real interpretation. Common training origin62.640583s has NCC.996048 versus
competing.188657. Disjoint[2,6]/[14,18]mix NCCs are.995299/.996177. All12individual
source correlations pass, range.963820–.985922. ALL12absolute gain checks FAIL,
range.023145–.023555 rather than unity±5%. Positive correlations alone are not
an actual-output pass, independently measured2ms error or full-song alignment.

Before/after native media policy records speaker15 and default-device5. This
disproves the simple assumption that the visible stream getter proves all
device indices are15, but does not identify the active fader during recording.
Do not rescale PCM, alter expected gains or declare a production volume bug from
that lead. No further volume/backend/recorder variant follows this failure.

Complete acquisition and restoration pass: original364-byte preferences,
volume5, app-ops, test-package absence, exact optimized APK/appId10216/inode565714
and stored AVD profile/GPU restore. Guest shutdown leaves no emulator
20:41:19UTC. Full backing, format/function parity and public signing still fail
or remain unverified; both shared-output flags stay off. Evidence:
`actual-six33-system-volume51-01/` (FAILED),
`capture-context52-check.json`, `actual-six33-system-volume52-02/`,
`shared-prospective52-score-01/`, E51/E52protocols and adapter receipts.

## E53/E54 — cancellation precondition fails; final read-only state passes

E53 uses the same exact optimized six-file journey and inserts a real sound
analysis cancellation sequence. The first post-tap hierarchy already shows
Suggested offsets2/5and Review offsets; it does not expose running-analysis
Cancel. The required running-state observation times out, so the test FAILS.
The screenshot is inspected. This is not proof of a broken Cancel or an app
hang; do not weaken the test into a completion-only pass or claim cancellation
was exercised. The prior manual and first save/reload steps pass; later steps
are not reached. Keep the complete failed XML/screenshot/report.

Exact preferences, volume5, app-ops, absent test package, APK/appId/inode restore
before shutdown. Guest sync succeeds, but the power-shutdown command times out
and console stop also fails. Only the PID/start-time/path-bound owned emulator
and QEMU are force-stopped; no desktop apps or phone are touched. Aggregate
restoration/shutdown remains FALSE despite the earlier successful checks.

E54 performs one READ-ONLY cold boot afterward: no install, recovery, analysis,
capture or setting writes. Exact optimized79cc…APK/appId10216/inode565714,
original access/volume5 and test-package absence survive. The normal exported
launcher reaches Library; the actual screenshot is inspected. Guest sync/
shutdown and final process absence pass at21:00:25UTC; stored profile/GPU hashes
remain unchanged. This later preservation pass does not rewrite E53's failure
or establish complete function/audio acceptance. Evidence:`stack-cancel53-01/`,
`a55-final-readonly54-01/` and E53/E54protocols.

## E55 — offline device-volume counterexample, never a gain rescue

No new recording or device run. Both E52policy dumps show speaker15 and default
device5on the media group. Reuse the independently pinned E39 AOSP formula,
without fitting any audio. The index5prediction is−32.525dB/.0236455815655linear;
all12NEW measured coefficients differ by at most2.1161%. Independent4/6/15
predictions all fail the original5%comparison. Inputs/scorer/captured PCM remain
byte-identical. All original unity-gain checks stay failed; fullGoalPass is false.

This falsifies treating the stream getter15as proof that all device indices
are15. It supports a common-policy-term explanation, not an individual muted
singer or proven production gain bug. Policy was recorded around, not during,
the active route: causal attribution remains unverified. No route/volume/model/
threshold follow-up or retrospective acceptance follows. Evidence:
`policy55-counterexample.json`, unchanged-formula binding and`E55-PROTOCOL.md`.

## E57/E58 — automatic Apply observed in part; keep the full check failed

This is a DIFFERENT check from E53cancellation. The exact optimized real-six
Sound Review shows Riona current17.375→proposed0.65ms, unc0→83.216ms, with
Forte/Yoshino/Morisray kept0. Actual screenshots are inspected. E57's private
reader expects semantic parent containers, but Compose flattens the review text
into siblings. It returns no rows and stops BEFORE Apply. No app failure is
inferred. Preserve that failed program/report and its successful restoration.

E58 makes one private reader repair, first replaying every retained E57XML and
requiring all SAME five rows/exact values. No app, matcher, test equality or
acceptance threshold changes. The actual Review/Apply retry reads those five
rows and taps Apply timing(2). All six resume. Opening normal manual dialogs
confirms Riona0.65ms, unc83.216ms and rejected Forte0. The next step encounters
multiple exposed scroll areas; the guard stops rather than guessing. Aggregate
test FAILS, Yoshino/Morisray applied values and new automatic-map save/reload
are NOT verified, and later primary steps are not reached. Do not convert the
three correct displayed values into a five-track/function/backing pass.

The screenshot also records a non-unit Riona speed fit. A future full sequence
must restore the earlier rate as well as offset before reusing old primary-
rebase assertions; editing the offset alone intentionally preserves the rate.
Do not misdiagnose a mismatched test setup as a primary-rebasing defect.

No more private parser/geometry retries in this bounded experiment. Both runs
restore exact preferences/APK/appId/inode, original app-ops, volume5 and test
absence. E58sync/guest shutdown and profile checks pass, with no emulator
21:18:23UTC. This later restoration pass does not turn the function check green.
Evidence:`stack-sound-apply57-01/`, `apply58-reader-replay.json`,
`stack-sound-apply58-01/` and E57/E58protocols/unchanged-source adapter bindings.

## Gain-contract clarification — source review only, not another recorder run

The frozen `Test-A55GainQualification.py::frozen_gain_assertions` compares
off/solo and combined/solo ratios at one fader, including the.001absence and5%
combined-gain limits. Its useful-output minimum is.0001. It does NOT assert that
the system fader itself equals unity. The frozen six-original scorer instead
checks each recovered source coefficient against fixedGAIN1/6with±5%absolute
tolerance. Both implementations are read directly, not changed or rerun here.

A common nonzero system attenuation cancels in the former ratios but not in the
latter coefficient. Therefore E21's relative-gain qualification and E52's failed
absolute unity gains are not contradictory. This does not prove which live
route supplied E52's fader, allow changing either gate, justify boosting the
production mixer, or fix backing detection. Keep recorder qualification, actual
output, native parity and music-identity evidence separate. No new capture,
PCM manipulation, qualification budget or app change follows this review.

## E60 — optional free-model consultation unavailable; no advice adopted

One bounded consultation is prepared with sanitized synthetic facts only, no
media, app code, song names, private paths or chat archive. The shared skill's
offline selftest passes. The live official catalog confirms three allowed
zero-price model IDs; requests would also forbid paid fallback. The existing
consultation key is unavailable from the single known local source, so the
precondition stops BEFORE any completion request:0chat calls,0answers. No
credential search, global configuration change, paid fallback or retry loop.
No external advice, new backing approach or app change is claimed. This optional
failure is not the cause of the already failed backing/gain/parity gates.
Private evidence:`free-consult60-01/` and`E60-PROTOCOL.md` in the resumed folder.

## E62 — stereo information exists, but it is not a backing label

Directly inspect the SAME six SHA-bound 44.1 kHz stereo analysis PCMs across the
six fixed 6 s regions. The mid/side energy identity passes; all six files retain
side information. Side-energy ranges are Miku 2.789–10.982%, Riona 3.205–12.765%,
unc 2.304–13.593%, Forte 10.721–38.100%, Yoshino 3.986–15.251%, Morisray 1.972–10.799%.
Thus mono averaging does discard a nonzero component, but these numbers do NOT
identify it as music or establish successful center-voice removal. Stereo
subtraction also removes centered instruments; no stereo-only fallback/adoption.
The original mono positives, false-match gates, player and media remain unchanged.

The first synthetic-only precheck incorrectly requires a Float64 fraction of
exactly 1 and gets 1.0000000000000007. Its failed program is retained. Applying
the already declared 1e-12 algebra tolerance fixes only that private precheck
before media use. The corrected measurement takes 1.25 s.
Evidence: `stereo-information62-01/` (failure), `stereo-information62-02/`,
fixed sources and `E62-PROTOCOL.md`.

## E64/E65 — original current-source A55 picture regressions pass

E64 stops BEFORE tests because private shell run-as cannot read the app external
fixture path. Keep that access-context failure; it is not a proven app access or
picture-matcher defect. One private correction reads the SAME files with normal
ADB shell, without root/chmod/provisioning/copies or altered permissions. All six
hashes match. The unchanged tests themselves check app-UID File/decoder access.

On the exact 1.22.33 diagnostic/test pair, Quick-first and Wider each pass one
test with zero skips. Native Quick: 40327 ms, offsetsUs [null,0,0,12500,0];
native Wide: 268794 ms, offsetsUs [null,0,0,20500,0]. The original 45 s Quick
limit, Riona rejection, unc/Forte/Morisray ±2 ms and Yoshino +12..+28 ms
assertions remain. Host instrumentation wall times 45.641 s / 270.953 s include
test overhead. This is current native picture
regression, not optimized normal-button acceptance or sound accuracy. Riona's
defined matching check rejects; do not infer all scenes differ from this alone.

Original preferences/volume 5/app-ops/test absence, exact optimized 1.22.33 APK,
appId/inode and profile/GPU are restored. Guest shutdown completes with no
emulator at 21:52:08 UTC. Evidence: `picture64-current33-01/` (preflight failure),
`picture65-current33-01/`, native logs and E64/E65 protocols. No app/scorer changes.

## E66/E67 — reference-transfer numeric controls pass; not independent acceptance

Test a different analysis mechanism: a short 32-tap linear path from an independent
instrumental, rather than a learned vocal separator. This is analogous to the
known-reference path in [echo cancellation](https://speex.org/docs/manual/speex-manual/node7.html),
whose linear-path assumption is a limitation, not a guarantee on covers.
Fit alternating 250 ms blocks and search a delay with training-masked correlation;
fixed rcond 1e-6, other blocks used for prediction checks. No new package/model,
band/tap/threshold search or original audio/gate change.

The first receipt fails on undefined 0/0 pair NCC for explicitly rejected zero
stems. Preserve the failed program/stems/partial JSON. E67 evaluates the SAME
retention AND condition first: below 0.20 means explicit abstention/null score,
not acceptance through NaN. Above the floor the unchanged scorer must be finite.
An adapter selector also fails before execution on Python's separate tuple
assignment nodes; its source is retained and the typed assignment selector is
corrected. These are private harness defects, not an estimator parameter change.

E67 then completes all 18 known constructed checks in 10.703 s. Six music
positives find 699.977–700.091 ms rather than 980 ms vocals, minimum pair NCC
0.9999706. All 12 wrong-music/shared-voice/voice-only negatives abstain. Original
NCC 0.9801886008056108, retention >0.20 and 2 ms remain. The controls are
selection-informed, not a fresh corpus. E69 below reveals that the claimed
within-clip independence is too strong. Do not advertise these 18 results as a
qualified separator or music-identity proof. Evidence: `reference-transfer66-01/`
(failed receipt), `reference-transfer67-01/`, unchanged core and E66/E67 protocols.

## E68 — all six original observations still fail the full target

Use the SAME estimator in a broad ±15 s search, retaining its competing-offset/
raw-prediction decision. A local ≤8 s scene uses the original 6/8 s energy scope;
it cannot rescue a rejected broad match. All 36 fixed observations finish in
24.375 s. Evidence support: Miku 3/6, Riona 4/6, unc 5/6, Forte 0/6, Yoshino 2/6,
Morisray 5/6. Only unc/Morisray form limited reference-relative fits,
152.967929 ms / 99.245147 ms, maximum fit residuals 0.000278 ms / 0.001328 ms.
Those residuals are NOT timing truth.

Miku remains unqualified, so NO primary subtraction or applied companion map.
Riona's admitted candidates vary between about 73.4 and 83.3 ms; a single confident
map is not established. Key-shift/late-section problems remain; no per-take
pitch/key or confidence rescue. These are host observations, not Android cost or
new actual-mix evidence. All six voices/source playback and old timing stay
untouched. Evidence: `original-reference-transfer68-01/` and `E68-PROTOCOL.md`.

## E69 — stronger independence audit rejects premature confidence

An index counterexample disproves strict within-clip independence: ALL samples
called held out at a 700 ms selected lag appear in the training mask at the 950 ms
alternative. Fitting at the chosen lag excludes those samples, but selecting
that lag has already consulted them under another hypothesis. Correct the
E66/E67 claim: their block prediction is selection-conditional, not untouched
validation. Do not silently redefine those 18 numeric passes as independent proof.

Fit ONLY region 0, observe/freeze its two filters/delays with a return trace, then
apply them to separate 36 s-spaced regions WITHOUT re-fitting or lag searching.
The first two held-out positive regions pass. The third true-positive primary
has explained fraction −0.0174894 (worse than zero predicted music), so that REQUIRED
region FAILS and the test stops, retaining its negatives too. All six tested changed-
backing/removed-backing transitions reject. Without raw validation, the replayed
reference would falsely pass their original NCC/retention checks, with pair NCC
about 0.999995. The raw-evidence guard catches that deliberate unsafe replay.

No parameter, window, threshold or reference-loopback rescue follows. This
candidate is not ready for production. Keep all known numeric passes, genuine
cross-region failure and actual-six limits distinct. Original solver/scorers,
source quality, offsets, APKs and default-off engine flags remain unchanged.
Evidence: `reference-independence69-01/`, source/index counterexample and
`E69-PROTOCOL.md`. The next architecture needs genuinely independent backing
evidence plus all six originals/key/tempo and output gates, not another tighter
drift loop or self-generated-reference correlation.

## E70 — Miku/Riona: stereo events agree locally, not yet a backing map (26 November)

At local mobile revision `3b71a2a`, a new direct, short-transient matcher compared the two SHA-bound stereo analysis copies. It did not load the instrumental until its candidate (including abstention) was written. Two fitting regions and the full ±15 s search on both sides were separated from three prospective evaluation regions. These are held out from this fit, **not** a new corpus: E68's searches left no untouched multi-second region across all six originals. The private protocol, code and three receipts are in `App/output/stack-backing-events-20261126/`.

- **Predeclared rule:** six patches per band/channel view; positive NCC ≥0.45, unique margin ≥0.02 outside 2 ms, ≥5/6 agreeing within 2 ms; both mid and side support required in each training region. Reference evaluation uses real raw signals, not a reconstruction. No changes to original acceptance tests.
- **Real pair:** the high-frequency stereo difference returned +0.998 ms in both regions (12/12 eligible events), but no mid-channel band qualified in the first. Frozen result: **abstain**. The independent instrumental referee had no qualifying five-event pair in any of the three reserved sections. Some individual events agreed near +1 ms; that is not independent full-song timing or an applied offset.
- **Controls:** 12/18 retained cases correct: all 12 negatives rejected, all six true mono backing cases missed. Fresh deterministic stereo controls rejected all three negatives, including duplicated chorus and panned voice-only, but missed both true positives. Do not mistake rejecting everything for reliability.
- **Cost/decision:** 5.27 s on host, Python worker peak 228.90 MiB (not FFmpeg children or Android cost). Reject the detector as a production solution. Next test should distinguish independently ambiguous short events from an ambiguous *sequence*, rather than relaxing the score. The owned A55 was offline with 1,589 MiB host RAM available; no recording, device change, APK change or playback timing adjustment.

## E71 — consensus of instrumental events, still no admitted Miku/Riona map (26 November)

Same source and private evidence directory as E70. New test: let the independent instrumental cast a vote for the *same absolute delay* across six separated patches before choosing a winner. Five same-band patches must agree, with ≥0.45 score and ≥0.02 gap beyond 2 ms. This referee measures raw takes; it never mixes the reference into playback. Source concepts considered: [time-consistent spectral landmarks](https://www.ee.columbia.edu/~dpwe/papers/Wang03-shazam.pdf), [audfprint](https://github.com/dpwe/audfprint) and [Panako](https://github.com/JorenSix/Panako). No third-party code, model or dependency adopted. Unlike a database fingerprint lookup, the probe tests timing precision and competing sequences; fingerprints alone cannot label a vocal as backing.

- Fitted on the single 54–58 s reference region: Miku +69.751 ms against the instrumental passed locally (0.462); Riona's strongest peak was +70.658 ms (0.382), below the frozen floor. **No pair was frozen.** The 171 s validation section independently admitted both with a difference of +0.998 ms; sections at 5 s and 91 s did not. This is one instrumental observation near the end, not a whole-song setting. Worst verified full-song error: unknown.
- All six retained positive controls and both fresh positive controls failed. All 12 retained negative pair decisions were rejections, but even the positive primary was rejected in each region; do not count those as proof of discrimination. Four fresh negatives rejected, including a repeated sequence with zero uniqueness margin. Host: 5.74 s, measured Python worker peak 196.21 MiB. A55, actual mix and mobile cost not measured.
- Independent review confirmed the sign (companion minus primary), disjoint input windows for the new fit, and a limitation: ±15 s was the padding of the read window, not a hard bound on each patch's possible lag. It does not convert any rejection to acceptance. These originals had been seen in other experiments. Keep the original controls and abstentions. E70 and E71 both assume sufficiently faithful short full-mix waveform patches; challenge that common assumption with a known backing-only / same-backing-plus-vocal counterfactual before another matcher variant.

## E72 — removing the known synthetic singer restores the planted backing lag

At `3b71a2a`, the hash-bound E71 referee and published thresholds were unchanged. In six 44.1 kHz mono fixture regions, subtract only the separately retained synthetic singer at the generator's actual gain and delay, verify the recovered backing samples agree to relative RMS <1e-5, then run the same referee. This tests the shared assumption behind E70/E71; it is not an algorithm available to the phone. See `App/output/stack-backing-events-20261126/E72-PROTOCOL.md` and `E72-oracle-ablation.json`.

The unchanged mixtures admitted **0/6** pairs. All **6/6** backing-only pairs recovered 700 ms (699.955–700.045 ms); wrong backing and silence each rejected in **6/6**. Runtime 3.22 s and Python worker peak 131.96 MiB on the host. Keep as a positive control: the interfering component explains this specific fixture failure. It does not identify the backing in arbitrary covers, qualify a real offset, establish Android cost or verify a mix. Do not rerun the oracle as a deployable separator.

## E73 — estimated backing vs the raw mixtures under the same independent referee

Same revision and private evidence directory. The predeclared `E73-PROTOCOL.md` compares *already inferred* instrumental estimates against E72's SHA-bound raw fixtures. The separators received no isolated singer or clean backing input. The unchanged E71 event referee then measured each output against the external instrumental. This is not the normal two-take app path: the reference tells the referee which component is music.

Raw mixes admitted 0/6 positives. The KUIELab vocal-complement estimates admitted 6/6 within 0.046 ms of 700 ms; all 18 individual wrong-backing/voice-only estimates rejected. Open-Unmix HQ direct estimates admitted 2/2 within 0.046 ms and rejected all six negative estimates; no output existed for the other four regions. Historical original NCC/retention gates remain unchanged and are not superseded. Host scoring used 4.91 s, peak worker 110.25 MiB, excluding earlier model inference and FFmpeg children. Evidence: `E73-estimated-backing.json`. Next remove the clean reference from the actual matcher and challenge shared-vocal negatives. No A55 measurement or applied offset.

## E74 — direct take matching does not inherit the instrumental referee's reliability

Same source. `E74-PROTOCOL.md` freezes a reference-free test of raw vs KUIELab estimates using the E71 scorer, vetoing placements without full query overlap. On the existing 69.823 s real excerpt, Miku→Riona did not qualify in either mode. With estimated backing, Miku→unc (+82.268 ms) and Riona→unc (+82.177 ms) did qualify, giving an indirect +0.091 ms. The direct edge was ineligible; do not apply that indirect result. A consistent path alone would not identify the instrumental. See [Bryan et al. on multi-recording consistency](https://paris.cs.illinois.edu/pubs/bryan-icassp2012.pdf); their same-event recordings are not different singers.

The reference-free raw matcher missed all six positive controls and accepted all six shared-voice/wrong-backing and all six voice-only pairs. With estimated backing it matched only 2/6 positives and falsely accepted 3/6 wrong-backing and 5/6 voice-only. Both correctly rejected all six duplicated targets. Cost 4.94 s host scoring, worker peak 141.42 MiB. Real predictions were saved before control scoring: `E74-real-frozen.json`, `E74-controls.json`. Rejected for production; no settings, files, engine or device playback changed.

## E75 — a common third query can still be a vocal witness

Same source/evidence directory. Instead of E74's two independent event lists, the same four-second query from a third take nominated the events in both targets. On the frozen real excerpt, unc's estimate qualified against Riona but not Miku. No offset. Two independently mixed fixture families (Gospel and Lushlife vocals over the same music) then exchanged witness roles. With raw or estimated backing, 0/12 true offsets qualified. All 12 wrong-music, 12 voice-only and 12 repeated-target controls per variant rejected when the witness carried the other singer. But when the witness carried the same voice over *different* music, it falsely admitted **12/12** voice-only pairs per variant. Consistency across three recordings does not establish that the common sound is instrumental. Keep this counterexample and reject a positive rescue via third-take agreement. `E75-PROTOCOL.md`, `E75-real-frozen.json`, `E75-controls.json`; host 12.70 s / 149.25 MiB peak worker; no A55 or playback change.

## E76 — real A55 UI attempt on the installed optimized 1.22.50 baseline

No Android binary was changed. The owned API 36 emulator cold-booted in 34.44 s at temporary 3 GiB RAM, read-only guest disk and original GPU. In that session, the installed code-371 APK matched the retained optimized 1.22.50 (SHA-256 `6d35cc4e824574eeb8fc7f9537e808971d6670637d09ac57a19535bb1363c073`); all six original media hashes matched. The normal Library → Stack picker added Miku and Riona; two slots were visible. The first test harness expected Align before Play together; current Stack only shows it for an active session. When retried with Play together, the accessibility dump temporarily had no XML. The harness stopped rather than inferring timing from the two selected rows. Neither review completed; no six-take UI, cold scan time, app peak RAM or actual mix was measured. Emulator shutdown was requested and its emulator/QEMU processes exited. No recording, permissions, host GPU, saved AVD profile or phone change was requested. Receipts: `E76-run.json`, `E76-active-pair.json`, boot logs and `a55_baseline.py` in same private directory. Use a bounded tree read that tolerates a transient non-XML response and retain its actual diagnostic on retry.

Independent receipt crosscheck: on the identical separated inputs, the **original** 40–180 Hz NCC >0.9801886008056108 AND retention >0.20 rejected every one of the eight E74 separated false accepts and admitted all six synthetic positives. That gate does not qualify the real Miku–Riona excerpt: retention 0.773/0.766 but NCC only 0.699; the +6.009 ms peak is not accepted. Do not characterize the E74 diagnostic errors as observed defects in the shipped acceptance gate. E52's device-output recording is not UID-only; the older UID-only path failed muted-tone controls. Neither qualifies the requested actual mix.

## E77 — new middle-section backing evidence supports the existing Miku–Riona proposal

Same mobile source revision and private evidence directory as E76; no binary change. `E77-PROTOCOL.md` froze the historical host estimate (+650.805 µs and 1.0000030099115358×), 4-second samples at 10/101/173 s, original E71 event thresholds, full-overlap veto and a 2 ms residual limit **before** scoring. This tested an existing prediction, not an estimated new offset. A clean backing audition was available only to the independent evaluator; the KUIELab CPU model received only each individual singer's original mix. File, model, evaluator and prediction-log hashes are in `E77-whole-song.json`.

Measured Riona-minus-Miku backing timing: at 10 s neither raw nor estimated pair qualified (estimated Miku score 0.391, below 0.45); at 101 s only the separated pair qualified, **+0.907 ms** measured, −0.054 ms from the historical prediction; at 173 s both qualified, **+0.998 ms**, −0.180 ms from prediction. The end section is near E71's earlier 171 s observation, not a new independent region relative to E71. New middle evidence helps locate the failure, but 2/3 windows is not whole-song proof; zero and about 1 ms are within this evaluation's 2 ms tolerance. Do not correct the first section by guessing, treat the audition as an app dependency, or infer that Android applied these offsets. No repeated-chorus, other-take or mixed-output verdict from this experiment. Host 94.36 s / 1,114.23 MiB peak worker, child processes excluded. Keep as diagnostic only.

## E78 — Android test stopped at the input check, before any UI action

Same revision/artifact. Compiled a private read-only foreground-app accessibility reader which does not need the idle condition that stopped E76. The original E78 protocol requires the exact APK and six fixture hashes before testing the new reader. New read-only A55 boot: 45.27 s, exact installed APK matched; the Miku fixture did not exist at its expected emulated-storage path at the first check. Exited normally without changing the app. No reader/UI, scan, app RAM, playback or mixed-output result. 57.73 s total; host peak not measured. `E78-a55.json`, `E78-PROTOCOL.md`, `E78-boot.log`. A disposable guest does not promise the previous run's fixtures; check CE/storage readiness and stage only absent, hash-bound copies in the task-owned test directory on retry.

E78b corrected the startup assumption: after waiting for credential-encrypted storage and the emulated volume to mount, **all six files were already present and hash-matched**. Nothing was copied. This is evidence for a readiness race, not for data loss. The APK also matched. The direct observer then returned no recognized XML before the first Stack action; the parser lost its diagnostic. Do not infer an app failure. Same read-only A55, 39.88 s boot, 83.14 s total, guest exited; app and host peaks not measured. `E78b-a55.json` and boot log. On follow-up, distinguish observer/service errors, wrong foreground and actual UI-idle failures by preserving shell status and using the stock reader only when the app is foreground.

## E79 — freeze repeated-passage candidates without seeing a cover

Same source and evidence directory. `E79-PROTOCOL.md` froze a reference-only pitch-class and onset descriptor, silence/overlap exclusions and at least 40 s separation. The test selected **116 and 157 seconds** (8 s windows; 4 s central queries at **118 and 159 s**) from 2,254 eligible pairs, cosine 0.96337. This selects similar passages for a future ambiguity challenge; it is **not** a verified chorus label, timing estimate or match. No singer data was loaded. `E79-reference-only.json` binds the reference and selector. Host selection 0.296 s / 112.70 MiB peak worker excluding FFmpeg. Test each true occurrence against the other before using either as independent timing evidence.

E78c (A55 UI, separate from E79): after 47.64 s boot, all hashes matched without copying anything. Android killed the private direct reader; stock accessibility fallback produced 15 usable trees and also reported a transient null root. Miku and Riona were staged and Play together worked: **2/2 tracks playing**, **Suggested offsets: 1/1**, Review became observable after 8.109 s (existing cache state, not cold). The actual review said **Reference track: 孤独毒毒-Riona.mp4**. The test reader required Riona as a companion, so no row could pass. This was not a missing proposal or a measured musician timing error. Apply was not pressed. 174.81 s total, guest exited, RAM not measured. `E78c-a55.json`. Check the live primary row and the exact reference printed in Review before binding a signed offset or a scale to Miku→Riona. Do not infer how the primary was selected from the order recorded by a test harness.

## E80 — a repeated passage can produce a confident, wrong event placement after separation

Same host inputs, mobile source unchanged. In `E80-PROTOCOL.md`, each frozen E79 central query competes against its distant similar occurrence and all local rivals in *each* take. No choosing alternate windows, no thresholds changed. At 118 s both raw and estimated pairs qualified at +0.907 ms (−0.105 ms from the earlier native map). At 159 s the raw Riona hit was ambiguous and correctly yielded no pair. After separation, the two local winners each beat their rivals but implied **−12,386.122 ms**, off the frozen proposal by **12,387.295 ms**: Miku's independent location jumped to +12,456.87 ms whereas Riona stayed at +70.75 ms. Beating the nominated 41-second-distant rival does not disambiguate *another* similar event inside the local search. This contradicts the candidate acceptance condition; it does **not** establish a 12-second physical offset between these videos or a defect in the production matcher. Do not Apply or permit the clean-reference event scorer to override a rejected native match. Keep this real counterexample alongside the synthetic wrong-chorus controls. `E80-rivals.json`, host 93.70 s / 1,173.39 MiB peak worker; no recording.

Recorder evidence correction (read-only, not a new recording): the historical UID-only **native streaming** trial also exists, in `stack-alignment-audit-20261111/native-rate-hold/stream-volume-analysis-01.log`. Both tones stayed at approximately 0.15 amplitude in every commanded gain phase, including both muted; WAV SHA-256 `1c60f2e2f721334aa116b9e8215b843353e245dc4d7c07e30401b742061dc60c`. Switching static to streaming is not a new remedy. Native tracks were still constructed separately from Media3 and kept writing through mute; there was no physically absent source on that route. Separately `native-rate-hold/trace-summary-20.log` contains 659 observations of the earlier diagnostic Android map (+650.084996 µs, 1.0000031311324713×). That is neither a speaker measurement nor the exact applied scale of 1.22.50; do not silently equate it with the host E77 hypothesis.

## E78d — normal A55 Align by sound → Review → Apply with the correct primary, pair then six

E78's device protocol plus one explicit identity guard from E78c: before reading a companion, require the review sheet to name Miku as the reference. Used the normal active row's primary selector where needed, not a test-only setter. On the same SHA-bound installed 1.22.50 and original six videos, the pair screen showed 2/2 playing, Riona +0 → **+0.65 ms**, and after pressing Apply, **Timing applied: 1/1**. After adding the four remaining originals, the screen showed 6/6 playing and still named Miku. Riona **+0.65 → +0.65 ms** (the pair value survived adding tracks); unc **+0 → +83.216 ms**; Forte, Yoshino and Morisray remained at **+0 ms**, each explicitly rejected because one consistent sound offset could not be established. The ordinary Apply button then produced **Timing applied: 2/5**. Miku was the reference, not a sixth proposal.

First observed review availability 5.578 s (pair) / 4.000 s (six), after tap completion, with existing caches. Not cold scan performance. Whole trial 232.735 s including 36.875 s boot; no peak app RAM, exact applied rate, manual/seek/loop/save-reload or acoustic measurements in this run. The optimized source APK and fixture hashes matched, no media needed copying, no permission was changed, and the owned read-only guest exited. Direct observer was killed; stock foreground-tree fallback worked. Keep `E78d-a55.json` and `E78d-boot.log`. **Actual mixed output not verified.** Do not substitute the UI confirmation for audible contributions or for source timing of the three rejected companions. Next source test: check whether a timing prediction from neighboring disjoint instrumental sections rejects the 12.39 s repeated-event error on a blind control, without admitting shared-vocal or different-arrangement counterexamples.

## E81 — neighboring backing cues alone conceal a genuine insert

Same mobile revision and private evidence directory. The five shuffled cases in `E81-PROTOCOL.md` reuse six hash-bound KUIELab analysis-only estimates, not true vocals or a clean instrumental in the matcher. The target's backing is delayed 700 ms; the shared singer is delayed 980 ms. The edited twin inserts 12 s, removes a different 12 s, and preserves both ends. The estimator searched unseeded, full-overlap 4 s queries within ±15 s. Original NCC and retention thresholds were kept; retention here is local to each matched 4 s rather than an entire fixture. Blind placements were written before joining to labels.

Both flanks returned +700 ms on **all three** of the intact, edited and repeated cases. Checking all six regions identified +12,700 ms on both displaced blocks and rejected both deleted ones; ambiguous repeats, wrong backing and voice-only cases were rejected. But the intact case also abstained: all six local peaks were at the true +700 ms, one with retained RMS ~0.18 below the fixed 0.20 floor. Result **4/5 case gates**; this detects a harmful bridge but is not a complete matcher. Do not vote away a missing region or lower the retention floor. Host 4.98 s / 281.69 MiB peak worker; no A55 or audio capture. `E81-blind-predictions.json`, `E81-controls.json`. [Partial music synchronization](https://www.audiolabs-erlangen.de/content/05_fau/professor/00_mueller/03_publications/2008_MuellerAppelt_PathConstraintPartialSync_ICASSP.pdf) motivates checking interior structure; that paper does not verify this app.

## E82 — the true backing itself falls below the local energy floor

Host only, revision `3b71a2a539639c6791eed6b3bc93880ec6a79f4f`; no change to the Android matcher. Before scoring, froze the rule in `output/stack-backing-events-20261126/E82-PROTOCOL.md`: re-create the known backing separately from each synthetic mixture, using the fixture's true vocal only in the evaluator. Check each of E81's six exact intact windows, not a favorable replacement. Reproduce the recorded stem/raw ratios; require the two clean reconstructions to agree to relative RMS <1e-5 and deliberately subtracting a wrongly positioned voice to fail that test.

All six reproductions and negative controls passed. In the rejected window (19 s in the stitched fixture, source region 5), the reference and target true RMS ratios were **0.175357 / 0.175888**; the model estimates were **0.181229 / 0.184371**. Both true values are below the local >0.20 floor. The other five true minima exceed the floor. The maximum correct reconstruction error was 4.16e-7, versus >5.6 for every wrong-position control. The genuine 700-ms match is still **not accepted**. Another perfectly faithful separator cannot clear this particular local gate. Do not amplify the estimate, discard the window, lower the gate, claim the historical whole-excerpt gate failed, or infer anything about a singer's actual volume from this fixture. No new media capture. 0.25 s / 116.01 MiB peak host worker. Receipt: `E82-local-truth.json` in the same private directory.

## E83 — actual-player UID recording, separate from source timing

Same mobile revision; no app, playback, matcher or release edits. `E83-PROTOCOL.md` freezes absent-source, five-phase gain, fixed 240000-frame and original coded-timing requirements; only a fully qualified route may verify the six singers. Built private stereo 48 kHz recorder plus a permission-free 997 Hz generator with a different UID. The latter permits playback capture; a no-capture-policy emitter would not challenge the UID filter. Signed APKs, their build/manifest checks, sources and isolated signer fingerprints are under `output/stack-backing-events-20261126/uidprobe/` and `E83-build.json`. The private keys were temporary; no Greater Art signing file used. Builds took 5.64 s and 6.81 s; peak build RAM not measured.

E83a failed **before granting permission or recording**. Owned A55 booted; installed optimized 1.22.50 SHA-256 and both isolated helper APKs matched. The runner expected a literal `granted=false` line in a package summary, but did not find one. This is not proof Android granted the permission. Both helpers were removed, the app hash remained unchanged, and the guest exited. Total 80.31 s / 92.56 MiB peak host worker (not guest or app RAM). Preserve `E83a-device.json`, boot log, and driver revision `0cef5b7dc04c9d9e12b405850557471656f35f1b5c4150e0ae5d4274477b82db`. Use Android's package-manager `dumpsys package check-permission` for actual denied/granted state; do not infer it from a missing summary line.

E83b used that permission query and confirmed the recorder permission was initially denied (-1). The exact APK and staged 441 Hz fixture matched. The driver stopped during ordinary Library playback setup, before the recorder grant or capture. Its diagnostic ADB call reported “device offline”; neither the first failed subcommand nor the cause of the disconnect was recorded. No PCM, solo/mute, gain, timing or singer verdict. Guest exit is recorded, not independent post-run verification of every helper. Host available at launch 1.183 GiB; boot 58.391 s, total 104.547 s, peak host worker 92.72 MiB. See `E83b-device.json` and `E83b-boot.log` beside E83a. Do not infer an out-of-memory crash or repeat the same recording route without new evidence. **Mixed output not verified.**

## E84 — original stereo instrumental independently tests Miku and Riona

Host evaluator at `3b71a2a`, unchanged source files/E71 scorer. Instead of matching cover to cover or decoding the audition to mono, match the known instrumental's stereo side to each original cover's raw stereo side. Five times, the E77 clock hypothesis, E79 competing occurrences and original eligibility limits were fixed before scoring. This is a different measurement on previously searched material, not an untouched song or an app dependency. See `App/output/stack-backing-events-20261126/E84-PROTOCOL.md`, `E84-pair-observations.json` and `E84-results.json`.

Riona minus Miku: 10 s **−0.181 ms**, 101 s **+0.907 ms**, 173 s **+0.998 ms**, 118 s **0.000 ms**. Maximum residual in those four was 1.0123 ms (within 2 ms). The 159 s pair **rejected**: Miku's +12,456.871 ms candidate beat its local rival by only 0.00175, below 0.02; Riona's +70.748 ms candidate qualified. No wrong 12-second offset was admitted. All four negative categories rejected in all six fixture regions. Only **1/6** delayed-vocal/true-backing positives passed; the fresh stereo synthetic positive and all four fresh negative checks passed. The zero-side negative alone does not show discrimination.

**Reject as a whole-song referee**, despite the first qualified early-section comparison. No timing was applied. Correlation cannot assign a new submillisecond setting from differences inside the 2 ms error bound. 9.75 s / 163.97 MiB host worker only; no A55 measurement or mix. Next diagnostic: test whether the artist's backing itself repeats around the 12.39-second separation in the failed passage. No auto-subtraction of a supposed phrase length.

## E85 — the backing itself has the 159 s rival; neither singer is needed to make it

Host, same revision. The frozen `E85-PROTOCOL.md` checks the untouched instrumental against **itself**, using sparse events and an independent four-second dense correlation across all fully contained non-self displacements of 1–15 s in each band. Exact duplicated waveform and attacks-only controls both passed. At 159 s both metrics, in both bands, independently chose **+12,387.120 ms**. High-band sparse 0.516 / dense 0.509, low-band 0.854 / 0.770. This lies **0.998 ms** from the difference between E84's two cover winners. At 118 s the same search did not pick that displacement. See `E85-instrumental-self-repeats.json`.

This localizes a real confound: the backing alone can produce the misleading occurrence, even if a separator removed every singer. It does **not** prove which occurrence a cover uses, its tempo or meter, a 12-second physical track offset, or an audible cause. Do not subtract the phrase or Apply it. Host 1.30 s / 170.71 MiB worker; no app, A55 or mix change. Next test: distinguish the two occurrences using the musical detail that differs between them, with an exact-duplicate control that must still abstain.

## E86 — subtracting the repeating part changes the winner, but not enough to accept it

`E86-PROTOCOL.md` froze a one-sided interference projection from the artist instrumental alone, with no expected lag used to select the winner. Same original sources, same revision. Matched the distinctive residual of six attack patches to the raw 159 s cover window and its separate 118 s rival. All four mechanism controls passed: planted desired occurrence, interfering occurrence alone, identical reference phrases, and duplicate target. Same-context unmodified event scoring reproduced E84's real baseline. On Miku, the distinctive template moved the winner from +12,456.871 to **+69.751 ms** and increased its lead from 0.00175 to 0.1460. But Miku's score was **0.42782**, below the existing 0.45 requirement. Riona still qualified at +70.748 ms, score 0.59680. **No accepted pair.** Do not round up, lower the cutoff, derive an applied offset from the rejected row, or depend on the artist instrumental in the app.

Receipt: `E86-locations.json` and `E86-results.json`. Host only, 1.906 s / 165.47 MiB worker; mixed output not verified. Positive mechanism controls do not supersede E84's failed genuine mixture controls. A distinct next check must address music identity on two mixes without a clean instrumental, rather than retrying the same query or tuning its thresholds.

## E87 — music outside a vocal-only passage can fool the reference-free verifier

Host diagnostic, same mobile revision. `E87-PROTOCOL.md` freezes a direct two-mixture test; the scorer has no clean reference or true vocal. First replayed **18/18** E14/E30 decisions, scores, offsets and full 6 s / 8 s retention ratios from the original files. Then generated six fresh pairs *before* separator inference. Two different instrumental bookends flank the same isolated Gospel vocal; the four-second queried interior has no added backing on either side. Both sides have 250 ms of extra vocal-only margin. Only inputs, never estimates, receive a common gain. Research fixtures may have bleed. Initial file-binding preflight stopped on a case-only Windows extension difference; the same SHA was required on corrected path lookup. No threshold change.

The historical full-excerpt presence + NCC combination **falsely admitted 4/6** new impostors. Every best lag was 700 ms, the planted **voice** alignment in these counterexamples, not shared instrumental timing. Full ratios all exceeded 0.39 on both sides; corresponding local ratios were only about 0.059–0.073. Adding E81's local >0.20 condition rejected all six here but also rejects the known genuine E81/E82 positive. Neither check is a replacement for musical identity. Do not weaken either, or describe these diagnostic false accepts as device Apply results.

Serial unchanged KUIELab inference, 44.734 s / 1,183.79 MiB peak host worker, excluding FFmpeg. Evidence: `E87-replay.json`, six per-region receipts, `E87-results.json` and the failed preflight record. No media exports, player setting, APK or device change. Follow the evidence: benchmark recurrence-based background extraction directly on two mixtures, with both a repeating-backing/non-repeating-singer positive **and its converse** (repeating singer, unrelated music). A repeating component alone does not establish music identity.

## E88 — weight-free REPET-SIM also mistakes a repeating singer for accompaniment

Same source. Host-only comparison using the original MIT [nussl REPET-SIM core](https://github.com/nussl/nussl/blob/master/nussl/separation/primitive/repet_sim.py), default masks including its low-bin rule, exact high/low and peak-selection functions, and a private SciPy audio container/transform adapter. Code blob IDs and license are in the adapter. No model weights, external installation, audio export or copied Android code. Compared with E87's KUIELab replay on the **same hash-bound 18 raw inputs**, using the original 6 s/8 s full RMS, fixed band, NCC and ±2 ms rules. All input lengths, transform round trips and low-bin-mask checks passed.

REPET-SIM admitted **5/6** correct positives and rejected **6/6** different-backing negatives, but falsely admitted **all 6/6 no-added-backing voice-only pairs** (KUIELab: 18/18 historical checks passed). It found 699.977 ms on the new repeating-music/independent-singers positive, but NCC 0.808 failed. Worse, it accepted the *repeating singer* at 980 ms over different music (NCC 0.99554, both retention ratios >0.96). Independent music rejected. This is a blind separator that finds repetition, not evidence that a repeated element is an instrument. **Reject these defaults for mobile adoption**; don't tune the low-frequency cutoff on these cases. 5.844 s / 167.85 MiB host worker. Receipts: `E88-PROTOCOL.md`, `E88-results.json`, pinned `e88_nussl_core.py` and `recurrence_trial.py`. No app/quality change or A55 output. Research score, not a deployed player defect.

| Take | Exact optimized 1.22.50, last real A55 sound Review/Apply (E78d) | Independent backing evidence since then | Actual app-only mixed output |
|---|---|---|---|
| Miku | Primary; not an offset proposal | Starting reference; the 159 s phrase has a strong rival in the music itself. | Not verified |
| Riona | +0.65 ms; pair Apply and six-take Apply | Four E84 positions within 1.013 ms of the prior map; 159 s rejected. Whole-song worst error unknown. | Not verified |
| unc | +83.216 ms | Earlier source fit is not independent whole-song truth relative to Miku. Worst error unknown. | Not verified |
| Forte | Retained 0; no consistent sound map | Coarse key often −3 semitones; no independently qualified fine map. | Not verified |
| Yoshino | Retained 0; no consistent sound map | Coarse key +3 semitones; no independently qualified fine map. | Not verified |
| Morisray | Retained 0; no consistent sound map | A reference-relative fit cannot justify an offset relative to an unqualified primary. | Not verified |

E78d used warm caches; no new cold A55 scan duration or peak app RAM from E84–E88. No new APK, push, production edits or merge. Preserve rejection rather than applying the tempting 159 s runner-up or silently routing audio through these research stems.

## E89 — an estimated-vocal countercheck did not distinguish the singer from the backing

Private host test, source 3b71a2a5. Protocol frozen in `E89-PROTOCOL.md`. Replayed the 18 original pairs using the same KUIELab accompaniment estimates and original thresholds. The backing alone proposed the lag; an estimated vocal complement could veto that lag but could not propose another. All 18 old controls, all six new co-timed backing/singer positives and both different-singer positives passed. But only **2/6** E87 voice-only-interior negatives rejected, exactly the two already rejected by the original check. Every other impostor had a higher backing NCC (0.985–0.991) than estimated vocal NCC (0.937–0.962), at the singer's planted lag. Both are outputs of the same imperfect separation; the stronger score was not reliable evidence of backing music. Reject the veto. No new take qualified and no Android or playback change. Private evidence: `E89-results.json`, historical and per-region receipts under `output/stack-backing-events-20261126/`. Serial host 110.719 s / 1,139.44 MiB peak worker; A55 and actual mix not measured.

## E90 — repaired a false pass in the private recorder's log check, not the audio path

Host-only verifier regression, source 3b71a2a5. On a frozen two-recording log, the real E83b validation statements approved a current file with **zero** independent witness readings by borrowing the earlier file's readings. The separate E90 driver binds a unique marker, filename, capture UID, both process IDs, exact finish, and witness continuity covering the scored interval. All 19 frozen log cases gave the expected result, including a valid current recording after an old failure, absent witness, stale same-name file, stopped/changed witness, missing coverage and duplicate boundaries. Original E83b retained byte-for-byte; original WAV, amplitude and exclusion limits unchanged. E90 did **not** start ADB or record anything. Driver validation is not a gain or playback pass. Host fixture replay 0.016 s / 89.97 MiB peak worker; no device time. Evidence `E90-PROTOCOL.md`, `E90-results.json`, `witness_interval.py`, `witness_falsepass.py`, and separate `single_source_uid_bound.py`. Keep the repair for the next justified device trial.

Why no audio verdict: the [pinned Media3 output](https://github.com/androidx/media/blob/1.11.1/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/audio/AudioTrackAudioOutput.java#L300-L303) uses AudioTrack volume. The observed UID capture retaining muted tones is consistent with Android's [secondary track path](https://android.googlesource.com/platform/frameworks/av/+/master/services/audioflinger/Tracks.cpp#1269), not proof of a bad speaker mix. [Visualizer](https://developer.android.com/reference/android/media/audiofx/Visualizer) cannot supply the original continuous stereo PCM; [scrcpy output](https://github.com/Genymobile/scrcpy/blob/master/doc/audio.md#audio-source) covers the device, not just Greater Art. Do not substitute those routes or change production gain to make the recorder pass. E83b's ADB disconnect preceded recording and is a separate unresolved failure.

## E91 — drum and bass clocks work on true instruments; extracted instruments lose most valid pairs

Source 3b71a2a5, private host only. Two licensed, previously unused test recordings supplied distinct backing arrangements. Two separately credited singers supplied the leads. No vocals, true stem, provided lag or filename entered the estimated timing algorithm. The pinned [Open-Unmix](https://github.com/sigsep/open-unmix-pytorch) aggregate nominated the time and its drums and bass had to support that time separately. Used the [documented MUSDB18 streams](https://sigsep.github.io/datasets/musdb.html) only for building the examples and a separately scored ideal-source comparison. Four strict weight loads, transform checks, exact track-license joins and archive hash passed. No downloaded music or isolated stems were saved.

On **true** instrument stems the unchanged assay passed **4/4 positives and rejected 8/8 negatives**, including similar drum loops, contradictory clocks and duplicated passages. The **estimated** heads rejected 8/8 negatives but admitted **only 1/4 positives**, and **neither** positive with different singers. All four aggregate proposals found +700 ms. On SDRNR/different singers the aggregate passed and the bass agreed, but the drum score was 0.273. On Falcon 69/different singers the target retention was 0.196 and both instrument checks failed. On Falcon 69/same singer, both instrument clocks agreed but aggregate NCC 0.97417 failed. These are separable failure causes; do not change the gates or equate a plausible lag with a pass. Keep the controls; reject this as a six-cover app method. `E91-PROTOCOL.md`, `E91-results.json`, side receipts and `instrument_clocks.py`. Host 32.204 s / 1,192.59 MiB peak worker, excludes FFmpeg child; no A55 or actual mix measurement. No production edit.

## E92 — exact-release save/reload trial prepared; first attempt stopped before Android

Unlike E78d, the new driver must compare every track's actual manual value after live Apply and after restarting the app and reloading a new saved Stack; Riona also exercises both 1 ms nudge buttons. The unchanged release signature/bytes, six input hashes, Miku reference and disposable guest setup remain pinned. `E92-PROTOCOL.md`, `persist_a55.py` and `E92-preflight.json`. Initial host available **1.653 GiB physical / 20.359 GiB commit**; below this trial's 2 GiB physical preflight for the authorized transient 3 GiB guest. No ADB invocation, app or setting change, device time, peak app memory or PCM output. Host later fell below 1 GiB. Wait for a materially different host state; don't repeat the E83b device loop or mistake available commit for free physical RAM. The older E58 normal-UI receipt captured three manual values before its list locator failed; don't credit that run with all five or a save/reload pass.

## E93 — other mixtures helped recover backing timing, but a common sound can still be a singer

Private host trial at 3b71a2a5. Compared a [multichannel common-signal method](https://www.jjburred.com/research/pdf/main_icassp2011_jjbpl.pdf) adapted to take both amplitude and phase from the quietest donor in each time/frequency cell, against a simple mean and a single mixture. Six licensed input voices; no clean backing entered the estimator. Two groups of three got **perfect internal synchronization** as an explicitly favorable bound. Neither group saw the other group's relative lag. No gain fitting against the hidden backing. This cannot replace the two-track feature and does not solve bootstrapping. Transform identity, archive/source provenance and fixed admission thresholds preserved.

The multi-donor estimate landed within 0.023 ms of the planted 700 ms on all four backing-positive conditions; **2/4** met *all* thresholds, versus **0/4** for either mean or first-donor controls. The other two failed event score (0.447 <0.45) or aggregate NCC (0.9781 below the original boundary). Both unrelated-backing cases and both repeated-occurrence cases rejected. But the shared isolated voice was falsely accepted at **980 ms**, NCC 1.0, in both blocks. That voice-only condition is the same content with different gain, NOT two independent singers or recordings. Reject this as a music-identity rule; keep its useful timing evidence separate from passing. Do not rerun other generic common-component filters as if a shared source must be the backing. 8.890 s, peak 229.89 MiB host worker excluding short FFmpeg children. `E93-PROTOCOL.md`, `E93-results.json`, `multitrack_common.py`. No app integration, playback change or new six-take device result. Mixed output not verified.

## E94 — an instrument label on the exact matched signal rejected the singer and all genuine pairs

Private host, same revision. Reused the cached Qualcomm YAMNet model plus its pinned frontend; the original 1,124-call whole-clip benchmark already showed overlapping evidence, so did not rerun it. New question: does the exact four-second common signal responsible for an E93 match contain a recognizable instrument? Cropped at the independently saved backing proposal; classifier cannot alter it. Frozen per-second instrument and singing rules are in `E94-PROTOCOL.md`. First replay failed on a one-ULP NCC difference when NumPy initialized its numerical runtime in a different import order; `E94-replay-mismatch.json` retains both values. Restored the original initialization order and reproduced every input hash, numeric result and decision exactly without changing a threshold. Class map, graph constraints, frontend and cat control passed. No new download.

**0/10** fixture pairs supplied even two corroborated instrument seconds; the filter rejected both false voice-only admissions AND both previously qualified genuine backing admissions. Maximum explicit instrument scores in those genuine pairs were only 0.00430 and 0.00617. This detector, at its frozen operating point, cannot verify the identity of the common signal. No lowering the threshold using these results. No clock or gain change. `E94-results.json`, `semantic_witness.py`; host 4.625 s / 283.21 MiB worker, not an Android timing or mixed-output result. The [publisher](https://huggingface.co/qualcomm/YamNet) now labels its current model MIT, but the pinned historical card says "other"; no redistribution/Android adoption authorized or implied. Next, before trying another classifier, run the identical test on the true instrument and vocal streams to distinguish a detector sensitivity failure from a reconstruction artifact.

## E95 — the classifier also misses the known backing before any separation

Isolated the common assumption behind E94: if the classifier cannot recognize the true backing, its rejection cannot diagnose a faulty reconstruction. Reused the identical E94 per-second classifier and exact E93 licensed sources; no new candidate, gain fitting, media export or detector threshold. Examined two backing-only recordings and six vocal tracks at natural decoded amplitude and at the two distinct input guard gains actually used in E93 (0.220749 and 0.196706). **0/24** source/level conditions met the original two-second criterion, including **neither** genuine backing at native amplitude. Highest instrument scores over their four native-level seconds were 0.017 and 0.003. All six vocal streams also abstained. This particular verifier has no demonstrated sensitivity on these arrangements, independent of separator quality; it is not evidence the instrument stems were absent. Do not repeat the classifier or lower its threshold. Evidence: `E95-PROTOCOL.md`, `E95-results.json`, `known_instrument_control.py`. Host 1.265 s / 187.04 MiB worker. No app changes or actual mixed-output verdict.

Next device priority is E92 as soon as host capacity permits. Source priority: validate whether the 159 s wrong-chorus rival can be distinguished using its independently different *musical context before and after the repeated phrase*, while explicitly testing a genuine inserted or deleted bar. Do not force a smooth global clock across an edit, reuse a singer as the time reference, or retry the failed standalone presence label. No push or merge.

## E96 — the 159 s repeated backing is resolved locally by its surrounding music

Private host assay at 3b71a2a5. Use the independently retained artist instrumental as referee only. Compare all legal placements of a consecutive twelve-second context (three four-second blocks at one lag), not the target time predicted from a player. Preserve the event score/margin, reject a contradictory unique block, and demand dense confirmation in every quarter second. Reject a whole-context distant rival too. The seven predeclared mechanism controls all behaved as required: both true placements kept, including the identical-middle/distinct-flanks case; the full duplicate, compensated inserted/deleted bar, half-second changed beat, unrelated backing and voice-only cases rejected. These do not supersede E84's failed genuine-cover controls.

At **159 s** the Miku center alone was still ambiguous, but its full context qualified at +69.751 ms relative to the referee. Riona's context qualified at +70.748 ms. Pair difference **+0.998 ms**, only **−0.138 ms** from the old *host* affine proposal, not a new setting. Context scores 0.604/0.693, uniqueness margins 0.477/0.585, and the worst of the 48 tile checks 0.575/0.651. At 118 s both qualified at +70.658 ms, giving pair difference 0.000 ms (−1.012 ms from that host proposal). Neither result is independent of the previously investigated song/occurrences; neither proves speaker timing. 12.08 s / 175.98 MiB peak host worker. `E96-PROTOCOL.md`, `E96-controls.json`, `E96-frozen.json`, `E96-results.json`. No new device run or app edit. Use this narrower local referee to **measure**, not discover or Apply, distributed per-take offsets against further sections, with a search for competing contexts across the entire original recording.

### E92 addendum — distinguish a test-driver miss from an app failure

The original test assumed the Save dialog had one text field. Two retained A55 Save dialogs actually contain both Stack name and keyword. The driver now finds the name by label and checks the other field stays unchanged. It selects the innermost track list, targets only the named row's own button, and waits for the saved preset after restart. Replayed 69 actual A55 UI trees: 90 visible row buttons fell inside the correct row, both forms resolved, and 13 nested list cases selected the inner list. A clipped row with a neighbor's button and two unrelated scroll lists were correctly rejected. `E92-ui-replay.json`, `ui_receipt_replay.py`, `persist_a55.py`; 0.094 s / 90.00 MiB on host. These historical screens are not evidence that a new save or reload worked. Host remained below 2 GiB available on recheck; no new Android run, no app or settings changed.

## E97 — distributed backing-only reference, full-recording rival search on all six originals

Same mobile revision as E96. Froze six additional starts plus the two E96 seeds before inspecting new results. Scored each twelve-second musical context at one offset. Every locally qualified placement had to beat *all* competing full-context placements in the original recording outside ±2 ms. Pruned and exhaustive searches agreed on a unique match, a duplicate spanning chunk boundaries, and a duplicate at the right edge. No thresholds changed; artist audio was an external laboratory reference, never given to the app. Acceptance was not extrapolated between the measured contexts.

| Take | Qualified contexts out of 8 vs artist | Simultaneously qualified with Miku | Interpretation |
|---|---:|---:|---|
| Miku | 4 | — | Primary qualified at 105, 118, 159 and 174 s; no early twelve-second verdict. |
| Riona | 5 | 4 | 0.000 to +0.998 ms vs Miku; worst discrepancy from earlier host proposal 1.013 ms, rounded up. |
| unc | 0 | 0 | Nominated times near +153 ms vs artist, but dense checks failed. A repeatable number is not a pass. |
| Forte | 0 | 0 | Insufficient original-key waveform evidence. |
| Yoshino | 0 | 0 | Insufficient original-key waveform evidence. |
| Morisray | 5 | 4 | +28.571 to +29.479 ms vs Miku across those four contexts. This was not applied and does not establish a full-song map. |

75.531 s / 232.46 MiB peak host worker, not Android cold cost. Receipts: `E97-PROTOCOL.md`, `E97-pruning.json`, `E97-take-0.json` through `E97-take-5.json`, `E97-results.json` and `six_contexts.py`. Keep as local reference evidence. Release behavior remains E78d; mixed output not verified. Before extrapolating a Forte/Yoshino offset, test whether a time-preserving pitch correction can retain a ±2 ms witness at all when the analysis and the cover use different processing.

## E98 — pitch-shifting a reference is not the same as a band playing the same notes in another key

Used the installed FFmpeg Rubber Band filter (fixed key ±3, unchanged tempo, preserved formants), with no private cover as input. Chords, bass and drum event times came from one known score rendered independently at each key. The backing starts at 700 ms, modulated lead at 980 ms. The unchanged E96 event and dense checks found 700.05 ms in original key and 699.95–700.05 ms against identical filter renders. All wrong-chord/identical-drums, lead-only, duplicate-context and compensated-edit controls correctly abstained at all three keys. But **neither** independently played shifted arrangement qualified: −3 nominated 255.06 ms and +3 nominated 796.10 ms, both rejected. No offsets from those rejections. A self-match cannot establish clocks across independently produced pitched recordings. No compensating delay, parameter search, or application to Forte/Yoshino. The synthetic lead is not a real vocal-separation test. 6.078 s / 161.44 MiB host worker excluding the short filter processes. `E98-PROTOCOL.md`, `pitched_reference.py`, `E98-results.json`. Only one original-key backing was identified in the [creator catalogue](https://piapro.jp/syudou/content_list/audio/2); no separate official pitched or drum master was verified. No media download or APK change.

## E99 — true stereo vs duplicate mono, input and positive/negative controls

E91 supplied two identical audio channels to a separator that uses interchannel statistics. In a paired test change *only* those channels, not the output scorer. Fresh stereo decodes of all eight licensed stems folded **bit-identically** to the earlier mono decoding path, but every stem had nonzero left/right differences (side RMS 0.0049–0.0384). The common safe gain for the two test arms is 0.658–0.971 times the historical mono-only guard, so a direct comparison against the old model output would confound stereo with gain. The actual paired collapsed input has the same gain as the stereo input.

The original E91 timing, gain, uniqueness and two-instrument checks passed **4/4 positives and 8/8 negatives** with the known stems at those safe gains. This confirms the fixtures, not estimated backing, mobile parity or the real mix. 3.78 s / 206.98 MiB peak host worker. `E99-PROTOCOL.md`, `stereo_model_control.py`, `E99-fixtures.json`. Actual model comparison requires 1.5 GiB available; previous single model reached 1192.59 MiB. Give live E92 A55 priority at 2 GiB plus adequate commit; never run the two together.

## E101 — Morisray: distinguish the first rejection from the accuracy of the rejected maps

The existing host replay on original audio had nonempty mono candidates in sections 0, 2, 4 and 5: **4/6, minimum 5**. Production requires a confident mono map, even when the stereo difference contains evidence. Stereo did have candidates in all six; its top two five-anchor maps diverged by 75.183 ms at the end and differed in score by only 0.04033 (required 0.06). The exact A55 review in E78d shows only the rejection, not debug scores. Both decision-source files in the archived 1.22.50 build and current 3b71a2a5 match after newline normalization.

Compared the zero setting and the four *previously recorded* timing maps with E97's qualified independent instrumental passages. No fit, seed selection, or threshold change. Of eight contexts, four qualified on both recordings. Neither coarse stereo map landed within ±2 ms on any of those four: worst errors **6.899 ms** (best) and **73.989 ms** (rival). Keeping zero would miss the measured backing by up to **29.479 ms** there. The two old conditional refinements from a hand-supplied +20 ms seed did land within ±2 ms at all four: worst 0.928 ms mono and 0.905 ms side, rounded up. This distinguishes missing evidence to establish the initial match from the precision attainable *given that seed*. It does not authorize injecting the seed, waiving the original safety checks, or claiming an unmeasured early passage or any output timing. Do not simply loosen the coarse ambiguity threshold.

`E101-PROTOCOL.md`, `moris_attribution.py`, `E101-results.json`. Host-only replay, below the monotonic timer's resolution, 19.85 MiB peak worker; no device or playback change. The earlier six-minute capacity watcher exited without starting E92 or E99 (peak available 0.994 GiB).

## E100 — prepare cold/warm A55 timing; no device timing yet

The Review button can stay visible after an earlier scan. A timer that stops on its presence can falsely report a fast scan. The observer now rejects a stale review and requires a fresh six-track result, the correct method and named files, and the correct app process. Host observer self-check passed; it is not a cold A55 scan. Planned cold inputs use unique paths and verified copies, not removal of any existing cache or user data. The second run measures reuse, not proven cache hits. RSS is a sampled maximum. Files: `E100-COLD-PROTOCOL.md`, `cold_a55.py`. Live execution depends on E92 persistence passing first.

## E102 — left and right spatial evidence can come from the same singer

Fixed the stereo masks and two-clock acceptance rule before testing. Kept E99 PCM and gain, and kept the original ±2 ms, residual retention and uniqueness checks. The two masks could reconstruct their test input within 6e-8; a known panning control responded as expected. The aggregate nominated the backing on all four positive fixtures, but the full blind method admitted **0/4 positives and falsely admitted 3/11 negatives**. A voice alone admitted at +980 ms, a moving voice also admitted at +980 ms, and an interior with only a singer passed at +700 ms. Two stereo directions do not prove that two different instruments supplied the clock. Do not tune these masks against these examples or run this failed candidate on the six takes. Host only: 9.50 s, 287.54 MiB peak worker. See `E102-PROTOCOL.md`, `stereo_lobes.py`, `E102-results.json`. No change to production, quality, or device acceptance.

## E103 — adding the stereo channels does not recover the missing timing

The earlier referee subtracts L and R, so centered backing disappears. Repeated the *same* eight twelve-second contexts on all six originals using (L+R)/2 throughout, with the exact old scorer, all 48 dense tiles and full-recording rival search. Inputs, synthetic controls and pruning receipts were hash-bound; the new projection retained centered content without integer overflow and chunked filtering matched contiguous filtering. No mixing of favorable mid/side tiles or durations.

Only the 118 s context qualified for Miku, Riona and Morisray. For Riona the relative backing clock was +0.907 ms by mid vs 0.000 by side. For Morisray it was +29.478 vs +28.571 ms. These agree within 2 ms but are not independent recordings. No previously unsupported passage qualified; unc, Forte and Yoshino each stayed at 0/8. Thus losing the centered instruments does not explain the missing coverage on this referee. No app or offset changes. 46.95 s / 229.60 MiB peak host worker; mixed output not verified. See `E103-PROTOCOL.md`, `center_context.py`, `E103-take-0.json` through `E103-take-5.json`, and `E103-results.json`.

E104 first attempt stopped before fitting the dictionaries or scoring any held-out signals. The two held-out Easton Ellises files have the identical license string `CC BY-NC-SA 3.0` in both the original receipt and the licensing table. The program incorrectly required the literal *unversioned* training label on the separately identified evaluation data. First driver SHA-256 `2494a53584dd15dc537d7ce787c0f9bbb27069a62366327f76362ed45e4e2843`; failed assertion `table[name]==meta['license']=='CC BY-NC-SA'`. Runtime and peak were not recorded for that aborted process. Keep the exact original training filter and check each evaluation license against the original receipt and the two explicit allowed labels. No release or data distribution.

## E104 — labels on training instruments do not make the estimated tracks pure

Learned 96 spectral shapes on isolated drums, bass, other instruments and vocals from 28 different training artists. A small private analysis-only dictionary (393,600 bytes, never exported) ran comfortably on the host. No evaluation performer was in training. All 15 evaluation inputs matched the E102 hashes; silence and the four-source mixture reconstruction passed (worst sample error 2.39e-7). With the original scorer, the aggregate found **700.000 ms for all four** backing positives. The full decision nevertheless admitted **0/4 positives** and falsely admitted **5/11 negatives**: both different-backing/voice-only interiors and all three isolated-singer cases. The supposed backing contained 35–53% of the original RMS on the isolated singers; both purported instrument clocks followed the same residual voice at +980 ms. No offset inferred from these rejections, and no threshold or example selection change. Reject the method; do not process the six takes with it or ship these research data/weights. Host-only 16.05 s total including 9.92 s loading and training, 309.56 MiB peak process. See `E104-PROTOCOL.md`, `labelled_basis.py`, `E104-results.json`. Neither the A55 nor the output recorder ran for E104.

Next routing decision: the E100 observer's fresh copies are specifically cold **app analysis keys**, not cold Android filesystem or decoder caches. The archived optimized version fingerprints ID, source, size, modification time and clip bounds; both region and pair caches derive from that fingerprint. No change to the original six files is needed. For a learned separator, keep the equal-gain true-stereo Open-Unmix test (E99) queued; the earlier measured model worker peaked near 1.2 GiB. Do not substitute repackaged Demucs models just because a port marks them MIT: [the upstream maintainer distinguishes the pretrained weights from the code and limits those weights to scientific purposes](https://github.com/facebookresearch/demucs/issues/327#issuecomment-1134828611). No Demucs weights were downloaded or packaged.

## E92 device attempt — host memory became available, but ADB failed before boot

Physical headroom was 2.040 GiB and commit headroom 19.910 GiB at launch. The SDK could not start its ADB server on local port 5037 during the initial device inventory. The driver exited after 2.281 s before executing the emulator launch, staging media, or changing any app, permission or setting. No boot log, no scans, no new save, no measured app RAM. Host worker peak not measured. The queue conservatively stopped because a guest-exit receipt was absent; the failure phase, launch order and live process inventory distinguish **never launched** from **abandoned running guest**. Preserve `E92-a55.json` and `queue-E92-attempt.json`. Retry under a new evidence name only after a working SDK handshake, headroom and no competing guest are independently verified. E99 host inference need not depend on ADB.

## E105 — both end-of-primary routes promote instead of looping the selected primary

Compiled the unmodified Kotlin decisions for the EOF callback, ticker and session duration, with fake clocks and recorded outgoing actions. Those exact decision sections match in the archived 1.22.50 build source and current HEAD. With a **12 s primary P and 30 s companion C**, Loop on and no sleep timer, both routes chose `PROMOTE:C`, not `SEEK:0` with P retained. Reported duration was 30 s. With equal lengths or a longer primary the restart control passed. Loop off kept the longer companion, sleep paused, and a gated/paused callback produced no action. The ready-but-at-boundary ticker also promoted incorrectly. The older six-track test seeks to the reported *session* end and does not assert primary identity; it can miss this defect. Exact six original container durations span 188.058413 to 188.313832 s; they give only a 255 ms observation window. Host red test is not evidence of audible restart or new device playback. First script invocation stopped at a bracket parse typo before executing Kotlin; corrected harness 4.94 s including compile, peaks 298.49 MiB compiler / 36.26 MiB JVM. See `E105-PROTOCOL.md`, `loop_decision.py`, `E105-jvm.json`. No app or artifact changes.

### Overnight cutoff — 26 November, 09:44 Taipei

The requested eight-hour window elapsed. Both local workers exited. E99 has only its fixture/oracle receipt, not a stereo-model result. E92 has a failed preflight receipt but no boot log; E100 has no device receipt. The SDK start command returned success in the host context, but the ordinary test context still could not complete an ADB handshake. Its error does not identify the underlying cause. Do not count this as starting the guest or as an emulator crash. No new release, grant, or mixed capture. E78d remains the normal-button receipt for 1.22.50: Miku reference; Riona +0.65 ms, unc +83.216 ms, Forte/Yoshino/Morisray retained zero. Fresh source timing still missing for unc/Forte/Yoshino; Morisray's zero missed the four qualified instrumental comparisons by up to 29.479 ms; Riona's retained host timing map differed by at most 1.013 ms in those four. These were not untouched independent songs. A55 cold scan time, peak app RAM and six-source mixed output remain unverified. Next high-value device experiment, once the SDK handshake works from the runner: run the prepared scoped UID recording test on known individual sources with its independent exclusion witness, before evaluating any real singer. A failed gain or exclusion check is not a recorder pass.
## E106 — the four weak unc tiles contain backing at the expected local time

Resumed locally, Android source `3b71a2a539639c6791eed6b3bc93880ec6a79f4f`, no production edits. An earlier native 0.8 s artist-only query at 109.734 s found unc at +152.959 ms from the artist backing (not from Miku). The longer side-channel test E97 found +152.925 ms around it but rejected three quarter-seconds. Do not infer that uncleared passages have no instruments.

Before opening the media, froze the failure tiles in the s=105 and s=118 contexts, their immediate neighbors, and an independent full-band mono/native-rate scan of **only each 250 ms**. Each scan searched the full local ±15 s, without the old clock as a seed. Required NCC ≥.45, rival gap ≥.02 outside ±2 ms, non-edge winner, and post-hoc agreement ≤2 ms with the earlier window. Planted +700 ms backing with a +980 ms singer, locally replaced audio with correct flanks, duplicate, silence and boundary controls passed. **unc: 11/11 tiles agreed**, including all four failed side tiles at +152.971 ms; their NCC was .567–.714 and their smallest rival gap was .144. **Miku and Riona: 0/11 each** under this alternate measurement; the same channel choice cannot be assumed to corroborate both recordings. This supports the presence of the shared artist backing in the four specific unc tiles, not whole-song acceptance, a phone-ready matcher, or a change to the app's +83.216 ms relative-to-Miku timing. Do not compare artist and primary clocks directly. Host: 4.28 s, peak 118.09 MiB. Private evidence: `output/stack-backing-events-20261126/E106-PROTOCOL.md`, `unc_tiles.py`, `E106-results.json`. Mixed output not verified.
## E107 — verify isolation in left and right, not only their average

Mobile source revision unchanged from E106. On quantized synthetic 48 kHz stereo, the frozen five-second E83/E90 scorer measured a 997 Hz leak of **0.025 in each channel** as only **8.56e-8** in their average when their polarity was opposite. It also passed an opposite-phase leak from the other Greater Art source and a completely missing right target. This is a false-pass mechanism, **not evidence that the emulator leaked**. The original emitter, which plays in phase, remains a necessary positive control.

Preserved the original scorer. Added a private, independent per-channel check on the exact same native prefix, same time span, taper, frequencies and thresholds. All 14 predeclared host cases behaved as expected: healthy 441 Hz and 733 Hz passed; silence, same-phase/left-only/opposite-phase external leaks, opposite-phase absent-source leaks and loss of one wanted channel failed. Both tests must pass on real recordings. Gain and timing are still separate requirements. No microphone or desktop/device capture for this experiment. Host: 0.61 s, 132.20 MiB peak. See `E107-PROTOCOL.md`, `stereo_exclusion.py`, `E107-host.json` under the existing private evidence folder. No production edit, new APK, or qualified six-take mix.
## E108 — training on shared sound recovers backing but still accepts a shared singer

Host analysis on the same Android revision as E106, no product edits. Rather than training dictionaries on clean stems or labeling an entire mix, trained a 36-feature linear classifier on the shared frequency content of aligned **pairs of mixtures**. Each query was paired once with a different singer on the same backing and once with the same singer on different backing. Shift, gain and crop policy were identical between labels. Private licensed sources: 15 training artists, 8 different held-out artists; none of the named historical challenge performers used in training. No media or weights exported. Required zero wrong admits and at least 75% correctly timed positives per gain. Same four-second crop, original 2 ms timing tolerance. Location from blind waveform search or frozen, independently generated baseline proposals; the classifier could veto only.

On unseen artists the blind search found all 24 true delays. The classifier admitted **23/24 true** but also **10/24 wrong** (5, 2 and 3 at singer/backing RMS .25, 1 and 4). Six false admits occurred even when the search had correctly located the shared *singer*: the content label itself failed. On 47 frozen challenge pairs, it retained all six original +700 backing / +980 singer matches and E89's six co-timed and two different-singer positives. But it admitted all six instrumental-bookend traps as content; four were already admitted by the old gate and all four survived. All six isolated Gospel vocal pairs also looked like backing to this classifier; their original rejection, not the classifier, protected the decision. It removed three of E104's five false admits but kept two; it could not rescue any of E104's four rejected true pairs. **Reject** as a backing discriminator; do not label the six real takes with it or tune a cutoff on these performers. 31.27 s, peak host worker 149.50 MiB. See private `E108-PROTOCOL.md`, `common_identity.py`, `E108-results.json`. Mixed output not verified.

E99 resumed preflight: the bounded idle job saw 1.666 GiB available before starting the model worker. After imports, only 1.359 GiB remained. The original 1.5 GiB minimum stopped it **before model inference**; exit 0 means deferred, not passed. No estimates file. Preserve `resumed-E99-attempt.json`. The A55 capture gate has a separate threshold and is not evidence of E99 completion.
## E109 — one duration decision fixes the simulated primary-loop boundary

Private comparison against the unchanged Android coordinator source and exact archived E105 build identity. The only trial change was the duration returned with Loop on: selected primary duration if known, otherwise unknown (0), never the tail of a longer companion. With Loop off the original maximum mapped duration was untouched. The native end callback, ticker, and seek decisions were identical to E105. Ran original and proposed classes in the **same** Kotlin JVM with the same fake sinks. Included known and unknown durations, native EOF versus still playing, Loop off, sleep, pause, readiness and a different selected primary. With a 12 s primary and a 30 s companion both original routes reproduced the incorrect promotion. With an unknown still-playing primary, the original ticker also restarted when only the companion reached 30 s. Original passed 12/30 combined identity/action/duration assertions; proposed rule passed **30/30**. Those 18 failures include repeated instances of reporting the wrong duration; they do not imply 18 separate playback bugs.

Keep the small rule as a prospective fix, **not installed**. This does not test actual callback ordering, seek-bar behavior for unknown media duration, the A55, or whether every original source audibly restarts. Production is untouched under the matcher-first constraint. 6.59 s including compilation; peak measured compiler 269.85 MiB / test JVM 43.44 MiB. See private `E109-PROTOCOL.md`, `primary_loop_trial.py`, `E109-jvm.json`. No APK, push or merge.
## E110 — transposed notes gave the right key, but the transient test did not prove timing

Host-only, unchanged Android revision. Unlike E98, did not pitch-shift the whole reference and its drums: split each raw mixture into sustained and transient content, searched all placements for the percussive clock, and independently compared time-varying pitch-class labels across all keys. No clean stem, MIDI, supplied key or known delay entered the candidate. Source: [FitzGerald's HPSS paper](https://www.dafx.de/paper-archive/details/DsmIVcydPX66AuaqEmKyTQ). HPSS does not identify instruments by itself. Used the independently rendered score, swapped +700/+980 backing/singer roles as well as the original trap, a different lead and a co-timed lead, at keys 0, −3 and +3. Frozen gates in `E110-PROTOCOL.md`; no threshold was changed.

All 12 genuine trials nominated the music delay within 0.05 ms and its correct key in all three four-second sections. Only **4/12** were actually admitted. All eight shifted-key positives failed transient confidence (minimum-block NCC .206–.284); do not turn accurate simulator guesses into accepted real offsets. Wrong chords over identical drums, singer only, and duplicate occurrences were rejected at all three keys. Worse, at key zero a two-second internal arrangement edit was **incorrectly accepted**, even though its neighboring regions matched. Total negatives 11/12 rejected. Do not try this candidate on Forte/Yoshino, lower its cutoff, or ship it. This distinguishes key identification from trustworthy local timing; it does not establish the originals' drum master. 9.72 s, peak host process 344.72 MiB. Private evidence: `pulse_harmony.py`, `E110-results.json`. No A55/new mixed audio.
## E111 — perfect timing and isolated sources still fool the shared-sound classifier

Tested the assumption behind E108 instead of adjusting thresholds. Restored the exact learned coefficient digest and reproduced all 48 original held-out blind scores/decisions. Then supplied the correct construction lag, removed the distractor on either side separately, and finally compared only the isolated common source on both sides. No new artist training, new feature, model export, gain fit or production change.

Across 24 backing / 24 vocal cases: blind 23 true admits and 10 false admits; oracle lag alone 23 / 9; pure primary 23 / 7; pure companion 24 / 7; **both pure 24 / 9**. Those last nine are three distinct held-out vocal performances at three levels each, not nine independent singers. All eight isolated backing recordings classified correctly, only five of eight isolated singers did. Gain made no change to the isolated scores. Even perfect removal of the other sources does not fix this particular shared-sound classifier; poor clock search is not the sole cause. This does not disprove source separation or other content features. Stop this classifier family. Host 10.33 s, peak 130.07 MiB. See private `E111-PROTOCOL.md`, `identity_ablation.py`, `E111-results.json`. No A55 conclusion or permission change.
## E112 — app-only playback capture can be upstream of the volume the user hears

No device or capture change. Verified the archived 1.22.50 optimized APK hash (`6d35cc4e824574eeb8fc7f9537e808971d6670637d09ac57a19535bb1363c073`), its archived source, and current 1.22.67 native-player configuration. Each Stack lane sends its level to its player. Inspected actual cached Media3 1.11.1 bytecode: `MediaCodecAudioRenderer.handleMessage → AudioSink.setVolume`, `DefaultAudioSink.setVolumeInternal → AudioOutput.setVolume`, and `AudioTrackAudioOutput.setVolume → android.media.AudioTrack.setVolume(float)`. This is the native path, not the disabled shared-output prototype or a software pre-mix.

On the specific Android 16 AOSP r1 secondary-output path, [the patch track is created at unity and unmuted](https://android.googlesource.com/platform/frameworks/av/+/refs/tags/android-16.0.0_r1/services/audioflinger/AudioFlinger.cpp#4094). [The playback track intercepts and copies its client buffer](https://android.googlesource.com/platform/frameworks/av/+/refs/tags/android-16.0.0_r1/services/audioflinger/Tracks.cpp#1192); [the buffer writer copies the samples](https://android.googlesource.com/platform/frameworks/av/+/refs/tags/android-16.0.0_r1/services/audioflinger/Tracks.cpp#3183). [The primary thread separately reads the playback gain](https://android.googlesource.com/platform/frameworks/av/+/refs/tags/android-16.0.0_r1/services/audioflinger/Threads.cpp#6070). This upstream mechanism explains the old A55 native-stream test: both captured tones stayed near .15 in all five phases, even with both track gains at zero. Not a proof of the exact system-image implementation, a real Media3 fader result, or a defect in speaker sound.

**Measurement decision:** the E90 physically absent-source / other-UID trial can establish inclusion and isolation, not post-volume mixing. Never interpret a well-isolated pre-volume stem recording as audible solo/mute proof or use it to change Riona's offset. A single actual Greater Art fader contrast can distinguish the exact release route if needed; if it reproduces the bypass, further changes of tone or averaging cannot fix that route. System stream volume/after-device E52 was a different gate and remains failed. No fallback to a microphone or unauthorized recording. `capture_volume_path.py`, `E112-PROTOCOL.md`, `E112-attribution.json`: 3.42 s, peak Python 26.14 MiB; javap child peaks were not measured. No new APK, app code edit, or qualified mixed output.

**E92b ready, not run on the A55.** The earlier E92 failed before boot. The private `persistence_retry.py --check` verified the hashes of the unchanged setup and button sequence, an unused receipt name, and that attached/offline devices are not an empty inventory. The retry uses the original pair → six → manual Earlier/Later → Save → process restart → Reload assertions. It cannot launch until the capture worker releases the device and host memory and time are sufficient. Preserve the original E92 failure. This host check measures neither the app nor the mix; at 13:43 the host reported 0.19 GiB available.

## E113/E114 — short center-channel peaks do not justify moving Riona

Private lab, same 1.22.67 revision. E113 paired the measurements of the artist's backing in Miku and Riona **before** comparing stereo center to stereo sides. Common absolute delay would cancel. Of 11 preselected quarter-second tiles, three had usable center readings for both singers plus a qualified 12 s side context. Center readings were −4.082, −3.787 and +34.921 ms; corresponding side-context readings were +0.998, 0 and 0 ms. Zero of three agreed within 2 ms. No pair with unc had qualified observations in both projections. A short event and a 12 s context are different measurements, and share input material. These numbers alone diagnose neither a channel delay nor an Android playback fault. `E113-PROTOCOL.md`, `relative_stereo.py`, `E113-results.json`: 0.0195 s, peak Python 19.84 MiB.

E114 tested the short-window explanation on the actual original PCM. It first reproduced all six raw tile scores to 2e-5. It then predicted two neighboring one-second excerpts at the **unchanged** candidate placements, excluding the fitted sample on each side. No search, normalization of output gain, alteration of the files or listening test. Neither the center-derived nor the side-derived times passed the **center-waveform** test on both flanks and both takes at any of the three tiles. The 35 ms result is therefore not transferable evidence to adjust Riona. This does not invalidate the original side-channel measurements at their own events, or prove which phase or production effect caused the short matches. Known-transfer and training-patch-only controls passed. `E114-PROTOCOL.md`, `placement_transfer.py`, `E114-results.json`: 1.29 s / 43.58 MiB Python, FFmpeg child peak not measured. Continue with independent instrumental identification; do not derive a player offset from these peaks.

## E115 — verified Spleeter assets and benchmark harness, not yet an alignment result

New offline two-stem candidate, not another tune of E110. The [Deezer authors' paper, p. 3](https://joss.theoj.org/papers/10.21105/joss.02154.pdf) explicitly covers their source and pretrained models under MIT; the present README mentions the code, and [a later weights clarification](https://github.com/deezer/spleeter/issues/959) is still open. The [Sherpa exporter](https://github.com/k2-fsa/sherpa-onnx/blob/master/scripts/spleeter/run.sh) starts with Deezer's original two-stem weights. Both full-precision graphs match the two independent [published sizes and SHA-256 values](https://huggingface.co/csukuangfj/sherpa-onnx-spleeter-2stems/commit/7001ba316a615cacddb3f9ef3ec416661a277e26): 78,636,679 bytes total. Retained privately with the isolated, hash-pinned 1.12.26 CPU runtime; no global install, temporary partials, media upload or APK change. The research directory contains the protocol, fetcher, exact two wheel hashes and private judge.

`spleeter_judge.py --check` passed: real binding/API import, exact model and 30 raw fixture hashes, unchanged E74 judge binding, and delay, swapped-channel and gain counterexamples. A subsequent model invocation **deferred before inference** because the 1 GiB headroom gate did not open. No stem estimate, model clock result, A55 cost or singer verdict. Exact harness preflight wall time and peak RAM were not separately instrumented. Next: run the frozen native CPU comparison on the six fixture regions; require all six to follow the 700 ms music, not the 980 ms voice, with all 18 negative cases rejected. Do not advance a failed candidate to the original covers.

## E116 — the six containers do not move the audio prefix when MP4 edit handling changes

Host only, unchanged Android source `3b71a2a5`. Checked the original media hashes, all audio streams, separate audio/video track timescales, edit lists, and packet payloads. Used identical stereo decode settings under the two [FFmpeg MOV edit-list modes](https://ffmpeg.org/ffmpeg-formats.html#mov_002fmp4_002f3gp). The synthetic AAC control with a priming edit revealed exactly 1024 samples (23.220 ms); the control without an edit revealed zero. The encoded control packets matched. Repeated or silent samples could not establish unique placement.

Each of the six actual files contains one stereo 44.1 kHz AAC track. Each audio edit starts at track time zero. The matching encoded packet has the same timestamp under both modes. In every take the **entire four-second PCM prefix was byte-identical** between modes. Three individually identifiable patches establish a zero shift for Miku, Riona, unc and Morisray; not all patches were identifiable for Forte and Yoshino. The nonzero video edit is in video ticks, not an audio correction. No basis to shift Riona by an AAC frame. The host result does not prove the Android extractor's behavior after seeking, device decoding, or audible timing. A negative timestamp may be valid in other primed files; do not treat this as a reproduced bug on the six takes. No production change. Private `E116-PROTOCOL.md`, `container_clocks.py`, `E116-container-clocks.json`: 3.08 s, peak Python 23.63 MiB excluding child processes; no new capture.

**E115 inference completed after E116.** The bounded worker ran the actual two-stem model. The summed stems reproduced each synthetic channel at zero measured delay and near-unity gain; this only qualifies the model frontend. On the unchanged E74 timing judge, **5/6** true pairs found the 700 ms backing within 0.05 ms; the sixth was rejected, with its best candidate at 829.48 ms. All six wrong-backing and six duplicate-occurrence cases rejected, but **5/6 no-added-backing vocal pairs were falsely accepted**. These are recordings, not a claim of zero microphone bleed. Reject this specific separator-plus-matcher, not all separation. Do not time the production covers or change acceptance thresholds with this candidate. `E115-model-run.json`: 24 decisions, 16.45 s / 550.70 MiB peak host worker. No Android inference, no playback change, mixed output not verified.

**E116b — complete file-to-analysis binding.** Before the run, required all six manifest source hashes and all cached PCM sizes and hashes to match a new end-to-end decode and the original E97 input digests. Ran Miku and Riona first; deliberately swapping those same-length files failed identity. The compressed-timeline check rejected a missing, duplicated and reordered packet and allowed a legal short last packet. All six complete decoded stereo tracks were bit-identical to the samples used for analysis. Their 8099/8099/8103/8105/8110/8099 AAC packets started at zero and remained contiguous. In each file the final packet end, declared audio duration and full decoded sample-frame count matched. Thus neither a stale host analysis copy nor an encoded timestamp jump explains these measurements. This is not a musical-offset test, Android playback result or capture. `E116b-PROTOCOL.md`, `whole_audio_binding.py`, `E116b-source-chain.json`: 6.61 s, Python peak 23.95 MiB excluding FFmpeg children. No temporary audio written.

**E115 secondary read-only comparison.** A reviewer joined the 24 model decisions to the prior KUIELab rows; the lead reproduced the counts. Requiring both to admit with times within 2 ms preserved only **2/6** backing positives, and still falsely admitted **4/6** vocal-only pairs. Wrong-backing and duplicate occurrences remained rejected. Two vocal-only times agreed exactly. Agreement between these two estimators is not independent evidence of an instrument. No new inference. Do not tighten the same agreement threshold or use it for Apply.

**A55 queue continuity:** at 18:20 the original worker had no live process or session. It had recorded only the deferred E99 preflight, with no E90 attempt, boot or capture evidence; its exact exit time is unknown. A replacement obtained an empty, healthy host ADB inventory and resumed **only the unstarted** device work, preserving the original 21:00 time limit, headroom checks and all existing evidence. Queue startup is not a device test. See `resumed-quiet-recovered.json`.

## E117 — labeled drum events as a coarse witness; preflight only

Unlike separating the recording and correlating the remaining waveform, this test reads a sequence of five instrument labels from the raw mix. The [ADTOF authors](https://github.com/MZehren/ADTOF) and [ONNX exporter](https://huggingface.co/thebluescreen/adtof-drums-onnx/blob/d0e809bb1c1b6fe8a4a00c576852117a0636ab5a/README.md) specify noncommercial licensing; isolated research only, no shipping recommendation. The 2,171,762-byte graph matches the published SHA-256. Before opening the raw fixtures, the first artificial check caught a 10 ms bias from taking the earliest of three tied bins. Ranking ties by exact same-class hits fixed the check without changing the requirement. Synthetic exact placement, duplicate, empty, single-class and two-to-one controls all pass. The first model preflight deferred for host headroom; downloading the graph and exercising the symbolic checker are not model inference, and a 100 Hz label stream cannot establish the mandatory 2 ms final timing. Preparation time and peak memory were not measured. See private `E117-PROTOCOL.md` and `drum_event_probe.py`. Do not apply any offsets.

**E117 actual CPU trial, first five regions:** genuine backing at 700 ms admitted in regions 0/1/2; region 3 nominated 700 ms but was correctly withheld under the frozen score and margin, and region 4 supplied only five primary events. All 15 wrong-backing, vocal-only and repeated-passage decisions rejected. These are five calibrated fixture regions, not five of the six real covers. The host/device-priority check stopped the run before region 5. `E117-results.json` is immutable: 7.45 s after setup, peak process 117.02 MiB. This exact candidate already cannot meet all-positive acceptance; finish only the missing region for a complete comparison. No full-resolution timing passed, and no A55 capture was involved.

**E117 completed.** Only region 5 was processed in the continuation; its primary contained three detected hits, and no offset was accepted. Original receipt hash and all 20 old decisions were preserved. Frozen total: **3/6 true backing pairs accepted at 700 ms, 18/18 negatives rejected**. In two sections with insufficient primary evidence the detector could not admit any destination, so those rejections by themselves say little about specificity. Stop this candidate as a complete matcher. Last four decisions: `E117-final-region.json`, 1.19 s after setup / 117.55 MiB peak. Before pursuing another drum detector, test whether the same real backing produces sufficient hits and unique placements when the known fixture singer is removed from one or both sides. No offsets applied.

## E118 — two passages lack sufficient detected drum evidence even without the singer

All six original E117 full-mixture results reproduced exactly. Subtracting the known fixture voice on both sides recovered backing with maximum relative RMS discrepancy below 3.3e-7; no estimate or proposed timing was moved. Region 3 changed from rejection to a correct clean/clean match, but removing the voice from only one side did not rescue it. Regions 4 and 5 **still failed**, with only four and five primary hits in the clean four-second windows. Overall, full/full admitted 3/6, clean/clean admitted 4/6. Clean/wrong backing and clean/silence each rejected 6/6. This falsifies the claim that the singer alone explains the three misses. It does not establish that the actual passages contain no percussion. A detector can use these events where informative, but they are neither universal nor a millisecond reference. No new production or device claim. `E118-PROTOCOL.md`, `drum_oracle.py`, `E118-drum-ablation.json`: 6.12 s, 103.24 MiB peak worker. No stems retained.

## E119 — a drum attack's time is not a clean recording of that drum

Private host test. E117 stored counts rather than attack times, so the exact model inferred attacks again from each actual full mixture, including modified targets. The coarse witness selected drum classes; the fine judge searched the original waveforms around six physically distinct attacks, across **all** full-passage placements. Compared original and counterfactual ±177-sample backing changes with equal and opposite vocal changes, in both directions. The fine judge found the planted non-grid signal in white noise in both directions and under common translation; a duplicate destination and corrupted attack patches both rejected. No isolated singer entered either estimator. Separately retained test sources were used only to generate challenges and verify ground truth.

Of 36 conditions (six regions, three shifts, two directions), 16 passed the drum-only coarse screen; **none passed the fine test**. On the three admitted unmodified forward pairs the best native-waveform lags were 981.995, 980 and 980 ms: at or near the singer's 980 ms, not the backing's 700 ms. The independent coarse constraint correctly withheld all three. The non-grid tests did not recover trustworthy instrumental timing. Do not narrow the fine search to conceal this stronger competitor. These 36 conditions are related, not distinct recordings. No new wrong-chord or real-cover result from this failed candidate. `E119-PROTOCOL.md`, `fine_drum_clock.py`, six `E119-region-*.json` receipts. 5.41 s over the six measured region blocks excluding shared setup and synthetic controls, peak process 171.61 MiB. No app change or capture.

## E120 — the strong duplicate-singer clock from the fixture was not observed on the covers

Miku→Riona first, then each remaining original against Miku. Before reading the independent E97 timings, searched both directions in eight fixed contexts per pair, using the original full-band stereo mean and every sample in ±15 s. On controls the same search recovered a ±4.014 ms planted difference and the fixture's known competing 980 ms singer (score .948), and rejected a duplicate and silence. On the original recordings **0/40** contexts produced a qualified two-way raw clock; none qualified even in just one direction. The best forward score for Riona was .334 versus the frozen .45 floor. There was therefore no admissible raw rival to compare with the four independently qualified Riona backing contexts, nor with the four for Morisray. This does not establish absence of backing, singing, or delay. It rules out using this particular method to subtract a presumed rival on these recordings. Stop the speculative subtraction branch; do not label a weak peak as a singer, and do not change player offsets. Private `E120-PROTOCOL.md`, `raw_rival_audit.py`, five `E120-raw-*.json` receipts and `E120-compared.json`: 17.69 s across five measured blocks, peak worker 257.9 MiB. No Android observation, no media written.

## E121 — digital silence in the actual app-only Miku/Riona recordings

New, offline comparison of two archived A55 native-engine recordings with the same source pair: normal observed 1.22.20 versus the diagnostic with companion speed held at its selected rate. Verified both recording and service-trace hashes, UID, format and sample counts. Counted contiguous runs of digital zero at least 20 ms long; the streaming counter passed cross-block, endpoint, negative-sample and one-sample-short controls. In the same nominal 18–60 s recording window, normal had **0** such gaps; the held run had **86**, totaling **2.59 s**. Across the entire WAV there were 2 and 102. Both have a roughly 46 ms all-zero interval shortly after the nominal Apply bracket; neither overlaps that bracket. The 4096-sample capture helper logs START/DONE but no AudioRecord frame timestamps. Total PCM duration differs from logged span by −7.26 ms and +1.62 ms; those are endpoint discrepancies, not bounds on local error. Keep normal speed control. These are not identical execution conditions or qualified post-volume recordings. We cannot assign a captured gap to a particular button, voice, rate command, speaker or version today. Private `E121-PROTOCOL.md`, `paired_capture_gaps.py`, `E121-scoped-pair-gaps.json`; 0.30 s measured analysis, 36.53 MiB process peak. No audio copied or app changed.

**E90a device result and handoff:** the resumed worker actually booted the disposable A55 in 74.14 s with the GPU unchanged and confirmed the pinned 1.22.50 APK and staged 441 Hz WAV hashes. Library did not expose one uniquely selectable test tone after the filter; two “Scan again” controls were present. Stopped before projection or recording permission; this is not an audio result. The app hash was preserved and the guest exited. E90b was not attempted. 159.92 s, 95.04 MiB host worker (not emulator RAM). Keep `E90a-device.json`, boot log, and `resumed-quiet-stop.json`. Do not repeat the recorder loop. The independent, already prepared E92b normal-button test can use the freed device when the existing host headroom checks pass; its last start is 20:25 Taipei, before the original 21:00 stop.

**E121b source control:** verified the direct-decode PCM hashes for all six originals against E116b and scanned each whole original, preserving every qualifying interval. During the common 18–60 s capture interval, checked the complete source ranges covered by both running players plus 2 s of margin. Neither the Miku nor Riona original contains even one 20 ms digital-zero run in either relevant source range, in stereo or in the conservative mono-fold test. This rules out simply copying a silent passage from either source as the explanation for the held capture's 86 holes. Of those holes, 81 have lengths exactly divisible by 1,024 samples. Several layers process blocks; these data cannot identify which layer produced the gaps or establish an acoustic offset. Do not disable speed correction, assume a dropout in current releases or compensate by seeking. `E121b-PROTOCOL.md`, `source_gap_control.py`, `E121b-source-gaps.json`. 0.52 s measured, peak worker 68.72 MiB. No new capture.

**E92b device result supersedes the pending status, not the original E92 preflight failure.** Ordinary Stack → Align by sound → Review → Apply on the A55, with the exact 1.22.50/code371 artifact (`6d35cc4e824574eeb8fc7f9537e808971d6670637d09ac57a19535bb1363c073`). Verified the six source hashes. Miku + Riona Review appeared in 2.594 s; all six in 2.719 s (pre-existing cache; not cold scan times). Miku remained primary. In the manual editor the actual post-Apply values were Riona +0.650 ms, unc +83.216 ms, Forte/Yoshino/Morisray zero after rejection. Earlier/Later/Earlier changed Riona to +1.650/+0.650/+1.650 ms. Confirmed the manual Apply, saved the six-track Stack, force-stopped and reopened the app, reloaded the preset and checked all five offsets again. All persisted; Miku was still the primary. This verifies these buttons, not acoustic timing, seeking or looping. One post-reload app PSS observation was 42,280 KiB, **not peak RAM**. 414.38 s including setup/UI/restoration; owned read-only guest exited. `E92b-a55.json` SHA-256 `c7e7420b1113c9d02ff075e6430bd30df94eb1ccc38ce41ced402ebe46268f06`. E100's private precondition now binds this exact passing receipt and the unchanged E92 failure; no scan/acceptance rules changed.

## E122 — a non-manual Morisray seed exists in the archive

Correction to E101: its manually supplied +20 ms seed was not the only previously tested starting point. A pre-E97 private test combined the measured Miku→Riona and Riona→Morisray mappings, then refined Miku→Morisray directly. Recomputed the exact scale/intercept composition from the archive, and compared all its named outputs against all eight E97 contexts without fitting. Only four contexts had qualified independent backing measurements. The bridge alone passed 1/4 (worst 2.486 ms); the stored direct mono refinement passed 4/4 (worst 1.948 ms); the side refinement passed 4/4 (worst 1.513 ms). The experiment source explicitly chose this route. It did not use the artist instrumental or +20 ms to estimate these maps, but the three full mixes are not an independent test of instrument identity. Earlier shared-vocal and repeated-section controls still apply, and there are no qualified early contexts. Do not set a Morisray offset in the app. `E122-PROTOCOL.md`, `archived_moris_bridge.py`, `E122-archived-bridge.json`: 0.002 s, 21.50 MiB; the initial parser stopped on E97's explicit missing values, then checked all eight against E101. No media or model run.

## E123 — cannot tell whether Miku time advanced through an individual held-rate gap

The most isolated interior hole in E121 was 1,024 samples, at 38.638005–38.661224 s. The old 32 s source template crossed the hole, so it could not independently establish what either side did. Before examining the held recording, tested two disjoint 100 ms Miku queries on each side of planted insert, overwrite and excision intervals in a constructed real-source mix and in the actual normal pair recording. The frozen score/margin and paired-position tests withheld all six edited controls. The same pre-gap window was ambiguous even in the known mixture (margin about .07, minimum .13); Riona-only, duplicate and silence all abstained. Therefore **no interpretation of the held WAV** from this method. Do not assert that the singer paused, that lost samples moved Riona, or that the app caused the hole. `E123-PROTOCOL.md`, `one_gap_clock.py`, `E123-one-gap-clock.json`: 1.00 s, 148.98 MiB peak. These IDs add no device or positive output gate.

## E124 — blind drum check on the actual original pair; incomplete across six

Used the frozen, five-class E117 drum detector on original Miku and Riona stereo mixes, with identical 4 s tiles and 2 s context at each end. The original signed-offset, competing-placement, single-class and empty controls passed; new signed global-origin and incomplete-search controls passed. No backing reference, singer timing, saved offset or E122 seed entered inference or search. Of eight fixed sections, **82 s and 118 s** qualified both directions, each at **0 ms on the 10 ms event grid**. Five other searches did not qualify both ways; 174 s did not have the full ±15 s rival range. This is backing-pattern support, not millisecond accuracy, song-wide evidence or an audio-output check. The raw E92b Riona setting of +0.650 ms is below this test's resolving power.

As of 20:57 Taipei, only the pair had a blind-result receipt. Partial feature blocks are resumable and contain no audio. No result on four other companions, no comparison to the Morisray map. Evidence: private `E124-PROTOCOL.md`, `real_drum_witness.py`, `E124-hits-0.json`, `E124-hits-1.json`, `E124-blind-1.json`; per-take inference time and peak process memory in those receipts are host measurements. The separate E100 observer has a window-start receipt but no attempt, boot or device result; its last permissible start was 20:20. No six-track cold-time or peak-RAM claim. The requested mixed output remains **not verified**. Production and exact APK unchanged; nothing pushed or merged.

**End-of-window handoff, November 26:** no running A55 or E100 worker at final check; 637 MiB of host RAM available, below the existing capacity gates. The final bounded E124 resume found no direct worker and yielded without inference. Completed E124 Miku/Riona inference took 9.27/10.10 s; blind search 0.68 s, maximum worker 110.84 MiB, host only. No device job is waiting to run after the cutoff.

| Original take | Actual sound Apply on 1.22.50 | Worst independently measured backing discrepancy of the applied map | Verified contribution to audible mix |
|---|---|---|---|
| Miku | Primary reference | Not applicable | No |
| Riona | +0.650 ms | About 1.013 ms upper bound, four qualified contexts only; not whole song | No |
| unc | +83.216 ms | Unknown; no jointly qualified reference contexts | No |
| Forte | 0 retained; no consistent map | Unknown | No |
| Yoshino | 0 retained; no consistent map | Unknown | No |
| Morisray | 0 retained; no consistent map | 29.479 ms in four qualified contexts; E122's better maps were not applied | No |

**Next experiment:** fix the *fixture entry* failure before another recorder trial. Use the normal Library scan/picker to establish exactly one readable synthetic title, actual Greater Art playback of that title and its MediaSession identity before requesting any capture permission. If that setup succeeds, run the existing one-source-present, other-source-absent and other-UID exclusion controls, in each stereo channel. That alone does not prove audible gain: the original gain and timing gates must still pass before an actual six-track contribution test. Do not switch to a microphone, another app, forced offsets, new speed policy or a relaxed threshold.

## E124 completed — coarse drum placements on all six original mixes (November 27)

Resumed the unchanged frozen E124 job from its feature cache. No backing reference, vocalist reference or proposed offset was provided. All five companion result files were saved before comparing the Morisray maps. Relative to Miku, signed forward/backward drum clocks agreed in both directions: Riona **0 ms at 82 and 118 s**; unc **+80 ms at 118 s**; Forte **+70 ms at 118 s**; Yoshino **+10 ms at 82 s**; Morisray **+30 ms at 82 and 118 s**. Only the last pair tests E122's bridge: zero was outside both 20 ms windows; all three previously recorded bridge/refinement maps were compatible. This coarse clock cannot distinguish those three from each other, certify ±2 ms, prove who is audible or cover the entire song. In particular, do not export the single Forte/Yoshino windows as song-wide offsets. Reuse the saved five drum-class event streams. `E124-coarse-report.json`, five `E124-blind-*.json`; 116.26 cumulative seconds across original and resumed inference, 2.77 s paired matching, peak measured host process 112.70 MiB. No audio or production changes.

## E125 — verify the test input reaches playback before any recording permission

The exact-version Library QA previously used Playlists → All songs, the top-bar **content description** for Scan again, and a title inside the row containing Actions. E90a did none of these. It staged a hash-verified WAV in the Downloads root and failed before checking the media session. Its saved labels cannot distinguish stale Library data from a filtered list or an ambiguous selector. In addition, ran the exact archived E90 session predicate on the saved Android dump shape: it falsely accepted the near-match E83Tone4419.wav for E83Tone441. The E125 private gate requires the exact file title and an active PLAYING session under the expected package, UID and PID. It passed the archived row and session positives and rejected filter/dock lookalikes, duplicate/disabled rows, wrong-title/wrong-process/other-app, inactive, paused and split records. 0.031 s, 27.02 MiB host worker. Separate device entry-only trial: no recording, grants, helper installs or app modifications. The first capacity check expired on a transient memory drop before any ADB boot. The retry preserves the original bounded 15-minute preflight window and rechecks memory at launch. See `E125-PROTOCOL.md`, `fixture_entry.py` and window receipts. This is not recorder qualification.

## E126 — all five companion comparisons challenged against every complete passage

E124 considered alternate placements within ±15 seconds; a repeated chorus could lie farther away. Before examining the remote scores, challenged the full-song check with a planted signed ±70 ms shift and an exact twin 60 seconds later. The old local check accepted the twin, the global check rejected it. Replayed all 40 frozen local results exactly. Then searched each complete possible 4 s placement in both directions on the six **original** drum event streams, including the final section excluded from the local test. All seven E124 two-way supporting contexts listed above survived the distant-rival search. No additional context qualified. For example, at Riona 105 s the strongest forward placement was 77.61 s early and the reverse was 52.64 s late; both were correctly withheld. This rules out a stronger remote same-class drum candidate in those seven contexts under this rule, not every musical ambiguity. No increase in timing resolution; no recorder evidence. `E126-PROTOCOL.md`, `global_drum_veto.py`, five `E126-global-*.json`. Aggregate 13.50 s matching, peak worker 31.50 MiB. Mobile source remains 3b71a2a5; no thresholds changed.

## E127 — choose new drum sections from Miku alone; no companion-guided retries

Selected two distinct four-second queries in each third using only Miku's event self-uniqueness. Froze 14, 42, 74, 94, 150 and 130 seconds before opening the five companions. At the unchanged E126 full-song, two-direction gates, Riona, unc, Forte and Yoshino had no joint nominations in these six. Morisray qualified at 14 and 150 seconds, +30 ms in both (signed reverse −30 ms). Combined with E126's 82 and 118 seconds, this spreads the same **10 ms grid** timing across the beginning, middle and end. E127 alone did not qualify any take at six of six queries, and the grid does not prove 2 ms accuracy. Retain the four coarse observations for a separate instrument-only time check; do not update the player. Source 3b71a2a5, same six hash-bound E124 event sets. Primary selection 2.71 s, five companion checks 10.98 s; worker peak 31.48 MiB. Private receipts: `E127-PROTOCOL.md`, `E127-primary-selection.json`, `E127-take-{1..5}.json`. No emulator or mix result in this experiment.

**E125 bounded device preflight outcome:** the original 15-minute window elapsed. No eligible A55 launch: `E125-preflight-resumed-stop.json` records attempted=false. No device settings, grants, output or recorder results. A shared desktop/device recording is not a substitute.

## E128 — test the frozen drum offset against separate instrumental audio

Before opening any of the new instrumental placements, froze +30 ms (Morisray only) from the four E126–127 drum witnesses; no other take met the coarse three-thirds nomination. Predeclared six 12 s intervals starting at 16, 40, 64, 92, 128 and 174 s, none overlapping the four fit windows; some overlap older reference investigations on this same song. Reproduced the old 118 s per-take reference result on all six original hashes. Miku and Riona both qualified at 128 and 174, respectively +0.000 and +0.998 ms between them. Morisray minus Miku in the same two windows was +28.481 and +29.478 ms (errors 1.519 and 0.522 ms versus +30). At 92 s Morisray alone passed but Miku did not, so no relative time there. No joint times for unc, Forte or Yoshino. These are two of six measurable sections, **not** 6/6 or proof of a constant over the song. No result is assigned zero error when the reference failed. Keep production unchanged. Exact inputs, frozen rules and per-take results: `disjoint_referee.py`, `E128-PROTOCOL.md`, `E128-frozen.json`, `E128-take-{0..5}.json`, `E128-results.json`. 61.34 s and 231.75 MiB host peak. No mixed-output result.

## E129–130 — test whether a drum detector can measure a 4 ms change without returning to the singer's waveform

Used the same graph and unchanged original event-admission rule, but sampled **the drum-class response**, not the input waveform, on five input origins spaced about 2 ms apart. Require independent physical hits, two classes, agreement of both time halves and both directions. Test an identical signal and the real E117 fixture with backing at +700 ms and a stronger singer at +980 ms; move backing ±177 samples (4.014 ms) while moving the singer oppositely. Model knows neither displacement. The first fixture passed all three mixed cases and three identical controls within 0.023 ms, forward and reverse. E129: 6.98 s, 103.88 MiB worker peak.

Extended without changing the predictor. Replayed all numeric fixture-zero results exactly. Across six calibration regions: **8/18 mixed positive cases passed**, all eight accepted times within 2 ms; the remaining ten abstained. Only 7/18 identical-signal controls qualified. All 18 original wrong-music, vocals-only and duplicated-passage controls rejected at the unchanged coarse gate. No evidence for confidently moving six real takes. This is a useful conditional timing measurement, not a replacement for the production engine: its coverage is poor, and even identical clips can fail. Do not treat the grid spacing as accuracy. Private receipts: `E129-PROTOCOL.md`, `sampled_drum_clock.py`, `E129-grid.json`, `E130-PROTOCOL.md`, `phase_grid_suite.py`, `E130-region-{0..5}.json`, `E130-results.json`. E130: 39.08 s, 103.95 MiB host peak. Same revision; no model installed in Android and no real mixed audio tested.

**E130 failure attribution:** all 10 missed full-mix cases and all 11 missed identical-clip cases already failed at least one original coarse direction. None was rejected solely by the five-origin estimator. Worst error among the eight accepted mixed cases was 1.010 ms in either direction. This isolates the tested calibration coverage loss; it does not prove that fine estimates on singers in the real song are correct. Existing E117 weights are for private analysis, not approved for redistribution.

## E131 — can the independent instrumental checker verify the early music when the lead is absent?

Predeclared causal control on the E128 referee, not a matcher/application change. Delayed the full original instrumental by 177 native samples (+4.014 ms), with no singer at first. The unchanged E97/E128 checks, including full-song rival search, identified **all 6/6** early/middle/late test passages at +3.991 ms (0.023 ms error). The alternate stereo-side decode matched the direct decode exactly in its 12 s calibration. Added an independently labeled stereo vocal at a different clock and at half the backing's whole-song *side-channel RMS*: only the 92 s and 128 s starts still passed, at the right time. At twice that RMS no section passed. Vocal alone: **0/6 false matches**. Crucially, this shows that vocal interference *can* hide an otherwise identifiable backing from this referee, not that the original vocalist alone caused every unqualified passage. Actual gain, per-tile measurements and failure reasons in `E131-{clean,half,double,voice-only}.json`, code `referee_dose.py`, rules `E131-PROTOCOL.md`. Same mobile revision, local source hashes; 38.95 s/227.43 MiB peak host worker. Source stream fixture was temporary and removed. No change to the app, device, or audio-output verdict.

**E128 archived-map crosscheck:** evaluated the pre-existing E97 Riona host affine map and all three pre-existing E122 Morisray maps (no refit) at the two new jointly qualified interval midpoints, including Miku's own instrumental displacement. Absolute Riona errors: 1.0543/0.1951 ms at the 128/174 s starts. Morisray: bridge 2.5059/2.5792 ms; mono-refined 1.9675/**2.0408 ms**; side-refined 1.5331/1.6064 ms. Thus the mono model which passed the four old measurements misses one additional interval at the unchanged 2 ms gate. Do not round it down or crown a winner from two overlapping late portions. Calculation used only `E97-results.json`, `E122-archived-bridge.json`, `E128-take-0.json` and `E128-results.json`.

## E132 — research-only alternate detector; compatibility and inference are separate checks

E130 found the original drum-pattern gate was the coverage bottleneck. Pinned the 47,610,914-byte Dettato CPU drum-only ONNX export, commit 26a42db7ef1bdbfe600a45341d5b80396ca72dbb, SHA-256 3bb7679ab3993c4093d3076c682b14ffff0814fd1c66c57f5aec5214762e8e06, against public LFS metadata. [Author license and limitations](https://github.com/kobimusic/dettato#licence); [export interface](https://huggingface.co/fpp-ableton/dettato-onnx). Source/weight license does not erase the noted training-data terms. Local ONNX validation: IR 8, standard opset 17, 2,075 top-level nodes, no external weights or custom operators. CPU session initialized, but low host memory stopped the initial run **before fixture 0**. No Android dependency or evidence of timing accuracy from the model's 20 ms grid. `E132-PROTOCOL.md`, `acquire_class_graph.py`, `kit_witness.py`. An independent one-shot, half-hour fixture window gives A55 priority; read actual result files before claiming any inference. The separate one-hour E100 fresh-identity cold-scan window uses the unchanged exact-version device driver and starts only after three eligible memory samples; its start receipt is not a device result.

**E132 scheduled trial outcome:** host RAM briefly permitted the outer launch, then fell below the in-process inference threshold. Graph and peak-picker checks ran; no fixture region or offset was produced. The runner exits normally when it yields to the host: code 0 here is **not** a benchmark pass. See `E132-host-window-stop.json`; require real per-region receipts. Keep the hash-verified graph for reuse, not a repeat download.

**E132 completed (November 27):** validated the identical pinned graph in a separate process (139.29 MiB peak), then let the inference worker reuse the validation bound to that file and the exact driver digest. Preserved CPU, classifier, selectors and pass rules. Actually ran all 24 fixture cases in `E132-region-{0..5}.json`: **1/6** genuine backing cases passed forward (fixture 1 at +710 ms, not sample-accurate), **18/18** wrong music, voice only and duplicate controls rejected. Original detector on the same inputs: **3/6 and 18/18**. Five genuine rejections are not successful alignment. GM lanes are MIDI keys, not automatically distinct drum families; forward results are not reciprocal timing proof. Across six regions: 392.13 s, peak 231.57 MiB host worker. Do not install in the app or run the real six through this failed candidate; actual mix unverified. Keep `E132-standalone-validation.json`, `E132-results.json` and the per-region receipts. No Android build or change.

## E133 — prevent a false stereo isolation pass; bind each tone to its actual player

The historical E107 CLI printed a failed per-channel check without failing the process. In the new private device driver, require BOTH the historical unchanged averaged score and a positive E107 check on each stereo channel, including on read-back after permission restoration. Preserve E90 capture service/marker/witness requirements. Use the E125 checked Library flow, exact synthetic title and the same PLAYING owner UID/PID; verify source immediately before and after capture, then hash and read both native PCM and the exact five-second prefix. The 733 Hz case cannot run without a fully verified separate 441 Hz case. This distinguishes wrong-source playback and one-sided audible contamination from a clean result.

Host checks passed: both healthy tones, wrong tone, absent or silent target, opposite-polarity external leak even though averaging passes, changed prefix, changed native hash, wrong session UID, short independent witness coverage and missing permission restoration. No actual audio capture implied. Temporary synthetic test files removed; 0.624 s, 135.82 MiB peak. Source revision 3b71a2a5. See `E133-PROTOCOL.md`, `uid_tone_entry.py`, `uid_fixture_capture_v2.py`, `E133-host-controls.json`. The private one-shot device queue waits until the earlier cold run ends, refuses other devices, keeps the installed 1.22.50 bytes and does not retry on a failed condition. Its start receipt does not show that Android ran or either tone passed. Gain and timing remain distinct gates.

## E134 — test cancellation of instrument-correlated stereo-side content in a two-file sum

In the two E128 jointly qualified 12-second passages (128/174 s starts), tested Miku–Riona first, then the remaining companions wherever qualified. Used unsubstituted native source samples at zero, retained affine map (midpoint per half), E128 drum constant if any, and the independent instrumental time as a judge only; no new time was fitted. In both halves of both sections, the retained Riona time reduced coherent stereo-side backing in 60–250 Hz to **15.4–17.4 dB below** its equal-phase upper bound, versus **5.6–6.4 dB below** at zero. Higher bands did not react uniformly. This is frequency-selective interference in an equal-gain side-channel source model. The corresponding component could be tiny in stereo; it does **not** establish an audible bass defect, a new correct Riona offset, or Android output. Morisray +30 ms did not improve any predeclared band by >=3 dB across both halves of either passage; individual bands reacted differently. No qualified pair for unc, Forte or Yoshino. Controls correctly detected inverted/shared sources, a planted signed delay, a half-only change and an unrelated source. `E134-PROTOCOL.md`, `backing_sum.py`, `E134-source-sum.json`. 1.66 s / 123.74 MiB host worker; no APK/media edits. Follow with actual left/right source-sum power before attaching perceptual meaning to the side-channel measurement.

## E135 — measure the complete left/right source sum; do not mistake side attenuation for total bass loss

Froze exactly the E134 windows, original stereo inputs, signed sample displacements and bands. Compared equal-gain floating-point sums at native resolution, including the vocals, and verified every full stereo band power independently as mid power plus side power. On Miku–Riona the side accounted for only **3.89–9.80%** of the zero-offset total power in 60–250 Hz. The retained source map versus zero reduced total stereo power there by **1.31/0.58 dB** in the two 128 s halves and **2.21/2.57 dB** in the two 174 s halves. No setting produced the predeclared sustained 3 dB total-level change in any tested band of either song pair. Thus E134 did not demonstrate a 15 dB loss of bass in stereo, and neither finding justifies changing Riona's time. The source sums are not device audio, and broad band power does not rule out audible narrow-band timbre, transient, gain or runtime-clock defects. Center-dominated, side-dominated, opposite-phase and single-channel controls passed. `E135-PROTOCOL.md`, `full_stereo_sum.py`, `E135-stereo-source.json`. 1.27 s / 125.47 MiB host worker; same source revision and no app change.

## E136 — the complete recording did not resolve Miku's center/side disagreement

Checked all 11 predetermined E106 artist backing excerpts against every full-rate start in Miku and unc, rather than just the local ±15 s. The old synthetic checks passed; a deliberately duplicated hit outside the old search radius correctly changed a local pass into a global rejection. Independent dense calculation agreed with chunked scoring. Both source time and web-download provenance are unchanged. See `E136-PROTOCOL.md`, `whole_take_tiles.py`, `E136-results.json` in the private lab. Host worker: 11.00 s / 163.65 MiB; source revision 3b71a2a5.

unc had 10/11 eligible global placements, all at artist +152.971 ms. Miku had 4/11. In the three jointly eligible **same-passage** events, center-derived unc minus Miku was +75.58 to +76.37 ms. The unchanged app map predicts +83.08 to +83.11 ms there (absolute differences 6.74–7.51 ms). At the fourth, Miku's single-tile best hit was in a *different passage 30.21 seconds earlier* despite passing the numerical score and rival margin. Do not count that as a shared musical event or treat the three remaining center peaks as an offset to apply. Two adjacent notes disagree with the qualified Miku 12-second side clock even after whole-file search; cannot attribute that disagreement to search radius alone. These were historical disputed sections, not newly held-out material. Preserve unc's prior timing and every old rejection. No change to playback or quality; not Android mix evidence.

## E137 — would a perfect detector of singing breaks solve the calibration fixtures?

Before installing anything, measured every legal 250 ms window of the six original +700 ms backing/+980 ms voice examples. Used the known voice and instrumental **only as an oracle** and checked that the two separately recovered backings agreed at the original 1e−5 relative RMS threshold. Each fixture contained 10–24 disjoint windows with active backing, but **zero of the six** had any window with the vocal energy at least 20 dB below the backing in both inputs. Even the primary alone had none. Five companions had one opportunity each, which did not help the paired test. The tighter −40 dB check also found none. Controls for disjoint pauses, a single exactly fitting common window, silence, amplitude scaling and a direct exhaustive comparison passed. These figures apply to the six synthetic traps, not the six commercial takes. Singing-break selection can be an optional aid elsewhere but cannot replace matching instruments underneath an active singer here. No need to install a singing-activity detector to establish that limit. `E137-PROTOCOL.md`, `quiet_backing_opportunity.py`, `E137-results.json`; source 3b71a2a5, 0.32 s computation / 116.83 MiB host worker, including neither interpreter startup nor Android. No mixed-output claim.

**A55 cold-test window, November 27, 15:41 Taipei:** the running observer reached its one-hour limit without launching the emulator. Peak available physical RAM was 1.935 GiB (threshold 2 GiB; three consecutive readings required). The observer exited cleanly; no cold scan, A55 peak RAM, audio or app change resulted. See `E100-Nov27-stop.json`. The separate bounded E133 recording-isolation queue is not proof of an attempted capture.

## E138 — reverse search catches the 30-second false match, not a reliable Riona time

Took every eligible 250 ms E136-style instrumental match and searched for that original cover excerpt against the *entire* clean reference. The wrong Miku hit 30.21 s earlier pointed back to a different artist passage **79.84 s earlier** than the query, rather than returning. Valid planted music returned, outside music/voice and duplicates failed, and a deliberately relocated unique snippet returned despite being structurally wrong: reciprocity is a veto, not proof. The 11 preselected tiles per take produced eligible forward/returned counts: Miku 4/3, Riona 5/4, unc 10/10, Forte 0/0, Yoshino 1/0, Morisray 9/9. Miku/Riona first, then all other sources; same hashes, E136 previous Miku and unc forward scores independently reproduced. In 3 jointly returning tiles Riona minus Miku was −3.79, +34.92 and −4.08 ms. The first two events are adjacent. E114 already showed these times did not transfer to the surrounding audio. Do not select a convenient number or call any a runtime error. No whole-song or mobile timing proposal. `E138-PROTOCOL.md`, `return_to_passage.py`, `E138-results.json`: 71.80 s, 195.02 MiB host worker, FFmpeg not included; Android 3b71a2a5 unchanged.

## E139 — skipping promotion alone leaves a stale-clock failure on paused loop restart

Extended the earlier private E109 check to use the *actual* source functions for explicit seek, pause, play, gate arming/opening, native primary EOF and Media3 seek acknowledgment. With Loop on, at the 12 s end of P and a 30 s companion C, original and duration-only versions both silently select C on explicit seek. Preventing seek promotion only while looping solves that route, including Sleep; but when playing from the paused endpoint with an unacknowledged zero seek, the old main position is still 12000. The start gate then parks the companions at 12000 although the main seek requested 0. Preserving a previously established restart target of 0 when parking and arming the gate avoids that error. This second failure is reproduced under controlled delayed acknowledgment, not observed on a physical device.

Passed out of 13 distinct new scenarios: original 5, duration-only 6, no-promotion 12, no-promotion plus retained restart target **13**. Includes unknown primary length, manual selection of the other primary, playing/paused seeks, genuine seek acknowledgment, and Loop-off promotion and unsuccessful rebase fallback. E109's earlier callback/ticker tests remain separately recorded, not counted again. Production and the optimized APK remain unchanged. The fake player tests dispatch and commanded lane positions, not audio/gain, decoder ordering on A55, or six audible voices. `E139-PROTOCOL.md`, `seek_boundary_trial.py`, `seek_boundary.kt.in`, `E139-jvm.json`: 10.02 s, Kotlin compiler peak 332.05 MiB, test JVM peak 52.20 MiB. Temporary compiler outputs removed. Mixed output not verified.

**A55 capture window, November 27, 16:01 Taipei:** E133's process finished after its allowed wait; `E133-queue-stop.json` says no stable RAM window and contains zero attempted stages. No guest, audio capture, permission change, 441 Hz result or 733 Hz result. Do not restart the same recorder loop or take its zero exit code as success.

**Distinct source route to screen, not an implementation or a device result:** earlier E91 tested separated bass **waveforms** and E110 tested whole-mix chroma. A bass-specific note sequence tested jointly with an independent percussion clock could survive transposition without matching the singer's melody. First check on isolation/known-source controls if there are enough distinctive bass note changes to tell the real passage from its repeat, and whether a shared solo voice gets misclassified. [The BassUNet authors](https://github.com/jakobabesser/bassunet) describe a jazz-bass transcription model; their [license](https://github.com/jakobabesser/bassunet/blob/master/LICENSE) explicitly restricts model and data files to CC BY-NC-SA 4.0. [Spotify Basic Pitch](https://github.com/spotify/basic-pitch) is instrument-agnostic, not an independent bass identity detector. Neither was installed, shipped, or measured in this review. Do not infer millisecond timing from the note pitch alone.

## E140 — bass notes were recognized, but the proposed transitions did not exist

Before any new model or original recording, checked an analysis-only low-band periodicity estimator on independently rendered notes in keys 0 and ±3. All three backing positives abstained: zero eligible note transitions even on the clean primary. The retained frame labels correctly found the successive notes, including 36, 41, 38 and 44, but left 4–7 unlabeled 10 ms frames around pitch changes; direct transitions required at most three intermediate frames. This failed the front-end gate before any MUSDB fixture or A55 run. Do not treat the empty negative results as specificity or widen the transition gate. Next, test whether *the two boundaries of an actually stable note* survive independently across recordings; that does not require bridging an unknown pitch. `E140-PROTOCOL.md`, `bass_note_clock.py`, `E140-results.json`. 0.248 s / 110.93 MiB host worker; no app change or mixed-output evidence.

## E141 — note identity survived the key change; one coarse boundary test still failed

Kept the exact E140 sample processing and tested each observed stable pitch interval independently, requiring both ends within one frame, no invented gap crossing and at least three distinct matching pitches. On independent clean renders the strongest placement was **+700 ms and the correct key in all three**. Unchanged key and +3 semitones passed 8/8 interior note intervals. At −3 semitones only 5/8 agreed on both ends (F1 .625 < .75): rejected. All four incorrect/ambiguous input controls rejected; additional same-onset/wrong-duration, duplicate and two-pitch event controls passed. **Do not promote the −3 result just because the best time happened to be right.** No real stem benchmark, original covers, Android recording or playback change. `E141-PROTOCOL.md`, `bass_plateau_clock.py`, `E141-results.json`. 0.289 s, 110.45 MiB host worker. Two note-marker methods have now failed; inspect actual start/end error against the generator's predetermined sample instants before proposing another.

**E142—measured label boundaries vs known note changes:** reproduced all three E141 placements. All eight interior note pitches matched the generator; none was absent or mislabeled. At −3, one note start shifted by −20 ms and two other note ends by −20 ms relative to the primary's measured edges despite identical generator times. Substituting exact starts alone restored 6/8, exact ends alone 7/8, both 8/8. Unchanged and +3 had 8/8 without substitution. The detector's “last stable frame” was typically 50–70 ms *before* the actual musical change. Do not infer precise onset time or move a singer using these pitch-stability timestamps. `E142-PROTOCOL.md`, `bass_boundary_oracle.py`, `E142-results.json`; 0.145 s / 99.25 MiB host. This diagnostic did not change the matcher, lower a threshold, or use device audio.

## E143 — bass waveform timing passed the clean rendering test but failed on real bass

Learned the neighboring pitches' local waveform shapes; required actual evidence of a change rather than moving the label thresholds. All original synthetic tests ran: independent key 0, −3 and +3 now each located +700 ms with 8/8 paired notes, excluding duplicates, wrong notes, a single pitch, silence and a 45 ms gap as applicable. Deliberately moving the backing by ±177 native samples exposed residual worst individual boundary error up to **3.11 ms** at −3, **2.34 ms** at +3, and **0.39 ms** in the same key. Coarse success did not meet ±2 ms across keys.

Then ran both arms on all twelve E99 stereo mixtures after checking the bytes and safe gain; added six shared-bass, shared-bass-and-drums/wrong-harmony and isolated-singer controls. Both raw and isolated-instrument arms admitted **0/4 genuine, 0/14 false**. The isolated bass supplied 0 and 1 usable interior note intervals in the two source excerpts; the raw arm supplied none. The isolated drum arm accepted the correct coarse time for only the second recording; in the first, a rival scored .909 against .955 for the candidate. The existing E99 *oracle waveform* comparison had 4/4 true and 8/8 false rejections on its original subset. It is not equivalent to retaining true instruments while requiring measurable note boundaries. Reject E143 as a replacement; do not run it on the six covers, ship weights, or revise any stored timing. `E143-PROTOCOL.md`, `bass_wave_change.py`, `E143-results.json`. 11.40 s / 226.93 MiB host worker (child FFmpeg not counted), temporary archive extracts removed. No A55 capture or app change.

## E144 — longer drum phrases select the correct coarse time, but local evidence still fails

Using the same raw 6 s E74 excerpts, built a continuous controlled program with original +700 ms instrumental and +980 ms shared-singer placement and checked sample identity before fresh model inference. Scored two disjoint 16 s queries, individual 4 s floors plus full-sequence search and reverse direction. Vector scores matched the original class-wise matcher at every tested position. Four bars that each repeated exactly at another time became unique when considered in order; a full duplicate and an altered middle failed. The two genuine raw mixture passages **both ranked +700 ms forward and −700 ms reverse** against every complete placement, but **neither qualified**. In the first, worst forward/reverse pieces scored .74627/.74510 below .75, despite good pooled margins. In the second, one primary piece had only one detected hit, another only five. All six wrong-backing, isolated-vocal and duplicate comparisons abstained. Original 4 s view closed on just the second positive, not both. These are two queries in one constructed program, not new independent recordings. Do not round up the score, drop the quiet section, or apply this method to the real six. The coarse clock hypothesis is useful for a candidate; it is not accurate and safe enough to apply without an independent instrumental witness. `E144-PROTOCOL.md`, `ordered_drum_passage.py`, `E144-results.json`, 5.83 s/299.03 MiB host worker; no APK, audio upload, or device change.
## E145 — selecting instrumental cells on one side does not identify the target by itself

Private host only, source `3b71a2a5`. `primary_tile_clock.py` scores the unchanged target waveform at every full placement using the primary's local time/frequency weights in the correlation and energy denominator. Bounds were fixed in `E145-PROTOCOL.md`; exact inputs, scores, runner-up margins and cost are in `E145-results.json`. Against the +700 ms backing / +980 ms singer, raw mixes chose the wrong clock in 6/6. Both true-primary and estimated-primary instrument masks recovered **5/6**, within 0.046 ms. On region 4 both nominated +965.805 ms and **rejected** it for insufficient uniqueness. Subtracting the known singer from both sides restored 6/6. With the same nonempty mixed-primary mask, each method rejected all 24 replacements (wrong backing, matched solo at +700, actual late singer at +980, full duplicate). However, for two matched solo recordings the estimated mask still selected 11–14% of cells and falsely accepted **6/6**. The clean-primary oracle had no instrumental cells on that test; its abstention does not prove detector performance. No held-out artist clock, device behavior or mixed audio verified. This is a diagnostic, not the original product gate. Cost: 10.97 s / 182.97 MiB peak host worker. Do not adopt it. Challenge the target-side masking assumption before changing the matcher.
## E146 — two independent masks recover the missing backing clock; singer identity still needs a separate check

On the exact E145 sources, let the target independently select its instrumental time/band cells before looking for any offset. At each placement normalize only over the intersection with the primary's cells. Direct-vs-FFT at every synthetic position, silence, positive gain, original hashes and primary mask identity passed. **Both ideal and KUIELab-estimated masks now place all 6/6 backing positives within 0.046 ms of 700**. Region 4 went from rejected at 965.805 to accepted at 699.955 ms (estimated score .9548, rival .8466). All six wrong arrangements, mixed-primary to isolated-singer-at-700, and repeated placements rejected for each method. Two estimated masks alone **still accept 6/6 pure matched singers**. Together with the unchanged, independently scored E87 whole-excerpt instrument floor and native low-band check, the estimated method passed the original six positive/six wrong/six solo set, something the existing native check also did alone. The tested estimated variant has no target estimate for the separate isolated +980 counterfactual; do not call that test passed. The ideal target has an empty mask there. Another issue remains: the whole-excerpt check admitted 4/6 previous bookend impostors, while adding its optional local floor would deny genuine positive region 5. This experiment did not rerun bookend separation. Keep both-sided selection as a clock *candidate*, not a guarantee of backing identity. `E146-PROTOCOL.md`, `bilateral_tile_clock.py`, `E146-results.json`; 22.80 s / 215.77 MiB peak host worker. No trims, phone run, or actual mix verification.
## E147 — two raw flanks can independently confirm the same wrong singer clock

Searched every complete position for two disjoint 640 ms raw passages outside the four-second nomination. The initial independent twin control caught a real *research-harness* error before any corpus access: when the twin was 368771 samples away, two exactly identical copies scored .9156 vs .6896 on a single downsample phase, and the test falsely chose one. One more native sample restored the tie. Scoring all four target sampling origins on a common native lag axis preserved the planted non-grid delay, rejected every twin residue and withheld a one-flank graft. On the six mixed positives, eleven of twelve independent witnesses confidently chose the **980 ms singer**, the twelfth abstained. The true backing was 700 ms. Both-flank confirmation therefore converted the baseline's **6/6 genuine admissions to 0/6**. All six original wrong arrangements, six matched solo pairs, and all six E87 impostors with different instrumental bookends were withheld; the native gate alone admitted four of those bookend impostors. The regenerated raw bookend interiors match the archived placement sample for sample. Reject mandatory unseparated flank confirmation, not every possible instrument witness. Do not use the two similar vocal positions to move a song. `E147-PROTOCOL.md`, `flank_witness.py`, `E147-results.json`: 15.89 s / 179.91 MiB host worker, excludes FFmpeg; no mobile build, A55 claim or new model inference.
## E148 — a circularly shifted finite clip did not reproduce the native-rival hypothesis

Compiled the untouched Android `StackFineTiming.kt` plus the exact peak interpolation, a private cached-all-lags alternative, and an independent full-resolution oracle. The first validator stopped on an unexpected exact-reference disagreement; the reporting-only rerun preserved every failure rather than deleting cases. At ±190..192 samples with a pulse period of 704, both helpers accepted the circularly shifted *17640-sample clip*. For +191, all-sample score .999981 vs .977135 for its best competitor: their .02285 gap actually exceeded the frozen .02 threshold. The exhaustive result differed from the intended nonunique construction in all seven periodic/gain cases; both distinct-position positives and silence behaved as expected. This input did **not** demonstrate a sparse-rival error. The clip length is not a multiple of the period (remainder 40). Check the waveform before the finite wrap rather than weakening the margin. `E148-PROTOCOL.md`, `native_rival.kt.in`, `native_rival_trial.py`, `E148-jvm.json`: final run 8.23 s, compiler 287.11 MiB, test JVM 53.91 MiB peak, scratch removed. Current mobile source unchanged; no whole-song/apply/mix claim.
## E149 — confirmed false uniqueness in the current Kotlin fine-timing helper, not a whole-song diagnosis

Generated both recordings directly from the same continuous periodic source, not by wrapping a truncated buffer. Verified raw equality for both candidate lags at every compared sample. Compiled actual current `StackFineTiming.kt` and exact interpolation on the host. In the +191 case (+4.331 ms), native correlation was 1.000000, and the competitor at −513 samples (−11.633 ms) was .999975. Production nevertheless returned +191. Its runner-up phase skips delays; a lab-only change that reuses **all** already-scored native candidates correctly withheld that result. Four of six cold-start signed offsets, plus the positive settled control, reproduced the false uniqueness; the other three ambiguous rows already abstained. The private variant rejected all eight ambiguous examples, preserved two nonrepeating shifts and the genuinely unique finite-seam comparison, and still rejected silence. `E149-PROTOCOL.md`, `continuous_rival.py`, `continuous_rival.kt.in`, `E149-jvm.json`, 7.30 s / 309.68 MiB compiler / 60.94 MiB test JVM. Not evidence that Riona's current six-file map uses a false peak. Check actual six-source coarse→native decisions before attributing an audible problem to this helper. No Android file or APK was changed.
## E150 — checking every native rival changes no result on the historical six-source host matcher

With all six original stereo PCM hashes verified, ran actual original and private E149 helper through the older host matcher, Miku→Riona first. Each arm began with a new empty cache, asserted its cold results equalled its warm results and logged the actual loaded helper class. The original reproduced all **five complete archived maps and native correction lists exactly**; the new variant changed **none**. Therefore the isolated periodic failure is real, but fixing it does not explain Riona's alignment on this benchmark. The archived coarse matcher accepted Forte/Yoshino/Morisray, unlike the newer A55 release. Those historical times are not proposals for the current app. `E150-PROTOCOL.md`, `six_native_rivals.py`, `E150-results.json`. 30.28 s total; original/variant peak matcher JVM 227.21/230.78 MiB; temporary build/cache trees gone. Host cold pair times 1.73–3.03 s across both runs, not A55 time or performance evidence. No audio capture, application edit or publication.
## E151 — current mobile source reproduces the confidence decisions; the sparse-rival bug does not move any of the six takes

Compiled today’s actual coarse matcher, selection, interpolation and fine timing into both private host arms (mobile source `3b71a2a5`); verified the loaded class origins and all six original PCM fingerprints. The old E150 host coarse rules are **not** the current rules. Current source proposed Riona +0.650805 ms and unc +82.860336 ms relative to Miku; rejected Forte, Yoshino and Morisray. The E149 all-rivals repair changed **zero** coarse maps or native correction lists on these inputs. All ten within-arm cold/warm results were identical. Earlier E92b normal A55 Apply likewise proposed Riona and unc and left the other three unchanged; the old device's unc observation differs slightly from host (+83.216 ms vs +82.860 ms), so do not treat host PCM as identical to Android decoding. This rules out this helper change as a solution to this six-take host reproduction, not every possible file. Do not release it as a fix for Riona. `E151-PROTOCOL.md`, `current_six_rivals.py`, `E151-results.json`; 47.50 s total, original/trial peak host matcher 242.61/237.19 MiB (compiler 352.84/361.00 MiB). Temporary classes and caches removed. No new mobile install, cold device measurement or actual mixed-output evidence.

## E152 — the frozen bilateral-mask candidate separates the 700 ms backing from the 980 ms singer in controlled mixtures

Predeclared in `output/stack-backing-events-20261126/E152-PROTOCOL.md`. Replayed the exact E146 estimated bilateral-mask scorer and checks against the same six saved synthetic mixtures; no model inference or app change. Before scoring, all saved input hashes and E145/E146 dependency hashes matched. The E146 scan reproduced its prior result for every region. The unchanged raw E145 feature baseline chose the **980 ms singer in 6/6**. The E146 estimated-mask candidate chose the **700 ms backing in 6/6**, at 699.955–700.045 ms. The candidate's nearest-grid backing scores were 0.9533–0.9964; its 980 ms singer scores were −0.4316–0.0227; the backing-minus-singer margin was 0.97–1.37, above the frozen 0.02 requirement. All six met the existing score, global-rival, overlap and ±2 ms gates. `E152-results.json`; 4.12 s, 133.18 MiB peak worker, 649 MiB available at start.

This is a post-hoc diagnostic on generated mixtures and retained KUIELab estimates. It does not prove the model on real covers, and it does not fix E146's separate matched-singer false acceptance or E87's bookend impostors. It is not A55, app-Apply or actual-mix evidence. Keep the candidate out of production. Next distinct test: run this same frozen candidate on the existing E87 bookend negatives, after an adequate host-memory preflight, without altering the separator, score or thresholds. No push, merge, release or APK change.

Primary-source review (29 November): cover-song identification methods such as beat-synchronous chroma match a composition across performances, but their features can contain melody and harmony as well as accompaniment; that is not proof of backing-only alignment. Open-Unmix and ByteDance Music Source Separation provide stem-separation research code, but a separated stem does not by itself prove the correct offset, false-match rejection or Android cost. The previous E73/E74/E146 tests already show why the estimated stem still needs reference-free negatives. No new model, license or app dependency was adopted. Sources: [Ellis and Poliner (2007)](https://www.ee.columbia.edu/~graham/papers/EllisP07-coversongs.pdf), [Essentia cover-song tutorial](https://essentia.upf.edu/tutorial_similarity_cover.html), [Open-Unmix](https://github.com/sigsep/open-unmix-pytorch), [ByteDance Music Source Separation](https://github.com/bytedance/music_source_separation).

## E153 preflight — bookend-mask falsification stopped before inference

Ran the frozen E153 preflight on host revision `f43e93bb8cfc1dee7b408891e3db343a5fb3cec5`. The predeclared gate requires three stable samples with at least 2 GiB available before loading KUIELab or decoding any fixture. The first sample was **1,050.1 MiB**, so the runner stopped immediately and wrote `output/stack-backing-events-20261126/E153-preflight-20261129-010639.json`. Script syntax passed. The receipt confirms no model load, decoding, inference, app change, A55 run or mixed-output test. The command took about 1.7 seconds including Python startup; model peak RAM and E87 input verification were not measured because the gate stopped first. This is a resource preflight, not an E153 candidate result. Keep the candidate unpromoted. Retry this same frozen test only when three consecutive samples meet the 2 GiB gate; do not lower the gate or repeat short memory-wait loops.

A55 readiness check on 29 November: the restored Android SDK and `GreaterArt_A55_API36` AVD configuration exist under `output/android-toolchain-20261110/sdk-restore`; the AVD is configured for 4 GiB RAM and host GPU. The SDK's `adb.exe devices -l` could not start the local ADB server (`could not read ok from ADB Server`) and returned no devices. Host available RAM was then **0.11 GiB**. No emulator or app test ran. Retry only after host resources recover; do not change the AVD profile or GPU setting to hide this setup failure.

Android feasibility review (29 November, source only; no runtime test): `StackAudioAlign.estimate()` delegates to `StackInstrumentAlign.estimate()`. The current app extracts six-second regions, computes 20 ms-hop percussion, bass and chroma features, fits anchors, and applies optional native attack corrections. `stackInstrumentFeatures()` uses a bounded median mask and explicitly does not create an isolated instrument stem. The E146 KUIELab bilateral-mask candidate is therefore **not implemented in Android**: the app build file has no ONNX Runtime dependency and `app/src/main` has no ONNX/TFLite model asset. Even if E153 passes, that would only clear one synthetic false-match control. A separate offline Android feasibility gate must check model/code licences, APK or asset size, A55 inference time and peak memory, and the real-source held-out controls before any production integration. No production source, playback quality or function changed.

Model-provenance check (29 November): local `separator-model-01/acquisition.json` records weights license CC BY 4.0 and code license MIT, but cites DOI `10.5281/zenodo.5717356`. The local ONNX archive MD5 is `72605d3722ebef18c353f831abdbfc07`; the official [KUIELab Zenodo record 6513062](https://zenodo.org/records/6513062) lists `onnx_A.zip` with that exact MD5 and CC BY 4.0. The pinned [KUIELab submission LICENSE](https://github.com/kuielab/mdx-net-submission/blob/13c98c0ed9a759b82a3a6d10514738f3e8518365/LICENSE) is MIT. The `5717356` DOI could not be verified in the available source lookup, so preserve the old acquisition record as historical evidence and use the hash-matched record for future attribution. This resolves the test model's provenance basis; it does not qualify the model's A55 cost or authorize app integration by itself.

E153 input-readiness recheck (29 November, existence only): an initial quick check found twelve paths, then a complete check found all **19 direct file dependencies** and the FFmpeg executable. This includes the model, public reference, two licensed separation fixtures, scorer, E87/E145/E146 records, candidate code, regional-control manifest and corpus report. The runner's SHA-256 binding checks did not run because the memory preflight stopped first; no media was decoded. A later host sample was **1.00 GiB**, still below the 2 GiB limit. No missing E153 input is currently known.

Saved-output reuse audit (29 November, source/file review): E87 used the same six-region voice-only-interior and different-music-bookends construction as E153, but `E87-region-0..5.json` retain only scalar scores, not the separated arrays required to build E146's per-frame masks. The `.f32` arrays in `separator-regional-controls-01` come from a different generator and continuous backing-under-voice controls; they are not byte-identical E153 inputs. Reusing either as if it were E153 would invalidate the test. Fresh separator inference is still required, so the 2 GiB gate remains in force.
