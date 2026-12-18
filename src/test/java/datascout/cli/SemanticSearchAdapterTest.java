package datascout.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import datascout.model.SearchResult;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

class SemanticSearchAdapterTest {

    @Test
    void formatsResultsFromSearch() {
        SearchResult result = new SearchResult(new ObjectId(), "semester.txt", "Du har 25 dagar.", 1.5, 0);
        SemanticSearchAdapter adapter = new SemanticSearchAdapter((query, limit) -> List.of(result), 5);

        assertEquals("semester.txt (score 1.50)\n  Du har 25 dagar.", adapter.apply("semester"));
    }

    @Test
    void returnsNoHitsMessageWhenSearchFindsNothing() {
        SemanticSearchAdapter adapter = new SemanticSearchAdapter((query, limit) -> List.of(), 5);

        assertEquals("Inga träffar.", adapter.apply("semester"));
    }

    @Test
    void wrapsIOExceptionInUncheckedIOException() {
        SemanticSearchAdapter adapter = new SemanticSearchAdapter(
                (query, limit) -> { throw new IOException("nätverksfel"); }, 5);

        UncheckedIOException e = assertThrows(UncheckedIOException.class, () -> adapter.apply("semester"));
        assertTrue(e.getMessage().contains("nätverksfel"));
    }

    @Test
    void turnsInterruptIntoIllegalStateException() {
        SemanticSearchAdapter adapter = new SemanticSearchAdapter(
                (query, limit) -> { throw new InterruptedException(); }, 5);

        assertThrows(IllegalStateException.class, () -> adapter.apply("semester"));
        assertTrue(Thread.interrupted()); // kontrollerar flaggan och nollställer den för andra tester
    }
}