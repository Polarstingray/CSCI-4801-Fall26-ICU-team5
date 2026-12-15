#!/usr/bin/env python3
"""Collect observations for issue #28 without changing the application or test suite."""

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import sqlite3
import subprocess
import time
import zipfile


parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--dependencies", type=Path, default=Path("target/dependency-classpath.txt"))
parser.add_argument("--classes", type=Path, default=Path("target/classes"))
parser.add_argument("--output", type=Path, default=Path("target/issue28-evidence"))
args = parser.parse_args()
classpath = os.pathsep.join(str(Path(p).resolve()) for p in
                           [str(args.classes), *args.dependencies.read_text().strip().split(os.pathsep)])
java = shutil.which("java")
if java is None:
    raise SystemExit("Java 17 or 21 is required.")
output = args.output.resolve()
output.mkdir(parents=True, exist_ok=False)
observations = {}


def cli(folder, inputs, name):
    run = subprocess.run([java, "-cp", classpath, "edu.icu.Main"], cwd=folder,
                         input="\n".join(inputs) + "\n", text=True,
                         stdout=subprocess.PIPE, stderr=subprocess.PIPE, timeout=30)
    (folder / (name + ".stdout.txt")).write_text(run.stdout)
    (folder / (name + ".stderr.txt")).write_text(run.stderr)
    if run.returncode:
        raise RuntimeError(f"CLI failed in {folder}: {run.stderr}")
    return run.stdout


def new_case(name):
    folder = output / name
    folder.mkdir()
    cli(folder, ["5"], "initialize")
    return folder


def student(folder, student_id, reference):
    with sqlite3.connect(folder / "icu.db") as db:
        db.execute("INSERT INTO students VALUES (?, ?, ?, ?, ?, ?)",
                   (student_id, "Test", "Student", "test@example.invalid", "TEST-A", str(reference)))


def records(folder):
    with sqlite3.connect(folder / "icu.db") as db:
        db.row_factory = sqlite3.Row
        return [dict(row) for row in db.execute("SELECT * FROM submissions ORDER BY id")]


# Synthetic byte fixtures isolate the prototype's byte-comparison boundary;
# they make no claim about facial-recognition accuracy.
boundary = new_case("threshold")
reference = boundary / "reference.jpg"
capture = boundary / "capture.jpg"
reference.write_bytes(bytes([1]) * 100)
capture.write_bytes(bytes([1]) * 75 + bytes([2]) * 25)
student(boundary, "1001", reference)
console = cli(boundary, ["2", "1001", str(capture), "n", "3", "5"], "threshold")
submission = records(boundary)[0]
assert submission["match_score"] == 0.75
observations["threshold"] = {
    "score": submission["match_score"], "status": submission["status"],
    "below_threshold_message": "VERIFICATION FLAGGED -> Score below threshold (0.75)." in console,
}
observations["timestamp"] = {
    "stored": submission["timestamp"],
    "displayed_without_formatting": "Time: " + submission["timestamp"] in console,
    "fractional_seconds": bool(re.search(r"T\d{2}:\d{2}:\d{2}\.\d+", submission["timestamp"])),
}


photo = new_case("text-photo")
text = b"This is plain text, not a student photograph.\n"
roster = photo / "text-photo-roster.zip"
with zipfile.ZipFile(roster, "w") as archive:
    archive.writestr("roster.csv", "student_id,first_name,last_name,email,section\n"
                     "1002,Test,Student,test@example.invalid,TEST-A\n")
    archive.writestr("photos/1002.txt", text)
live = photo / "live.txt"
live.write_bytes(text)
console = cli(photo, ["1", str(roster), "2", "1002", str(live), "5"], "text-photo")
with sqlite3.connect(photo / "icu.db") as db:
    imported_reference = db.execute("SELECT ref_image_path FROM students WHERE student_id='1002'").fetchone()[0]
submission = records(photo)[0]
observations["text_photo"] = {
    "reference_path": imported_reference, "reference_bytes_are_plain_text": Path(imported_reference).read_bytes() == text,
    "score": submission["match_score"], "status": submission["status"],
    "verification_passed_message": "VERIFICATION PASSED -> Submission ACCEPTED" in console,
}


def flagged(folder, student_id):
    with sqlite3.connect(folder / "icu.db") as db:
        db.execute("INSERT INTO submissions (student_id,status,match_score,override_reason,live_image_path,timestamp) "
                   "VALUES (?, 'FLAGGED', 0.1, 'Test fixture', NULL, '2026-12-15T08:00:00')", (student_id,))


def read_until_export(process, lines):
    while True:
        line = process.stdout.readline()
        if not line:
            raise RuntimeError("CLI ended before completing the export.")
        lines.append(line)
        match = re.search(r"SUCCESS: Exported OCS evidence ZIP to: (.+)", line)
        if match:
            return Path(match.group(1).strip())


# A boundary crossing causes a retry in a new folder, not a claimed collision.
for attempt in range(1, 6):
    folder = new_case(f"exports-{attempt}")
    student(folder, "1003", "")
    flagged(folder, "1003")
    export_dir = folder / "exports"
    lines = []
    with (folder / "exports.stderr.txt").open("w") as errors:
        process = subprocess.Popen([java, "-cp", classpath, "edu.icu.Main"], cwd=folder,
                                   stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=errors, text=True)
        try:
            # Start close to the beginning of a wall-clock second.
            while time.time() % 1 > 0.05:
                time.sleep(0.005)
            process.stdin.write("4\n" + str(export_dir) + "\n")
            process.stdin.flush()
            first = read_until_export(process, lines)
            first_bytes = first.read_bytes()
            (folder / "first-snapshot.zip").write_bytes(first_bytes)
            flagged(folder, "1003")
            process.stdin.write("4\n" + str(export_dir) + "\n")
            process.stdin.flush()
            second = read_until_export(process, lines)
            rest, _ = process.communicate("5\n", timeout=30)
            lines.append(rest)
            if process.returncode:
                raise RuntimeError("Export CLI failed.")
        finally:
            if process.poll() is None:
                process.kill()
                process.wait()
    (folder / "exports.stdout.txt").write_text("".join(lines))
    if first != second:
        continue
    second_bytes = second.read_bytes()
    with zipfile.ZipFile(folder / "first-snapshot.zip") as archive:
        first_report = archive.read("ocs_flagged_report.csv").decode()
    with zipfile.ZipFile(second) as archive:
        second_report = archive.read("ocs_flagged_report.csv").decode()
    observations["exports"] = {
        "first_path": str(first), "second_path": str(second), "same_path": first == second,
        "zip_count_in_export_directory": len(list(export_dir.glob("*.zip"))),
        "first_sha256": hashlib.sha256(first_bytes).hexdigest(),
        "second_sha256": hashlib.sha256(second_bytes).hexdigest(),
        "first_report": first_report, "second_report": second_report,
        "earlier_snapshot_replaced": first_bytes != second_bytes,
    }
    break
else:
    raise RuntimeError("No same-second pair observed in five attempts; do not claim a reproduced collision.")

(output / "observations.json").write_text(json.dumps(observations, indent=2) + "\n")
print(json.dumps(observations, indent=2))
print("Evidence directory:", output)
