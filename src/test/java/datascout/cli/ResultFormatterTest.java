package datascout.cli;

import datascout.model.SearchResult;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultFormatterTest {

    private SearchResult result(String fileName, String text, double score) {
        return new SearchResult(new ObjectId(), fileName, "Testmaterial/" + fileName, text, score, 0);
    }

    @Test
    void emptyListGivesNoHitsMessage() {
        assertEquals("Inga träffar.", ResultFormatter.format(List.of()));
    }

    @Test
    void formatsFileNameScoreAndText() {
        String output = ResultFormatter.format(List.of(result("semester.txt", "Du har 25 dagar.", 1.5)));

        assertEquals("semester.txt (score 1.50)\n  Du har 25 dagar.", output);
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
}