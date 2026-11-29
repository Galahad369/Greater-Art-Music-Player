# Greater Art — OWASP MASVS assessment plan (Android)

**Full assessment not run.** This sheet records a testing plan and narrow evidence, not an OWASP certification, accreditation or overall pass. OWASP does **not** issue official MASVS certificates. Assess actual built APK(s), source, Android versions and documented app features using the [MASVS](https://mas.owasp.org/MASVS/) controls and [MASTG](https://mas.owasp.org/MASTG/) testing instructions.

## What is MASVS?

**Mobile Application Security Verification Standard** = list of things a secure app should do. **MASTG** = testing instructions. A qualified assessor can publish a report saying what they checked and what passed/failed; do not market it as 'OWASP-certified'.

## Scope and evidence per test

Date; reviewer; exact app source SHA/version, APK SHA-256 and signing cert, physical/emulated device + API level, defined threat model, test case, steps, expected/actual, screenshot/log with secrets redacted, result (PASS/FAIL/NOT RUN/N/A with reason), remediation issue and re-test.

| MASVS group | Priority for offline media player | Example concrete tests | Current status |
|---|---|---|---|
| STORAGE | High | Verify permissions, cached images/lyrics, backup settings, shared preferences, revoked SAF URIs, accidental data exposure to other apps | NOT RUN as a full assessment |
| PLATFORM | High | Inspect exported components, MediaSession client trust and browse/search, `content://` grants, malicious URI/share intents, clipboard and permission denial | NOT RUN |
| CODE | High | CodeQL/manual review, dependency SBOM/versions, unsafe input parsing, archive/import limits, leaks in logs, release/debug segregation | PARTIAL automation, manual assessment NOT RUN |
| PRIVACY | High | No network permission in merged APK, bounded local indexing, media data disclosure/retention, opt-in and user-initiated share/delete | NOT RUN end-to-end |
| CRYPTO | Applicable to release signatures / protected secrets | Verify signature, certificate, key custody, version and checksum; check whether app data needs encryption beyond platform protections | NOT RUN end-to-end |
| AUTH | Determine applicability | App has no user account, but cross-process MediaSession and provider authorization still matter; justify any N/A at control level | NOT ASSESSED |
| NETWORK | Determine applicability | Confirm no outbound permission, endpoint or unexpected networking in actual APK/dependencies; assess only real communications | NOT ASSESSED |
| RESILIENCE | Risk-based | Debuggable flags, production signing, tamper/debug settings and realistic threat model for a local media app | NOT RUN |

## Static maintenance APK check — 24 November 2026

- APK: `com.local.listentomusic`, **1.22.57 / code 378**, 5,620,696 bytes, SHA-256 `8642e39cc074fbac823421e92723aef353ffa8019d052805c8b26d37b1a48d41`. The receipt records local source context `e21c9b007fd2c3c9e15a13f65d18bb3380bc65bd`; it is not independent build provenance.
- The maintenance certificate and 16 KiB ZIP alignment passed. Checking the same bytes against the original sideload certificate failed with the expected signer mismatch. No production signing or device result is implied.
- Device: none available. Fixture: frozen maintenance APK bytes. Evidence: private `apk-1.22.57-static.json`, retained separately from the repository. Local verification and small fixture audits are not an independent security assessment.

| Control / risk | Result for this file | Still unverified |
|---|---|---|
| [PLATFORM-1](https://mas.owasp.org/MASVS/controls/MASVS-PLATFORM-1/) / R05, R06, R08 | Static subset passed: four exported components matched the expected type and permission policy. | Cross-app MediaSession connection and browse authorization, exact receiving-app URI permission, denial, revoke, delete/cancel and app links/imports. |
| [PRIVACY-1](https://mas.owasp.org/MASVS/controls/MASVS-PRIVACY-1/) / R01, R09 | Offline manifest subset passed: no `INTERNET`. Least-privilege cutover not met: `MANAGE_EXTERNAL_STORAGE` remains declared. | Runtime grant scope, cache/backup/log minimization, support-data handling. No conclusion on NETWORK controls from manifest alone. |
| Release segregation / R02, R10 | Static subset passed: non-debuggable and not test-only; package, maintenance signer and ZIP layout verified. | Independent source binding, original publisher identity, production key custody and exact-device acceptance. APK signing is supporting release evidence, not a MASVS-CRYPTO pass. |
| STORAGE, CODE, CRYPTO / R05, R07, R09 | Partial inventory only: the retained Android Gradle Plugin report lists 138 Maven coordinates. The signed maintenance APK retains all 308 build payload entries unchanged. | Cross-app device storage, benign malformed import/restore handling, a candidate-specific advisory assessment and applicability/evidence for app data cryptography. No complete SBOM, advisory or source attestation claim. |
| [CODE-4](https://mas.owasp.org/MASVS/controls/MASVS-CODE-4/) / R05, R08, R09 | Partial host result, private receipt GA-INPUT-20261124: 10 saved-Stack/path-list checks and 8 M3U parser/resolver checks passed on the retained 1.22.57 pre-R8 classes with synthetic fixtures. The reversed restore assertion failed as intended. | Exact-APK Android import/restore entry points, DataStore restore atomicity, provider grants, error UI and broader untrusted inputs. These host checks did not execute the packaged APK or complete CODE-4. |

## Practical test sequence

1. Obtain the current OWASP MASVS control list and MASTG cases; select scope based on assets and threat model.
2. Static assessment: `AndroidManifest.xml`, merged manifest, `aapt`, `apksigner`, debug flags, source SAST, dependency advisories, key and log hygiene.
3. Dynamic assessment on a test phone: deny/revoke all grants, malformed M3U and bad document URIs, external media browsers, exported components, share/delete targets, cross-profile/file-provider behavior, background/PiP/overlay lifecycle.
4. Reproduce and grade actual findings with a fix owner. Repair/retest using an exact new version/source and new signed binary as required by `VERSION_RULES.md`.
5. Have someone competent *independently review* the scope, test evidence, known exclusions and risk acceptance. Publish only a redacted, dated report.

## Completion criteria

All selected control-level tests executed or justified N/A; every finding tracked, fixed or expressly accepted by authorized owner; exact candidate APK/device proof; independent review and scope limitations documented. A passing CodeQL workflow, an offline app, and a successful emulator test are never substitutes for the report.

Official explanation: https://mas.owasp.org/MASVS/04-Assessment_and_Certification/ .
