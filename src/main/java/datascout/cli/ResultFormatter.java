package datascout.cli;

import datascout.model.SearchResult;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    // Letar upp id:t för träff nummer N i en färdig söktext (som den ser ut efter format).
    public static Optional<String> findDocumentId(String searchOutput, int number) {
        Pattern pattern = Pattern.compile("(?m)^" + number + "\\. .*  id: ([0-9a-f]{24})$");
        Matcher matcher = pattern.matcher(searchOutput);
        if (matcher.find()) {
            return Optional.of(matcher.group(1));
        }
        return Optional.empty();
    }

    private static String preview(String text) {
        String oneLine = text.replace("\n", " ");
        if (oneLine.length() > AppConfig.PREVIEW_LENGTH) {
            return oneLine.substring(0, AppConfig.PREVIEW_LENGTH) + "...";
        }
        return oneLine;
    }
}