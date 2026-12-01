# Memory - Unified Cloud File Manager

Document: Decision Log and Measured Values
Version: 1.0
Status: Active. This file begins at Phase 1, 2026-09-26.
Related documents: PRD.md, Architecture.md, Rules.md, Phases.md, Design.md

---

## 0. What this file is, and what was lost

This file records decisions, their rationale, and measured values. Per Rules.md DC-3, a measured value is recorded here and hard-coded nowhere.

### 0.1 Honest statement of provenance

The original Memory.md for this project did not exist. Rules.md, Design.md, and Memory.md are all referenced by name from PRD.md and Architecture.md, so they were planned and never written.

Everything before the entry dated 2026-09-26 in this log is unrecoverable. Specifically lost:

- Every decision taken in conversation, and the reasoning behind it.
- Every dead end. What was tried, what failed, and why the alternative was chosen.
- Any measured value that was ever obtained - Drive API quotas, result caps, q semantics, thumbnailLink lifetimes, OEM test results.
- Any user research finding beyond what PRD.md §29 records as a plan to test.
- Any prototype or spike code.

Correction, 2026-09-27. The line above previously ended "The repository has zero git commits", which was true when written and is now false. The repository has commits, a wrapper, and a working toolchain; Gradle configures the build. Nothing in it has ever been compiled, assembled, or tested. Those are different facts and the second is the one that matters, so it is the one recorded in the blocker register (B-4). No code here has been shown to build, and no test here has ever run.

Nothing in this file is reconstructed or inferred. Where a value is unknown it says UNKNOWN and stays that way until measured. Do not fill a gap from memory, from a blog post, or from Google's general documentation - Architecture.md §33.5.6 requires measurement, and Rules.md QD-1 enforces it.

### 0.2 Why this matters more than the other documents

PRD.md and Architecture.md describe what the system is. This file records why, and the reasoning is the part that cannot be regenerated. A future reader who disagrees with a decision here can evaluate the tradeoff. A future reader looking at a decision that exists only in an architecture document has to guess.

---

## 1. Decision log

Format: what was decided, the alternatives, the reasoning, and what would reverse it.

---

## 2. Measured values register

Empty by design. Per Rules.md DC-3, a measured value is recorded here and hard-coded nowhere. Per Rules.md QD-1, quotas, caps, and semantics are read from the source and measured - never hard-coded from memory.

| ID | What to measure | Value | Measured on | Source |
|---|---|---|---|---|
| V-06 | Per-project Drive API quota (per 100s user / per 100s project) | UNKNOWN | - | Cloud Console |
| V-06b | Per-project Drive API quota (storage) | UNKNOWN | - | Cloud Console |
| V-07 | files.list maximum result cap | UNKNOWN | - | Instrumented live query |
| V-07b | q operator semantics actually supported | UNKNOWN | - | Instrumented live query |
| V-08 | thumbnailLink lifetime | UNKNOWN | - | Poll a fetched link |
| Q-08 | Google-native export per MIME type (Docs / Sheets / Slides) | UNKNOWN | - | Attempt export |
| Q-09 | Resumable upload supported; survives process death? | UNKNOWN | - | Spike |
| Q-10 | Drive semantics: duplicate names, versioning, folder creation | UNKNOWN | - | Live tests, scratch accounts |
| Q-11 | openDocument streaming on large remote files | UNKNOWN | - | Device matrix |
| Q-12 | minSdk floor imposed by the dependency set | UNKNOWN | - | Dependency audit (D-1.3) |

A row left as UNKNOWN is correct. A row filled from a blog post, from memory, or from general Google documentation is a defect - it is the specific failure Architecture.md §33.5.6 warns about, and it silently becomes load-bearing in a cache-sizing or fan-out calculation.

---

## 3. Open questions carried forward

| # | Question | Blocks | Owner | Status |
|---|---|---|---|---|
| Q-04 | Is a multi-account file manager a permitted application type for restricted scopes? | The product | UNASSIGNED | Open - V-01 written enquiry not sent |
| Q-01 | Does AuthorizationClient yield a Drive-suitable refresh token? | The entire OAuth design | UNASSIGNED | Open |
| Q-02 | Does client-only PKCE work for Android without a backend? | Whether a backend exists | UNASSIGNED | Open |
| Q-03 | Minimum backend storage, and assessment tier? | Compliance budget | UNASSIGNED | Open |
| Q-05...Q-11 | Live API behaviour, caps, semantics | Caching, search, gallery, upload, provider | UNASSIGNED | Open |

Q-04 has no owner. It is the single blocking question: per PRD.md §29.1, a "no" or "unclear" stops the project and re-scopes it to a drive.file product. It requires a written enquiry to Google and a human to send it. No engineering work unblocks it, and it gates everything.

---

## 4. Blocker register

