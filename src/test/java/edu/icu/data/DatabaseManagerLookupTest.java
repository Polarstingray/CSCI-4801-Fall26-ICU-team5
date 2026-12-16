package edu.icu.data;

import edu.icu.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Area 2: Student lookup (DatabaseManager.findStudentsByIdentifier)
// Students are inserted directly with upsertStudent, so these tests do not depend on roster import.
class DatabaseManagerLookupTest {

    @TempDir
    Path tempDir;

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(tempDir.resolve("test.db").toString());
        db.upsertStudent(new Student("1001", "Alice", "Smith", "alice.smith@university.edu", "CS101-A", ""));
        db.upsertStudent(new Student("1002", "Bob", "Smith", "bob.smith@university.edu", "CS101-B", ""));
        db.upsertStudent(new Student("1003", "Charlie", "Brown", "charlie.brown@university.edu", "CS101-A", ""));
        db.upsertStudent(new Student("1012", "Alice", "Johnson", "alice.johnson@university.edu", "CS101-B", ""));
    }

    // Major: Multi-Candidate Lookup Issue
    @Test
    void sharedFirstNameReturnsAllCandidates() {
        assertEquals(List.of("1001", "1012"), idsFor("Alice"));
    }

    // Major: Multi-Candidate Lookup Issue
    @Test
    void sharedLastNameReturnsAllCandidates() {
        assertEquals(List.of("1001", "1002"), idsFor("Smith"));
    }

    // Minor: Case-Sensitive Last Name Lookup (#24)
    @Test
    void lastNameLookupIgnoresCase() {
        assertEquals(List.of("1003"), idsFor("brown"), "Last name search should ignore case.");
    }

    // Major: Invalid / Empty Lookup Input Issue
    @Test
    void unknownIdentifierReturnsNoStudents() {
        assertEquals(List.of(), idsFor("9999"));
    }

    // Major: Invalid / Empty Lookup Input Issue
    @Test
    void emptyInputReturnsNoStudents() {
        assertEquals(List.of(), idsFor(""));
    }

    private List<String> idsFor(String query) {
        return db.findStudentsByIdentifier(query).stream()
                .map(Student::getStudentId)
                .sorted()
                .toList();
    }
}
