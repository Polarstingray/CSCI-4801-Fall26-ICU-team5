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
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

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

    // #28: a second export must preserve the earlier completed evidence package.
    @Test
    void sameSecondExportsPreserveEarlierArchive() throws IOException {
        db.logSubmission("1001", "FLAGGED", 0.10, "First flagged submission", null);

        // Retry a pair if the wall clock crosses a second boundary. The assertion
        // runs only after both real exports complete within the same second.
        for (int attempt = 0; attempt < 10; attempt++) {
            Path outputDir = tempDir.resolve("rapid-exports-" + attempt);
            LocalDateTime started = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
            Path first = Path.of(zipService.exportOcsPackage(outputDir.toString()));
            List<String> originalIds = reportRows(first).stream().map(row -> row[0]).toList();

            db.logSubmission("1002", "FLAGGED", 0.20, "Later flagged submission", null);
            zipService.exportOcsPackage(outputDir.toString());

            if (!started.equals(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))) {
                continue;
            }

            assertEquals(originalIds, reportRows(first).stream().map(row -> row[0]).toList(),
                    "A second export within the same second must not overwrite the first evidence ZIP.");
            return;
        }

        assumeTrue(false, "Could not observe two exports within one second in ten attempts.");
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
