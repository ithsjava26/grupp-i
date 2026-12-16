package datascout.document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import datascout.model.DocumentChunk;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class ChunkRepository {
    private final MongoCollection<Document> collection;

    public ChunkRepository(MongoDatabase database) {
        this.collection = database.getCollection("chunks");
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
}