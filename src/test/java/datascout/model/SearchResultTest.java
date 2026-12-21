package datascout.model;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchResultTest {

    private final ObjectId documentId = new ObjectId();
    private final String fileName = "test.txt";
    private final String text = "Detta är ett testdokument.";
    private final double score = 0.85;
    private final Integer chunkIndex = 0;

    @Test
    void shouldCreateSearchResultWithValidValues() {
        SearchResult result = new SearchResult(
                documentId, fileName, text, score, chunkIndex);

        assertEquals(documentId, result.getDocumentId());
        assertEquals(fileName, result.getFileName());
        assertEquals(text, result.getText());
        assertEquals(score, result.getScore());
        assertEquals(chunkIndex, result.getChunkIndex());
    }

    @Test
    void nullDocumentIdThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(null, fileName, text, score, chunkIndex));
    }

    @Test
    void nullFileNameThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, null, text, score, chunkIndex));
    }

    @Test
    void blankFileNameThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, " ", text, score, chunkIndex));
    }

    @Test
    void nullTextThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, null, score, chunkIndex));
    }

    @Test
    void blankTextThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, " ", score, chunkIndex));
    }

    @Test
    void negativeScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, text, -0.1, chunkIndex));
    }

    @Test
    void nanScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, text, Double.NaN, chunkIndex));
    }

    @Test
    void positiveInfinityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, text, Double.POSITIVE_INFINITY, chunkIndex));
    }

    @Test
    void negativeInfinityScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, text, Double.NEGATIVE_INFINITY, chunkIndex));
    }

    @Test
    void negativeChunkIndexThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new SearchResult(documentId, fileName, text, score, -1));
    }
}