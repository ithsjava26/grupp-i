package datascout.cli;

import datascout.model.SearchResult;

import java.util.List;
import java.util.Locale;

/*
 * Gör om sökträffar till text som kan skrivas ut i terminalen.
 */
public final class ResultFormatter {

    private ResultFormatter() {
        // Klassen ska inte instansieras.
    }

    public static String format(List<SearchResult> results) {
        if (results.isEmpty()) {
            return "Inga träffar.";
        }
        StringBuilder output = new StringBuilder();
        int number = 1;
        for (SearchResult result : results) {
            output.append(number).append(". ")
                    .append(result.getFileName())
                    .append(" (score ").append(String.format(Locale.ROOT, "%.2f", result.getScore())).append(")")
                    .append("  id: ").append(result.getDocumentId().toHexString()).append("\n")
                    .append("  ").append(preview(result.getText())).append("\n");
            number++;
        }
        return output.toString().trim();
    }

    private static String preview(String text) {
        String oneLine = text.replace("\n", " ");
        if (oneLine.length() > AppConfig.PREVIEW_LENGTH) {
            return oneLine.substring(0, AppConfig.PREVIEW_LENGTH) + "...";
        }
        return oneLine;
    }
}