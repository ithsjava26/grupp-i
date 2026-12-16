package datascout.cli;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.document.DocumentRepository;

public class Main {
    public static void  main() {
        String uri = System.getenv("MONGODB_URI");

        if (uri == null || uri.isBlank()) {
            System.err.println("Fel: Miljövariabeln MONGODB_URI saknas!");
            return;
        }

        try (MongoClient mongoClient = MongoClients.create(uri)){
        /* Mellan detta try/catch block kommer hela programmet köras!
        på detta sätt behöver vi bara koppla upp oss en gång till clustret.*/

            MongoDatabase database = mongoClient.getDatabase("Testdata");
            DocumentRepository documentRepository = new DocumentRepository(database);
            new CommandLoop(documentRepository).run();

        } catch (Exception e) {
        System.err.println("Ett fel uppstod med databasanslutningen: " + e.getMessage());
    }
    }
}
