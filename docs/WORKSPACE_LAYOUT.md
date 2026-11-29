# Greater Art repository map

The Git checkout is **Greater-Art-Music-Player**. The local workspace's `output/` is not source.

| Area | Open here |
| --- | --- |
| Android Gradle project | [greater-art/](../greater-art/) |
| Android app module and source | [app/](../greater-art/app/) · [Kotlin and Java](../greater-art/app/src/main/java/com/local/listentomusic/) · [resources](../greater-art/app/src/main/res/) |
| Windows app | [desktop/](../desktop/) |
| Build, audit and sync tools | [scripts/](../scripts/) · [safe-sync instructions](SAFE_SYNC.md) |
| App verification | [current Android handoff](../greater-art/HANDOFF.md) · [version rules](../greater-art/VERSION_RULES.md) · [optimized APK gate](../greater-art/docs/ANDROID_RELEASE_GATE.md) |
| Stack research | [experiment notebook](../greater-art/docs/STACK_ALIGNMENT_LAB_NOTEBOOK.md) |
| Privacy and security | [security documentation](../security/README.md) |
| Public site | [landing page](../index.html) · [user demo](../greater-art-user-demo.html) · [technical demo](../greater-art-technical-demo.html) |

## Files that stay separate

- Preserve published APKs in [greater-art/releases/](../greater-art/releases/). Only a release that passes the signing, exact-artifact and device gates belongs there as a new verified APK.
- Keep private builds, signing material, original media, raw logs and emulator data out of Git. From the checkout, put new local run evidence in the sibling `../output/runs/<YYYY-MM-DD>-<topic>/`. Put retries under that run, not beside it.
- Prefer self-cleaning temporary storage for scratch. Keep receipts with the exact files they describe. Do not move referenced runner or test fixtures just to reduce the folder count.
- The handoff describes current state. Retain older decisions and results in the [historical handoff](../greater-art/docs/archive/HANDOFF_2026-11-29.md) or the relevant report, not another copy in the active handoff.
- Archived root notes: [1.13.8 A55 inspection](archive/inspection-1.13.8.txt) and [legacy Telegram media example](archive/telegram-media-example.txt). Neither is a build or a current release instruction.
