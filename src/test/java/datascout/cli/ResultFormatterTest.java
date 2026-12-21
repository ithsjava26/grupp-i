package datascout.cli;

import datascout.model.SearchResult;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultFormatterTest {

    private SearchResult result(String fileName, String text, double score) {
        return new SearchResult(new ObjectId(), fileName, text, score, 0);
    }

    @Test
    void emptyListGivesNoHitsMessage() {
        assertEquals("Inga träffar.", ResultFormatter.format(List.of()));
    }

    @Test
    void formatsNumberFileNameScoreIdAndText() {
        ObjectId id = new ObjectId();
        SearchResult hit = new SearchResult(id, "semester.txt", "Du har 25 dagar.", 1.5, 0);

        String output = ResultFormatter.format(List.of(hit));

        assertEquals("1. semester.txt (score 1.50)  id: " + id.toHexString() + "\n  Du har 25 dagar.", output);
    }

    @Test
    void numbersEachHit() {
        String output = ResultFormatter.format(List.of(
                result("a.txt", "första", 1.0),
                result("b.txt", "andra", 0.5)));

        assertTrue(output.contains("1. a.txt"));
        assertTrue(output.contains("2. b.txt"));
    }

    @Test
    void longTextIsShortened() {
        String longText = "a".repeat(AppConfig.PREVIEW_LENGTH + 50);

        String output = ResultFormatter.format(List.of(result("a.txt", longText, 1.0)));

        assertTrue(output.endsWith("..."));
        assertFalse(output.contains(longText));
    }

    @Test
    void newlinesInTextBecomeSpaces() {
        String output = ResultFormatter.format(List.of(result("a.txt", "rad ett\nrad två", 1.0)));

        assertTrue(output.contains("rad ett rad två"));
    }

    @Test
    void findsDocumentIdByHitNumber() {
        ObjectId first = new ObjectId();
        ObjectId second = new ObjectId();
        String output = "CACHE MISS\n" + ResultFormatter.format(List.of(
                new SearchResult(first, "a.txt", "första", 1.0, 0),
                new SearchResult(second, "b.txt", "andra", 0.5, 0)));

        assertEquals(Optional.of(second.toHexString()), ResultFormatter.findDocumentId(output, 2));
        assertEquals(Optional.empty(), ResultFormatter.findDocumentId(output, 3));
    }
}