package datascout.cli;

import datascout.model.SearchResult;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.function.Function;

// En mellanklass då lambda ej kan hantera exceptions, skapas för att hålla Main ren


/*
 * Gör om semantisk sökning till en vanlig Function<String, String>,
 * så att CachedSearch kan använda den.
 */
public class SemanticSearchAdapter implements Function<String, String> {

    // Gör interface för att testa logik utan databaskoppling. Sparar på credits och kräver inte rätt IP adress


    @FunctionalInterface
    public interface Search {
        List<SearchResult> search(String query, int limit) throws IOException, InterruptedException;
    }

    private final Search search;
    private final int limit;

    public SemanticSearchAdapter(Search search, int limit) {
        this.search = search;
        this.limit = limit;
    }

    @Override
    public String apply(String query) {
        try {
            return ResultFormatter.format(search.search(query, limit));
        } catch (IOException e) {
            throw new UncheckedIOException("Kunde inte skapa embedding: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Sökningen avbröts.", e);
        }
    }
}