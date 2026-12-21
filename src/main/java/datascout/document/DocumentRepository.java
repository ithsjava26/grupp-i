package datascout.document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import datascout.model.StoredDocument;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.Optional;

public class DocumentRepository {
    private final MongoCollection<Document> collection;

    public DocumentRepository(MongoDatabase database) {
        this.collection = database.getCollection("documents");
    }

    // Kollar om exakt samma fil (sökväg + hash) redan finns i databasen
    public boolean existsWithHash(String filePath, String contentHash) {
        Document found = collection.find(
                Filters.and(
                        Filters.eq("filePath", filePath),
                        Filters.eq("hash", contentHash)
                )
        ).first();
        return found != null;
    }

    public ObjectId save(StoredDocument doc) {
        Document existing = collection.find(Filters.eq("filePath", doc.getFilePath())).first();
        ObjectId id = (existing != null) ? existing.getObjectId("_id") : new ObjectId();

        Document bsonDoc = new Document("_id", id)
                .append("fileName", doc.getFileName())
                .append("filePath", doc.getFilePath())
                .append("timestamp", doc.getTimestamp().toString())
                .append("hash", doc.getHash())
                .append("content", doc.getContent());

        collection.replaceOne(
                Filters.eq("filePath", doc.getFilePath()),
                bsonDoc,
                new ReplaceOptions().upsert(true)
        );
        return id;
    }

    public Optional<StoredDocument> findById(ObjectId id) {
        Document found = collection.find(Filters.eq("_id", id)).first();
        if (found == null) {
            return Optional.empty();
        }
        return Optional.of(new StoredDocument(
                found.getString("fileName"),
                found.getString("filePath"),
                LocalDateTime.parse(found.getString("timestamp")),
                found.getString("hash"),
                found.getString("content")));
    }

    public long countDocuments() {
        return collection.countDocuments();
    }
}