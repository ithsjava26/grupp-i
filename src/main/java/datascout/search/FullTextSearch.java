package datascout.search;

import datascout.document.ChunkRepository;
import datascout.model.SearchResult;

import java.util.List;
import org.bson.Document;

public class FullTextSearch {

    private final ChunkRepository chunkRepository;

    public FullTextSearch(ChunkRepository chunkRepository) {
        this.chunkRepository = chunkRepository;
    }

    public List<SearchResult> search(String query, int limit) {
        validateQuery(query);
        validateLimit(limit);

        List<Document> matches = chunkRepository.searchByText(query, limit);

        List<SearchResult> results = matches.stream()
                .map(this::mapToSearchResult)
                .toList();

        return results;
    }

    private SearchResult mapToSearchResult(Document document) {
        SearchResult result = new SearchResult(document.getObjectId("documentId"),
                                               document.getString("fileName"),
                                        null, //TODO!
                                               document.getString("text"),
                                               document.getDouble("score"),
                                               document.getInteger("chunkIndex"));
        return result;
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
