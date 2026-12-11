package edu.icu;

import edu.icu.data.DatabaseManager;
import edu.icu.model.Student;
import edu.icu.model.Submission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Area 4: Intake flow - retry, override, status (Main)
//
// Main always uses "icu.db" in the current working directory. pom.xml runs tests in
// target/test-workdir so these tests never touch the icu.db in the project root.
// When run from somewhere else (e.g. an IDE using the project root), the tests are skipped.
class MainIntakeFlowTest {

    private static final Path DB_FILE = Path.of("icu.db");

    @TempDir
    Path tempDir;

    private Path matchingCapture;
    private Path imposterCapture;
    private InputStream originalIn;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() throws IOException {
        assumeTrue(Path.of("").toAbsolutePath().endsWith("test-workdir"),
                "Run with 'mvn test' so Main's icu.db is created under target/test-workdir");

        Files.deleteIfExists(DB_FILE);

        byte[] face = new byte[1000];
        Arrays.fill(face, (byte) 1);
        byte[] otherFace = new byte[1000];
        Arrays.fill(otherFace, (byte) 2);

        Path refImage = Files.write(tempDir.resolve("1002_ref.jpg"), face);
        matchingCapture = Files.write(tempDir.resolve("1002_live.jpg"), face);
        imposterCapture = Files.write(tempDir.resolve("imposter.jpg"), otherFace);

        new DatabaseManager(DB_FILE.toString()).upsertStudent(
                new Student("1002", "Bob", "Smith", "bob.smith@university.edu", "CS101-B", refImage.toString()));

        originalIn = System.in;
        originalOut = System.out;
    }

    @AfterEach
    void tearDown() throws IOException {
        if (originalIn != null) {
            System.setIn(originalIn);
            System.setOut(originalOut);
            Files.deleteIfExists(DB_FILE);
        }
    }

    // Major: Manual Override Justification Issue
    @Test
    void overrideWithBlankReasonIsRejected() {
        String console = runMain("2", "1002", imposterCapture.toString(), "y", "", "5", "5");
        boolean blankOverrideLogged = submissions().stream()
                .filter(s -> s.getStatus().equals("ACCEPTED_WITH_OVERRIDE"))
                .anyMatch(s -> s.getOverrideReason() == null || s.getOverrideReason().isBlank());
        assertTrue(!blankOverrideLogged,
                "A manual override was accepted without a reason.\nConsole output:\n" + console);
    }

    // Major: Live-Capture Image Retry Issue
    @Test
    void retryAfterMissingImageContinuesIntake() {
        Path missing = tempDir.resolve("does_not_exist.jpg");
        String console = runMain("2", "1002", missing.toString(), "y", matchingCapture.toString(), "5", "5");
        boolean accepted = submissions().stream()
                .anyMatch(s -> s.getStudentId().equals("1002") && s.getStatus().equals("ACCEPTED"));
        assertTrue(accepted,
                "Retrying with a valid image should continue the intake.\nConsole output:\n" + console);
    }

    // Feeds each line to Main and returns everything that Main printed.
    private String runMain(String... inputLines) {
        String input = String.join("\n", inputLines) + "\n";
        ByteArrayOutputStream captured = new ByteArrayOutputStream();

        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        try {
            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }

    private List<Submission> submissions() {
        return new DatabaseManager(DB_FILE.toString()).getAllSubmissions();
    }
}
