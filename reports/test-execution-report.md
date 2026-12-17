# Unit Test Execution Report - I-C-U v0.5

**Prepared by:** Liibaan (Liibon)
**Updated by:** Jehoon, 2026-12-16 (latest 19-test results)
**Issue:** #7 Validate test execution reports show expected results
**Latest run:** 2026-12-16, finished 20:33 CST
**Earlier runs:** 2026-12-13 (13 tests), 2026-12-15 (16 tests) and 2026-12-16 13:34 (18 tests), summarized at the end

All 19 current tests were run against four versions of the application code:

| Version | Commit | Description |
|---|---|---|
| v0.5 | `53c3b5e4be0d7d56231cc12577a6230a609b65ae` | Original code as delivered |
| Before bonus fixes | `bc6c8484ed97dff47cddc9b187e53630d2bd9c02` | `main` after PR #31: critical, major, #22 and #24 fixed |
| PR #36 | `3640c47` | `main` after PR #36: adds the bonus fixes for the three #28 defects and the #26 test |
| Current | `9b253aa73c9d246a6b44309d589e94b8125e1bc1` | `jehoon/fix-26-duplicate`: adds the bonus fix for #26 |

The same `src/test` folder and `pom.xml` from `3640c47` were used for every run; the #26 fix changes application code only. The original v0.5 has no test folder or JUnit/Surefire configuration, so they were copied into each worktree. The application code in each worktree was unchanged. Once `jehoon/fix-26-duplicate` is merged, the Current row applies to the merge commit on `main`.

## Environment

| Item | Value |
|---|---|
| OS | Microsoft Windows 11 Pro 10.0.26200, 64-bit |
| JDK | Eclipse Temurin 21.0.13.1 |
| Build tool | Apache Maven 3.9.16 |
| Test framework | JUnit Jupiter 5.14.5, Maven Surefire 3.6.1 |
| Command | `mvn --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"` |

Each older version ran in a fresh `git worktree`; Current ran in the project checkout. Intake tests (`MainIntakeFlowTest`) run under `target/test-workdir`. Results were read from `target/surefire-reports/TEST-*.xml`.

## Summary

| Version | Total tests | Passed | Failed | Errors | Skipped |
|---|---|---|---|---|---|
| v0.5 (`53c3b5e`) | 19 | 1 | 17 | 1 | 0 |
| Before bonus fixes (`bc6c848`) | 19 | 15 | 4 | 0 | 0 |
| PR #36 (`3640c47`) | 19 | 18 | 1 | 0 | 0 |
| Current (`9b253aa`) | 19 | 19 | 0 | 0 | 0 |

- **v0.5:** all 18 defect tests fail or error. Only the environment smoke test passes.
- **Before bonus fixes:** the three #28 tests and the #26 test fail.
- **PR #36:** only the #26 test fails.
- **Current:** all 19 tests pass, and none are skipped.

Maven reported `BUILD SUCCESS` for every run because `maven.test.failure.ignore=true` was set. The Surefire totals above show the actual results.

## Results by test

Severity follows the assignment's bug list; findings not on its Critical or Major list are Minor. Bug IDs match the test case documentation and `reports/test-case-notes.md`.

### Environment check: `SmokeTest`

| # | Test | Checks | Bug | Severity | v0.5 | Before bonus | PR #36 | Current |
|---|---|---|---|---|---|---|---|---|
| 1 | `newDatabaseHasNoSubmissions` | Test setup works (JDK, Maven, dependencies) | n/a | n/a | Pass | Pass | Pass | Pass |

### Area 1: Roster import: `ZipServiceImportTest`

| # | Test | Checks | Bug | Severity | v0.5 | Before bonus | PR #36 | Current |
|---|---|---|---|---|---|---|---|---|
| 2 | `validRosterZipImportsAllStudents` | A valid roster ZIP imports every student | C1 | Critical | Fail | Pass | Pass | Pass |
| 3 | `firstDataRowIsImported` | The first student row is not skipped | C2 | Critical | Fail | Pass | Pass | Pass |
| 4 | `importStoresAllStudentFields` | All student fields are stored | M1 | Major | Fail | Pass | Pass | Pass |
| 5 | `textFileIsNotUsedAsReferencePhoto` | Plain text is not linked as a reference photo | m4 | Minor | Error | Fail | Pass | Pass |

