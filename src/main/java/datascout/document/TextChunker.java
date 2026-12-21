package datascout.document;

import java.util.ArrayList;
import java.util.List;
/**
 * TextChunker är ansvarig för att dela upp en text i mindre delar (chunks) med hjälp av en fast storlek och överlappning.
 * Anropa genom att ange önskad chunkSize och overlap till instruktorn.
 */
public class TextChunker {

    private final int chunkSize;
    private final int overlap;

    public TextChunker(int chunkSize, int overlap) {
        if (chunkSize <= 0) {
            throw new IllegalArgumentException("chunkSize måste vara större än 0");
        }
        if (overlap < 0 || overlap >= chunkSize) {
            throw new IllegalArgumentException("overlap måste vara mellan 0 och chunkSize - 1");
        }
        this.chunkSize = chunkSize;
        this.overlap = overlap;
    }

    public List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        // Normalisera radbrytningar och onödiga blanksteg
        String cleaned = text.replace("\r\n", "\n").trim();
        int length = cleaned.length();
        int start = 0;

        while (start < length) {
            int end = Math.min(start + chunkSize, length);

            if (end < length) {
                // Sök från end - 1 så att en punkt precis utanför chunken inte räknas med
                int lastPeriod = cleaned.lastIndexOf('.', end - 1);
                int lastNewline = cleaned.lastIndexOf('\n', end);

                // +1 efter punkten så att själva punkten följer med i chunken
                int sentenceEnd = (lastPeriod != -1) ? lastPeriod + 1 : -1;
                int breakPoint = Math.max(sentenceEnd, lastNewline);

                if (breakPoint > start + (chunkSize / 2)) {
                    end = breakPoint;
                } else {
                    // om ingen punkt/radbrytning hittades i andra halvan, bryt vid mellanslag
                    int lastSpace = cleaned.lastIndexOf(' ', end);
                    if (lastSpace > start + (chunkSize / 2)) {
                        end = lastSpace;
                    }
                }
            }

            String chunk = cleaned.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end >= length) {
                break;
            }

            // Flytta fram startpositionen minus överlappet
            start = Math.max(start + 1, end - overlap);
        }

        return chunks;
    }
}