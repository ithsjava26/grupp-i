package datascout.cli;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import datascout.document.ChunkRepository;
import datascout.document.DocumentIngestionService;
import datascout.document.DocumentRepository;
import datascout.cache.RedisCache;
import datascout.document.TextChunker;
import datascout.search.EmbeddingService;
import redis.clients.jedis.RedisClient;
import datascout.cache.CachedSearch;
import datascout.search.FullTextSearch;
import datascout.search.SemanticSearch;
import java.util.function.Supplier;

    public class Main {
        public static void  main() {
            String uri = System.getenv("MONGODB_URI");

            if (uri == null || uri.isBlank()) {
                System.err.println("Fel: Miljövariabeln MONGODB_URI saknas!");
                return;
            }

            // Adress till Redis. Standard är localhost:6379, ändras i AppConfig.

            String redisHost = System.getenv().getOrDefault("REDIS_HOST", AppConfig.DEFAULT_REDIS_HOST);
            int redisPort = Integer.parseInt(System.getenv().getOrDefault("REDIS_PORT", AppConfig.DEFAULT_REDIS_PORT));

            try (MongoClient mongoClient = MongoClients.create(uri);
                RedisClient redisClient = RedisClient.create(redisHost, redisPort)) {

            /* Mellan detta try/catch block kommer hela programmet köras!
            På detta sätt behöver vi bara koppla upp oss en gång till clustret.*/


                MongoDatabase database = mongoClient.getDatabase(AppConfig.DATABASE_NAME);
                DocumentRepository documentRepository = new DocumentRepository(database);
                ChunkRepository chunkRepository = new ChunkRepository(database);
                chunkRepository.createVectorIndex();
                chunkRepository.checkVectorIndexStatus();
                TextChunker textChunker = new TextChunker(AppConfig.CHUNK_SIZE, AppConfig.CHUNK_OVERLAP);
                RedisCache redisCache = new RedisCache(redisClient);
                FullTextSearch fullTextSearch = new FullTextSearch(chunkRepository);

                // Här sätter vi ihop search
                CachedSearch cachedSearch = new CachedSearch(
                        redisCache,
                        AppConfig.SEARCH_CACHE_PREFIX,
                        AppConfig.CACHE_TTL_SECONDS,
                        query -> ResultFormatter.format(fullTextSearch.search(query, AppConfig.SEARCH_LIMIT)));

                // Receptet för vsearch. Körs först när användaren skriver "vsearch", eftersom
                // EmbeddingService kräver OPENROUTER_API_KEY och annars skulle krascha programmet vid start.
                Supplier<CachedSearch> vectorSearchFactory = () -> new CachedSearch(
                        redisCache,
                        AppConfig.VSEARCH_CACHE_PREFIX,
                        AppConfig.CACHE_TTL_SECONDS,
                        new SemanticSearchAdapter(
                                new SemanticSearch(chunkRepository, new EmbeddingService())::search,
                                AppConfig.SEARCH_LIMIT));



                /*
                DocumentIngestionService skapas inte här, utan först när användaren skriver "import".
                Varför: den behöver EmbeddingService, som kräver miljövariabeln OPENROUTER_API_KEY
                och ger fel om den saknas. Skapade vi den här skulle hela programmet krascha vid start.
                Nu startar programmet alltid, och bara "import" ger ett felmeddelande utan nyckel.
                "() ->" är en Supplier: en beskrivning av hur tjänsten skapas, som CommandLoop
                kör först när den behövs.
                 */

                // Main gör alltså ingen funktion själv, här skapas allt och ger det vidare till CommandLoop

                new CommandLoop(documentRepository, redisCache, cachedSearch, vectorSearchFactory,
                        () -> new DocumentIngestionService(
                                documentRepository, chunkRepository, textChunker, new EmbeddingService()))
                        .run();

            } catch (Exception e) {
            System.err.println("Ett fel uppstod med databasanslutningen: " + e.getMessage());
        }
    }
}
