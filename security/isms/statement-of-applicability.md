# ISO/IEC 27001:2022 Statement of Applicability — working draft

**NOT APPROVED / NOT COMPLETE.** The [93-item review worksheet](annex-a-review-draft.md) records proposed applicability, evidence gaps and decisions for the owner. This page is a risk-mapped summary. Check the licensed standard, confirm scope and approve decisions before treating either document as an approved SoA.

| Control area / Annex A reference examples | Provisional applicability and rationale | Current evidence / gap |
|---|---|---|
| 5.1 information security policies | Yes: operating rules and approvals | Draft [scope and policy](scope-and-policy.md); no owner approval |
| 5.9 inventory of information and other associated assets | Yes: code, releases, keys, CI, device-local assets | Asset inventory and ownership not signed off |
| 5.15 / 5.18 access control / access rights | Yes: repo, production key, vendor accounts | Main protection partially evidenced; owner/admin review pending |
| 5.19 / 5.21 supplier relationships / ICT supply chain | Yes: GitHub, Google/Android and Gradle dependencies | Dependency review exists; supplier inventory/evaluation pending |
| 5.24–5.28 incident preparedness, response and evidence | Yes: vulnerability and incident processes | SECURITY.md revised; no exercised incident records |
| 5.31 / 5.34 legal requirements / privacy and PII protection | Likely: media data, user rights, distribution jurisdictions | Confirm applicable laws and data flow; obtain qualified legal review when necessary |
| 5.35 / 5.36 independent review / compliance | Yes: security audits and findings | No periodic independent ISMS assessment established |
| 5.37 documented operating procedures | Yes: builds, response and release | Partial workflow docs; approvals and execution logs incomplete |
| 8.8 technical vulnerability management | Yes: mobile dependencies and code | CodeQL, dependency checks; manual findings treatment pending |
| 8.9 configuration management | Yes: Android manifest, Gradle, CI and repos | Version guard / reviewed configuration, change process must be documented |
| 8.10 information deletion | Yes: user-file deletion and caches | Deletion confirmations exist; test actual behavior and permissions |
| 8.12 data leakage prevention | Yes: code logs, issue reporting, APK handling | Secret/path scans; current-tree and historical signals remain unresolved in #24. R03/R09 |
| 8.15 / 8.16 logging / monitoring | Yes with privacy minimization | No documented monitoring/retention/access policy |
| 8.24 use of cryptography | Yes for signed releases and any sensitive store | 1.22.57 maintenance APK signature verified; original publisher identity, key custody and app data crypto scope are separate. R02 |
| 8.25–8.29 secure SDLC, application security requirements, secure coding and security tests | Yes | CI and local static checks provide partial evidence; current device MASVS tests remain pending. R01/R05–R10 |
| 8.32 change management | Yes: patches, PRs, tagged release chain | Version guard and exact-file receipt; no current production release attestation. R02/R10 |

**Decision log:** All entries are provisional. No control has an approved exclusion or implementation sign-off. Resolve open worksheet decisions and record applicability, rationale, implementation, evidence, accountable owner and date for each control. An offline Android app does not remove organizational responsibilities for hosting, build or signing.

Related: [risk register](risk-register.md), [audit/evidence](audit-evidence.md), [security hub](../README.md).
