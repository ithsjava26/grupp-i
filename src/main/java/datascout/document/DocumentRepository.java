package datascout.document;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import datascout.model.StoredDocument;
import org.bson.Document;

public class DocumentRepository {
    private final MongoCollection<Document> collection;

    // Konstruktorn tar emot databas-kopplingen som skapades i Main
    public DocumentRepository(MongoDatabase database) {
        this.collection = database.getCollection("documents");
    }
        /* Jag funderar på om vi inte ska använda den inbyggda document. Då kan vi utnyttja de metoder som finns inbyggda?
         Fördelen med att göra ett StoredDocumment som du gjort är ju att alla dokument får samma fält å andra sidan, vi
         snacka ihop oss om detta. alternativt att det är ett interface/ärver från Document?
         */
    public void saveTestDocument(String fileName, String content) {
        Document doc = new Document("fileName", fileName)
                .append("content", content);
        collection.insertOne(doc);
        System.out.println("Sparade '" + fileName + "' i MongoDB!");
    }

    public long countDocuments() {
        return collection.countDocuments();
    }
}