package datascout.cache;

import java.util.Optional;
import java.util.function.Function;

public class CachedSearch {

    private final RedisCache cache;
    private final String keyPrefix;
    private final long ttlSeconds;
    private final Function<String, String> searcher;

    public CachedSearch(RedisCache cache, String keyPrefix, long ttlSeconds,
                        Function<String, String> searcher) {
        this.cache = cache;
        this.keyPrefix = keyPrefix;
        this.ttlSeconds = ttlSeconds;
        this.searcher = searcher;
    }

    public String search(String query) {
        cache.increment(RedisCache.STATS_SEARCHES);
        cache.addToHistory(query);

        String key = keyPrefix + query;
        Optional<String> cached = cache.get(key);

        if (cached.isPresent()) {
            cache.increment(RedisCache.STATS_CACHE_HITS);
            return "CACHE HIT\n" + cached.get();
        }

        cache.increment(RedisCache.STATS_CACHE_MISSES);
        String result = searcher.apply(query);
        cache.put(key, result, ttlSeconds);
        return "CACHE MISS\n" + result;
    }
}