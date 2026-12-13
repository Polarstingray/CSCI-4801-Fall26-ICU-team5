# Unit Test Execution Report - I-C-U v0.5

**Prepared by:** Liibaan (Liibon)
**Issue:** #7 Validate test execution reports show expected results
**Date run:** ____
**Commit tested:** ____ (main, after PR #21)

## Environment

| Item | Value |
|---|---|
| OS | ____ |
| JDK | ____ (Java 17 or 21) |
| Build tool | Maven, JUnit 5 + Surefire (see ENVIRONMENT_SETUP.md) |
| Command | `mvn test` |

## Summary

| Total tests | Passed | Failed | Skipped |
|---|---|---|---|
| 13 | ____ | ____ | ____ |

## Results by test

Severity and issue names come from the comments in each test file.

### Environment check: `SmokeTest`

| # | Test | Checks | Severity | Result |
|---|---|---|---|---|
| 1 | `newDatabaseHasNoSubmissions` | Test setup works (JDK, Maven, dependencies) | n/a | ____ |

### Area 1: Roster import: `ZipServiceImportTest`

| # | Test | Checks | Severity | Result |
|---|---|---|---|---|
| 2 | `validRosterZipImportsAllStudents` | A valid roster ZIP imports every student | Critical | ____ |
| 3 | `firstDataRowIsImported` | The first student row is not skipped | Critical | ____ |
| 4 | `importStoresAllStudentFields` | All student fields are stored | Major | ____ |

### Area 2: Student lookup: `DatabaseManagerLookupTest`

| # | Test | Checks | Severity | Result |
|---|---|---|---|---|
| 5 | `sharedFirstNameReturnsAllCandidates` | Shared first name returns every match | Major | ____ |
| 6 | `sharedLastNameReturnsAllCandidates` | Shared last name returns every match | Major | ____ |
| 7 | `unknownIdentifierReturnsNoStudents` | Unknown input returns no students | Major | ____ |
| 8 | `emptyInputReturnsNoStudents` | Empty input returns no students | Major | ____ |

### Area 3: Image matching: `ImageMatchServiceTest`

No tests yet. The file only contains a header comment. See Gaps below.

### Area 4: Intake flow: `MainIntakeFlowTest`

| # | Test | Checks | Severity | Result |
|---|---|---|---|---|
| 9 | `overrideWithBlankReasonIsRejected` | Override needs a non-empty reason | Major | ____ |
| 10 | `retryAfterMissingImageContinuesIntake` | Retry after a missing image keeps going | Major | ____ |

Note: these run in `target/test-workdir`. Run them with `mvn test`, not from the IDE at the project root, or they are skipped.

### Area 5: Session logs and OCS export: `ZipServiceExportTest`

| # | Test | Checks | Severity | Result |
|---|---|---|---|---|
| 11 | `exportIncludesEveryFlaggedAndOverriddenSubmission` | Export includes every flagged and overridden record | Critical | ____ |
| 12 | `exportIncludesOverrideReason` | Export includes the override reason | Major | ____ |
| 13 | `exportIncludesLiveCaptureImage` | Export includes the live capture image | Major | ____ |

## Failures

For each failed test: name, expected vs actual (paste the assertion message), and the related issue number.

| Test | Expected | Actual | Issue |
|---|---|---|---|
| ____ | ____ | ____ | ____ |

## Gaps

- **Area 3 (image matching and the 0.75 threshold) has no tests.** `ImageMatchServiceTest.java` is empty.
- **Open bugs with no test yet:** #18 (override accepts any answer except 'y' as decline), #22 (short roster rows skipped silently), #23 (comma breaks a record), #24 (case-sensitive last name search), #25 (re-importing photos keeps old ones), #26 (same student accepted twice).
