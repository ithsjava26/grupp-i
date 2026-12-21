package datascout.document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import datascout.model.DocumentChunk;
import org.bson.Document;
import org.bson.types.ObjectId;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.SearchIndexModel;
import com.mongodb.client.model.SearchIndexType;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Projections;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.List;

public class ChunkRepository {
    private final MongoCollection<Document> collection;

    public ChunkRepository(MongoDatabase database) {
        this.collection = database.getCollection("chunks");
        this.collection.createIndex(Indexes.text("text"));

        createVectorIndex();
    }

    public void deleteByDocumentId(ObjectId documentId) {
        collection.deleteMany(Filters.eq("documentId", documentId));
    }


    public void saveChunks(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return;
        }

        List<Document> bsonDocs = new ArrayList<>();
        for (DocumentChunk chunk : chunks) {
            Document doc = new Document()
                    .append("documentId", chunk.getDocumentId())
                    .append("fileName", chunk.getFileName())
                    .append("chunkIndex", chunk.getChunkIndex())
                    .append("text", chunk.getText());

            if (chunk.getEmbedding() != null) {
                doc.append("embedding", chunk.getEmbedding());
            }

            bsonDocs.add(doc);
        }

        collection.insertMany(bsonDocs);
    }

    public long countChunks() {
        return collection.countDocuments();
    }

    public List<Document> searchByText(String query, int limit) {
        validateQuery(query);
        validateLimit(limit);

        return collection.find(Filters.text(query))
                .projection(Projections.metaTextScore("score"))
                .sort(Sorts.metaTextScore("score"))
                .limit(limit)
                .into(new ArrayList<>());
    }

    public List<Document> searchByVector(List<Double> embedding, int limit) {
        validateEmbedding(embedding);
        validateLimit(limit);

        int numCandidates = Math.max(limit * 10, 100);

        Document vectorSearchStage = new Document("$vectorSearch",
                new Document("index", "vector_index")
                        .append("path", "embedding")
                        .append("queryVector", embedding)
                        .append("numCandidates", numCandidates)
                        .append("limit", limit));

        Document projectionStage = new Document("$project",
                new Document("documentId", 1)
                        .append("fileName", 1)
                        .append("text", 1)
                        .append("chunkIndex", 1)
                        .append("score", new Document("$meta", "vectorSearchScore")));

        List<Bson> pipeline = List.of(vectorSearchStage, projectionStage);

        return collection.aggregate(pipeline).into(new ArrayList<>());
    }

    public void checkVectorIndexStatus() {
        List<Document> indexes = collection.listSearchIndexes().into(new ArrayList<>());

        for (Document index : indexes){
            if ("vector_index" .equals(index.getString("name"))) {
                String status = index.getString("status");
                IO.println("Vektorsök-index status: " + status);
                return;
            }
        }

        IO.println("Vektorsök-indexet hittades inte.");
    }

    public void waitForVectorIndex() {
        int attempts = 0;
        int maxAttempts = 30;

        while (attempts < maxAttempts) {
            List<Document> indexes = collection.listSearchIndexes()
                    .into(new ArrayList<>());

            for (Document index : indexes) {
                if ("vector_index".equals(index.getString("name"))) {
                    String status = index.getString("status");

                    if ("READY".equals(status)) {
                        IO.println("Vektorsök-indexet är redo.");
                        return;
                    }
                }
            }

            attempts++;

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Väntan på vektorindex avbröts.", e);
            }
        }

        throw new IllegalStateException("Vektorsök-indexet blev inte redo i tid.");
    }

    private void validateQuery(String query) {
        if (query == null || query.isBlank())
            throw new IllegalArgumentException("Sökfrågan får inte vara tom.");
    }

    private void validateLimit(int limit) {
        if (limit <= 0)
            throw new IllegalArgumentException("Gränsen måste vara större än 0.");
    }

    private void validateEmbedding(List<Double> embedding) {
        if (embedding == null || embedding.size() != 1536) {
            throw new IllegalArgumentException("Embedding måste innehålla 1536 dimensioner.");
        }

        for (Double value : embedding) {
            if (value == null || !Double.isFinite(value)) {
                throw new IllegalArgumentException("Embedding innehåller ogiltiga värden.");
            }
        }
    }

    private void createVectorIndex() {
        String indexName = "vector_index";

        List<Document> indexes = collection.listSearchIndexes().into(new ArrayList<>());

        boolean indexExists = indexes.stream().anyMatch(index -> indexName.equals(index.getString("name")));

        if (indexExists)
            return;

        Document indexDefinition = new Document("fields", List.of(
                new Document("type", "vector")
                        .append("path", "embedding")
                        .append("numDimensions", 1536)
                        .append("similarity", "cosine")));

        SearchIndexModel indexModel = new SearchIndexModel(indexName, indexDefinition, SearchIndexType.vectorSearch());

        collection.createSearchIndexes(List.of(indexModel));

        IO.println("Vektorsök-index har skickats för skapande");
    }
}