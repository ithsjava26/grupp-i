package datascout.document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import datascout.model.StoredDocument;
import org.bson.Document;
import org.bson.types.ObjectId;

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
                        Filters.eq("contentHash", contentHash)
                )
        ).first();
        return found != null;
    }

    // Översätter StoredDocument -> org.bson.Document och sparar i MongoDB
    public ObjectId save(StoredDocument doc) {
        ObjectId id = new ObjectId();
        Document bsonDoc = new Document("_id", id)
                .append("fileName", doc.getFileName())
                .append("filePath", doc.getFilePath())
                .append("content", doc.getContent())
                .append("contentHash", doc.getHash())
                .append("updatedAt", doc.getTimestamp().toString());

        // Uppdaterar om filePath redan finns, annars skapas ett nytt dokument
        collection.replaceOne(
                Filters.eq("filePath", doc.getFilePath()),
                bsonDoc,
                new ReplaceOptions().upsert(true)
        );
        return id;
    }

    public long countDocuments() {
        return collection.countDocuments();
    }
}