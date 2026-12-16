package datascout.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StoredDocumentTest {

    String fileName = "test.txt";
    String filePath = "/documents.test.txt";
    LocalDateTime timestamp = LocalDateTime.now();
    private final String validHash = "a".repeat(64);
    String content = "Test content";

    @Test
    void shouldCreateStoredDocumentWithValidValues() {
        StoredDocument result = new StoredDocument(fileName, filePath, timestamp, validHash, content);

        assertEquals(fileName, result.getFileName());
        assertEquals(filePath, result.getFilePath());
        assertEquals(timestamp, result.getTimestamp());
        assertEquals(validHash, result.getHash());
        assertEquals(content, result.getContent());
    }

    @Test
    void nullAsFileNameThrowsException() {
        fileName = null;

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath, timestamp, validHash, content)
        );
    }

    @Test
    void blankFilePathThrowsException() {
        filePath = "";

        assertThrows(IllegalArgumentException.class,
                () -> new StoredDocument(fileName, filePath, timestamp, validHash, content)
        );
    }

}