package datascout.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerApi;
import com.mongodb.ServerApiVersion;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class TestConnection {
    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI");

        if (uri == null || uri.isBlank()) {
            System.err.println("Fel: Miljövariabeln MONGODB_URI saknas!");
            return;
        }

        // Aktiverar Stable API (standard för MongoDB Atlas)
        ServerApi serverApi = ServerApi.builder()
                .version(ServerApiVersion.V1)
                .build();

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(uri))
                .serverApi(serverApi)
                .build();

        // Öppnar anslutningen och skickar ett ping-kommando
        try (MongoClient mongoClient = MongoClients.create(settings)) {
            MongoDatabase database = mongoClient.getDatabase("admin");
            database.runCommand(new Document("ping", 1));
            System.out.println("Lyckades! Ansluten till MongoDB Atlas-clustret.");
        } catch (Exception e) {
            System.err.println("Kunde inte ansluta till MongoDB: " + e.getMessage());
        }
    }
}