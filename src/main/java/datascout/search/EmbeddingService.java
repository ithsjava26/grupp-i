package datascout.search;

import tools.jackson.databind.ObjectMapper;

import java.net.http.HttpClient;

public class EmbeddingService {

    private static final String API_URL = "https://openrouter.ai/api/v1/embeddings";
    private static final String MODEL = "openai/text-embedding-3-small";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public EmbeddingService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.apiKey = System.getenv("OPENROUTER_API_KEY");

        if (apiKey == null || apiKey.isBlank())
            throw new IllegalStateException("OPENROUTER_API_KEY saknas.");
    }


}
