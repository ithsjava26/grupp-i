package datascout.document;

import datascout.model.StoredDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchResultToFileTest {

    @Test
    void saveResultLocallyReturnsPathToSavedFile(@TempDir Path tempDir) throws IOException {
        String originalHome = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        try {
            StoredDocument doc = new StoredDocument("semester.txt", "testmaterial/semester.txt",
                    LocalDateTime.now(), "a".repeat(64), "Du har 25 dagar.");

            Optional<Path> saved = new SearchResultToFile(doc).saveResultLocally();

            assertTrue(saved.isPresent());
            assertEquals("Du har 25 dagar.", Files.readString(saved.get()));
        } finally {
            System.setProperty("user.home", originalHome);
        }
    }
}