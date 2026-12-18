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

    private void validateQuery(String query) {

    }

    private void validateLimit(int limit) {

    }
}
