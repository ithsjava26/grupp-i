package datascout.model;

import static org.junit.jupiter.api.Assertions.*;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class DocumentChunkTest {

    private ObjectId documentId = new ObjectId();
    private String fileName = "test.txt";
    private int chunkIndex = 0;
    private String text = "Test content";
    private List<Double> embedding = List.of(0.1, 0.2, 0.3);

    @Test
    void shouldCreateDocumentChunkWithValidValues() {
        DocumentChunk result = new DocumentChunk(
                documentId, fileName, chunkIndex, text, embedding);

        assertEquals(documentId, result.getDocumentId());
        assertEquals(fileName, result.getFileName());
        assertEquals(chunkIndex, result.getChunkIndex());
        assertEquals(text, result.getText());
        assertEquals(embedding, result.getEmbedding());
    }

    @Test
    void nullDocumentIdThrowsException() {
        documentId = null;

        assertThrows(IllegalArgumentException.class,
                () -> new DocumentChunk(documentId, fileName,
                        chunkIndex, text, embedding));
    }

    @Test
    void nullFileNameThrowsException() {
        fileName = null;

        assertThrows(IllegalArgumentException.class,
                () -> new DocumentChunk(documentId, fileName,
                        chunkIndex, text, embedding));
    }

    @Test
    void blankFileNameThrowsException() {
        fileName = "";

        assertThrows(IllegalArgumentException.class,
                () -> new DocumentChunk(documentId, fileName,
                        chunkIndex, text, embedding));
    }

    @Test
    void negativeChunkIndexThrowsException() {
        chunkIndex = -1;

        assertThrows(IllegalArgumentException.class,
                () -> new DocumentChunk(documentId, fileName,
                        chunkIndex, text, embedding));
    }

    @Test
    void nullTextThrowsException() {
        text = null;

        assertThrows(IllegalArgumentException.class,
                () -> new DocumentChunk(documentId, fileName,
                        chunkIndex, text, embedding));
    }

    @Test
    void blankTextThrowsException() {
        text = "";

        assertThrows(IllegalArgumentException.class,
                () -> new DocumentChunk(documentId, fileName,
                        chunkIndex, text, embedding));
    }

    @Test
    void emptyEmbeddingThrowsException() {
        embedding = List.of();

        assertThrows(IllegalArgumentException.class, () ->
                new DocumentChunk(documentId, fileName, chunkIndex, text, embedding)
        );
    }

    @Test
    void nullValueInEmbeddingThrowsException() {
        List<Double> invalidEmbedding = new ArrayList<>();
        invalidEmbedding.add(0.1);
        invalidEmbedding.add(null);
        invalidEmbedding.add(0.3);

        assertThrows(IllegalArgumentException.class, () ->
                new DocumentChunk(documentId, fileName, chunkIndex, text, invalidEmbedding)
        );
    }
}