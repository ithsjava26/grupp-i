package datascout.search;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.document.ChunkRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.mongodb.MongoDBAtlasLocalContainer;
import org.bson.Document;

/**
 *  Detta test måste starta upp Docker innan start! Första körningen kan ta ganska lång tid, upp emot 10 min.
 */
class SearchIntegrationTest {

    private static MongoDBAtlasLocalContainer mongoContainer;
    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static ChunkRepository chunkRepository;

    @BeforeAll
    static void setUp() {
        mongoContainer = new MongoDBAtlasLocalContainer(
                "mongodb/mongodb-atlas-local:7.0.9"
        );

        chunkRepository = new ChunkRepository(database);

        mongoContainer.start();

        mongoClient = MongoClients.create(
                mongoContainer.getConnectionString()
        );

        database = mongoClient.getDatabase("dataScoutTest");
    }

    @AfterAll
    static void tearDown() {
        mongoClient.close();
        mongoContainer.stop();
    }

    @Test
    void canConnectToMongoDB() {
        database.runCommand(new Document("ping", 1));
    }
}