package datascout.document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import datascout.search.EmbeddingService;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.mongodb.MongoDBAtlasLocalContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
class DocumentIngestionServiceTest {

        @Container
        private static final MongoDBAtlasLocalContainer mongoDBContainer =
                new MongoDBAtlasLocalContainer("mongodb/mongodb-atlas-local:7.0.9");

        private static MongoClient mongoClient;

        private MongoDatabase database;
        private MongoCollection<Document> documents;
        private MongoCollection<Document> chunks;
        private FakeEmbeddingService embeddingService;
        private DocumentIngestionService service;

        @TempDir
        Path tempDir;

        @BeforeAll
        static void connect() {
                mongoClient = MongoClients.create(mongoDBContainer.getConnectionString());
        }

        @AfterAll
        static void disconnect() {
                mongoClient.close();
        }

        @BeforeEach
        void setUp() {
                database = mongoClient.getDatabase("datascout_test");
                database.drop();

                documents = database.getCollection("documents");
                chunks = database.getCollection("chunks");

                embeddingService = new FakeEmbeddingService();
                service = new DocumentIngestionService(
                        new DocumentRepository(database),
                        new ChunkRepository(database),
                        new TextChunker(50, 10),
                        embeddingService
                );
        }

        @Test
        void ingestsTxtAndMdFilesAndIgnoresOtherExtensions() throws IOException {
                writeFile("policy.txt", "Det här är en policy om semester.");
                writeFile("guide.md", "# Guide\nSå här använder du git.");
                writeFile("bild.png", "inte text");
                writeFile("data.json", "{\"a\": 1}");

                service.ingestDirectory(tempDir.toString());

                assertEquals(2, documents.countDocuments());
                assertNotNull(documents.find(Filters.eq("fileName", "policy.txt")).first());
                assertNotNull(documents.find(Filters.eq("fileName", "guide.md")).first());
                assertNull(documents.find(Filters.eq("fileName", "bild.png")).first());
                assertNull(documents.find(Filters.eq("fileName", "data.json")).first());
        }

        @Test
        void acceptsUppercaseExtensions() throws IOException {
                writeFile("VERSALER.TXT", "Text i en fil med versal filändelse.");

                service.ingestDirectory(tempDir.toString());

                assertEquals(1, documents.countDocuments());
        }

        @Test
        void storesDocumentWithContentHashAndNormalizedPath() throws IOException {
                String content = "Innehåll som ska sparas.";
                writeFile("doc.txt", content);

                service.ingestDirectory(tempDir.toString());

                // Sökvägen sparas relativt: <namnet på rotmappen>/<filens relativa sökväg>
                String expectedPath = tempDir.getFileName() + "/doc.txt";

                Document stored = documents.find(Filters.eq("fileName", "doc.txt")).first();
                assertNotNull(stored);
                assertEquals(content, stored.getString("content"));
                assertTrue(stored.getString("hash").matches("[a-f0-9]{64}"));
                assertEquals(expectedPath, stored.getString("filePath"));
                assertFalse(stored.getString("filePath").contains("\\"));
                assertNotNull(stored.getString("timestamp"));
        }

        @Test
        void savesChunksWithEmbeddingsLinkedToDocument() throws IOException {
                String content = "Första meningen är här. Andra meningen kommer sedan. "
                        + "Tredje meningen avslutar texten på ett bra sätt.";
                writeFile("lang.txt", content);

                service.ingestDirectory(tempDir.toString());

                Document stored = documents.find().first();
                assertNotNull(stored);
                ObjectId documentId = stored.getObjectId("_id");

                List<String> expectedParts = new TextChunker(50, 10).chunkText(content);
                List<Document> savedChunks = chunks.find(Filters.eq("documentId", documentId))
                        .sort(Sorts.ascending("chunkIndex"))
                        .into(new ArrayList<>());

                assertTrue(expectedParts.size() > 1, "Testtexten ska ge flera chunks");
                assertEquals(expectedParts.size(), savedChunks.size());

                for (int i = 0; i < savedChunks.size(); i++) {
                        Document chunk = savedChunks.get(i);
                        assertEquals(i, chunk.getInteger("chunkIndex"));
                        assertEquals("lang.txt", chunk.getString("fileName"));
                        assertEquals(expectedParts.get(i), chunk.getString("text"));
                        assertEquals(FakeEmbeddingService.embeddingFor(expectedParts.get(i)),
                                chunk.getList("embedding", Double.class));
                }
        }

        @Test
        void skipsBlankFiles() throws IOException {
                writeFile("tom.txt", "");
                writeFile("blanksteg.md", "   \n\t  ");

                service.ingestDirectory(tempDir.toString());

                assertEquals(0, documents.countDocuments());
                assertEquals(0, chunks.countDocuments());
                assertEquals(0, embeddingService.calls);
        }

        @Test
        void ingestsFilesInSubdirectories() throws IOException {
                Files.createDirectories(tempDir.resolve("a/b"));
                writeFile("rot.txt", "Fil i roten.");
                writeFile("a/mitten.md", "Fil i en undermapp.");
                writeFile("a/b/djup.txt", "Fil djupt ner i strukturen.");

                service.ingestDirectory(tempDir.toString());

                assertEquals(3, documents.countDocuments());
        }

