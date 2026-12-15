# Unit Test Execution Report - I-C-U v0.5

**Prepared by:** Liibaan (Liibon)
**Issue:** #7 Validate test execution reports show expected results
**Historical run:** 2026-12-13 (America/Chicago)
**Latest run:** 2026-12-15, finished 10:11:59 CST
**Latest tested commit:** `a043fe4905953a2f4f5c16bfff10467150ecb8a5` (PR #30)
**v0.5 commit:** `53c3b5e4be0d7d56231cc12577a6230a609b65ae` (original code)
**After-fix commit:** `632a620c265a4d31d55b3d43756775919d93d38b` (main, after PR #21)

The December 13 comparison used the same 13 tests and `pom.xml` from the after-fix commit. The original v0.5 has no test folder or JUnit/Surefire configuration, so those were copied into a separate worktree. The latest run adds three JUnit defect tests to PR #30. Application code is unchanged.

## Environment

| Item | Value |
|---|---|
| OS | macOS 15.3.2 (24D81), arm64 |
| JDK | Oracle Java 21.0.1 |
| Build tool | Apache Maven 3.9.9 |
| Test framework | JUnit Jupiter 5.14.5, Maven Surefire 3.6.1 |
| Historical command | `mvn --batch-mode --no-transfer-progress test "-Dmaven.test.failure.ignore=true"` |
| Latest command | `mvn --batch-mode --no-transfer-progress test` |

A local Maven binary and a separate dependency cache were used. The two historical runs used fresh worktrees. Intake tests run under `target/test-workdir`.

## Summary

| Version | Total tests | Passed | Failed | Errors | Skipped |
|---|---|---|---|---|---|
| v0.5 | 13 | 1 | 12 | 0 | 0 |
| After fix (December 13) | 13 | 13 | 0 | 0 | 0 |
| PR #30 (December 15) | 16 | 13 | 3 | 0 | 0 |

Counts and individual results were read from `target/surefire-reports/` for each run. All 12 original tests that failed on v0.5 passed after PR #21. In the latest run, all 13 original tests passed and the three new tests failed on their confirmed defects. There were no compilation errors, test errors, or skipped tests.

Both historical Maven runs reported `BUILD SUCCESS` because `maven.test.failure.ignore=true` was set. The Surefire totals above show the actual test results. The after-fix run finished at 17:14:34 CST, and the v0.5 run finished at 17:14:51 CST.

The latest run used normal failure handling and exited with status 1 and `BUILD FAILURE`, as expected for these three defect-revealing assertions. The tests remain enabled.

## Results by test

The original severity and issue names come from the test comments. The new threshold case is Major; severity of the other two findings remains subject to team review. `Not run` means the test was not part of the historical 13-test suite, not that JUnit skipped it.

### Environment check: `SmokeTest`

| # | Test | Checks | Severity | v0.5 (Dec 13) | After fix (Dec 13) | PR #30 (Dec 15) |
|---|---|---|---|---|---|---|
| 1 | `newDatabaseHasNoSubmissions` | Test setup works (JDK, Maven, dependencies) | n/a | Pass | Pass | Pass |

### Area 1: Roster import: `ZipServiceImportTest`

| # | Test | Checks | Severity | v0.5 (Dec 13) | After fix (Dec 13) | PR #30 (Dec 15) |
|---|---|---|---|---|---|---|
| 2 | `validRosterZipImportsAllStudents` | A valid roster ZIP imports every student | Critical | Fail | Pass | Pass |
| 3 | `firstDataRowIsImported` | The first student row is not skipped | Critical | Fail | Pass | Pass |
| 4 | `importStoresAllStudentFields` | All student fields are stored | Major | Fail | Pass | Pass |
| 15 | `textFileIsNotUsedAsReferencePhoto` | Plain text is not linked as a reference photograph | Under review | Not run | Not run | Fail |

### Area 2: Student lookup: `DatabaseManagerLookupTest`

| # | Test | Checks | Severity | v0.5 (Dec 13) | After fix (Dec 13) | PR #30 (Dec 15) |
|---|---|---|---|---|---|---|
| 5 | `sharedFirstNameReturnsAllCandidates` | Shared first name returns every match | Major | Fail | Pass | Pass |
| 6 | `sharedLastNameReturnsAllCandidates` | Shared last name returns every match | Major | Fail | Pass | Pass |
| 7 | `unknownIdentifierReturnsNoStudents` | Unknown input returns no students | Major | Fail | Pass | Pass |
| 8 | `emptyInputReturnsNoStudents` | Empty input returns no students | Major | Fail | Pass | Pass |

### Area 3: Image matching: `ImageMatchServiceTest`

| # | Test | Checks | Severity | v0.5 (Dec 13) | After fix (Dec 13) | PR #30 (Dec 15) |
|---|---|---|---|---|---|---|
| 14 | `scoreEqualToThresholdIsAccepted` | Equality with the 0.75 threshold is accepted (SPEC-AO-02-01) | Major | Not run | Not run | Fail |

### Area 4: Intake flow: `MainIntakeFlowTest`

| # | Test | Checks | Severity | v0.5 (Dec 13) | After fix (Dec 13) | PR #30 (Dec 15) |
|---|---|---|---|---|---|---|
| 9 | `overrideWithBlankReasonIsRejected` | Override needs a non-empty reason | Major | Fail | Pass | Pass |
| 10 | `retryAfterMissingImageContinuesIntake` | Retry after a missing image keeps going | Major | Fail | Pass | Pass |

Note: these run in `target/test-workdir`. Run them with `mvn test`, not from the IDE at the project root, or they are skipped.

### Area 5: Session logs and OCS export: `ZipServiceExportTest`

| # | Test | Checks | Severity | v0.5 (Dec 13) | After fix (Dec 13) | PR #30 (Dec 15) |
|---|---|---|---|---|---|---|
| 11 | `exportIncludesEveryFlaggedAndOverriddenSubmission` | Export includes every flagged and overridden record | Critical | Fail | Pass | Pass |
| 12 | `exportIncludesOverrideReason` | Export includes the override reason | Major | Fail | Pass | Pass |
| 13 | `exportIncludesLiveCaptureImage` | Export includes the live capture image | Major | Fail | Pass | Pass |
| 16 | `sameSecondExportsPreserveEarlierArchive` | A second same-second export preserves the first ZIP | Under review | Not run | Not run | Fail |

## Latest JUnit defect tests

These are the three new failing cases, read from the December 15 Surefire reports. Temporary-directory prefixes are shortened to `<temp>`.

| Test | Class | Expected | Actual assertion message | Result |
|---|---|---|---|---|
| `scoreEqualToThresholdIsAccepted` | `ImageMatchServiceTest` | Score 0.75 is accepted | `A score equal to the configured threshold must be accepted (SPEC-AO-02-01). ==> expected: <true> but was: <false>` | Fail |
| `textFileIsNotUsedAsReferencePhoto` | `ZipServiceImportTest` | A valid roster imports without linking its plain-text file as a reference photograph | `A plain text file must not be stored as a student's reference photo. ==> expected: <> but was: <<temp>/icu_data/photos/1001.txt>` | Fail |
| `sameSecondExportsPreserveEarlierArchive` | `ZipServiceExportTest` | The first completed ZIP still contains its original submission IDs after another export | `A second export within the same second must not overwrite the first evidence ZIP. ==> expected: <[1]> but was: <[1, 2]>` | Fail |

The export test measures the time around two real exports and retries if a second boundary is crossed. It tests the saved first archive's contents, without hard-coding its filename. If ten attempts cannot produce a same-second pair, it reports an assumption skip instead of a false pass or a false defect. This run observed a same-second pair and failed its preservation assertion; nothing was skipped.

As a validation check, all three new tests passed in a separate working copy with temporary fixes for the three defects. Those application changes are excluded from PR #30.

The report files for these cases are `edu.icu.service.ImageMatchServiceTest.txt`, `edu.icu.service.ZipServiceImportTest.txt`, and `edu.icu.service.ZipServiceExportTest.txt` under `target/surefire-reports/`.

To reproduce the exact tested suite from a clone containing this commit:

```bash
git worktree add --detach ../icu-junit-defects a043fe4905953a2f4f5c16bfff10467150ecb8a5
mvn -f ../icu-junit-defects/pom.xml test
```

Expected totals for this application version are 16 tests, 3 failures, 0 errors, and 0 skipped. These failures identify the three defects; the production fixes are not part of PR #30.

## Historical v0.5 failures (December 13)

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

- **Area 3 now covers equality at the configured threshold.** Dedicated cases for the similarity algorithm, other score boundaries, and malformed live-image contents remain to be added.
- **Open bugs with no test yet:** #18 (override accepts any answer except 'y' as decline), #22 (short roster rows skipped silently), #23 (comma breaks a record), #24 (case-sensitive last name search), #25 (re-importing photos keeps old ones), #26 (same student accepted twice).
