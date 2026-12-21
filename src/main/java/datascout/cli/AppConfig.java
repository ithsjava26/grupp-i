package datascout.cli;

/*
 * Samlar inställningar för programmet på ett ställe.
 */
public final class AppConfig {

    public static final long CACHE_TTL_SECONDS = 3600;
    public static final int SEARCH_LIMIT = 5;
    public static final String SEARCH_CACHE_PREFIX = "search:";
    public static final int CHUNK_SIZE = 1000;
    public static final int CHUNK_OVERLAP = 100;
    public static final String DATABASE_NAME = "testdata";
    public static final String DEFAULT_REDIS_HOST = "localhost";
    public static final String DEFAULT_REDIS_PORT = "6379";
    public static final int PREVIEW_LENGTH = 150;
    public static final String VSEARCH_CACHE_PREFIX = "vsearch:";

    private AppConfig() {
        // Klassen ska inte instansieras.
    }
}