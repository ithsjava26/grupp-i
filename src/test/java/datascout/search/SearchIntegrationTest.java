package datascout.search;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.document.ChunkRepository;
import datascout.model.DocumentChunk;
import datascout.model.SearchResult;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.mongodb.MongoDBAtlasLocalContainer;
import org.bson.Document;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 *  Detta test måste starta upp Docker innan start! Första körningen kan ta ganska lång tid, upp emot 10 min.
 */
class SearchIntegrationTest {

    private static MongoDBAtlasLocalContainer mongoContainer;
    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static ChunkRepository chunkRepository;
    private static FullTextSearch fullTextSearch;
    private ObjectId testDocumentId;
    private static SemanticSearch semanticSearch;

    @BeforeAll
    static void setUp() {
        mongoContainer = new MongoDBAtlasLocalContainer(
                "mongodb/mongodb-atlas-local:7.0.9"
        );
        mongoContainer.start();
        mongoClient = MongoClients.create(
                mongoContainer.getConnectionString());
        database = mongoClient.getDatabase("dataScoutTest");
        chunkRepository = new ChunkRepository(database);
        chunkRepository.createVectorIndex();
        chunkRepository.waitForVectorIndex();
        fullTextSearch = new FullTextSearch(chunkRepository);
        semanticSearch = new SemanticSearch(chunkRepository, new TestEmbeddingService());
    }

    @AfterEach
    void cleanUp() {
        if (testDocumentId != null) {
            chunkRepository.deleteByDocumentId(testDocumentId);
            testDocumentId = null;
        }
    }

    @AfterAll
    static void tearDown() {
        mongoClient.close();
        mongoContainer.stop();
    }

    @Test
    void canConnectToMongoDB() {
        database.runCommand(new Document("ping", 1));
    }

    @Test
    void fullTextSearchFindsMatchingChunk() {
        // Arrange
        testDocumentId = new ObjectId();

        DocumentChunk chunk = new DocumentChunk(
                testDocumentId,
                "astronomi.txt",
                0,
                "Jupiter är den största planeten i vårt solsystem.",
                java.util.Collections.nCopies(1536, 0.1)
        );

        chunkRepository.saveChunks(List.of(chunk));

        // Act
        List<SearchResult> results = fullTextSearch.search("Jupiter", 10);

        // Assert
        assertFalse(results.isEmpty());
        assertEquals("astronomi.txt", results.get(0).getFileName());
        assertTrue(results.get(0).getText().contains("Jupiter"));
    }

    @Test
    void fullTextSearchReturnsEmptyListWhenNoMatch() {
        // Arrange
        testDocumentId = new ObjectId();

        DocumentChunk chunk = new DocumentChunk(
                testDocumentId,
                "astronomi.txt",
                0,
                "Jupiter är den största planeten i vårt solsystem.",
                Collections.nCopies(1536, 0.1)
        );

        chunkRepository.saveChunks(List.of(chunk));

        // Act
        List<SearchResult> results =
                fullTextSearch.search("uniktsokord123xyz", 10);

        // Assert
        assertTrue(results.isEmpty());
    }

    @Test
    void semanticSearchFindsMatchingChunk() throws IOException, InterruptedException {
        // Arrange
        testDocumentId = new ObjectId();

        DocumentChunk chunk = new DocumentChunk(
                testDocumentId,
                "astronomi.txt",
                0,
                "Jupiter är den största planeten i vårt solsystem.",
                Collections.nCopies(1536, 0.1)
        );

        chunkRepository.saveChunks(List.of(chunk));

        // Act
        List<SearchResult> results = waitForSemanticResults("stor planet", 10);

        // Assert
        assertFalse(results.isEmpty());
        assertEquals("astronomi.txt", results.get(0).getFileName());
        assertTrue(results.get(0).getText().contains("Jupiter"));
    }

    private List<SearchResult> waitForSemanticResults(String query, int limit)
            throws IOException, InterruptedException {

        for (int attempt = 0; attempt < 30; attempt++) {
            List<SearchResult> results = semanticSearch.search(query, limit);
            IO.println("Försök: " + (attempt + 1));

            if (!results.isEmpty()) {
                return results;
            }

            Thread.sleep(500);
        }

        return List.of();
    }
}

class TestEmbeddingService extends EmbeddingService {

    TestEmbeddingService() {
        super("fake-api-key");
    }

    @Override
    public List<Double> createEmbedding(String text) {
        return Collections.nCopies(1536, 0.1);
    }
}