### Area 2: Student lookup: `DatabaseManagerLookupTest`

| # | Test | Checks | Bug | Severity | v0.5 | Before bonus | PR #36 | Current |
|---|---|---|---|---|---|---|---|---|
| 6 | `sharedFirstNameReturnsAllCandidates` | Shared first name returns every match | M2 | Major | Fail | Pass | Pass | Pass |
| 7 | `sharedLastNameReturnsAllCandidates` | Shared last name returns every match | M2 | Major | Fail | Pass | Pass | Pass |
| 8 | `lastNameLookupIgnoresCase` | Last-name search ignores case | m1 (#24) | Minor | Fail | Pass | Pass | Pass |
| 9 | `unknownIdentifierReturnsNoStudents` | Unknown input returns no students | M3 | Major | Fail | Pass | Pass | Pass |
| 10 | `emptyInputReturnsNoStudents` | Empty input returns no students | M3 | Major | Fail | Pass | Pass | Pass |

### Area 3: Image matching: `ImageMatchServiceTest`

| # | Test | Checks | Bug | Severity | v0.5 | Before bonus | PR #36 | Current |
|---|---|---|---|---|---|---|---|---|
| 11 | `scoreEqualToThresholdIsAccepted` | A score equal to the 0.75 threshold is accepted | m3 | Minor | Fail | Fail | Pass | Pass |

### Area 4: Intake flow: `MainIntakeFlowTest`

| # | Test | Checks | Bug | Severity | v0.5 | Before bonus | PR #36 | Current |
|---|---|---|---|---|---|---|---|---|
| 12 | `overrideWithBlankReasonIsRejected` | Override needs a non-empty reason | M4 | Major | Fail | Pass | Pass | Pass |
| 13 | `retryAfterMissingImageContinuesIntake` | Retry after a missing image keeps going | M5 | Major | Fail | Pass | Pass | Pass |
| 14 | `rosterImportReportsSkippedRows` | A short roster row is reported, not skipped silently | m2 (#22) | Minor | Fail | Pass | Pass | Pass |
| 19 | `secondSubmissionFromSameStudentIsNotAccepted` | The same student is not accepted twice | m6 (#26) | Minor | Fail | Fail | Fail | Pass |

Note: these run in `target/test-workdir`. Run them with `mvn test`, not from the IDE at the project root, or they are skipped.

### Area 5: Session logs and OCS export: `ZipServiceExportTest`

| # | Test | Checks | Bug | Severity | v0.5 | Before bonus | PR #36 | Current |
|---|---|---|---|---|---|---|---|---|
| 15 | `exportIncludesEveryFlaggedAndOverriddenSubmission` | Export includes every flagged and overridden record | C3 | Critical | Fail | Pass | Pass | Pass |
| 16 | `exportIncludesOverrideReason` | Export includes the override reason | M6 | Major | Fail | Pass | Pass | Pass |
| 17 | `exportIncludesLiveCaptureImage` | Export includes the live capture image | M6 | Major | Fail | Pass | Pass | Pass |
| 18 | `sameSecondExportsPreserveEarlierArchive` | A second same-second export keeps the first ZIP | m5 | Minor | Fail | Fail | Pass | Pass |

## Failures on v0.5

Assertion messages are copied from the Surefire reports. Temporary directory prefixes are shortened to `<temp>`, and repeated menu output is omitted.

| # | Test | Expected | Actual / failure message | Related issue or fix |
|---|---|---|---|---|
| 2 | `validRosterZipImportsAllStudents` | Import all 3 students from a valid ZIP | `Unexpected exception thrown: java.io.FileNotFoundException: Roster ZIP file not found: <temp>\roster.zip` | #2, #8; fixed in PR #21 |
| 3 | `firstDataRowIsImported` | Import student 1001 (Alice), the first data row | Same `FileNotFoundException` as #2 | #14, blocked by C1; fixed in PR #21 |
| 4 | `importStoresAllStudentFields` | Store Bob's name, email, section and reference image path | Same `FileNotFoundException` as #2 | #15, blocked by C1; fixed in PR #21 |
| 5 | `textFileIsNotUsedAsReferencePhoto` | No reference photo linked for a `.txt` file | Error: `java.io.FileNotFoundException: Roster ZIP file not found: <temp>\text_photo.zip` | #28, blocked by C1; fixed in PR #36 |
| 6 | `sharedFirstNameReturnsAllCandidates` | Return both Alice IDs: 1001 and 1012 | `expected: <[1001, 1012]> but was: <[1001]>` | PR #21: multi-candidate lookup fix |
| 7 | `sharedLastNameReturnsAllCandidates` | Return both Smith IDs: 1001 and 1002 | `expected: <[1001, 1002]> but was: <[1001]>` | PR #21: multi-candidate lookup fix |
| 8 | `lastNameLookupIgnoresCase` | `brown` finds 1003 | `Last name search should ignore case. ==> expected: <[1003]> but was: <[0000]>` | #24; fixed in PR #33 |
| 9 | `unknownIdentifierReturnsNoStudents` | Return an empty list | `expected: <[]> but was: <[0000]>` | PR #21: unknown lookup input fix |
| 10 | `emptyInputReturnsNoStudents` | Return an empty list | `expected: <[]> but was: <[0000]>` | PR #21: empty lookup input fix |
| 11 | `scoreEqualToThresholdIsAccepted` | `isMatchPassed(0.75)` returns true | `expected: <true> but was: <false>` | #28; fixed in PR #36 |
| 12 | `overrideWithBlankReasonIsRejected` | Reject an override with no justification | `A manual override was accepted without a reason.` Console: `OVERRIDE LOGGED -> Submission ACCEPTED_WITH_OVERRIDE (Log #1).` | #17; fixed in PR #21 |
| 13 | `retryAfterMissingImageContinuesIntake` | Accept student 1002 after retrying with a valid image | `Retrying with a valid image should continue the intake.` Console: `Retry unavailable in current session. Exiting intake...` | #16; fixed in PR #21 |
| 14 | `rosterImportReportsSkippedRows` | Console reports the skipped row (line 2 or 1004) | `The skipped roster row was not reported.` Console: `ERROR importing roster: Roster ZIP file not found: <temp>\roster.zip` | #22, blocked by C1; fixed in PR #33 |
| 15 | `exportIncludesEveryFlaggedAndOverriddenSubmission` | Export all 3 submission IDs | `expected: <[1, 2, 3]> but was: <[2, 3]>` | #19; fixed in PR #21 |
| 16 | `exportIncludesOverrideReason` | Export `Verified with photo ID` in the reason column | `expected: <Verified with photo ID> but was: <>` | PR #21: override reason export fix |
| 17 | `exportIncludesLiveCaptureImage` | Include the live capture image in the ZIP | `Expected the live capture image in the export. Entries found: [ocs_flagged_report.csv] ==> expected: <true> but was: <false>` | PR #21: live capture export fix |
| 18 | `sameSecondExportsPreserveEarlierArchive` | First ZIP still contains only the first log ID | `expected: <[1]> but was: <[2]>` | #28; fixed in PR #36 |
| 19 | `secondSubmissionFromSameStudentIsNotAccepted` | Student 1002 is ACCEPTED only once after two intakes | `The same student was accepted more than once.` | #26; fixed in `9b253aa` |

**Bugs hidden by other bugs on v0.5:**
- **C1 blocks the import tests.** Tests 3, 4, 5 and 14 stop at the C1 file-not-found exception, so on v0.5 they don't reach their own checks. Their bugs are shown separately by the "Before bonus" run, or by the code just after C1 was fixed:
  - Tests 3, 4 and 14 pass before the bonus fixes.
  - Test 5 fails on its own assertion before the bonus fixes.
  - On `f84c638`, which has C1 fixed but not #22, test 14's console showed `SUCCESS: Imported 0 student records` with no warning.
- **M3 changes test 8.** On v0.5, test 8 returns the fake `0000` student. On `f84c638` it returned `[]`.
- **C3 changes test 18.** On v0.5, the first ZIP is overwritten and record 1 is also dropped, so it reads `[2]` instead of `[1, 2]`.

## Failures after the critical and major fixes

These four tests fail before the bonus fixes (`bc6c848`). Only test 19 still fails on PR #36 (`3640c47`).

| # | Test | Expected | Actual / failure message | Fixed by |
|---|---|---|---|---|
| 5 | `textFileIsNotUsedAsReferencePhoto` | No reference photo linked for a `.txt` file | `expected: <> but was: <<temp>\icu_data\photos\1001.txt>` | PR #36: removed `.txt` from the photo extensions in `ZipService.locateReferencePhoto` |
| 11 | `scoreEqualToThresholdIsAccepted` | `isMatchPassed(0.75)` returns true | `expected: <true> but was: <false>` | PR #36: `ImageMatchService.isMatchPassed` uses `>=` instead of `>` |
| 18 | `sameSecondExportsPreserveEarlierArchive` | First ZIP still contains only the first log ID | `expected: <[1]> but was: <[1, 2]>` | PR #36: export adds a `_2`, `_3`, … suffix when the name is taken and opens with `CREATE_NEW` |
| 19 | `secondSubmissionFromSameStudentIsNotAccepted` | Student 1002 is ACCEPTED only once after two intakes | `The same student was accepted more than once.` | `9b253aa`: intake checks `DatabaseManager.hasAcceptedSubmission` and logs a second submission as `FLAGGED` with reason "Duplicate submission: student already accepted" |

Test 18 waits for the start of a new second before the first export, so both exports normally fall within the same second. Test 19 runs two intakes for student 1002 with a matching image and counts the `ACCEPTED` submissions.

## Reproduce the runs

From a clone that has these commits:

```bash
git worktree add --detach ../icu-v05 53c3b5e4be0d7d56231cc12577a6230a609b65ae
git worktree add --detach ../icu-before-bonus bc6c8484ed97dff47cddc9b187e53630d2bd9c02
git worktree add --detach ../icu-pr36 3640c47
git worktree add --detach ../icu-current 9b253aa73c9d246a6b44309d589e94b8125e1bc1
git archive 3640c47 src/test pom.xml | tar -x -C ../icu-v05
git archive 3640c47 src/test pom.xml | tar -x -C ../icu-before-bonus
mvn -f ../icu-v05/pom.xml --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"
mvn -f ../icu-before-bonus/pom.xml --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"
mvn -f ../icu-pr36/pom.xml --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"
mvn -f ../icu-current/pom.xml --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"
```

Expected totals: v0.5 19 tests / 17 failures / 1 error; before bonus 19 / 4 failures; PR #36 19 / 1 failure; current 19 / 0 failures. Results are in each worktree's `target/surefire-reports/`.

## Earlier runs

| Date | Environment | Code tested | Tests | Passed | Failed | Errors | Skipped |
|---|---|---|---|---|---|---|---|
| 2026-12-13 | macOS, Oracle Java 21.0.1, Maven 3.9.9 | v0.5 (`53c3b5e`) | 13 | 1 | 12 | 0 | 0 |
| 2026-12-13 | macOS | After PR #21 (`632a620`) | 13 | 13 | 0 | 0 | 0 |
| 2026-12-15 | macOS | PR #30 (`a043fe4`) | 16 | 13 | 3 | 0 | 0 |
| 2026-12-16 13:34 | Windows (same as above) | v0.5 / `bc6c848` / `988dfec` | 18 | 1 / 15 / 18 | 16 / 3 / 0 | 1 / 0 / 0 | 0 |

The latest results match these: every test that failed on v0.5 in the earlier runs fails again, and each defect test passes once its fix is applied.

## Gaps

- **Image matching beyond the threshold.** Area 3 only covers equality at the configured threshold. The similarity algorithm itself, other score boundaries and invalid live-capture files (for example a `.txt` live image) have no dedicated tests.
- **Duplicate check scope.** v0.5 has no exam-session concept, so the #26 fix treats any earlier accepted submission in `icu.db` as a duplicate. Deleting `icu.db` starts a new session.
- **Open findings with no test yet:**
  - #23 (a comma inside a CSV field breaks the record)
  - #25 (re-importing photos keeps old ones)
  - #18 (any answer except `y` declines the override; likely not a defect)
