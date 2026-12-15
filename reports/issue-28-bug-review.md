# Bug candidate review for #28

**Prepared by:** Liibaan (Liibon)
**Date tested:** 2026-12-15 (America/Chicago)
**Application commit reviewed:** `51f04490088179fee42a8bb59efaa2451389f1cb` (main)
**JUnit suite tested:** `a043fe4905953a2f4f5c16bfff10467150ecb8a5` (PR #30)
**Related task:** #28 Find Bugs (Minor) In Each file

The four requested candidates were checked against the team's [Assignment 2 SRS](https://docs.google.com/document/d/1BHEnNGYUI7RZgKSe9qkLHqCZQ0aFRGMoH6FPc2J7WiM/edit) and reproduced on the unchanged application. The table distinguishes observed behavior from the recommended severity. The project's `TESTING_GUIDE.md` defines Minor as cosmetic or edge-case formatting, Major as a broken core requirement, and Critical as a crash or data loss.

| Candidate | Observed result | Assessment |
|---|---|---|
| Score exactly 0.75 | Logged as `FLAGGED` with “Score below threshold (0.75).” | Confirmed defect; Major, outside the Minor list |
| `.txt` reference photo | Plain text was imported as a reference photo; identical text used as a live capture scored 1.00 and was `ACCEPTED` | Confirmed defect; recommend Major because it affects verification |
| Two exports in one second | Both operations returned the same filename; the second ZIP replaced the earlier snapshot | Confirmed collision; recommend Major and review the evidence-loss impact |
| Raw ISO timestamps | The CLI printed the stored timestamp, including fractional seconds | Cosmetic improvement candidate; no timestamp-format requirement violation established |

No new cosmetic SRS violation was established by these four checks. The timestamp display can be proposed as a Minor usability improvement. The `.txt` and export findings should be reviewed for their functional impact before being assigned Minor severity.

## Environment and validation

| Item | Value |
|---|---|
| OS | macOS 15.3.2 (24D81), arm64 |
| Java | Oracle JDK 21.0.1 |
| Maven | Apache Maven 3.9.9 |
| Test framework | JUnit Jupiter 5.14.5, Surefire 3.6.1 |
| Execution | Terminal; isolated working directories and synthetic student data |
| Latest JUnit suite | 16 tests, 13 passed, 3 failures, 0 errors, 0 skipped |

The original 13 test cases still pass. Three added JUnit cases now identify the threshold, text-photo, and export defects with failing assertions. The execution report records [each new result](test-execution-report.md#latest-junit-defect-tests). The separate [reproduction script](reproduce-issue28.py) remains available for CLI observations, including timestamp display. Application code and the original 13 test cases are unchanged.

## C28-01: Score equal to the threshold is rejected

**Severity:** Major.
**Requirement:** `SPEC-AO-02-01`. The alert condition is a result below the configured threshold. Equality does not satisfy that condition; the expected boundary behavior is acceptance. The incorrect “below” explanation also affects the clarity required by `SPEC-USE-01-01`.

**JUnit test:** `ImageMatchServiceTest.scoreEqualToThresholdIsAccepted` fails on the current implementation.

**Code:** `src/main/java/edu/icu/service/ImageMatchService.java:57` uses `score > MATCH_THRESHOLD`; the rejection message is at `src/main/java/edu/icu/Main.java:136`.

**Preconditions:** Run the reproduction script below. Its `threshold` directory contains an isolated `icu.db`, student 1001, `reference.jpg`, and `capture.jpg`. These synthetic byte fixtures have exactly 75 matching positions out of 100, isolating the prototype's score calculation. They are not a facial-recognition accuracy test. Manual reruns add log entries, so the log number can increase.

**Steps to reproduce manually:**

1. Launch `edu.icu.Main` with the `threshold` directory as the working directory.
2. Enter `2` for Student Lookup & Exam Intake.
3. Enter `1001`.
4. Enter the absolute path to that directory's `capture.jpg`.
5. At the override prompt, enter `n`.
6. Enter `3` to view the session logs, then `5` to exit.

**Expected:** A score of exactly 0.75 is accepted.

**Actual:**

```text
Computed Image Similarity Score: 0.75 (Threshold: 0.75)
VERIFICATION FLAGGED -> Score below threshold (0.75).
SUBMISSION FLAGGED -> Logged for OCS review (Log #1).
```

The database recorded `match_score = 0.75` and `status = FLAGGED`.

## C28-02: Plain text can be used as a reference photo

**Recommended severity:** Major. Importing an unsupported extension alone might be treated as a small validation issue, but the reproduced result also permits acceptance without image data.

**Requirements:** `SPEC-DEP-02-02` concerns official student reference photographs linked to student IDs; `SPEC-ENG-02-01` concerns comparing a live image with an official reference photo. Neither requirement specifies a filename-extension allowlist. This report concerns confirmed plain-text content being treated as photographic input, rather than the extension alone. `ZipService` also documents JPG/PNG input in its import method comment.

**JUnit test:** `ZipServiceImportTest.textFileIsNotUsedAsReferencePhoto` fails on the stored `.txt` path.

**Code:** `src/main/java/edu/icu/service/ZipService.java:114` includes `.txt` in the reference-photo extensions. `ImageMatchService.computeSimilarityScore` reads file bytes and returns 1.0 for identical content without validating image content.

**Preconditions:** Use the script's `text-photo/text-photo-roster.zip`. It contains one roster row for student 1002 and a `photos/1002.txt` entry containing only:

```text
This is plain text, not a student photograph.
```

The same directory contains `live.txt` with identical content.

**Steps to reproduce manually:**

1. Launch `edu.icu.Main` in a new, empty working directory.
2. Enter `1` and the absolute path to `text-photo-roster.zip`.
3. Enter `2`, then `1002`.
4. Enter the absolute path to `live.txt` as the live capture.
5. Enter `3` to view the resulting acceptance log, then `5` to exit.

**Expected:** Plain text is not treated as a reference photograph or a valid live image. Invalid image input should be identified, with an appropriate retry or alternative verification action.

**Actual:** The stored reference path ended in `icu_data/photos/1002.txt`; the console reported:

```text
Computed Image Similarity Score: 1.00 (Threshold: 0.75)
VERIFICATION PASSED -> Submission ACCEPTED (Log #1).
```

The database recorded `match_score = 1.0` and `status = ACCEPTED`.

## C28-03: Same-second exports replace an earlier ZIP

**Recommended severity:** Major, subject to team triage. A completed export file is silently replaced. If an earlier package holds the only copy of evidence that becomes unavailable, the project's data-loss criterion would justify Critical severity. The reproduction establishes replacement of the ZIP snapshot; it does not establish loss of the source database or destruction of captured image bytes.

**Related requirements:** `SPEC-INS-07-01` and `SPEC-OCS-02-01` concern evidence-package and timestamped case-summary export. `SPEC-OCS-UB-01-03` additionally protects packaged image evidence, but this reproduction uses CSV-only packages and does not independently demonstrate image-evidence destruction. The SRS does not explicitly prescribe a unique-filename scheme.

**JUnit test:** `ZipServiceExportTest.sameSecondExportsPreserveEarlierArchive` fails because the first archive changes from IDs `[1]` to `[1, 2]`.

**Code:** `src/main/java/edu/icu/service/ZipService.java:132` formats filenames to whole seconds. Line 135 opens the destination with `FileOutputStream`, which replaces existing contents without a collision check or warning.

**Reproduction:** The script starts one CLI process with a fresh database and one flagged submission, performs an export, saves its bytes for comparison, adds a second synthetic flagged submission, and performs another export to the same directory. It retries in a fresh directory if the clock crosses a second boundary. Both CLI calls must return the same path for the collision to count as reproduced.

**Expected:** Preserve the first completed export using a unique destination, or explicitly reject/confirm replacement.

**Actual:** Both success messages named:

```text
OCS_Evidence_Export_20261215_100110.zip
```

Only one ZIP remained in the export directory. Its CSV changed from one data row to two, confirming that the first snapshot was replaced. Both operations reported success without an overwrite warning.

| Snapshot | SHA-256 |
|---|---|
| First export, saved before replacement | `0f52331cbee7331eaf21d2c5b81f9db3e6108c97a96fdf8e7d1bff81c1ed6b0d` |
| Second export at the same path | `a82cc9be00997274aea9575c3c0d41f26d03681841bc925588b97b3bb1db9a76` |

This is a timed reproduction. Typing the two export commands manually may cross a second boundary and miss the condition; the script is the repeatable way to exercise it.

## C28-04: Session logs display raw ISO timestamps

**Assessment:** Minor cosmetic improvement candidate; not a demonstrated SRS defect.

**Related requirement:** `SPEC-INS-03-01` requires timestamps in displayed submission logs. The reviewed specification does not require a particular date format or prohibit fractional seconds. This finding concerns formatting only; it does not assess the other fields required by that specification.

**Code:** `src/main/java/edu/icu/data/DatabaseManager.java:153` stores `ISO_LOCAL_DATE_TIME`. `src/main/java/edu/icu/model/Submission.java:33` passes that timestamp directly into the display string, which `Main.handleViewLogs` prints.

**Steps to reproduce:**

1. Complete any intake so a submission is logged.
2. Enter `3` for View All Session Logs.
3. Inspect the `Time:` field.

**Observed:**

```text
Time: 2026-12-15T10:01:07.839474
```

**Suggested improvement:** Display a consistent date and time at whole-second precision, such as `2026-12-15 10:01:07`, while preserving the original timestamp and precision in storage. This is a proposed presentation preference, not an existing SRS acceptance criterion.

## Run the checks

From the repository root, with Java 17 or 21, Maven, and Python 3 installed:

```bash
mvn test "-Dmaven.test.failure.ignore=true"
mvn dependency:build-classpath "-Dmdep.outputFile=target/dependency-classpath.txt"
python3 reports/reproduce-issue28.py
```

The three JUnit failures are expected while the defects remain. The ignore flag above allows the commands to continue; it does not change Surefire results.

The script writes `target/issue28-evidence/observations.json`, CLI transcripts, synthetic input files, SQLite databases, and the saved first ZIP snapshot. It refuses to reuse an existing evidence directory. For a later run, choose a new location:

```bash
python3 reports/reproduce-issue28.py --output target/issue28-evidence-2
```

Each case launches the application in its own working directory. It does not use a project-root `icu.db`. A later fix may change the observations; compare the output to the expected behavior above. These findings remain subject to team severity review, and this report does not close #28.
