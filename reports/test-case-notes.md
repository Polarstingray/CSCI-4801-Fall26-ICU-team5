# Test Case Notes for the Test Case Documentation (#6)

Source material for the test case documentation. Each block below has the fields the document needs; copy them into the final format.

**Spec:** System Requirements Specification (SRS), I-C-U, team Assignment 2 version (26-page PDF). Page numbers below refer to that PDF.
**Code versions:** v0.5 = `53c3b5e` (original). Current = `9b253aa` (`main` after PR #36 plus the #26 fix). The bonus fixes for m3 to m6 are marked `[BUG FIX] Bonus:` in the code. Replace this with the merge commit once it's merged.
**Environment for the results below:** Windows, Temurin JDK 21.0.13.1, Maven 3.9.16, JUnit Jupiter 5.14.5, Surefire 3.6.1.
**Command:** `mvn test "-Dmaven.test.failure.ignore=true"`. For the v0.5 column, the current `src/test` and `pom.xml` were copied onto the v0.5 code.

## Summary

| Run | Total | Passed | Failed | Errors |
|---|---|---|---|---|
| v0.5 | 19 | 1 | 17 | 1 |
| `main` before the bonus fixes (`bc6c848`) | 19 | 15 | 4 | 0 |
| Current (with bonus fixes, `9b253aa`) | 19 | 19 | 0 | 0 |

## Defect list

Severity follows the assignment's bug list. Anything not on its Critical or Major list is Minor.

| Bug | Title | Severity | Requirement(s) | Test case(s) | Fixed |
|---|---|---|---|---|---|
| C1 | Roster import always fails with "file not found" | Critical | SPEC-MNT-02-01, SPEC-DEP-02-01, SPEC-DEP-04-01 | TC-02 | Yes |
| C2 | Roster import skips the first student | Critical | SPEC-MNT-02-01, SPEC-MNT-02-02 | TC-03 | Yes |
| C3 | OCS export drops the first flagged record | Critical | SPEC-INS-07-01, SPEC-OCS-01-01, SPEC-OCS-02-01 | TC-14 | Yes |
| M1 | Student section is not stored on import | Major | SPEC-MNT-02-01, SPEC-DEP-02-01 | TC-04 | Yes |
| M2 | Lookup returns only one of several matching students | Major | SPEC-REL-02-01 (indirect) | TC-06, TC-07 | Yes |
| M3 | Unknown or empty lookup returns a fake "0000 Default Student" | Major | SPEC-ADM-UB-01-01 | TC-09, TC-10 | Yes |
| M4 | Override accepted with a blank reason | Major | SPEC-AO-04-03, SPEC-AO-04-01 | TC-12 | Yes |
| M5 | Retry after a missing image ends the intake | Major | SPEC-AO-03-01 | TC-13 | Yes |
| M6 | OCS package missing the override reason and live photo | Major | Live photo: SPEC-INS-07-01, SPEC-OCS-01-01. Reason: SPEC-AO-04-02, SPEC-OCS-02-01 (indirect) | TC-15, TC-16 | Yes |
| m1 | Last-name lookup is case-sensitive (#24) | Minor | SPEC-REL-02-01 (indirect) | TC-08 | Yes |
| m2 | Short roster rows are skipped without a warning (#22) | Minor | SPEC-MNT-02-02 | TC-11 | Yes |
| m3 | Score exactly at the 0.75 threshold is flagged | Minor | SPEC-AO-02-01, SPEC-INS-01-01 | TC-18 | Yes (bonus) |
| m4 | Plain `.txt` file accepted as a reference photo | Minor | SPEC-DEP-02-02, SPEC-ENG-02-01, SPEC-MNT-02-02 | TC-05 | Yes (bonus) |
| m5 | Second export in the same second overwrites the first ZIP | Minor | SPEC-OCS-UB-01-03, SPEC-OCS-01-01 | TC-17 | Yes (bonus) |
| m6 | Same student can be accepted twice (#26) | Minor | SPEC-STU-UB-01-01 | TC-19 | Yes (bonus) |

"Indirect" means the SRS has no requirement written for this exact behavior. Say so in the document.

- **M2 and m1:** the SRS assumes the ID card is scanned and has no keyboard lookup requirement. SPEC-REL-02-01 (p.21) lets the AO "manually enter the required identity information", which is what v0.5's lookup does. Also cite the README feature: "Universal Single-Attribute Lookup … with multi-candidate disambiguation".
- **M6 reason:** neither SPEC-INS-07-01 nor SPEC-OCS-01-01 lists the override reason. SPEC-AO-04-02 (p.8) requires the reason to be recorded, and a case summary without it is incomplete.
- **m3 to m5:** Liibaan's `reports/issue-28-bug-review.md` rates these Major. They are listed as Minor here because the assignment's Major list is fixed at six named bugs. Settle this as a team.

## Test cases

### TC-01 `SmokeTest.newDatabaseHasNoSubmissions`
- **Bug:** none (environment check)
- **Setup:** none
- **Steps:** create a new database and read all submissions.
- **Expected:** the list is empty.
- **v0.5:** Pass. **Current:** Pass.
- **Identifies a defect:** No.

### TC-02 `ZipServiceImportTest.validRosterZipImportsAllStudents`
- **Bug:** C1. **Requirement:** SPEC-MNT-02-01 (p.24): "shall accept and import the provided records."
- **Setup:** a fresh database and a valid roster ZIP with 3 students (1001 Alice Smith, 1002 Bob Smith, 1003 Charlie Brown) and a photo for each.
- **Steps:** import the ZIP.
- **Expected:** no exception; 3 students imported.
- **v0.5 actual:** Fail. `FileNotFoundException: Roster ZIP file not found` even though the file exists. Cause: the real existence check was commented out and replaced by an unconditional `throw`.
- **Current:** Pass.

### TC-03 `ZipServiceImportTest.firstDataRowIsImported`
- **Bug:** C2. **Requirement:** SPEC-MNT-02-01; SPEC-MNT-02-02 (the skipped row is not reported).
- **Setup:** same as TC-02.
- **Steps:** import the ZIP, then look up 1001.
- **Expected:** student 1001 (Alice), the first data row, is found.
- **v0.5 actual:** Fail. It stops at the C1 exception, so the first-row bug is hidden on v0.5. Cause in code: the loop skips `i <= 1` (header and row 1) instead of `i == 0`.
- **Current:** Pass.

### TC-04 `ZipServiceImportTest.importStoresAllStudentFields`
- **Bug:** M1. **Requirement:** SPEC-MNT-02-01, SPEC-DEP-02-01 (p.14).
- **Setup:** same as TC-02.
- **Steps:** import the ZIP, then look up 1002.
- **Expected:** first name Bob, last name Smith, email `bob.smith@university.edu`, section `CS101-B`, reference photo linked.
- **v0.5 actual:** Fail. It stops at the C1 exception, so the bug is hidden on v0.5. Cause in code: the section is hard-coded to `""`.
- **Current:** Pass.

### TC-05 `ZipServiceImportTest.textFileIsNotUsedAsReferencePhoto`
- **Bug:** m4. **Requirement:** SPEC-DEP-02-02 (p.14): "official university student reference photo files"; SPEC-ENG-02-01 (p.18): facial comparison between two images; SPEC-MNT-02-02.
- **Setup:** a roster ZIP whose only photo is `photos/1001.txt` containing plain text.
- **Steps:** import the ZIP, then look up 1001.
- **Expected:** no reference photo is linked to 1001.
- **v0.5 actual:** Error. It stops at the C1 exception.
- **Before the bonus fix (`bc6c848`):** Fail. The stored reference photo path ends in `icu_data\photos\1001.txt`. Cause: `.txt` is in the list of accepted photo extensions.
- **Current:** Pass. Fix (bonus): `.txt` was removed from the accepted extensions in `ZipService.locateReferencePhoto`.

### TC-06 `DatabaseManagerLookupTest.sharedFirstNameReturnsAllCandidates`
- **Bug:** M2. **Requirement:** SPEC-REL-02-01 (indirect) and the README feature.
- **Setup:** students 1001 Alice Smith, 1002 Bob Smith, 1003 Charlie Brown, 1012 Alice Johnson are inserted directly.
- **Steps:** look up `Alice`.
- **Expected:** `[1001, 1012]`.
- **v0.5 actual:** Fail. `expected: <[1001, 1012]> but was: <[1001]>`. Cause: the SQL query ends with `LIMIT 1`, so the disambiguation prompt never appears.
- **Current:** Pass.

### TC-07 `DatabaseManagerLookupTest.sharedLastNameReturnsAllCandidates`
- **Bug:** M2. **Requirement:** same as TC-06.
- **Setup:** same as TC-06.
- **Steps:** look up `Smith`.
- **Expected:** `[1001, 1002]`.
- **v0.5 actual:** Fail. `expected: <[1001, 1002]> but was: <[1001]>`.
- **Current:** Pass.

### TC-08 `DatabaseManagerLookupTest.lastNameLookupIgnoresCase`
- **Bug:** m1 (#24). **Requirement:** SPEC-REL-02-01 (indirect).
- **Setup:** same as TC-06.
- **Steps:** look up `brown` (lowercase).
- **Expected:** `[1003]`.
- **v0.5 actual:** Fail. `but was: <[0000]>` (the fake student from M3). On the code just before the fix (`f84c638`) it returns `[]`. Cause: ID, first name, and email are compared with `LOWER()`, but last name is not.
- **Current:** Pass.

### TC-09 `DatabaseManagerLookupTest.unknownIdentifierReturnsNoStudents`
- **Bug:** M3. **Requirement:** SPEC-ADM-UB-01-01 (p.18): when identity "cannot be … verified", continue and direct the user to an alternative.
- **Setup:** same as TC-06.
- **Steps:** look up `9999`.
- **Expected:** empty list, so the CLI shows "NO MATCH".
- **v0.5 actual:** Fail. `expected: <[]> but was: <[0000]>`. The fake "0000 Default Student" is returned and can then be verified and logged.
- **Current:** Pass.

### TC-10 `DatabaseManagerLookupTest.emptyInputReturnsNoStudents`
- **Bug:** M3. **Requirement:** same as TC-09.
- **Setup:** same as TC-06.
- **Steps:** look up an empty string.
- **Expected:** empty list.
- **v0.5 actual:** Fail. `expected: <[]> but was: <[0000]>`.
- **Current:** Pass.

### TC-11 `MainIntakeFlowTest.rosterImportReportsSkippedRows`
- **Bug:** m2 (#22). **Requirement:** SPEC-MNT-02-02 (p.24): "shall report the records that failed to import."
- **Setup:** a roster ZIP whose only data row has 4 fields (`1004,Diana,Prince,d@university.edu`, no section).
- **Steps:** run the CLI: `1`, the ZIP path, `5`.
- **Expected:** the console reports the skipped row (line 2 or student 1004).
- **v0.5 actual:** Fail. It hits the C1 error first. On `f84c638` (C1 fixed) the console shows `SUCCESS: Imported 0 student records` with no warning.
- **Current:** Pass. It prints `WARNING: Skipped roster line 2 (fewer than 5 fields).`

### TC-12 `MainIntakeFlowTest.overrideWithBlankReasonIsRejected`
- **Bug:** M4. **Requirement:** SPEC-AO-04-03 (p.8): an override without a reason "shall reject the request"; SPEC-AO-04-01 (p.7).
- **Setup:** student 1002 with a reference image; a different "imposter" capture image.
- **Steps:** run the CLI: `2`, `1002`, the imposter image path, `y` (override), an empty reason, `5`.
- **Expected:** no `ACCEPTED_WITH_OVERRIDE` record with a blank reason.
- **v0.5 actual:** Fail. The console shows `OVERRIDE LOGGED -> Submission ACCEPTED_WITH_OVERRIDE (Log #1).`
- **Current:** Pass. The override is rejected and the submission is logged as `FLAGGED`.

### TC-13 `MainIntakeFlowTest.retryAfterMissingImageContinuesIntake`
- **Bug:** M5. **Requirement:** SPEC-AO-03-01 (p.7): retry a step "without resetting the entire transaction".
- **Setup:** student 1002 with a reference image; a matching capture image.
- **Steps:** run the CLI: `2`, `1002`, a path that does not exist, `y` (retry), the matching image path, `5`.
- **Expected:** the intake continues and 1002 is logged `ACCEPTED`.
- **v0.5 actual:** Fail. The console shows `Retry unavailable in current session. Exiting intake...`
- **Current:** Pass.

### TC-14 `ZipServiceExportTest.exportIncludesEveryFlaggedAndOverriddenSubmission`
- **Bug:** C3. **Requirement:** SPEC-INS-07-01 (p.6); SPEC-OCS-01-01 (p.15): a "complete" evidence package; SPEC-OCS-02-01 (p.15–16).
- **Setup:** 3 submissions logged: 1 `FLAGGED`, 2 `ACCEPTED_WITH_OVERRIDE`, 3 `FLAGGED`.
- **Steps:** export the OCS package and read the CSV.
- **Expected:** log IDs `[1, 2, 3]`.
- **v0.5 actual:** Fail. `expected: <[1, 2, 3]> but was: <[2, 3]>`. Cause: with 2 or more records the loop starts at index 1.
- **Current:** Pass.

### TC-15 `ZipServiceExportTest.exportIncludesOverrideReason`
- **Bug:** M6 (reason). **Requirement:** SPEC-AO-04-02 (p.8), SPEC-OCS-02-01 (indirect).
- **Setup:** 1 `ACCEPTED_WITH_OVERRIDE` submission with reason `Verified with photo ID`.
- **Steps:** export and read the CSV `override_reason` column.
- **Expected:** `Verified with photo ID`.
- **v0.5 actual:** Fail. `expected: <Verified with photo ID> but was: <>`. Cause: the format string writes an empty column.
- **Current:** Pass.

### TC-16 `ZipServiceExportTest.exportIncludesLiveCaptureImage`
- **Bug:** M6 (live photo). **Requirement:** SPEC-INS-07-01 and SPEC-OCS-01-01 both list the "live presenter photo".
- **Setup:** 1 `FLAGGED` submission with a live capture image `live_1002.jpg`.
- **Steps:** export and list the ZIP entries.
- **Expected:** the ZIP contains `live_1002.jpg`.
- **v0.5 actual:** Fail. `Entries found: [ocs_flagged_report.csv]`. Only the CSV is exported.
- **Current:** Pass.

### TC-17 `ZipServiceExportTest.sameSecondExportsPreserveEarlierArchive`
- **Bug:** m5. **Requirement:** SPEC-OCS-UB-01-03 (p.16): reject attempts to overwrite image evidence in an audit package; SPEC-OCS-01-01: "tamper-evident" package.
- **Setup:** 1 `FLAGGED` submission.
- **Steps:** wait for the start of the next second; export; log a second flagged submission; export again to the same folder (both exports fall in the same second); re-read the first ZIP.
- **Expected:** the first ZIP still contains only log `[1]`.
- **v0.5 actual:** Fail. `expected: <[1]> but was: <[2]>`. The first ZIP was overwritten. Record 1 is also missing because of C3.
- **Before the bonus fix (`bc6c848`):** Fail. `expected: <[1]> but was: <[1, 2]>`. Cause: the file name has only 1-second precision and is overwritten without a check.
- **Current:** Pass. Fix (bonus): when the file name is taken, the export adds `_2`, `_3`, … (e.g. `OCS_Evidence_Export_20261216_140501_2.zip`) and opens the file with `CREATE_NEW`, so an existing package is never replaced.
- **Notes:** the test waits until a new second starts before the first export, so both exports normally share a file name. It exports CSV-only packages, so its link to SPEC-OCS-UB-01-03 (image evidence) would be exact only if a live image were added.

### TC-18 `ImageMatchServiceTest.scoreEqualToThresholdIsAccepted`
- **Bug:** m3. **Requirement:** SPEC-AO-02-01 (p.7): alert when results "fall below the configured threshold"; SPEC-INS-01-01 (p.3): the threshold is what's "required for auto-acceptance".
- **Setup:** none.
- **Steps:** call `isMatchPassed(0.75)`.
- **Expected:** `true`.
- **v0.5 actual:** Fail. `expected: <true> but was: <false>`.
- **Before the bonus fix (`bc6c848`):** Fail (same). Cause: `score > MATCH_THRESHOLD` should be `>=`. In the CLI, a 0.75 score prints `VERIFICATION FLAGGED -> Score below threshold (0.75).`
- **Current:** Pass. Fix (bonus): `ImageMatchService.isMatchPassed` now uses `score >= MATCH_THRESHOLD`.

### TC-19 `MainIntakeFlowTest.secondSubmissionFromSameStudentIsNotAccepted`
- **Bug:** m6 (#26). **Requirement:** SPEC-STU-UB-01-01 (p.12): if a Student ID has already been recorded as "Accepted", "flag the incoming exam as a duplicate."
- **Setup:** student 1002 with a reference image; a matching capture image.
- **Steps:** run the CLI: `2`, `1002`, the matching image path, then `2`, `1002`, the matching image path again, `5`. Count the `ACCEPTED` submissions for 1002.
- **Expected:** exactly 1 `ACCEPTED` submission for 1002.
- **v0.5 actual:** Fail. `The same student was accepted more than once.` Both intakes were logged `ACCEPTED`.
- **Before the bonus fix (`3640c47`):** Fail (same). Cause: intake has no duplicate check.
- **Current:** Pass. Fix (bonus): intake calls `DatabaseManager.hasAcceptedSubmission`; if the student is already accepted, the new exam is logged `FLAGGED` with reason "Duplicate submission: student already accepted" and the console shows `DUPLICATE FLAGGED`.
- **Notes:** v0.5 has no exam-session concept, so any earlier accepted submission in `icu.db` counts. Deleting `icu.db` starts a new session.

## Bugs hidden by other bugs on v0.5

- **C1 hides other import tests.** TC-03, TC-04, TC-05 and TC-11 can't reach their own checks on v0.5 because C1 throws first. Their bugs were confirmed on the code after C1 was fixed.
- **C3 overlaps TC-17.** On v0.5, TC-17's actual result is also affected by C3.
- **M3 changes TC-08's result.** On v0.5, TC-08 returns the fake student `0000` instead of an empty list.

## Findings not counted as defects

| Item | Requirement | Status |
|---|---|---|
| #23 A comma inside a CSV field breaks the record | SPEC-MNT-02-01 / 02-02 | No test. |
| #25 Re-importing keeps stale photos | SPEC-DEP-02-01 | No test. |
| #18 Any answer other than `y` declines the override | SPEC-USE-01-02 (weak) | Not a defect. |
| Raw ISO timestamps in the log display | SPEC-INS-03-01 sets no format | Not a defect. |

## Out of scope for v0.5

The SRS also requires AO identity in logs (SPEC-INS-03-01, SPEC-AO-05-01) and an ID card image and exam header in the evidence package (SPEC-INS-07-01, SPEC-OCS-01-01). The v0.5 prototype has none of these features, so they are missing features, not bugs. Mention them as out of scope rather than listing them as defects.
