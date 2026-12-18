package datascout.cache;

import com.redis.testcontainers.RedisContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisException;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
@Testcontainers

class CachedSearchTest {

    @Container
    private static final RedisContainer redis = new RedisContainer(
            "redis:8.6.10");



    private static RedisClient redisClient;
    private RedisCache cache;

    @BeforeAll
    static void connectToRedis() {
        redisClient = RedisClient.create(redis.getHost(), redis.getFirstMappedPort());



        boolean available;
        try {
            redisClient.ping();
            available = true;
        } catch (JedisException e) {
            available = false;
        }
        assumeTrue(available, "Redis körs inte, hoppar över CachedSearch-testerna");
    }

    @AfterAll
    static void closeRedis() {
        redisClient.close();
    }

    @BeforeEach
    void setUp() {
        redisClient.flushDB();
        cache = new RedisCache(redisClient);
    }

    @Test
    void secondSearchForSameQueryIsCacheHitAndDoesNotRunSearchAgain() {
        AtomicInteger calls = new AtomicInteger();
        CachedSearch cachedSearch = new CachedSearch(cache, "search:", 60, query -> {
            calls.incrementAndGet();
            return "svar för " + query;
        });

        String first = cachedSearch.search("semester");
        String second = cachedSearch.search("semester");

        assertEquals("CACHE MISS\nsvar för semester", first);
        assertEquals("CACHE HIT\nsvar för semester", second);
        assertEquals(1, calls.get());
    }

    @Test
    void searchUpdatesStatsAndHistory() {
        CachedSearch cachedSearch = new CachedSearch(cache, "search:", 60, query -> "svar för " + query);

        cachedSearch.search("semester");
        cachedSearch.search("git");
        cachedSearch.search("semester");

        assertEquals(3, cache.getCount(RedisCache.STATS_SEARCHES));
        assertEquals(1, cache.getCount(RedisCache.STATS_CACHE_HITS));
        assertEquals(2, cache.getCount(RedisCache.STATS_CACHE_MISSES));
        assertEquals(List.of("semester", "git", "semester"), cache.getHistory());
    }
}