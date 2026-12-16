package datascout.document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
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


    public void saveChunks(ObjectId documentId, String fileName, List<String> textParts) {
        if (textParts == null || textParts.isEmpty()) {
            return;
        }

        List<Document> bsonDocs = new ArrayList<>();
        for (int i = 0; i < textParts.size(); i++) {
            Document doc = new Document()
                    .append("documentId", documentId)
                    .append("fileName", fileName)
                    .append("chunkIndex", i)
                    .append("text", textParts.get(i));
            bsonDocs.add(doc);
        }

        collection.insertMany(bsonDocs);
    }

    public long countChunks() {
        return collection.countDocuments();
    }
}