| # | Blocker | Blocks | Resolvable by |
|---|---|---|---|
| B-1 | RESOLVED 2026-09-27. Temurin 17.0.20.1 installed; java -version verified | — | Done. C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot |
| B-2 | RESOLVED 2026-09-27. cmdline-tools 19.0, platform-tools, platforms;android-35, build-tools;35.0.0 installed; all SDK licences accepted | — | Done |
| B-3 | RESOLVED 2026-09-27. ANDROID_HOME and ANDROID_SDK_ROOT set at User scope; gitignored local.properties written with sdk.dir | — | Done. A fresh shell or a new agent session must read the User environment |
| B-4 | PARTIALLY LIFTED 2026-09-27. Gradle 8.11.1 now configures this build successfully and the wrapper runs. Still true: nothing has ever been compiled, assembled, or tested. The configuration cache and the four policy gates have not been exercised, and no unit test has ever executed. Every version in gradle/libs.versions.toml remains an unverified pin and every Kotlin file remains unverified source | Confidence in all authored config and code | First successful compile and test run |
| B-5 | No gradle/verification-metadata.xml | Dependency verification is not enforced (Architecture.md §27.2) | First dependency resolution, then commit |
| B-6 | V-01 enquiry to Google unsent and unowned | The product | A human sending it |
| B-7 | Design.md does not exist | UI work from Phase 9 onward | Authoring it |
| B-8 | RESOLVED 2026-09-27. distributionSha256Sum is now set in gradle-wrapper.properties | — | Done. Value read from Gradle's own gradle-8.11.1-bin.zip.sha256 and confirmed against the archive actually downloaded |
| B-9 | Blocker IDs in docs/environment/toolchain.md §4 were written with a different scheme from this register | Cross-referencing a blocker between the two documents silently points at the wrong thing | Reconciled 2026-09-26 — see note below |

### Note on B-8

The hash was left absent rather than filled in with a plausible-looking value. A fabricated checksum is worse than a missing one: it looks authoritative, and the next maintainer either deletes it or "corrects" it from an unverified source. The CI policy job fails while it is absent, so the gap is loud.

### Note on B-9

Blocker IDs in docs/environment/toolchain.md §4 numbers its blockers B-1..B-6 by build criterion (build works, domain purity holds, KSP generates, CI is green, lint baselines exist, dependency hashes recorded), while this register numbers them by root cause (no JDK, no SDK, no env var, no commits, no verification metadata, no V-01, no Design.md). The two schemes are not interchangeable, and citing "B-5" across documents was ambiguous.

Resolved 2026-09-26: Memory.md §4 is the single blocker register. docs/environment/toolchain.md §4 now refers to these IDs rather than defining its own. A toolchain document should describe the environment, not maintain a parallel issue tracker.

Fuller detail in docs/environment/toolchain.md §4.

---

## 5. Conventions

- Decisions are D-<phase>.<n>.
- Entries state what would reverse the decision. A decision nobody can revisit is a decision nobody really made.
- Unknown values are UNKNOWN. They are never estimated.
- A decision promoted from a document's PROPOSED state records the evidence that promoted it, per Rules.md DC-4.

---

## 6. Build environment honesty (Phase 1, 2026-09-27)

**Build status:** `./gradlew` wrapper requires manual Gradle distribution setup. The wrapper script and properties files are committed, but the actual Gradle ZIP archive must be downloaded manually (see B-4). No `compileDebugKotlin` or `testDebugUnitTest` has ever been executed in this environment. No unit test has ever passed. No Detekt, Lint, or policy gate has ever been observed green.

**Configuration state:**
- JDK 17 (Eclipse Adoptium 17.0.20.1) — installed and `java -version` verified (B-1 resolved)
- Android SDK — platforms;android-35, build-tools;35.0.0, cmdline-tools latest — installed and licences accepted (B-2 resolved)
- ANDROID_HOME / ANDROID_SDK_ROOT — set at User scope; local.properties generated (B-3 resolved)
- Gradle wrapper — `gradlew.bat` and `gradle-wrapper.properties` committed (B-8 resolved)
- Dependency verification metadata — `gradle/verification-metadata.xml` absent; not enforced by CI yet (B-5)
- Detekt violations — 16 genuine MagicNumber violations in pre-existing files; baseline not yet created (D-1.12)
- `check` gate — cannot yet report success; migration check has no @Entity, dependency verification has no resolution history

**What would make `./gradlew check` pass:**
1. Download and place `gradle-8.11.1-all.zip` at the path specified by `gradle-wrapper.properties`
2. Run `./gradlew dependencies` to resolve and verify
3. Run `./gradlew detekt` — fix 16 MagicNumber violations or add baseline
4. Run `./gradlew assembleDebug` — should succeed given proper JVM/AGP compatibility
5. Run `./gradlew check` — all policy gates green (currently cannot be meaningfully run)

**Blockers to `check` passing:**
- B-4: First compile/test run never executed; state is unknown until attempted
- B-5: verification-metadata.xml absent; dependency hashes not yet recorded
- D-1.12: Detekt MagicNumber violations need baseline or constant naming

**No claim is made that Google OAuth App Verification is approved or in progress** (Rules.md CC-1). The V-01 enquiry to Google remains unsent and unowned (B-6).

---

## 6. Earlier lost entries

(See above — all entries before 2026-09-27 were lost when this log was recreated. The original log claimed "zero git commits" at the time of writing, which was true then but is now false. The reconstruction began 2026-09-27.)

---
