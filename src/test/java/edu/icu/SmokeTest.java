package edu.icu;

import edu.icu.data.DatabaseManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Environment check only (ticket T1). Not tied to any SRS requirement.
 * If this fails, suspect the JDK, Maven, or dependency setup rather than the application code.
 */
class SmokeTest {

    @TempDir
    Path tempDir;

    @Test
    void newDatabaseHasNoSubmissions() {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("smoke.db").toString());

        assertTrue(db.getAllSubmissions().isEmpty());
    }
}
