package datascout.cli;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.document.DocumentRepository;
import datascout.cache.RedisCache;
import redis.clients.jedis.RedisClient;

public class Main {
    public static void  main() {
        String uri = System.getenv("MONGODB_URI");

        if (uri == null || uri.isBlank()) {
            System.err.println("Fel: Miljövariabeln MONGODB_URI saknas!");
            return;
        }

        // Adress till Redis. Standard är localhost:6379, kan ändras med miljövariablerna REDIS_HOST och REDIS_PORT.

        String redisHost = System.getenv().getOrDefault("REDIS_HOST", "localhost");
        int redisPort = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", "6379"));

        try (MongoClient mongoClient = MongoClients.create(uri);
            RedisClient redisClient = RedisClient.create(redisHost, redisPort)) {

        /* Mellan detta try/catch block kommer hela programmet köras!
        på detta sätt behöver vi bara koppla upp oss en gång till clustret.*/

            MongoDatabase database = mongoClient.getDatabase("Testdata");
            DocumentRepository documentRepository = new DocumentRepository(database);
            RedisCache redisCache = new RedisCache(redisClient);
            new CommandLoop(documentRepository, redisCache).run();

        } catch (Exception e) {
        System.err.println("Ett fel uppstod med databasanslutningen: " + e.getMessage());
    }
    }
}
