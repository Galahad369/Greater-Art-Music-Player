# Stack PCM capture diagnosis —13 November2026

Status: **measurement-boundary diagnosis, not capture qualification or an app
fix**. Android1.22.27/code348, runtime7749357, is unchanged. The owner approved
a bounded exact-PCM investigation with no matcher change, no weaker checks,
no quality reduction and no push/merge. Two experiments were used.

## What is established

1. The original FFT-bin peak is frequency-position dependent. On exact known
   equal-gain PCM, shifting only the combined tones by0.125Hz changes both
   reported gain ratios to0.848828, failing the unchanged5% test. No gain was
   actually reduced in those generated samples. This proves a measurement
   sensitivity; it does not excuse distorted real captures.
2. Native captured PCM has spectral spreading and discontinuities not reproduced
   by the clean low-amplitude S16 or standard resampling controls. Their largest
   absent ratios are0.000131 and0.000073, both below the frozen0.001 floor.
   Low level, ordinary quantization or that resampling model alone is not a
   sufficient explanation. The model is not Android's actual resampler.
3. An existing helper's fixed PCM-file/static path also fails absence checks.
   Thus its streaming producer thread is not the sole cause. No Greater Art
   matcher, player or Stack is involved in these synthetic failures.
4. Raw speaker S16 converts exactly to the retained float WAV samples, and
   source/device fixture hashes agree. The failures are not introduced by our
   S16-to-float numeric conversion or by an incorrectly labelled sample rate.
5. A later same-boot733Hz streaming capture is clean enough for the unchanged
   absent-source floor. The impairment is variable, not a universally broken
   sine generator or a guaranteed16-bit measurement ceiling.

## Device observations

All recordings use native48kHz stereo S16 with no resampling, repaired samples,
time-warp or gap filling. The original scorer and assertions are unchanged.

| Existing helper path | Absent/present ratio | Original0.001 floor |
| --- | ---: | --- |
| Streaming441Hz |0.003171 | Fail |
| Static PCM441Hz |0.002669 | Fail |
| Static PCM733Hz |0.006163 | Fail |
| Later streaming733Hz |0.000100 | Pass for this case only |

The five static gain phases still FAIL. Peak-based combined/solo ratios are
0.960200 and1.458998. As an explanation only, band-integrated amplitude ratios
are1.031380/1.022544 and combined RMS relative to the quadrature sum of solos
is1.004180. Energy is much more stable than a single spectral peak. These
diagnostics MUST NOT replace the frozen gates or turn this run into a pass.
Recorded off-frequency energy is real; it is not proof of an absent player.

The static input is reconstructed from the same documented44.1kHz S16 source
and .1 gain. Rounding before submission differs by at most0.5 input-S16 unit;
the static branch also requests audio focus. It is not a bit-identical
MODE_STATIC-versus-MODE_STREAM experiment. Nevertheless, its failure rules out
the streaming producer as the sole explanation.

## Boundary and unresolved cause

Known source PCM passes the host controls. Distortion is already present in
the emulator's speaker bytes, before our unchanged numerical conversion and
scoring. The remaining boundary is **Android submission/mixing → emulator
output/capture**, not a proven Greater Art gain leak.

Android's mixer versus the emulator/backend is not isolated. Packet-clock
correlation is weak. Hilbert phase can unwrap incorrectly near gaps, so its
apparent mean frequency must not be interpreted as an actual device clock.

Host load was not controlled: first-stream free RAM was327MiB, later cases
about1.1–1.5GiB. AudioFlinger reports a1123ms blocked write during the first
stream. This makes resource starvation plausible, not proven. The later static
failures have no matching explicit warning in the retained filtered log.

The existing envelope-coded timing scorer intentionally tolerates carrier
phase/frequency spreading. Its earlier4/4 timing pass therefore does not prove
that a sine-wave gain/absence capture is faithful.

## Preserved harness failures and prevention

- Wrong AVD registration-directory binding stopped the first command before
  boot. Use the existing registration that points to the relocated, pinned
  data; do not recreate/edit the profile.
