package datascout.search;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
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
        this(System.getenv("OPENROUTER_API_KEY"));
    }

    protected EmbeddingService(String apiKey) {
        if (apiKey == null || apiKey.isBlank())
            throw new IllegalStateException("OPENROUTER_API_KEY saknas.");

        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.apiKey = apiKey;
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

        String requestBody = objectMapper.writeValueAsString(requestData);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                    "OpenRouter returnerade statuskod: "
                            + response.statusCode()
            );
        }

        JsonNode responseData =
                objectMapper.readTree(response.body()).path("data");

        if (!responseData.isArray()
                || responseData.size() != texts.size()) {
            throw new IOException(
                    "Ogiltigt svar från OpenRouter."
            );
        }

        List<List<Double>> embeddings = new ArrayList<>();

        for (JsonNode item : responseData) {
            JsonNode vector = item.path("embedding");

            if (!vector.isArray() || vector.size() != DIMENSIONS) {
                throw new IOException(
                        "Ogiltig embedding från OpenRouter."
                );
            }

            List<Double> embedding = new ArrayList<>();

            for (JsonNode value : vector) {
                embedding.add(value.asDouble());
            }

            embeddings.add(List.copyOf(embedding));
        }

        return List.copyOf(embeddings);
    }
}