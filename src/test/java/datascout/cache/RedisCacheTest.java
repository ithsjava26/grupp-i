package datascout.cache;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;
import redis.clients.jedis.exceptions.JedisException;
import java.util.List;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class RedisCacheTest {

    // Testerna använder databas 15 så att den riktiga datan i databas 0 aldrig rörs.
    private static final int TEST_DATABASE = 15;

    private static RedisClient redisClient;
    private RedisCache cache;

    @BeforeAll
    static void connectToRedis() {
        redisClient = RedisClient.builder()
                .hostAndPort("localhost", 6379)
                .clientConfig(DefaultJedisClientConfig.builder().database(TEST_DATABASE).build())
                .build();

        boolean available;
        try {
            redisClient.ping();
            available = true;
        } catch (JedisException e) {
            available = false;
        }
        assumeTrue(available, "Redis körs inte, hoppar över RedisCache-testerna");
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
    void putThenGetReturnsTheStoredValue() {
        cache.put("test:key", "hello", 60);

        Optional<String> result = cache.get("test:key");

        assertEquals(Optional.of("hello"), result);
    }

    @Test
    void getReturnsEmptyWhenKeyDoesNotExist() {
        Optional<String> result = cache.get("test:missing");

        assertEquals(Optional.empty(), result);
    }

    @Test
    void putSetsAnExpiryTimeOnTheKey() {
        cache.put("test:ttl", "value", 60);

        long remainingSeconds = redisClient.ttl("test:ttl");

        assertTrue(remainingSeconds > 0 && remainingSeconds <= 60,
                "Nyckeln ska ha en utgångstid mellan 1 och 60 sekunder, men TTL var " + remainingSeconds);
    }

    @Test
    void incrementCountsUpByOneEachTime() {
        long first = cache.increment("test:counter");
        long second = cache.increment("test:counter");

        assertEquals(1, first);
        assertEquals(2, second);
        assertEquals(2, cache.getCount("test:counter"));
    }

    @Test
    void getCountReturnsZeroWhenCounterDoesNotExist() {
        long count = cache.getCount("test:never-counted");

        assertEquals(0, count);
    }

    @Test
    void historyReturnsNewestSearchFirst() {
        cache.addToHistory("hockey");
        cache.addToHistory("java");
        cache.addToHistory("redis");

        List<String> history = cache.getHistory();

        assertEquals(List.of("redis", "java", "hockey"), history);
    }

    @Test
    void historyKeepsOnlyTheTenLatestSearches() {
        for (int i = 1; i <= 12; i++) {
            cache.addToHistory("search" + i);
        }

        List<String> history = cache.getHistory();

        assertEquals(10, history.size());
        assertEquals("search12", history.get(0));
        assertEquals("search3", history.get(9));
        assertEquals(10, redisClient.llen("history:searches"));
    }

    @Test
    void historyIsEmptyWhenNothingHasBeenSaved() {
        List<String> history = cache.getHistory();

        assertEquals(List.of(), history);
    }
}
