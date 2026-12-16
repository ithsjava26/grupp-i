package datascout.search;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Map;

public class EmbeddingService {

    private static final String API_URL = "https://openrouter.ai/api/v1/embeddings";
    private static final String MODEL = "openai/text-embedding-3-small";
    private static final int DIMENSIONS = 1536;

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

    public List<Double> createEmbedding(String text) throws IOException, InterruptedException {
        return createEmbeddings(List.of(text)).get(0);
    }

    public List<List<Double>> createEmbeddings(List<String> texts) throws IOException, InterruptedException {
        if (texts == null || texts.isEmpty())
            throw new IllegalArgumentException("Textlistan får inte vara tom");

        for (String text : texts) {
            if (text == null || text.isBlank())
                throw new IllegalArgumentException("Texten får inte vara tom");
        }

        Map<String, Object> requestData = Map.of("model", MODEL, "input", texts, "dimensions", DIMENSIONS);



        return List.of();
    }

}
