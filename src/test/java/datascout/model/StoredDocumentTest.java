package datascout.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StoredDocumentTest {

    private String fileName = "test.txt";
    private String filePath = "/documents.test.txt";
    private final LocalDateTime validTimestamp = LocalDateTime.of(2026, 12, 14, 9, 0);
    private final String validHash = "a".repeat(64);
    private String content = "Test content";

    @Test
    void shouldCreateStoredDocumentWithValidValues() {
        StoredDocument result = new StoredDocument(fileName, filePath, validTimestamp, validHash, content);

        assertEquals(fileName, result.getFileName());
        assertEquals(filePath, result.getFilePath());
        assertEquals(validTimestamp, result.getTimestamp());
        assertEquals(validHash, result.getHash());
        assertEquals(content, result.getContent());
    }

    @Test
    void nullAsFileNameThrowsException() {
        fileName = null;

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath, validTimestamp, validHash, content)
        );
    }

    @Test
    void blankFileNameThrowsException() {
        fileName = "";

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath, validTimestamp, validHash, content)
        );
    }

    @Test
    void blankFilePathThrowsException() {
        filePath = "";

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath, validTimestamp, validHash, content)
        );
    }

    @Test
    void nullFilePathThrowsException() {
        filePath = null;

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath,
                        validTimestamp, validHash, content));
    }

    @Test
    void nullTimestampThrowsException() {
        LocalDateTime timestamp = null;

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath,
                        timestamp, validHash, content));
    }

    @Test
    void nullHashThrowsException() {
        String hash = null;

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath,
                        validTimestamp, hash, content));
    }

    @Test
    void blankHashThrowsException() {
        String hash = "";

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath,
                        validTimestamp, hash, content));
    }

    @Test
    void invalidHashThrowsException() {
        String hash = "not-a-valid-hash";

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath,
                        validTimestamp, hash, content));
    }

    @Test
    void nullContentThrowsException() {
        String content = null;

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath,
                        validTimestamp, validHash, content));
    }

    @Test
        void blankContentThrowsException() {
            content = "";

            assertThrows(IllegalArgumentException.class,
                    () -> new StoredDocument(fileName, filePath,
                            validTimestamp, validHash, content));
    }
}