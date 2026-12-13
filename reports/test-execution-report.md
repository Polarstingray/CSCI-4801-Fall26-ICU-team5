# Unit Test Execution Report - I-C-U v0.5

**Prepared by:** Liibaan (Liibon)
**Issue:** #7 Validate test execution reports show expected results
**Date run:** 2026-12-13 (America/Chicago)
**v0.5 commit:** `53c3b5e4be0d7d56231cc12577a6230a609b65ae` (original code)
**After-fix commit:** `632a620c265a4d31d55b3d43756775919d93d38b` (main, after PR #21)

Both versions were run with the same tests and `pom.xml` from the after-fix commit. The original v0.5 has no test folder or JUnit/Surefire configuration, so those were copied into a separate worktree. Its application code was unchanged.

## Environment

| Item | Value |
|---|---|
| OS | macOS 15.3.2 (24D81), arm64 |
| JDK | Oracle Java 21.0.1 |
| Build tool | Apache Maven 3.9.9 |
| Test framework | JUnit Jupiter 5.14.5, Maven Surefire 3.6.1 |
| Command | `mvn --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"` |

A local Maven binary and a separate dependency cache were used. Both runs used fresh worktrees, and the intake tests ran under `target/test-workdir`.

## Summary

| Version | Total tests | Passed | Failed | Errors | Skipped |
|---|---|---|---|---|---|
| v0.5 | 13 | 1 | 12 | 0 | 0 |
| After fix | 13 | 13 | 0 | 0 | 0 |

Counts and individual results were read from `target/surefire-reports/` for each run. All 12 tests that failed on v0.5 passed after the fixes. The smoke test passed on both versions.

Both Maven runs reported `BUILD SUCCESS` because `maven.test.failure.ignore=true` was set. The Surefire totals above show the actual test results. The after-fix run finished at 17:14:34 CST, and the v0.5 run finished at 17:14:51 CST.

## Results by test

Severity and issue names come from the comments in each test file.

### Environment check: `SmokeTest`

| # | Test | Checks | Severity | v0.5 | After fix |
|---|---|---|---|---|---|
| 1 | `newDatabaseHasNoSubmissions` | Test setup works (JDK, Maven, dependencies) | n/a | Pass | Pass |

### Area 1: Roster import: `ZipServiceImportTest`

| # | Test | Checks | Severity | v0.5 | After fix |
|---|---|---|---|---|---|
| 2 | `validRosterZipImportsAllStudents` | A valid roster ZIP imports every student | Critical | Fail | Pass |
| 3 | `firstDataRowIsImported` | The first student row is not skipped | Critical | Fail | Pass |
| 4 | `importStoresAllStudentFields` | All student fields are stored | Major | Fail | Pass |

### Area 2: Student lookup: `DatabaseManagerLookupTest`

| # | Test | Checks | Severity | v0.5 | After fix |
|---|---|---|---|---|---|
| 5 | `sharedFirstNameReturnsAllCandidates` | Shared first name returns every match | Major | Fail | Pass |
| 6 | `sharedLastNameReturnsAllCandidates` | Shared last name returns every match | Major | Fail | Pass |
| 7 | `unknownIdentifierReturnsNoStudents` | Unknown input returns no students | Major | Fail | Pass |
| 8 | `emptyInputReturnsNoStudents` | Empty input returns no students | Major | Fail | Pass |

### Area 3: Image matching: `ImageMatchServiceTest`

No tests yet. The file only contains a header comment. See Gaps below.

### Area 4: Intake flow: `MainIntakeFlowTest`

| # | Test | Checks | Severity | v0.5 | After fix |
|---|---|---|---|---|---|
| 9 | `overrideWithBlankReasonIsRejected` | Override needs a non-empty reason | Major | Fail | Pass |
| 10 | `retryAfterMissingImageContinuesIntake` | Retry after a missing image keeps going | Major | Fail | Pass |

Note: these run in `target/test-workdir`. Run them with `mvn test`, not from the IDE at the project root, or they are skipped.

### Area 5: Session logs and OCS export: `ZipServiceExportTest`

| # | Test | Checks | Severity | v0.5 | After fix |
|---|---|---|---|---|---|
| 11 | `exportIncludesEveryFlaggedAndOverriddenSubmission` | Export includes every flagged and overridden record | Critical | Fail | Pass |
| 12 | `exportIncludesOverrideReason` | Export includes the override reason | Major | Fail | Pass |
| 13 | `exportIncludesLiveCaptureImage` | Export includes the live capture image | Major | Fail | Pass |

## Failures

These failures are from v0.5. There were no failures after the fixes. Assertion text and relevant console excerpts are copied from the Surefire `.txt` reports; temporary directory prefixes are shortened to `<temp>` and repeated menu output is omitted.

| Test | Expected | Actual / failure message | Related issue or fix |
|---|---|---|---|
| `validRosterZipImportsAllStudents` | Import all 3 students from a valid ZIP | `Unexpected exception thrown: java.io.FileNotFoundException: Roster ZIP file not found: <temp>/roster.zip` | #2, #8; fixed in PR #21 |
| `firstDataRowIsImported` | Import student 1001 (Alice), the first data row | `Unexpected exception thrown: java.io.FileNotFoundException: Roster ZIP file not found: <temp>/roster.zip` | #2, #8 block the #14 check; fixed in PR #21 |
| `importStoresAllStudentFields` | Store Bob's name, email, section and reference image path | `Unexpected exception thrown: java.io.FileNotFoundException: Roster ZIP file not found: <temp>/roster.zip` | #2, #8 block the #15 check; fixed in PR #21 |
| `sharedFirstNameReturnsAllCandidates` | Return both Alice IDs: 1001 and 1012 | `expected: <[1001, 1012]> but was: <[1001]>` | PR #21: multi-candidate lookup fix; no separate issue found |
| `sharedLastNameReturnsAllCandidates` | Return both Smith IDs: 1001 and 1002 | `expected: <[1001, 1002]> but was: <[1001]>` | PR #21: multi-candidate lookup fix; no separate issue found |
| `unknownIdentifierReturnsNoStudents` | Return an empty list | `expected: <[]> but was: <[0000]>` | PR #21: unknown lookup input fix; no separate issue found |
| `emptyInputReturnsNoStudents` | Return an empty list | `expected: <[]> but was: <[0000]>` | PR #21: empty lookup input fix; no separate issue found |
| `overrideWithBlankReasonIsRejected` | Reject an override with no justification | `A manual override was accepted without a reason.` Console: `OVERRIDE LOGGED -> Submission ACCEPTED_WITH_OVERRIDE (Log #1).` Assertion: `expected: <true> but was: <false>` | #17; fixed in PR #21 |
| `retryAfterMissingImageContinuesIntake` | Accept student 1002 after retrying with a valid image | `Retrying with a valid image should continue the intake.` Console: `Retry unavailable in current session. Exiting intake...` Assertion: `expected: <true> but was: <false>` | #16; fixed in PR #21 |
| `exportIncludesEveryFlaggedAndOverriddenSubmission` | Export all 3 submission IDs | `expected: <[1, 2, 3]> but was: <[2, 3]>` | #19; fixed in PR #21 |
| `exportIncludesOverrideReason` | Export `Verified with photo ID` in the reason column | `expected: <Verified with photo ID> but was: <>` | PR #21: override reason export fix; no separate issue found |
| `exportIncludesLiveCaptureImage` | Include the live capture image in the ZIP | `Expected the live capture image in the export. Entries found: [ocs_flagged_report.csv] ==> expected: <true> but was: <false>` | PR #21: live capture export fix; no separate issue found |

The three roster tests all stop at the unconditional file-not-found exception. The v0.5 run therefore does not independently demonstrate the first-row bug (#14) or missing-section bug (#15). Their assertions are reached and pass after PR #21.

The source report files are `edu.icu.SmokeTest.txt`, `edu.icu.service.ZipServiceImportTest.txt`, `edu.icu.data.DatabaseManagerLookupTest.txt`, `edu.icu.MainIntakeFlowTest.txt`, and `edu.icu.service.ZipServiceExportTest.txt` under each worktree's `target/surefire-reports/`.

## Reproduce both runs

From a clone containing these commits, create separate worktrees and add the same test setup to the original code:

```bash
git worktree add --detach ../icu-after-fix 632a620c265a4d31d55b3d43756775919d93d38b
git worktree add --detach ../icu-before-fix 53c3b5e4be0d7d56231cc12577a6230a609b65ae
git archive 632a620c265a4d31d55b3d43756775919d93d38b src/test pom.xml | tar -x -C ../icu-before-fix
mvn -f ../icu-after-fix/pom.xml --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"
mvn -f ../icu-before-fix/pom.xml --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"
```

## Gaps

- **Area 3 (image matching and the 0.75 threshold) has no tests.** `ImageMatchServiceTest.java` is empty.
- **Open bugs with no test yet:** #18 (override accepts any answer except 'y' as decline), #22 (short roster rows skipped silently), #23 (comma breaks a record), #24 (case-sensitive last name search), #25 (re-importing photos keeps old ones), #26 (same student accepted twice).
