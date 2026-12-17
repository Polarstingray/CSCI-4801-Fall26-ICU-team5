# Bug Review for #28

Defects found by running the prototype against the SRS. Each one has a JUnit test that fails until the bug is fixed. Bugs 1 to 3 are now fixed, and bug 4 is still open. The steps and output below are from before the fixes (`0104dcd`).

| Bug | Severity | Requirement | Test | Status |
|---|---|---|---|---|
| 1. Score equal to the threshold is flagged | Minor | SPEC-AO-02-01 | `ImageMatchServiceTest.scoreEqualToThresholdIsAccepted` | Fixed |
| 2. Text file is used as a reference photo | Minor | SPEC-DEP-02-02 | `ZipServiceImportTest.textFileIsNotUsedAsReferencePhoto` | Fixed |
| 3. Second export in the same second replaces the first | Minor | SPEC-OCS-UB-01-03 | `ZipServiceExportTest.sameSecondExportsPreserveEarlierArchive` | Fixed |
| 4. Same student can be accepted twice (#26) | Major | SPEC-STU-UB-01-01 | `MainIntakeFlowTest.secondSubmissionFromSameStudentIsNotAccepted` | Open |

**Environment:** macOS 15.3.2, Oracle JDK 21.0.1, terminal

## Setup

Run this in the project root to create the test files. Student 1001 has a 100-byte photo, and `live75.jpg` matches 75 of those bytes. Student 1002 has a text file instead of a photo.

```bash
mkdir -p bugtest/photos && cd bugtest
printf 'A%.0s' {1..100} > photos/1001.jpg
printf 'not a photo' > photos/1002.txt
(printf 'A%.0s' {1..75}; printf 'B%.0s' {1..25}) > live75.jpg
printf 'B%.0s' {1..100} > live0.jpg
cat > roster.csv <<'CSV'
student_id,first_name,last_name,email,section
1001,Alice,Smith,alice@university.edu,CS101-A
1002,Bob,Jones,bob@university.edu,CS101-B
CSV
zip -r roster.zip roster.csv photos
cd ..
```

Before each bug, delete `icu.db` and `icu_data/`, start `Main`, and import the roster with `1`, then `bugtest/roster.zip`.

## 1. Score equal to the threshold is flagged

**Steps:** `2`, `1001`, `bugtest/live75.jpg`, `n`

**Expected:** Accepted. SPEC-AO-02-01 only alerts when results fall below the threshold.

**Actual:**

```
Computed Image Similarity Score: 0.75 (Threshold: 0.75)
VERIFICATION FLAGGED -> Score below threshold (0.75).
```

**Cause:** `ImageMatchService.isMatchPassed` uses `>` instead of `>=`.

## 2. Text file is used as a reference photo

**Steps:** `2`, `1002`, `bugtest/photos/1002.txt`

**Expected:** Student 1002 has no reference photo, because SPEC-DEP-02-02 covers photo files.

**Actual:** The text file is stored as the photo, and the same text passes as a live capture.

```
Stored Reference Image: .../icu_data/photos/1002.txt
Computed Image Similarity Score: 1.00 (Threshold: 0.75)
VERIFICATION PASSED -> Submission ACCEPTED (Log #1).
```

**Cause:** `ZipService.locateReferencePhoto` includes `.txt` in its list of photo extensions.

## 3. Second export in the same second replaces the first

**Steps:** `2`, `1001`, `bugtest/live0.jpg`, `n`, then `4`, `ocs` twice. Both exports have to land in the same second, so paste the last four lines together.

**Expected:** Two packages. SPEC-OCS-UB-01-03 does not allow recorded evidence to be overwritten.

**Actual:** Both exports report success with the same file name, and only one ZIP is in `ocs/`.

```
SUCCESS: Exported OCS evidence ZIP to: .../ocs/OCS_Evidence_Export_20261216_143606.zip
SUCCESS: Exported OCS evidence ZIP to: .../ocs/OCS_Evidence_Export_20261216_143606.zip
```

**Cause:** `ZipService.exportOcsPackage` names files to the second and overwrites an existing file.

## 4. Same student can be accepted twice (#26)

**Steps:** `2`, `1001`, `icu_data/photos/1001.jpg`, then the same three inputs again, then `3`

**Expected:** The second exam is flagged as a duplicate (SPEC-STU-UB-01-01).

**Actual:** Both are accepted.

```
Log #1 | Student: 1001 | Status: ACCEPTED | Score: 1.00 | Reason: N/A
Log #2 | Student: 1001 | Status: ACCEPTED | Score: 1.00 | Reason: N/A
```

**Cause:** `Main.handleStudentIntake` does not check for an earlier accepted submission.
