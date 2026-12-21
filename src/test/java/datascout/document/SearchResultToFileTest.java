package datascout.document;

import datascout.model.StoredDocument;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SearchResultToFileTest {

    private static final String SAVE_FOLDER = "nedladdat_från_data-scout";
    private static final String HASH = "a".repeat(64);

    @TempDir
    Path tempDir;

    private String originalHome;

    @BeforeEach
    void setUp() {
        originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
    }

    @AfterEach
    void tearDown() {
        System.setProperty("user.home", originalHome);
    }

    private StoredDocument document(String fileName, String content) {
        return new StoredDocument(fileName, "testmaterial/" + fileName, LocalDateTime.now(), HASH, content);
    }

    @Test
    void saveResultLocallyReturnsPathToSavedFile() throws IOException {
        StoredDocument doc = document("semester.txt", "Du har 25 dagar.");

        Optional<Path> saved = new SearchResultToFile(doc).saveResultLocally();

        assertTrue(saved.isPresent());
        assertEquals("Du har 25 dagar.", Files.readString(saved.get()));
    }

    @Test
    void savesFileInDataScoutFolderUnderUserHome() {
        StoredDocument doc = document("semester.txt", "Du har 25 dagar.");

        Optional<Path> saved = new SearchResultToFile(doc).saveResultLocally();

        assertTrue(saved.isPresent());
        assertEquals(tempDir.resolve(SAVE_FOLDER).resolve("semester.txt"), saved.get());
    }

    @Test
    void createsSaveFolderIfItDoesNotExist() {
        Path saveFolder = tempDir.resolve(SAVE_FOLDER);
        assertFalse(Files.exists(saveFolder));

        new SearchResultToFile(document("semester.txt", "Innehåll")).saveResultLocally();

        assertTrue(Files.isDirectory(saveFolder));
    }

    @Test
    void worksWhenSaveFolderAlreadyExists() throws IOException {
        Files.createDirectories(tempDir.resolve(SAVE_FOLDER));

        Optional<Path> saved = new SearchResultToFile(document("semester.txt", "Innehåll")).saveResultLocally();

        assertTrue(saved.isPresent());
        assertEquals("Innehåll", Files.readString(saved.get()));
    }

    @Test
    void overwritesExistingFileWithSameName() throws IOException {
        new SearchResultToFile(document("policy.txt", "Gammal version")).saveResultLocally();

        Optional<Path> saved = new SearchResultToFile(document("policy.txt", "Ny version")).saveResultLocally();

        assertTrue(saved.isPresent());
        assertEquals("Ny version", Files.readString(saved.get()));
    }

    @Test
    void savesMultipleDocumentsAsSeparateFiles() throws IOException {
        Optional<Path> first = new SearchResultToFile(document("a.txt", "Första")).saveResultLocally();
        Optional<Path> second = new SearchResultToFile(document("b.txt", "Andra")).saveResultLocally();

        assertTrue(first.isPresent());
        assertTrue(second.isPresent());
        assertNotEquals(first.get(), second.get());
        assertEquals("Första", Files.readString(first.get()));
        assertEquals("Andra", Files.readString(second.get()));
    }

    @Test
    void preservesMultilineContentAndSwedishCharacters() throws IOException {
        String content = "Rad ett: åäö ÅÄÖ\nRad två: semesterersättning\n\nRad fyra.";

        Optional<Path> saved = new SearchResultToFile(document("åäö.txt", content)).saveResultLocally();

        assertTrue(saved.isPresent());
        assertEquals(content, Files.readString(saved.get()));
    }

    @Test
    void returnsEmptyWhenSaveFolderIsAFile() throws IOException {
        // En vanlig fil med samma namn som mappen gör att mappen inte kan skapas
        Files.writeString(tempDir.resolve(SAVE_FOLDER), "jag är ingen mapp");

        Optional<Path> saved = new SearchResultToFile(document("semester.txt", "Innehåll")).saveResultLocally();

        assertTrue(saved.isEmpty());
    }

    @Test
    void returnsEmptyWhenTargetPathIsADirectory() throws IOException {
        // En mapp med samma namn som filen gör att filen inte kan skrivas
        Files.createDirectories(tempDir.resolve(SAVE_FOLDER).resolve("semester.txt"));

        Optional<Path> saved = new SearchResultToFile(document("semester.txt", "Innehåll")).saveResultLocally();

        assertTrue(saved.isEmpty());
    }
}
