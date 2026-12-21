package datascout.search;

import datascout.document.ChunkRepository;
import datascout.model.SearchResult;
import java.io.IOException;
import java.util.List;
import org.bson.Document;

public class SemanticSearch {

    private final ChunkRepository cr;
    private final EmbeddingService es;

    public SemanticSearch(ChunkRepository cr, EmbeddingService es) {
        this.cr = cr;
        this.es = es;
    }

    public List<SearchResult> search(String query, int limit) throws IOException, InterruptedException {
        validateQuery(query);
        validateLimit(limit);

        List<Double> queryEmbedding = es.createEmbedding(query);

        List<Document> matches = cr.searchByVector(queryEmbedding, limit);

        List<SearchResult> results = matches.stream()
                .map(this::mapToSearchResult)
                .toList();

        return results;
    }

    private SearchResult mapToSearchResult(Document document) {
        return new SearchResult(document.getObjectId("documentId"),
                document.getString("fileName"),
                document.getString("text"),
                document.getDouble("score"),
                document.getInteger("chunkIndex"));
    }

    private void validateQuery(String query) {
        if (query == null || query.isBlank())
            throw new IllegalArgumentException("Sökfrågan får inte vara tom.");
    }

    private void validateLimit(int limit) {
        if (limit <= 0)
            throw new IllegalArgumentException("Limit måste vara större än 0.");
    }
}
