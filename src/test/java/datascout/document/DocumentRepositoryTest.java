package datascout.document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.model.StoredDocument;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class DocumentRepositoryTest {

    @Container
    private static final MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:latest");

    private static final String HASH_A = "a".repeat(64);
    private static final String HASH_B = "b".repeat(64);

    private static MongoClient client;
    private static MongoDatabase database;

    private DocumentRepository repository;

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
        database.getCollection("documents").drop();
        repository = new DocumentRepository(database);
    }

    private StoredDocument document(String filePath, String hash, String content) {
        String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);
        return new StoredDocument(fileName, filePath, LocalDateTime.of(2026, 12, 21, 10, 30), hash, content);
    }

    // --- countDocuments ---

    @Test
    void countDocumentsIsZeroForEmptyCollection() {
        assertEquals(0, repository.countDocuments());
    }

    @Test
    void countDocumentsIncreasesForEachNewFilePath() {
        repository.save(document("docs/a.txt", HASH_A, "Innehåll A"));
        repository.save(document("docs/b.txt", HASH_B, "Innehåll B"));

        assertEquals(2, repository.countDocuments());
    }

    // --- save ---

    @Test
    void saveReturnsNonNullId() {
        ObjectId id = repository.save(document("docs/a.txt", HASH_A, "Innehåll"));

        assertNotNull(id);
    }

    @Test
    void saveGivesDifferentIdsToDifferentFilePaths() {
        ObjectId first = repository.save(document("docs/a.txt", HASH_A, "Innehåll A"));
        ObjectId second = repository.save(document("docs/b.txt", HASH_B, "Innehåll B"));

        assertNotEquals(first, second);
    }

    @Test
    void saveWithSameFilePathKeepsIdAndDoesNotCreateDuplicate() {
        ObjectId first = repository.save(document("docs/a.txt", HASH_A, "Gammal version"));
        ObjectId second = repository.save(document("docs/a.txt", HASH_B, "Ny version"));

        assertEquals(first, second);
        assertEquals(1, repository.countDocuments());
    }

    @Test
    void saveWithSameFilePathReplacesContentAndHash() {
        ObjectId id = repository.save(document("docs/a.txt", HASH_A, "Gammal version"));
        repository.save(document("docs/a.txt", HASH_B, "Ny version"));

        StoredDocument found = repository.findById(id).orElseThrow();

        assertEquals("Ny version", found.getContent());
        assertEquals(HASH_B, found.getHash());
    }

    // --- findById ---

    @Test
    void findByIdReturnsSavedDocumentWithAllFields() {
        StoredDocument doc = document("docs/semester.txt", HASH_A, "Du har 25 dagar.\nÅäö fungerar.");

        ObjectId id = repository.save(doc);
        Optional<StoredDocument> found = repository.findById(id);

        assertTrue(found.isPresent());
        assertEquals(doc.getFileName(), found.get().getFileName());
        assertEquals(doc.getFilePath(), found.get().getFilePath());
        assertEquals(doc.getTimestamp(), found.get().getTimestamp());
        assertEquals(doc.getHash(), found.get().getHash());
        assertEquals(doc.getContent(), found.get().getContent());
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        repository.save(document("docs/a.txt", HASH_A, "Innehåll"));

        assertTrue(repository.findById(new ObjectId()).isEmpty());
    }

    @Test
    void findByIdReturnsEmptyForEmptyCollection() {
        assertTrue(repository.findById(new ObjectId()).isEmpty());
    }

    // --- existsWithHash ---

    @Test
    void existsWithHashIsTrueForSameFilePathAndHash() {
        repository.save(document("docs/a.txt", HASH_A, "Innehåll"));

        assertTrue(repository.existsWithHash("docs/a.txt", HASH_A));
    }

    @Test
    void existsWithHashIsFalseWhenHashDiffers() {
        repository.save(document("docs/a.txt", HASH_A, "Innehåll"));

        assertFalse(repository.existsWithHash("docs/a.txt", HASH_B));
    }

    @Test
    void existsWithHashIsFalseWhenFilePathDiffers() {
        repository.save(document("docs/a.txt", HASH_A, "Innehåll"));

        assertFalse(repository.existsWithHash("docs/annan.txt", HASH_A));
    }

    @Test
    void existsWithHashIsFalseForEmptyCollection() {
        assertFalse(repository.existsWithHash("docs/a.txt", HASH_A));
    }

    @Test
    void existsWithHashReflectsLatestVersionAfterUpdate() {
        repository.save(document("docs/a.txt", HASH_A, "Gammal version"));
        repository.save(document("docs/a.txt", HASH_B, "Ny version"));

        assertFalse(repository.existsWithHash("docs/a.txt", HASH_A));
        assertTrue(repository.existsWithHash("docs/a.txt", HASH_B));
    }
}
