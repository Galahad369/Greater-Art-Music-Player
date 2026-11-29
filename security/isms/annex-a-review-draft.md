# Annex A applicability review — draft, 24 November 2026

This is a 93-item review worksheet for the [proposed Android and repository scope](scope-and-policy.md), not an approved Statement of Applicability. The descriptions below are project-specific review questions, not ISO control text. Check the references against a licensed copy of [ISO/IEC 27001:2022](https://www.iso.org/standard/27001) before approval. See also [ISO/IEC 27002:2022](https://www.iso.org/standard/75652.html).

**Include** means there is a known reason to assess and treat the control. **Determine** means an owner must establish the facts before selecting or excluding it. No exclusions are approved. A **partial** result describes the named evidence only. Other rows are evidence requests, not operating controls. All owners, due dates, residual-risk decisions and approval dates remain unassigned.

Evidence IDs: **E1** = local static verification of Android 1.22.57/code 378 ([assessment limits](../assessments/masvs-baseline.md)); **E2** = selected-folder implementation and older tests ([migration record](../../greater-art/docs/STORAGE_MIGRATION.md)); **E3** = historical-path tools and unresolved release/ref scope ([plan](../plans/history-remediation-execution.md)); **E4** = workflow definitions and contribution controls, not a periodic audit. Risk IDs refer to the [risk register](risk-register.md).

## Organizational

| Ref | Proposal and reason for this project | Evidence to retain or decision to make |
|---|---|---|
| A.5.1 | Include: permissions and publishing need consistent rules. | Approve, distribute and review the draft policy. |
| A.5.2 | Include: key, release and incident decisions need a named owner. | Assign the roles and alternates. R02/R12. |
| A.5.3 | Include: code authors must not silently override release review. | E4 partial; define independent review and sole-maintainer exceptions. R10. |
| A.5.4 | Include: people who can change the app or publish must follow the rules. | Record onboarding, responsibilities and how exceptions are approved. |
| A.5.5 | Include: privacy and incident obligations can require regulator contact. | Identify jurisdictions, authority contacts and notification triggers. |
| A.5.6 | Include: Android and GitHub security advisories affect maintenance. | Name the feeds, responsible person and review cadence. R07/R12. |
| A.5.7 | Include: dependency, platform and account threats change. | E4 partial; show how relevant advisories become tracked decisions. R07. |
| A.5.8 | Include: storage/mixer changes have privacy and release risks. | Retain a dated risk-and-test decision for a concrete change. R01/R10. |
| A.5.9 | Include: source, runners, release files, keys and fixtures need ownership. | Maintain an asset inventory without recording secret material. |
| A.5.10 | Include: local fixtures, diagnostics and AI input can contain private data. | Approve safe-use rules and record how contributors receive them. R09/R10. |
| A.5.11 | Determine: equipment and accounts may be issued to contributors. | Confirm staffing/asset arrangements before deciding; revoke access even for unmanaged equipment. |
| A.5.12 | Include: publishable source differs from keys, logs and media. | Assign classifications and retention to each class. R02/R09. |
| A.5.13 | Include: local-only receipts must not be confused with public artifacts. | Label private evidence, release candidates and approved artifacts. R09. |
| A.5.14 | Include: copied receipts, user share intents and release distribution move data. | E1/E2 partial; verify recipient grants and approve allowed support channels. R08/R09. |
| A.5.15 | Include: accounts, Gradle secrets and media access need clear boundaries. | E1/E4 partial; approve account-access rules and test runtime authorization. R01/R05/R06. |
| A.5.16 | Include: contributor identities, automation accounts and publisher identity differ. | Inventory each identity and its enrollment, recovery and removal. R02/R10. |
| A.5.17 | Include: tokens and signing credentials protect builds and account access. | Record custody, rotation and recovery; do not publish credentials. R02. |
| A.5.18 | Include: collaborator, runner and signing access changes over time. | E4 partial; review current access and record removal checks. R02/R10. |
| A.5.19 | Include: code hosting, build tooling and distribution rely on suppliers. | List suppliers, data access and service risks. R07. |
| A.5.20 | Include: supplier terms affect retention, security and exit options. | Inspect terms for services actually used; document issues and owner decisions. |
| A.5.21 | Include: app libraries, Actions and Gradle artifacts can affect release integrity. | E4 partial; verify dependency provenance and disposition of findings. R07. |
| A.5.22 | Include: supplier policy and dependency changes can invalidate evidence. | Set review triggers; log a real update outcome. R07. |
| A.5.23 | Include: GitHub and hosted CI are in proposed scope even if the app is offline. | Document owner settings, retained data and an exit path. R07/R10. |
| A.5.24 | Include: the project needs a playbook for a report or compromised key. | Assign owners and test the response procedure. R02/R12. |
| A.5.25 | Include: path exposure, credential leaks and normal crashes need different triage. | Define escalation criteria and maintain a private decision log. R03/R12. |
| A.5.26 | Include: confirmed incidents require containment, repair and verification. | E3 preparation only; test a synthetic response, without touching public refs. R03/R12. |
| A.5.27 | Include: recurring build, release or data failures need prevention. | Link an incident to a specific changed work instruction and retest. R10/R12. |
| A.5.28 | Include: incident proof can contain sensitive path or file information. | E3 partial; agree custody, redaction and retention. R03/R09. |
| A.5.29 | Include: security rules still apply during outages and break-glass repairs. | Test read-only fallback; predefine who may authorize emergency changes. |
| A.5.30 | Include: checkout or signing-host loss must not prevent recovery. | Prove controlled restore and approved update identity without touching live history. R02/R03. |
| A.5.31 | Include: distribution, licensing and data obligations require review. | Confirm applicable regions and requirements with qualified advice. |
| A.5.32 | Include: analysis dependencies, fonts, sample media and code need permission to ship. | Inventory licenses and confirm distribution rights. R07/R09. |
| A.5.33 | Include: release, audit and incident records must survive edits and outages. | Define retention and protected storage; exercise restore. R02/R09. |
| A.5.34 | Include: support files, diagnostics and paths can identify users or maintainers. | Verify data flows, minimization, and response rights. E1/E3 partial. R03/R09. |
| A.5.35 | Include: review must be independent of implementation and risk approval. | Appoint a competent reviewer and retain audit results. R10. |
| A.5.36 | Include: a drafted policy does not prove anyone follows it. | Sample actual handling of deviations, access, risks and releases. R10. |
| A.5.37 | Include: repeatable builds and storage/incident tests protect against mistakes. | E4 partial; approve runbooks and sample their actual use. R02/R12. |

## People

| Ref | Proposal and reason for this project | Evidence to retain or decision to make |
|---|---|---|
| A.6.1 | Determine: verify whether staff or contractors gain privileged access. | Confirm personnel arrangements and decide lawful checks for the role. |
| A.6.2 | Determine: employment or vendor terms may carry security duties. | Identify arrangements and check the actual confidentiality/access terms. |
| A.6.3 | Include: humans and agent operators need safe handling rules. | Record training for credentials, evidence and release changes. R09/R10. |
| A.6.4 | Determine: personnel arrangements govern the appropriate response to violations. | Identify the process and legal authority; maintain access revocation regardless. |
| A.6.5 | Include: collaborator departure can leave access or keys at risk. | Document handover, access removal and continuing responsibilities. R02/R10. |
| A.6.6 | Determine: access to private reports, signers or media may need confidentiality terms. | Inventory recipients and obligations, including external support. R09. |
| A.6.7 | Include: maintainer workstations and hosted runners operate remotely from each other. | Confirm workstation safeguards and transfers to approved services only. R02/R09. |
| A.6.8 | Include: contributors need a way to report a suspected problem. | Verify private intake and incident escalation. R04/R12. |

## Physical

| Ref | Proposal and reason for this project | Evidence to retain or decision to make |
|---|---|---|
| A.7.1 | Determine: the location of devices and offline signing backups sets the boundary. | Identify controlled areas and supplier responsibilities before any exclusion. |
| A.7.2 | Determine: verify who can reach the build host and key backups. | Confirm entry controls for relevant locations. R02. |
| A.7.3 | Determine: working and storage locations may expose private files or keys. | Map rooms/storage and verify restrictions appropriate to the scope. |
| A.7.4 | Determine: physical monitoring needs a risk and privacy decision. | State whether supplier or local measures are necessary; avoid unneeded surveillance. |
| A.7.5 | Include: device, fire or water loss can affect signing and recovery. | Record protected backup locations and test recovery. R02. |
| A.7.6 | Determine: special managed areas may be used for signing or evidence. | Verify whether such areas exist, and decide applicable work practices. |
| A.7.7 | Include: displays, printouts and unattended devices may expose private records. | Verify screen lock and handling practices for local records. R09. |
| A.7.8 | Include: the host and test phone must not expose secrets or become easy to steal. | Assess equipment location and environmental protection. R02/R11. |
| A.7.9 | Include: laptops, phones and backups can leave the maintainer's location. | Verify encryption and inventory for equipment taken off-site. R11. |
| A.7.10 | Include: removable media may hold backups or test APKs. | Determine media in use and approve transfer, storage and disposal rules. R02/R09. |
| A.7.11 | Determine: outages may interrupt services or signing. | Establish the acceptable downtime and confirm supplier/local power arrangements. |
| A.7.12 | Determine: managed cabling and its exposure depend on the actual sites. | Record responsibility and decide whether extra protection is necessary. |
| A.7.13 | Include: device servicing can expose keys, cache or fixtures. | Approve repair workflow that protects or removes sensitive data first. R02/R09/R11. |
| A.7.14 | Include: reused or retired equipment may retain private data. | Record verified erasure or controlled disposal, not just a file deletion. R02/R09. |

## Technology

| Ref | Proposal and reason for this project | Evidence to retain or decision to make |
|---|---|---|
| A.8.1 | Include: developer and test endpoints handle source, tokens and local fixtures. | Inventory and assess protections on those endpoints. R02/R09/R11. |
| A.8.2 | Include: GitHub admins and signing/build operators have elevated rights. | E4 partial; review actual grants, approvals and time-limited elevation. R02/R10. |
| A.8.3 | Include: data must be limited to granted folders, exact URIs and approved users. | E1/E2 partial; prove scope, revoke and receiver behavior. R01/R05/R06/R08. |
| A.8.4 | Include: source and workflow changes can bypass verification if access is weak. | Review actual repo and automation access rights. R10. |
| A.8.5 | Include: repo/vendor accounts need strong authentication even without app login. | Verify MFA/recovery for suppliers and separately verify app caller trust. R06/R10. |
| A.8.6 | Include: engine and build resources can fail under load. | Measure sustained capacity; define audio underrun and host limits. #146. |
| A.8.7 | Include: the build host and dependency chain process untrusted files. | Verify current host/repository safeguards and locked build inputs. R07. |
| A.8.8 | Include: upstream and app vulnerabilities need timely treatment. | E4 partial; show dated decisions and retests. R07/R12. |
| A.8.9 | Include: Gradle, CI and manifests define offline behavior and release flags. | E1/E4 partial; compare actual configuration with approved settings. R01/R02. |
| A.8.10 | Include: deletion of user data, local cache and evidence must be deliberate. | Prove exact fixture deletion and retention enforcement. R08/R09. |
| A.8.11 | Include: diagnostic exports and support data can expose paths and media names. | E3 partial; verify reporting/export redaction with synthetic data. R03/R09. |
| A.8.12 | Include: public Git and APK distribution can leak local data. | E3/E4 partial; maintain separate current-tree and reachable-history checks. R03/R09. |
| A.8.13 | Include: keys, builds and test evidence need recoverable private backups. | Record access, retention and successful isolated restoration. R02/R09. |
| A.8.14 | Determine: resilience needs depend on acceptable outage and custody. | Set recovery targets before choosing redundant equipment or providers. R02/R12. |
| A.8.15 | Include: logs must support diagnosis without over-retaining personal metadata. | Test exact release logging and approve retention/read access. R09. |
| A.8.16 | Include: dependency, account and release anomalies need an observer. | E4 partial; verify alerts, ownership and follow-up. R07/R12. |
| A.8.17 | Include: audit and build timestamps must correlate between systems. | Verify trusted clock settings on build/CI; record UTC receipt times. |
| A.8.18 | Include: signing/rewrite utilities can bypass normal workflows. | Restrict tools and require explicit approval for sensitive operations. R02/R03/R10. |
| A.8.19 | Include: build hosts and devices should install only reviewed tools/binaries. | Verify tool origins and pinning; restrict installs on relevant systems. R07. |
| A.8.20 | Include: repo, CI and release network access remain in scope. | E1 partial for the APK only; map host/provider paths separately. R07. |
| A.8.21 | Include: hosting and CI supply network services even to an offline app. | Verify configured service controls and owner responsibilities. R07. |
| A.8.22 | Determine: isolation needs depend on the actual build, signing and test networks. | Map separation and interfaces; document how restricted workloads are isolated. R02. |
| A.8.23 | Determine: managed endpoints or build egress may require web restrictions. | Decide based on host and provider use; no APK Internet permission is not an exclusion. |
| A.8.24 | Include: signatures and protection of signing secrets matter. | E1 partial for one certificate; document production custody and data crypto scope. R02. |
| A.8.25 | Include: changes need traceable review and acceptance before release. | E4 partial; sample exact artifacts and approvals from change to release. R10. |
| A.8.26 | Include: offline access, grant boundaries and input validation are app requirements. | Link each requirement to source and an exact build/device test. R01/R05/R06/R08. |
| A.8.27 | Include: URI identity, media ownership and release gating define trust boundaries. | Maintain design decision records and verify actual behavior. R05/R06. |
| A.8.28 | Include: production code must safely process media and imported data. | E4 partial; retain source review and normal error-handling test evidence. R07/R08/R09. |
| A.8.29 | Include: build and security acceptance require both static and dynamic proof. | E1/E2 partial; run current-device controls and retain independent review. R10. |
| A.8.30 | Determine: identify any external development or hosted coding service in scope. | Record agreements and review authority; no assumed exclusion for AI tooling. R10. |
| A.8.31 | Include: debug, instrumentation, maintenance and publisher builds serve different roles. | E1 partial; prove release excludes tooling and restrict credentials per environment. R02/R10. |
| A.8.32 | Include: exact revision, version and release custody must trace each change. | E1/E4 partial; prove source binding and recorded authorization. R02/R10. |
| A.8.33 | Include: test media and diagnostics may contain private material. | Prefer owned synthetic fixtures; approve use and retention of any other media. R09. |
| A.8.34 | Include: audit tests must not damage live data, release artifacts or account access. | E3 partial; approve isolated targets, restoration and stop rules. R03/R08/R12. |

## Decisions before approval

- Confirm the organization, maintainers, devices, supplier boundaries, channels and retention rules. Decide where authority is shared and where an independent reviewer is required.
- Resolve each **Determine** row. For every exclusion, state the factual scope and risk rationale. Record implementation status, accountable person, date and evidence for every selected control. Add any necessary controls outside Annex A.
- Approve the risk method and treatment plan separately. Run the device security tests and key/recovery checks. Obtain an independent internal audit, management review and corrective-action evidence before any certification claim.
