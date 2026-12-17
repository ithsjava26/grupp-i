//package datascout.search;
//
//import datascout.document.ChunkRepository;
//import datascout.model.SearchResult;
//import com.mongodb.client.MongoDatabase;
//import org.bson.Document;
//import org.bson.types.ObjectId;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
// TODO!
// class FullTextSearchTest {
//
//    private final FakeChunkRepository chunkRepository =
//            new FakeChunkRepository();
//
//    private final FullTextSearch fullTextSearch =
//            new FullTextSearch(chunkRepository);
//
//    private String query = "Java";
//    private int limit = 10;
//
//    @Test
//    void shouldReturnSearchResultsWithValidValues() {
//        ObjectId documentId = new ObjectId();
//
//        Document document = new Document()
//                .append("documentId", documentId)
//                .append("fileName", "java.txt")
//                .append("filePath", "/documents/java.txt")
//                .append("text", "Java is a programming language")
//                .append("score", 1.5)
//                .append("chunkIndex", 0);
//
//        chunkRepository.setResults(List.of(document));
//
//        List<SearchResult> results =
//                fullTextSearch.search(query, limit);
//
//        assertEquals(1, results.size());
//
//        SearchResult result = results.get(0);
//
//        assertEquals(documentId, result.getDocumentId());
//        assertEquals("java.txt", result.getFileName());
//        assertEquals("/documents/java.txt", result.getFilePath());
//        assertEquals("Java is a programming language", result.getText());
//        assertEquals(1.5, result.getScore());
//        assertEquals(0, result.getChunkIndex());
//    }
//
//    @Test
//    void nullQueryThrowsException() {
//        query = null;
//
//        assertThrows(IllegalArgumentException.class,
//                () -> fullTextSearch.search(query, limit));
//    }
//
//    @Test
//    void blankQueryThrowsException() {
//        query = "";
//
//        assertThrows(IllegalArgumentException.class,
//                () -> fullTextSearch.search(query, limit));
//    }
//
//    @Test
//    void whitespaceQueryThrowsException() {
//        query = "   ";
//
//        assertThrows(IllegalArgumentException.class,
//                () -> fullTextSearch.search(query, limit));
//    }
//
//    @Test
//    void zeroLimitThrowsException() {
//        limit = 0;
//
//        assertThrows(IllegalArgumentException.class,
//                () -> fullTextSearch.search(query, limit));
//    }
//
//    @Test
//    void negativeLimitThrowsException() {
//        limit = -1;
//
//        assertThrows(IllegalArgumentException.class,
//                () -> fullTextSearch.search(query, limit));
//    }
//
//    @Test
//    void shouldReturnEmptyListWhenNoMatchesAreFound() {
//        chunkRepository.setResults(List.of());
//
//        List<SearchResult> results =
//                fullTextSearch.search(query, limit);
//
//        assertNotNull(results);
//        assertTrue(results.isEmpty());
//    }
//
//    @Test
//    void shouldReturnMultipleSearchResults() {
//        Document firstDocument = createDocument("java.txt", 0);
//        Document secondDocument = createDocument("sql.txt", 1);
//
//        chunkRepository.setResults(
//                List.of(firstDocument, secondDocument));
//
//        List<SearchResult> results =
//                fullTextSearch.search(query, limit);
//
//        assertEquals(2, results.size());
//        assertEquals("java.txt", results.get(0).getFileName());
//        assertEquals("sql.txt", results.get(1).getFileName());
//    }
//
//    private Document createDocument(String fileName, int chunkIndex) {
//        return new Document()
//                .append("documentId", new ObjectId())
//                .append("fileName", fileName)
//                .append("filePath", "/documents/" + fileName)
//                .append("text", "Test content")
//                .append("score", 1.0)
//                .append("chunkIndex", chunkIndex);
//    }

//    private static class FakeChunkRepository extends ChunkRepository {
//
//        private List<Document> results = List.of();
//
//        FakeChunkRepository() {
//            super((MongoDatabase) null);
//        }
//
//        @Override
//        public List<Document> searchByText(String query, int limit) {
//            return results;
//        }
//
//        void setResults(List<Document> results) {
//            this.results = results;
//        }
//    }
//}