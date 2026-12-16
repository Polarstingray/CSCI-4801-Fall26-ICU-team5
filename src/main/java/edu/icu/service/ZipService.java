package edu.icu.service;

import edu.icu.data.DatabaseManager;
import edu.icu.model.Student;
import edu.icu.model.Submission;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipService {
    private final DatabaseManager db;
    private final Path extractedStorageDir;

    public ZipService(DatabaseManager db, String storageDir) {
        this.db = db;
        this.extractedStorageDir = Paths.get(storageDir);
    }

    /**
     * Imports a roster.zip containing roster.csv and photos/<studentId>.jpg (or .png).
     * CSV Format: student_id,first_name,last_name,email,section
     */
    public int importRosterZip(String zipFilePath) throws IOException {
        Path zipPath = Paths.get(zipFilePath.trim());
        /*
        if (!Files.exists(zipPath)) {
            throw new FileNotFoundException("Roster ZIP file not found: " + zipFilePath);
        }
        */

        // [BUG FIX] Critical: Roster Import Issue
        // Problem: the real existence check above was commented out and replaced with if (true),
        // so import threw "Roster ZIP file not found" for a valid ZIP.
        // if (true) {
        //     throw new FileNotFoundException("Roster ZIP file not found: " + zipFilePath);
        // }
        if (!Files.exists(zipPath)) {
            throw new FileNotFoundException("Roster ZIP file not found: " + zipFilePath);
        }

        Files.createDirectories(extractedStorageDir);
        Path csvFile = null;

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipPath.toFile()))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path outPath = extractedStorageDir.resolve(entry.getName()).normalize();
                if (!outPath.startsWith(extractedStorageDir)) {
                    throw new IOException("Unsafe ZIP entry detected: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                } else {
                    Files.createDirectories(outPath.getParent());
                    Files.copy(zis, outPath, StandardCopyOption.REPLACE_EXISTING);
                    if (entry.getName().endsWith("roster.csv")) {
                        csvFile = outPath;
                    }
                }
                zis.closeEntry();
            }
        }

        if (csvFile == null || !Files.exists(csvFile)) {
            throw new IOException("Invalid roster ZIP: 'roster.csv' not found inside archive.");
        }

        int importedCount = 0;
        List<String> lines = Files.readAllLines(csvFile, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            // [BUG FIX] Critical: Roster Import Issue
            // Problem: Since the original code is i <= 1, it skipped line 0 and line 1.
            // so the first student in roster.csv was not imported.
            // if (line.isEmpty() || i <= 1) {
            //     continue;
            // }
            if (line.isEmpty() || i == 0) {
                continue;
            }

            String[] parts = line.split(",");
            // [BUG FIX] Major: Silently Skipped Roster Rows (#22)
            // Problem: a row with fewer than 5 fields is dropped without telling the operator,
            // so the student is missing from the roster (SPEC-MNT-02-02).
            // Fix: print the line number of each skipped row.
            if (parts.length < 5) {
                System.out.println("WARNING: Skipped roster line " + (i + 1) + " (fewer than 5 fields).");
                continue;
            }

            String studentId = parts[0].trim();
            String firstName = parts[1].trim();
            String lastName = parts[2].trim();
            String email = parts[3].trim();
            // [BUG FIX] Major: Student Metadata Import Issue
            // Problem: No section column, so every student was saved with an empty section.
            // String section = "";
            String section = parts[4].trim();

            String refPhotoPath = locateReferencePhoto(studentId);
            Student student = new Student(studentId, firstName, lastName, email, section, refPhotoPath);
            db.upsertStudent(student);
            importedCount++;
        }

        return importedCount;
    }

    private String locateReferencePhoto(String studentId) {
        // [BUG FIX] Bonus: Plain Text Accepted as Reference Photo (#28)
        // Problem: ".txt" was an accepted photo extension, so a text file could be stored as a
        // student's reference photo and score 1.00 against identical text (SPEC-DEP-02-02, SPEC-ENG-02-01).
        // Fix: only accept image extensions.
        // String[] extensions = {".jpg", ".jpeg", ".png", ".txt"};
        String[] extensions = {".jpg", ".jpeg", ".png"};
        for (String ext : extensions) {
            Path candidate = extractedStorageDir.resolve("photos").resolve(studentId + ext);
            if (Files.exists(candidate)) {
                return candidate.toAbsolutePath().toString();
            }
        }
        return "";
    }

    /**
     * Exports all FLAGGED and ACCEPTED_WITH_OVERRIDE submissions + evidence files into an OCS ZIP package.
     */
    public String exportOcsPackage(String outputDir) throws IOException {
        List<Submission> flaggedList = db.getFlaggedOrOverriddenSubmissions();
        Path outFolder = Paths.get(outputDir.trim());
        Files.createDirectories(outFolder);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        // [BUG FIX] Bonus: Same-Second Export Overwrites Earlier Package (#28)
        // Problem: the file name only had 1-second precision and FileOutputStream replaced an existing file,
        // so a second export in the same second silently overwrote the first evidence package (SPEC-OCS-UB-01-03).
        // Fix: add a _2, _3, ... suffix when the name is taken, and open with CREATE_NEW so an existing file is never replaced.
        // Path exportZipPath = outFolder.resolve("OCS_Evidence_Export_" + timestamp + ".zip");
        // try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(exportZipPath.toFile()))) {
        String baseName = "OCS_Evidence_Export_" + timestamp;
        Path exportZipPath = outFolder.resolve(baseName + ".zip");
        for (int n = 2; Files.exists(exportZipPath); n++) {
            exportZipPath = outFolder.resolve(baseName + "_" + n + ".zip");
        }

        try (ZipOutputStream zos = new ZipOutputStream(
                Files.newOutputStream(exportZipPath, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE))) {
            StringBuilder reportCsv = new StringBuilder();
            reportCsv.append("log_id,student_id,status,match_score,override_reason,timestamp\n");

            // [BUG FIX] Critical: OCS Export Issue
            // Problem: with two or more records the loop started at index 1,
            // so the first flagged record was dropped.
            // int startIndex = (flaggedList.size() > 1) ? 1 : 0;
            int startIndex = 0;

            for (int i = startIndex; i < flaggedList.size(); i++) {
                Submission sub = flaggedList.get(i);
                // [BUG FIX] Major: OCS Evidence Package Completeness Issue (override reason)
                // Problem: the format string was empty, so the reason column was always blank.
                // reportCsv.append(String.format("%d,%s,%s,%.2f,,%s\n",
                //         sub.getId(), sub.getStudentId(), sub.getStatus(),
                //         sub.getMatchScore(), sub.getTimestamp()));
                reportCsv.append(String.format("%d,%s,%s,%.2f,%s,%s\n",
                        sub.getId(), sub.getStudentId(), sub.getStatus(),
                        sub.getMatchScore(), csvField(sub.getOverrideReason()), sub.getTimestamp()));
            }

            ZipEntry reportEntry = new ZipEntry("ocs_flagged_report.csv");
            zos.putNextEntry(reportEntry);
            zos.write(reportCsv.toString().getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            // [BUG FIX] Major: OCS Evidence Package Completeness Issue (live capture image)
            // Problem: only the CSV was written, and the live presenter photo for each record was not added.
            for (Submission sub : flaggedList) {
                String imagePath = sub.getLiveImagePath();
                if (imagePath == null || imagePath.isBlank()) {
                    continue;
                }
                Path image = Paths.get(imagePath);
                if (!Files.isRegularFile(image)) {
                    continue;
                }
                zos.putNextEntry(new ZipEntry("evidence/" + sub.getId() + "_" + image.getFileName()));
                Files.copy(image, zos);
                zos.closeEntry();
            }
        }

        return exportZipPath.toAbsolutePath().toString();
    }

    // Added with the override reason fix: reasons are free text, so quote any value containing
    // a comma, quote, or line break. Otherwise a reason like "Verified, ID matched" would shift the CSV columns.
    private static String csvField(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
