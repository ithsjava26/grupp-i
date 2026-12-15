package datascout.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class StoredDocumentTest {

    private final String validHash = "a".repeat(64);

    @Test
    void shouldCreateStoredDocumentWithValidValues() {
        String fileName = "test.txt";
        String filePath = "/documents.test.txt";
        LocalDateTime timestamp = LocalDateTime.now();
        String content = "Test content";

        StoredDocument result = new StoredDocument(fileName, filePath, timestamp, validHash, content);

        assertEquals(fileName, result.getFileName());
        assertEquals(filePath, result.getFilePath());
        assertEquals(timestamp, result.getTimestamp());
        assertEquals(validHash, result.getHash());
        assertEquals(content, result.getContent());
    }

}