- The next launch lacked gRPC. Direct console inspection and SDK help proved
  that the service was inactive. Correct test control with explicit localhost
  token-authenticated flags; never disable authentication.
- The first audio entry locator expected mixed case, but the actual Android
  button is `PLAY TIMING FIXTURE`. Preserve the failed receipt; the follow-up
  changes only that observed label, fresh output names and reuse of the one
  already completed same-boot stream case. Numeric assertions do not change.
- The planned device cutoff11:25:57UTC was missed: the report completed at
  11:26:29.777, about33s late. Manual polling did not enforce the promised
  deadline. Preserve this procedural failure. Future hard cutoffs need an
  in-worker absolute deadline and cleanup, not a later manual stop command.
  The overall90-minute owner window was not exceeded. No further audio ran.

## Next decision

### Later owner-directed3GiB attempt — actual execution

The owner explicitly says to run with3GB and to attempt it despite the host
headroom concern. Use a temporary `-memory3072` override, not a stored-profile
edit or a video/audio quality limit. The A55 boots and completes all six
precommitted original suites. Guest MemTotal is3047468kB; stored4GiB profile
hash and the exact1.22.27/code348 installed APK remain unchanged.

| Round | Timing | Gain | Physical absence |
| --- | --- | --- | --- |
| Initial |4/4 pass | Fail |0/2 pass |
| Warm |4/4 pass | Fail |0/2 pass |

Initial gain maximum off/solo ratio0.003003 exceeds0.001; combined/solo peaks
are1.665188/1.062968. Warm off/solo reaches0.007017, with peaks1.090878/1.307442.
Independent absence ratios are0.004223/0.005480 initial and0.002914/0.006189
warm. No assertion, floor,5% gain tolerance or timing gate changes. Saved WAVs
are remeasured by the original scorers and match their receipts; raw S16 to
float conversion is exact. A diagnostic's exit0 is not a qualification pass.

This proves that the3GiB emulator can execute the tests. Recommended host
headroom must not be misrepresented as an absolute SDK/application requirement.
It does not prove a quiet host: recorded free host RAM ranges from665MiB to
about1.9GiB, and no resource-causality claim follows. Original capture gain and
absence gates remain unresolved. No actual six-song mix is accepted.

Private evidence: repair-window-20261113-1718/attempt-3g-20261113-2036/ under
the existing backing-repair output folder. See checks.json, verified-results.json,
six original suite reports, baseline and preservation receipt. The in-worker
absolute deadline is21:06:31Taipei. All runtime suites and shutdown request
finish around20:47, within the limit. Read-only saved-data verification and
administrative closeout occur later; do not claim the whole agent session
finished within30minutes. The emulator is confirmed exited. Volume stays5,
app-ops remain default, no other apps are closed, and no new APK/push/merge occurs.

Keep the original checks red and do not change the matcher. A controlled
quiet-host cold/warm repetition of the unchanged PCM/gain/absence controls is
the smallest next test of the resource/startup hypothesis. It needs a new
bounded test allocation and permission to coordinate the other emulator;
do not silently stop another project or start a third experiment here.

If distortion persists under controlled load, a genuinely guest-side post-mix
measurement is needed to split Android from the emulator. The documented
AudioFlinger tee is a custom-build feature; this standard image has no exposed
tee diagnostic in the observed dump or located library strings. Availability
is not proved. Do not root the A55, enable properties, build a custom image or
reuse the earlier pre-gain UID capture as though this problem were solved.

## Bounded read-only upstream follow-up

After the3GiB run, inspect the public AOSP emulator audio glue and the official
Emulator37 release notes. This is source research only, not another experiment.
No additional recording, emulator launch, download/install or app edit follows.

