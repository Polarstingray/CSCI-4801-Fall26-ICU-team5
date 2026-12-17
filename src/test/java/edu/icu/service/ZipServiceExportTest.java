package edu.icu.service;

import edu.icu.data.DatabaseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Area 5: Session logs and OCS export (ZipService.exportOcsPackage, Submission)
// Submissions are logged directly with logSubmission, so these tests do not depend on intake.
class ZipServiceExportTest {

    private static final String REPORT_ENTRY = "ocs_flagged_report.csv";

    @TempDir
    Path tempDir;

    private DatabaseManager db;
    private ZipService zipService;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(tempDir.resolve("test.db").toString());
        zipService = new ZipService(db, tempDir.resolve("icu_data").toString());
    }

    // Critical: OCS Export Issue
    @Test
    void exportIncludesEveryFlaggedAndOverriddenSubmission() throws IOException {
        int first = db.logSubmission("1001", "FLAGGED", 0.10, "Operator declined override", null);
        int second = db.logSubmission("1002", "ACCEPTED_WITH_OVERRIDE", 0.20, "Verified with photo ID", null);
        int third = db.logSubmission("1003", "FLAGGED", 0.30, "Operator declined override", null);
        List<String> exportedIds = reportRows(export()).stream().map(row -> row[0]).toList();
        assertEquals(List.of(String.valueOf(first), String.valueOf(second), String.valueOf(third)), exportedIds);
    }

    // Major: OCS Evidence Package Completeness Issue (override reason)
    @Test
    void exportIncludesOverrideReason() throws IOException {
        db.logSubmission("1002", "ACCEPTED_WITH_OVERRIDE", 0.20, "Verified with photo ID", null);
        List<String[]> rows = reportRows(export());
        assertEquals(1, rows.size());
        assertEquals("Verified with photo ID", rows.get(0)[4]);
    }

    // Major: OCS Evidence Package Completeness Issue (live capture image)
    @Test
    void exportIncludesLiveCaptureImage() throws IOException {
        Path liveImage = Files.write(tempDir.resolve("live_1002.jpg"), new byte[] {1, 2, 3});
        db.logSubmission("1002", "FLAGGED", 0.20, "Operator declined override", liveImage.toString());
        List<String> entryNames = entryNames(export());
        assertTrue(entryNames.stream().anyMatch(name -> name.endsWith("live_1002.jpg")),
                "Expected the live capture image in the export. Entries found: " + entryNames);
    }

    // Minor: OCS Export Overwrite Issue (SPEC-OCS-UB-01-03)
    // File names only go down to the second, so two quick exports share a name.
    @Test
    void sameSecondExportsPreserveEarlierArchive() throws Exception {
        int first = db.logSubmission("1001", "FLAGGED", 0.10, "Operator declined override", null);
        waitForNextSecond();
        Path firstExport = export();
        db.logSubmission("1002", "FLAGGED", 0.20, "Operator declined override", null);
        export();

        List<String> firstExportIds = reportRows(firstExport).stream().map(row -> row[0]).toList();
        assertEquals(List.of(String.valueOf(first)), firstExportIds);
    }

    // Starting right after a new second keeps both exports inside the same one.
    private static void waitForNextSecond() throws InterruptedException {
        Thread.sleep(1000 - System.currentTimeMillis() % 1000);
    }

    private Path export() throws IOException {
        return Path.of(zipService.exportOcsPackage(tempDir.resolve("ocs_exports").toString()));
    }

    private static List<String[]> reportRows(Path exportZip) throws IOException {
        try (ZipFile zip = new ZipFile(exportZip.toFile())) {
            ZipEntry report = zip.getEntry(REPORT_ENTRY);
            assertNotNull(report, REPORT_ENTRY + " is missing from the export");
            try (InputStream in = zip.getInputStream(report)) {
                List<String> lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
                return lines.stream()
                        .skip(1) // header
                        .filter(line -> !line.isBlank())
                        .map(line -> line.split(",", -1))
                        .toList();
            }
        }
    }

    private static List<String> entryNames(Path exportZip) throws IOException {
        try (ZipFile zip = new ZipFile(exportZip.toFile())) {
            return Collections.list(zip.entries()).stream().map(ZipEntry::getName).toList();
        }
    }
}
