# First fullscreen entry — Android 1.22.54 / code 375

The exact 1.22.50 A55 emulator recording shows the outgoing Now Playing
picture for roughly 1.9 s before SDR Ambient fullscreen appears, and roughly
3 s in a separate Battery Saver recording. These are estimates from recorded
transition frames, not synchronized input measurements or a repeated benchmark.
Both runs already had playing media. HDR10 did not decode on the emulator, which
also reports no HDR display types. Those results do not cover the physical A55.

## Change

- Expanded and fullscreen borrow one live presentation model from a
  reference-counted ViewModel store. On a direct launch the model starts in
  presentation-only mode and does not start Library history or waveform work.
- For a selected, eligible SDR track, fullscreen selects Ambient in the
  initial composition. It waits for the new EGL input before asking the shared
  player to switch surfaces. Do not start on a native surface just to replace it.
- Keep the outgoing expanded cover until the destination generation gets a
  decoder frame. For SDR Ambient also require the destination's first draw.
  The existing frame callback and timeout remain; there is no added fixed
  delay before a successful cut. Library does not treat a pending fullscreen
  launch as Home or request a Mini detach that could remove that cover.
- Preserve native HDR and Battery Saver video, Fit/Crop, resolution, frame rate,
  shader output, and the existing playback session. No additional decoder,
  frame copy, or HDR-to-SDR conversion. This does not repair other transitions
  (Library/Mini to Now Playing or fullscreen return).

## Acceptance

Use one known non-black SDR fixture, beginning in Expanded with playback
already moving. On the unchanged baseline and the separately signed optimized
candidate, record the first fullscreen entry after a fresh app process, then
two repeat entries, for Battery Saver off and on. Mark the actual input in the
recording and measure time to the first full-area fullscreen picture. Report
whether the cover stayed visible, whether Ambient appeared with the SDR
picture, and whether a short black interval remained. Keep the same fixture,
screen size, GPU and input method. Keep HDR10 on a separate physical-device
matrix. Do not pass speed from a unit test, or HDR from the virtual device.

The 1.22.50 APK is unchanged. The fixed source is **SOURCE_ONLY**. Six
baseline recordings, the failed/passed cover assertion and the host test
log are in the local evidence folder. Optimized assembly is blocked at the
8 GiB disk-space gate, so candidate A55 timings, signing and physical HDR
are not verified. Do not treat this source as an installable release.
