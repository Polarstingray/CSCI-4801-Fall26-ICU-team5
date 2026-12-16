package edu.icu.service;

import edu.icu.data.DatabaseManager;
import edu.icu.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Area 1: Roster import (ZipService.importRosterZip)
class ZipServiceImportTest {

    private static final String ROSTER_CSV = """
            student_id,first_name,last_name,email,section
            1001,Alice,Smith,alice.smith@university.edu,CS101-A
            1002,Bob,Smith,bob.smith@university.edu,CS101-B
            1003,Charlie,Brown,charlie.brown@university.edu,CS101-A
            """;

    @TempDir
    Path tempDir;

    private DatabaseManager db;
    private ZipService zipService;
    private Path rosterZip;

    @BeforeEach
    void setUp() throws IOException {
        db = new DatabaseManager(tempDir.resolve("test.db").toString());
        zipService = new ZipService(db, tempDir.resolve("icu_data").toString());
        rosterZip = createRosterZip(tempDir.resolve("roster.zip"));
    }

    // Critical: Roster Import Issue
    @Test
    void validRosterZipImportsAllStudents() {
        int count = assertDoesNotThrow(() -> zipService.importRosterZip(rosterZip.toString()));
        assertEquals(3, count);
    }

    // Critical: Roster Import Issue (first data row)
    @Test
    void firstDataRowIsImported() {
        assertDoesNotThrow(() -> zipService.importRosterZip(rosterZip.toString()));
        Student alice = findOne("1001");
        assertEquals("Alice", alice.getFirstName());
    }

    // Major: Student Metadata Import Issue
    @Test
    void importStoresAllStudentFields() {
        assertDoesNotThrow(() -> zipService.importRosterZip(rosterZip.toString()));
        Student bob = findOne("1002");
        assertEquals("Bob", bob.getFirstName());
        assertEquals("Smith", bob.getLastName());
        assertEquals("bob.smith@university.edu", bob.getEmail());
        assertEquals("CS101-B", bob.getSection());
        assertFalse(bob.getRefImagePath().isEmpty(), "Reference photo should be linked to the student");
    }

    // #28: SPEC-DEP-02-02 requires reference photographs, not plain text files.
    @Test
    void textFileIsNotUsedAsReferencePhoto() throws IOException {
        Path textPhotoRoster = tempDir.resolve("text-photo-roster.zip");
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(textPhotoRoster))) {
            zos.putNextEntry(new ZipEntry("roster.csv"));
            zos.write(ROSTER_CSV.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            zos.putNextEntry(new ZipEntry("photos/1001.txt"));
            zos.write("This is plain text, not a student photograph.\n".getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        zipService.importRosterZip(textPhotoRoster.toString());

        assertEquals("", findOne("1001").getRefImagePath(),
                "A plain text file must not be stored as a student's reference photo.");
    }

    private Student findOne(String studentId) {
        List<Student> results = db.findStudentsByIdentifier(studentId);
        assertEquals(1, results.size());
        Student student = results.get(0);
        assertEquals(studentId, student.getStudentId());
        return student;
    }

    private static Path createRosterZip(Path zipPath) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            zos.putNextEntry(new ZipEntry("roster.csv"));
            zos.write(ROSTER_CSV.getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
            for (String id : new String[] {"1001", "1002", "1003"}) {
                zos.putNextEntry(new ZipEntry("photos/" + id + ".jpg"));
                zos.write(new byte[] {1, 2, 3});
                zos.closeEntry();
            }
        }
        return zipPath;
    }
}
