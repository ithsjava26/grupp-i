package datascout.document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.model.DocumentChunk;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class ChunkRepositoryTest {

    @Container
    private static final MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:latest");

    private static MongoClient client;
    private static MongoDatabase database;

    private ChunkRepository repository;

    @BeforeAll
    static void connect() {
        client = MongoClients.create(mongoDBContainer.getConnectionString());
        database = client.getDatabase("datascout_test");
    }

    @AfterAll
    static void disconnect() {
        client.close();
    }

    @BeforeEach
    void setUp() {
        database.getCollection("chunks").drop();
        repository = new ChunkRepository(database);
    }

    private List<Double> validEmbedding() {
        return Collections.nCopies(1536, 0.1);
    }

    private DocumentChunk chunk(ObjectId docId, String fileName, int index, String text) {
        return new DocumentChunk(docId, fileName, index, text, validEmbedding());
    }

    // --- countChunks ---

    @Test
    void countChunksIsZeroForEmptyCollection() {
        assertEquals(0, repository.countChunks());
    }

    @Test
    void countChunksMatchesNumberOfSavedChunks() {
        ObjectId docId = new ObjectId();
        repository.saveChunks(List.of(
                chunk(docId, "a.txt", 0, "Första delen."),
                chunk(docId, "a.txt", 1, "Andra delen.")
        ));

        assertEquals(2, repository.countChunks());
    }

    // --- saveChunks ---

    @Test
    void saveChunksDoesNothingForNullOrEmptyList() {
        assertDoesNotThrow(() -> repository.saveChunks(null));
        assertDoesNotThrow(() -> repository.saveChunks(List.of()));
        assertEquals(0, repository.countChunks());
    }

    @Test
    void saveChunksStoresAllFieldsIncludingEmbedding() {
        ObjectId docId = new ObjectId();
        List<Double> embedding = validEmbedding();
        DocumentChunk input = new DocumentChunk(docId, "policy.txt", 2, "Semester och ledighet", embedding);

        repository.saveChunks(List.of(input));

        Document saved = database.getCollection("chunks").find().first();
        assertNotNull(saved);
        assertEquals(docId, saved.getObjectId("documentId"));
        assertEquals("policy.txt", saved.getString("fileName"));
        assertEquals(2, saved.getInteger("chunkIndex"));
        assertEquals("Semester och ledighet", saved.getString("text"));
        assertEquals(1536, saved.getList("embedding", Double.class).size());
    }

    // --- deleteByDocumentId ---

    @Test
    void deleteByDocumentIdRemovesOnlyMatchingDocumentsChunks() {
        ObjectId docA = new ObjectId();
        ObjectId docB = new ObjectId();

        repository.saveChunks(List.of(
                chunk(docA, "a.txt", 0, "Text A1"),
                chunk(docA, "a.txt", 1, "Text A2"),
                chunk(docB, "b.txt", 0, "Text B1")
        ));

        repository.deleteByDocumentId(docA);

        assertEquals(1, repository.countChunks());
        Document remaining = database.getCollection("chunks").find().first();
        assertNotNull(remaining);
        assertEquals(docB, remaining.getObjectId("documentId"));
    }

    @Test
    void deleteByDocumentIdDoesNotFailForUnknownId() {
        repository.saveChunks(List.of(chunk(new ObjectId(), "a.txt", 0, "Text")));

        assertDoesNotThrow(() -> repository.deleteByDocumentId(new ObjectId()));
        assertEquals(1, repository.countChunks());
    }

    // --- searchByText ---

    @Test
    void searchByTextFindsMatchingChunksAndIncludesScore() {
        ObjectId docId = new ObjectId();
        repository.saveChunks(List.of(
                chunk(docId, "semester.txt", 0, "Du har rätt till 25 dagar semester."),
                chunk(docId, "git.md", 0, "Skapa alltid en ny feature-branch.")
        ));

        List<Document> results = repository.searchByText("semester", 5);

        assertEquals(1, results.size());
        assertEquals("semester.txt", results.get(0).getString("fileName"));
        assertNotNull(results.get(0).getDouble("score"));
    }

    @Test
    void searchByTextRespectsLimit() {
        ObjectId docId = new ObjectId();
        repository.saveChunks(List.of(
                chunk(docId, "a.txt", 0, "Java är ett programmeringsspråk."),
                chunk(docId, "b.txt", 0, "Java används för backend."),
                chunk(docId, "c.txt", 0, "Java och Maven fungerar bra ihop.")
        ));

        List<Document> results = repository.searchByText("Java", 2);

        assertEquals(2, results.size());
    }

    @Test
    void searchByTextReturnsEmptyListWhenNoMatch() {
        repository.saveChunks(List.of(chunk(new ObjectId(), "a.txt", 0, "En vanlig text.")));

        List<Document> results = repository.searchByText("kvantfysik", 5);

        assertTrue(results.isEmpty());
    }

    @Test
    void searchByTextThrowsOnInvalidQueryOrLimit() {
        assertThrows(IllegalArgumentException.class, () -> repository.searchByText(null, 5));
        assertThrows(IllegalArgumentException.class, () -> repository.searchByText("   ", 5));
        assertThrows(IllegalArgumentException.class, () -> repository.searchByText("java", 0));
        assertThrows(IllegalArgumentException.class, () -> repository.searchByText("java", -1));
    }

    // --- searchByVector (validering) ---

    @Test
    void searchByVectorThrowsOnInvalidEmbeddingOrLimit() {
        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(null, 5));
        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(List.of(0.1, 0.2), 5));

        List<Double> withNull = new ArrayList<>(validEmbedding());
        withNull.set(0, null);
        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(withNull, 5));

        List<Double> withNaN = new ArrayList<>(validEmbedding());
        withNaN.set(0, Double.NaN);
        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(withNaN, 5));

        List<Double> withInfinity = new ArrayList<>(validEmbedding());
        withInfinity.set(0, Double.POSITIVE_INFINITY);
        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(withInfinity, 5));

        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(validEmbedding(), 0));
        assertThrows(IllegalArgumentException.class, () -> repository.searchByVector(validEmbedding(), -3));
    }
}