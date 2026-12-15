package datascout.cli;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public class Main {
    public static void  main() {
        String uri = System.getenv("MONGODB_URI");

        if (uri == null || uri.isBlank()) {
            System.err.println("Fel: Miljövariabeln MONGODB_URI saknas!");
            return;
        }

        try (MongoClient mongoClient = MongoClients.create(uri)){
            // Hela programmet körs här, medan databasanslutningen är öppen.
            // På så sätt behöver vi bara koppla upp oss en gång till klustret.
            new CommandLoop().run();

        } catch (Exception e) {
        System.err.println("Ett fel uppstod med databasanslutningen: " + e.getMessage());
    }
    }
}
