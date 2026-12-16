package datascout.cache;

import redis.clients.jedis.RedisClient;
import redis.clients.jedis.params.SetParams;
import java.util.Optional;
import java.util.List;

public class RedisCache {

    private static final String HISTORY_KEY = "history:searches";
    private static final int MAX_HISTORY = 10;
    public static final String STATS_SEARCHES = "stats:searches";
    public static final String STATS_CACHE_HITS = "stats:cache_hits";
    public static final String STATS_CACHE_MISSES = "stats:cache_misses";

    private final RedisClient jedis;

    public RedisCache(RedisClient jedis) {
        this.jedis = jedis;
    }

    //Sparar ett värde till en nyckel. Raderas automatiskt efter vad ttlSeconds har satts som sekunder

    public void put(String key, String value, long ttlSeconds) {
        jedis.set(key, value, SetParams.setParams().ex(ttlSeconds));
    }

    // Hämtar ett värde. Är den tom betyder det MISS (nyckeln finns inte eller så har den gått ut)

    public Optional<String> get(String key) {
        return Optional.ofNullable(jedis.get(key));
    }

    /*
    Räknaren INCR ger +1 på varje HIT och MISS. I stats kan användaren se hur många sökningar, HIT och MISS som har
    använt cachen. Väljer INCR då int searches = 0 nollställs varje gång programmet startas om. Redis sparar statistiken
    så länge containern finns, det räknar automatiskt och säkert.
     */

    public long increment(String key) {
        return jedis.incr(key);
    }

    // Läser av räknaren, finns den inte returneras 0. Redis sparar räknaren i text, vi gör om det till ett tal.

    public long getCount(String key) {
        String value = jedis.get(key);
        if (value == null) {
            return 0;
        }
        return Long.parseLong(value);
    }

    // Lägger en sökning först i historiken och behåller bara de MAX_HISTORY har för värde (10).
    public void addToHistory(String query) {
        jedis.lpush(HISTORY_KEY, query);
        jedis.ltrim(HISTORY_KEY, 0, MAX_HISTORY - 1);
    }

    // Hämtar sökhistoriken, med den senaste sökningen först. Tom lista om inget har sparats.
    public List<String> getHistory() {
        return jedis.lrange(HISTORY_KEY, 0, MAX_HISTORY - 1);
    }
}