        @Test
        void doesNotReimportUnchangedFiles() throws IOException {
                writeFile("policy.txt", "Oförändrad text om policy.");

                service.ingestDirectory(tempDir.toString());
                long documentsAfterFirst = documents.countDocuments();
                long chunksAfterFirst = chunks.countDocuments();
                int callsAfterFirst = embeddingService.calls;

                service.ingestDirectory(tempDir.toString());

                assertEquals(documentsAfterFirst, documents.countDocuments());
                assertEquals(chunksAfterFirst, chunks.countDocuments());
                assertEquals(callsAfterFirst, embeddingService.calls, "Embeddings ska inte hämtas igen");
        }

        @Test
        void reimportsChangedFileAndReplacesOldChunks() throws IOException {
                writeFile("policy.txt", "Gammal version av texten.");
                service.ingestDirectory(tempDir.toString());

                Document before = documents.find().first();
                assertNotNull(before);

                String newContent = "Ny version av texten. Den är längre än den gamla och "
                        + "kommer därför att delas upp i fler chunks än tidigare.";
                writeFile("policy.txt", newContent);
                service.ingestDirectory(tempDir.toString());

                assertEquals(1, documents.countDocuments(), "Samma fil ska inte ge en ny post");
                Document after = documents.find().first();
                assertNotNull(after);
                assertEquals(before.getObjectId("_id"), after.getObjectId("_id"));
                assertEquals(newContent, after.getString("content"));
                assertNotEquals(before.getString("hash"), after.getString("hash"));

                List<String> expectedParts = new TextChunker(50, 10).chunkText(newContent);
                assertEquals(expectedParts.size(), chunks.countDocuments(), "Gamla chunks ska ha tagits bort");
                assertNull(chunks.find(Filters.eq("text", "Gammal version av texten.")).first());
        }

        @Test
        void doesNothingWhenDirectoryDoesNotExist() {
                service.ingestDirectory(tempDir.resolve("finns-inte").toString());

                assertEquals(0, documents.countDocuments());
                assertEquals(0, embeddingService.calls);
        }

        @Test
        void doesNothingWhenPathIsAFile() throws IOException {
                Path file = writeFile("fil.txt", "Detta är en fil, inte en mapp.");

                service.ingestDirectory(file.toString());

                assertEquals(0, documents.countDocuments());
                assertEquals(0, embeddingService.calls);
        }

        @Test
        void doesNotSaveDocumentWhenEmbeddingFails() throws IOException {
                writeFile("trasig.txt", "Den här filen får ett fel vid embedding.");
                embeddingService.failWith = new IOException("API nere");

                service.ingestDirectory(tempDir.toString());

                assertEquals(0, documents.countDocuments());
                assertEquals(0, chunks.countDocuments());
        }

        @Test
        void continuesWithOtherFilesWhenOneFileFails() throws IOException {
                writeFile("ok.txt", "Den här filen fungerar fint.");
                writeFile("trasig.txt", "FEL: den här filen får ett fel vid embedding.");
                embeddingService.failWhenTextContains = "FEL:";

                service.ingestDirectory(tempDir.toString());

                assertEquals(1, documents.countDocuments());
                assertNotNull(documents.find(Filters.eq("fileName", "ok.txt")).first());
        }

        @Test
        void restoresInterruptFlagWhenEmbeddingIsInterrupted() throws IOException {
                writeFile("avbruten.txt", "Embedding-anropet avbryts.");
                embeddingService.failWith = new InterruptedException("avbruten");

                try {
                        service.ingestDirectory(tempDir.toString());
                        assertTrue(Thread.currentThread().isInterrupted());
                } finally {
                        Thread.interrupted(); // nollställ så att andra tester inte påverkas
                }
                assertEquals(0, documents.countDocuments());
        }

        private Path writeFile(String relativePath, String content) throws IOException {
                Path file = tempDir.resolve(relativePath);
                Files.writeString(file, content, StandardCharsets.UTF_8);
                return file;
        }
        @Test
        void ingestPathShouldReportMissingPath() {
                DocumentIngestionService service = new DocumentIngestionService(null, null, null, null);

                PrintStream originalErr = System.err;
                ByteArrayOutputStream err = new ByteArrayOutputStream();
                System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
                try {
                        service.ingestPath("finnsinte.txt");
                } finally {
                        System.setErr(originalErr);
                }

                assertTrue(err.toString(StandardCharsets.UTF_8).contains("Sökvägen hittades inte"));
        }


        /**
         * Fejkad EmbeddingService som inte gör några HTTP-anrop.
         * Ger en deterministisk vektor per text så att testerna kan verifiera vad som sparas.
         */
        private static class FakeEmbeddingService extends EmbeddingService {
                int calls = 0;
                Exception failWith;
                String failWhenTextContains;

                FakeEmbeddingService() {
                        super("test-key");
                }

                static List<Double> embeddingFor(String text) {
                        return List.of((double) text.length(), (double) text.hashCode(), 1.0);
                }

                @Override
                public List<List<Double>> createEmbeddings(List<String> texts) throws IOException, InterruptedException {
                        calls++;
                        if (failWith instanceof IOException io) throw io;
                        if (failWith instanceof InterruptedException ie) throw ie;
                        if (failWhenTextContains != null
                                && texts.stream().anyMatch(t -> t.contains(failWhenTextContains))) {
                                throw new IOException("Simulerat fel");
                        }
                        return texts.stream().map(FakeEmbeddingService::embeddingFor).toList();
                }
        }
}
            