The inspected public QEMU commit is
`ae9d18d2b6261179fbd57fffec720a04f7bfb053`, associated with35.6.3 Canary,
not the installed37.2.13/build16740729. In that older implementation,
`QemuAudioCaptureEngine::start` registers `AUD_add_capture` with the requested
sample format, and its callback passes the captured buffer to `onSample`.
This is an emulator capture boundary, not a direct read of the app's submitted
PCM. It supports investigating the mixer/backend/capture path; it does not
identify a defect in the installed emulator or establish the origin of the
observed distortion. The newer gRPC buffering implementation is not established
by this limited source review.

The official37.2.13 release note lists an OpenGL ES host-memory leak repair.
The nearby documented audio-distortion fix concerns macOS multichannel audio,
not this Windows run. Neither is evidence that changing SDK versions will solve
our gain/absence failures. Do not install, downgrade or patch the emulator on
that assumption. Keep the failed qualification and the Android-versus-emulator
boundary open. A version-matched output tap or a separately controlled run is
still needed before attributing these failures to Greater Art.

Primary sources inspected:
[AOSP capture glue, pinned older commit](https://android.googlesource.com/platform/external/qemu/+/ae9d18d2b6261179fbd57fffec720a04f7bfb053/android-qemu2-glue/audio-capturer.cpp),
[official Emulator release notes](https://developer.android.com/studio/releases/emulator).

## Offline client packet audit — no additional recording

Inspect the actual installed SDK's `emulator/lib/emulator_controller.proto`
(SHA-256 `564e00a929e7e4a7af78269a738ea715f32d88c0fc9f92659bb8a1251c9d558f`)
alongside the unchanged capture client. The request/response fields agree on
48 kHz, stereo and little-endian signed16 PCM. The delivery-mode field is
explicitly input-only: switching it to real-time is not a documented fix for
speaker capture. Packet timestamps are Unix-epoch microseconds, not guest
sample positions; timestamp deltas alone cannot prove a dropped PCM frame.

Run one host-only packet-decoder check against the exact frozen client's
parser and data callback, extracted in an isolated Node VM without executing
its ADB, HTTP, audio or file-output entry points. Reconstruct canonical gRPC
messages from the saved initial441 Hz absence-control PCM and packet lengths.
This is generated wire data, not retained actual server messages.

All four layouts preserve the expected bytes: all458 messages coalesced,
one message per chunk,1108 irregular chunks, and4565 single-byte chunks for
the first three messages. The complete cases retain240039 stereo frames.
A deliberate one-stereo-frame deletion is caught by the same byte comparison.
This narrows the chunk-handling hypothesis for these inputs; it is not a
proof that the server emitted an undamaged waveform or a qualification pass.

Private evidence under the existing3GiB attempt folder: `Audit-CaptureWire.mjs`
and `client-wire-audit.json`. No new recording, emulator boot, original-client
edit, matcher/check change, APK build, push or merge occurs. The original gain
and physically absent-source failures remain red. Android mixing versus the
emulator's audio/capture implementation is still unresolved.

## Earlier blocked checkpoint after the follow-up audit

Re-read the owner objective and current receipts. The same unqualified-recording
condition persists across the resumed goal turns: the live3GiB retry fails gain
and physical absence, the upstream review does not establish an installed-version
fix, and the client packet audit does not explain the distortion. No app/matcher
change is justified by these measurements, and full-song acceptance remains open.

The final native recheck finds2.98 GiB available host RAM, no emulator process
and no ADB device. The sandbox's earlier denied CIM query printed zero defaults;
those are invalid readings, superseded by the successful native query. ADB starts
its local daemon for device enumeration only. No A55 or audio test is started.
This is not an assertion that3GiB cannot run: E18 proves that it can.

The bounded live allocation is finished. Do not silently start a third live
round, change the original checks, install a new recorder or modify the A55.
Recommended next decision: authorize one new30-minute controlled-host window
for the unchanged initial/warm qualification, with measured load and explicit
stop/cleanup. If controlled conditions still fail, require a separately reviewed
guest-side post-mix measurement path rather than another blind matcher change.
Until that authorization or a usable external test setup exists, the full goal
is blocked, not complete. Preserve all failures and existing APKs.

## Owner-directed fresh3GiB repeat —23:28–23:34Taipei

The owner says "fuck just run it cant u" after the blocked checkpoint. Treat
this as authorization for the requested new bounded run, not a reason to ask
again or impose the old5GiB free-RAM gate. Launch the registered A55 once with
temporary `-memory3072`; keep its stored profile and every original check.

The30-minute allocation starts23:24:47, with an absolute23:54:47 stop. Actual
execution is23:28:14–23:33:56. Guest MemTotal is3047468kB, and the installed
APK is the exact retained1.22.27/code348 file. Initial host availability is
2476MiB; later suite snapshots remain under memory pressure. No quiet-host,
CPU-causality, backing-only or real-song output claim follows.

| Round | Timing | Gain | Physically absent source |
| --- | --- | --- | --- |
| Initial |4/4 pass | Fail |0/2 pass |
| Warm |4/4 pass | Fail |0/2 pass |

Initial/warm maximum off-to-solo ratios are0.005889/0.006225 against the
unchanged0.001 floor. Combined-to-solo spectral peak ratios are
1.027511/0.937484 and1.211510/0.942918. Physical-absence ratios are
0.003438/0.003468 initial and0.003572/0.006270 warm. These are original
measurement results, not proof of a production Stack gain or voice leak.

Original scorers reproduce every saved result; raw S16-to-float samples and
file hashes agree. Reuse the prior verifier with only its failure-assuming
aggregate label/assertion generalized to the actual all-pass flag. Individual
timing, gain, absence, numerical and byte-equality assertions are unchanged;
the executed verifier recipe/hash is recorded. All six suites complete, but
`allQualificationSuitesPass=false`. Diagnostic exit0 is not acceptance.

Source inventory names and all629 mapped contents, HEAD, prior artifacts,
registration, stored profile and pinned input hashes are unchanged during the
run. Volume remains5, both app-ops remain default, the owned QEMU process exits,
and runtime, saved-data remeasurement and cleanup finish before the cutoff.
Only this attempt's launch is stopped. No app/matcher change, new APK, quality
reduction, push or merge occurs. The failure remains; do not run a third round
or infer that repeated memory-pressure trials qualify the recorder.

Private evidence in the existing backing-repair output:
`repair-window-20261113-1718/retry-3g-20261113-2324/`: protocol, baseline,
`checks.json`, six original suite reports, raw audio/packet logs,
`verified-results.json`, and `bootstrap.json`. Full-song acceptance is still
incomplete; all earlier evidence and APKs remain intact.

## Saved-waveform follow-up — fixed-size phase-slip evidence

After the fresh repeat, inspect the same saved raw PCM only. Keep all original
checks red. A fixed3-S16-unit diagnostic finds22–43 sharp steps in each new
single-tone capture, grouped into10–16 short disturbances. Two earlier static
captures also contain disturbances; the retained clean733 Hz stream has none.
Clean quantized441/733 Hz controls contain no such steps, while a deliberately
injected10 ms zero gap is detected. This diagnostic does not replace an
acceptance gate, and no sample is repaired, discarded or resampled.

The source sends identical left/right samples. The six failed streaming/static
captures differ on194–320 interior frames, by at most2–3 S16 units; the retained
clean case has identical channels. Differences cluster in short oscillating
bursts, not throughout the tone. This is more specific than an unexplained FFT
peak mismatch. It does not yet identify Android mixing versus emulator capture.

Local512-frame sine fits before/after each disturbance show a phase change
equivalent to approximately-34 samples for441 Hz. For733 Hz, the modulo-cycle
result is about+31.48 samples, equivalent to-34 modulo its65.48-sample period.
Most events agree closely; some adjacent-window fits have R-squared down to
about0.92. Keep that limitation. Clean-tone and known quarter-cycle controls
check the phase calculation. Do not interpret this modulo observation as an
absolute device clock or proof that exactly34 samples were inserted at a
particular layer. It is distinct from the earlier unreliable Hilbert unwrap.

Only some disturbances touch gRPC packet boundaries. The frozen client already
preserves canonical packet fragments. A blanket packet-drop or parser-bug claim
is unsupported. The public emu-prebuilts tree is dated2023 and emu-master-dev
2025; neither matches the installed37.2.13. No SDK or Android resampler patch is
justified from those older sources alone.

Private evidence in E19's existing folder: `Inspect-Waveform.py`,
`waveform-diagnostic.json`, `Inspect-Stereo.py`, `stereo-diagnostic.json`,
`Inspect-LocalPhase.py` and `local-phase-diagnostic.json`. All seven retained
capture hashes and S16 representation are checked. No new audio, emulator boot,
app/matcher edit, weaker check, tool/model install, build, push or merge occurs.

Proposed next diagnostic: compare a private48 kHz source with the existing
44.1 kHz source, using the same48 kHz speaker capture. This could test the
sample-rate-conversion route; the phase-slip signature does not establish that
route as the cause. Request owner approval before building/installing the new
helper. Even a passing48 kHz comparison would not replace or qualify the failed
original44.1 kHz controls, nor authorize a production output-rate change.

## Synthetic sufficiency check — no changed real samples

While approval for the private helper is pending, test whether the observed
slip pattern is sufficient to create an absent-source failure. Fix the14 event
positions from the initial441 Hz capture and reuse them for733 Hz without
tuning. Keep the previous0.00025-amplitude synthetic controls,34-sample gaps,
the exact original FFT scorer and0.001 absence floor. Generate clean PCM,
zero replacement without a phase delay, and zero insertion with a phase delay.
These are new synthetic files, never repaired recordings or acceptance inputs.

Both clean controls pass: absent/present ratios0.000131 and0.000052. Replacing
34 samples at those positions gives0.001091/0.001156; inserting them with the
corresponding phase delay gives0.004232/0.003327. All four damaged controls fail
the original floor despite never constructing the other source. The733 Hz
case uses441 Hz event positions unchanged. No amplitude or threshold search
is performed.

This proves that a modeled disturbance of the observed size can produce the
failure without another voice/source. It does not prove that this exact zero
insertion happens in Android or QEMU, nor locate the responsible layer. Keep
the actual recorder failed; do not substitute model results for qualification.
Private evidence: E19's `Model-ObservedSlips.py` and
`synthetic-slip-model-01/report.json`. No recording, A55 launch, helper install,
matcher/check edit, APK build, push or merge occurs. Helper approval remains
pending; automatic goal continuation is not that approval.

## Approved private source-rate diagnostic —13–14NovemberTaipei

The owner approves building/installing the private48 kHz diagnostic. Build a
separate permission-free package, `com.local.greaterart.ratediagnostic`, with
both44100/48000 source modes. Keep the original helper4 and Greater Art intact.
Use the same generated stereo tones,0.1 track gain,10 ms writes and buffer
policy. Preserve the exact original capture format, scorer and0.001 floor.
No microphone, new model, production output policy or primary quality change.

The helper APK hash is
`a2dc825999b956edca2ce287fb4b0e11abdc39b6ef263969d8b04d2a8a79d186`.
Its existing local debug signer is
`0248a255a01ee6903c3bc25b2a4978cd65fc60f39223804af2a6507bb89c193f`.
That is a private-probe certificate, NOT proof of possession of Greater Art's
original or maintenance signing identity. No new key or Greater Art APK is
created. Do not use this test signer to claim an upgrade-compatible app release.

### Actual execution and limits

1. First launch: Android refuses to construct AudioTrack before the first
   capture. Retain the stack trace and aborted report. No rate result exists.
2. Setup-conditioned retry: retained helper4 reaches READY/DONE first. New
   helper44100/441 captures five seconds and fails. The next48000/441 capture
   delivers only31518 frames in about10 seconds and times out; no accepted WAV
   is emitted. This does not complete the planned comparison.
3. Terminal fault reproduction: same APK,48000/441 only, after the same original
   helper startup check. This time five seconds arrive, but the waveform still
   fails the original absence floor and has the same approximate phase slips.

| Completed source case | Absent/present | Steps over diagnostic3 S16 units | Result |
| --- | ---: | ---: | --- |
|44100Hz,441Hz tone |0.006420 |51 | Original absence gate fails |
|48000Hz,441Hz tone |0.003094 |15 | Original absence gate fails |

Both helpers report zero AudioTrack underruns at natural completion. Actual
source rates match requested rates; the output-rate property reports48000.
Buffers are16048/17440 source frames, about364/363 ms. These logs do not prove
that no internal/downstream conversion exists. The cases also occur on
different boots; no comparative performance or reduction claim is justified.
The eight-case/two-frequency/reverse-order matrix remains INCOMPLETE.

Saved-byte remeasurement reproduces both original-scorer results and confirms
exact raw S16-to-float conversion. Local fits on the completed48000 capture
still show approximately-34-sample-equivalent phase changes. Therefore a simple
source-rate switch is not a demonstrated cure. The actual Android-versus-QEMU
fault remains unresolved; neither original capture qualification nor six-song
backing/output acceptance passes.

### Mistakes retained and prevention

- Three launches exceeded the initial one-launch plan and the recovery stop.
  The recovery/deviation is explicit in private protocols; do not claim those
  narrower limits were met. All runtime/cleanup/remeasurement stay within the
  same23:55:50–00:25:50 allocation, with no deadline reset or fourth trial.
- The stalled stream's mean is34 frames per packet, not every packet's size.
  The first post-verifier rejects that incorrect inference. Preserve its
  source, then correct only the diagnostic histogram assertion:589 packets
  have34 frames,161 have33,161 have35, and16 others range2–65. Original audio
  gates and numerical criteria do not change. Average alone is not a histogram.
- The original capture client discards raw PCM when collection is incomplete.
  That failed48000 stream retains metadata/packets but NOT its partial waveform.
  A separate diagnostic client adds explicitly labelled partial-raw retention
  while still rejecting incomplete audio. Its failure branch is not runtime
  verified, because the terminal reproduction completes its capture. Do not
  invent retained data or a successful reproduction of the exact stall.
- `sys.boot_completed` alone is not proof that a new AudioTrack can be created.
  The original-helper startup check conditions later results; it does not
  retrospectively prove the first failure's cause or establish cold-start parity.

The new package is removed after each launch; original app/helper hashes,
stored4GiB profile, registration, volume5 and app-op modes match before/after.
All629 source entries, HEAD and input pins stay unchanged during testing.
Owned emulators exit. No app/matcher/check change, new Greater Art APK,
source-quality reduction, key creation, branch, push or merge occurs.

Private evidence: `App/output/stack-backing-repair-20261113/`
`rate-diagnostic-20261113-2355/`: index, three protocols, private build/source,
first aborted report, `harness-retry-01/`, `terminal-fault-01/`, and
`verified-results.json`. Keep all earlier failures and artifacts.

## Evidence, preservation and references

Private evidence: App/output/stack-backing-repair-20261113/
pcm-diagnosis-20261113-1853/. See PROTOCOL.md, EXPERIMENT_2.md,
host-pcm-01/report.json, a55-pcm-paths-01/02/03 reports, the two exact adapter
recipes, analysis.json and audio-service-warnings.log. Every failed run, source
PCM, raw S16 and packet log is retained. Do not add media or tokens to Git.

The exact1.22.27 APK, helper4, source media, registration, profile and existing
signer are preserved. Both app-ops remain default and media volume remains5.
No RECORD_AUDIO grant, microphone, desktop mix, new tool/model install or app
build occurs. Only the owned A55 is stopped; PlayMatch is left alone. This
does not qualify real-song output, high-resolution fidelity or a new release.

Primary references checked, not substitutes for the measurements:
[SciPy spectral scaling and amplitude example](https://docs.scipy.org/doc/scipy/reference/generated/scipy.signal.periodogram.html),
[AudioTrack PCM write/underrun contracts](https://developer.android.com/reference/android/media/AudioTrack),
[AOSP audio debugging and tee limits](https://source.android.com/docs/core/audio/debugging).
