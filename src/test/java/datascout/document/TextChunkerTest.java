package datascout.document;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.List;

class TextChunkerTest {

    // --- Konstruktor ---

    @Test
    void shouldThrowWhenChunkSizeIsZero() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(0, 0));
    }

    @Test
    void shouldThrowWhenChunkSizeIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(-5, 0));
    }

    @Test
    void shouldThrowWhenOverlapIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(10, -1));
    }

    @Test
    void shouldThrowWhenOverlapEqualsChunkSize() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(10, 10));
    }

    @Test
    void shouldThrowWhenOverlapIsLargerThanChunkSize() {
        assertThrows(IllegalArgumentException.class, () -> new TextChunker(10, 15));
    }

    @Test
    void shouldAcceptOverlapOfChunkSizeMinusOne() {
        assertDoesNotThrow(() -> new TextChunker(10, 9));
    }

    // --- Tom/null input ---

    @Test
    void shouldReturnEmptyListForNullText() {
        TextChunker chunker = new TextChunker(10, 0);

        assertTrue(chunker.chunkText(null).isEmpty());
    }

    @Test
    void shouldReturnEmptyListForEmptyText() {
        TextChunker chunker = new TextChunker(10, 0);

        assertTrue(chunker.chunkText("").isEmpty());
    }

    @Test
    void shouldReturnEmptyListForBlankText() {
        TextChunker chunker = new TextChunker(10, 0);

        assertTrue(chunker.chunkText("   \n\t  ").isEmpty());
    }

    // --- Korta texter ---

    @Test
    void shouldReturnSingleChunkWhenTextIsShorterThanChunkSize() {
        TextChunker chunker = new TextChunker(100, 10);

        List<String> result = chunker.chunkText("Kort text.");

        assertEquals(List.of("Kort text."), result);
    }

    @Test
    void shouldTrimSurroundingWhitespace() {
        TextChunker chunker = new TextChunker(100, 0);

        List<String> result = chunker.chunkText("   Hej världen   ");

        assertEquals(List.of("Hej världen"), result);
    }

    @Test
    void shouldNormalizeWindowsLineBreaks() {
        TextChunker chunker = new TextChunker(100, 0);

        List<String> result = chunker.chunkText("rad ett\r\nrad två");

        assertEquals(List.of("rad ett\nrad två"), result);
    }

    // --- Brytpunkter ---

    @Test
    void shouldSplitAtPeriodAndKeepPeriodInChunk() {
        TextChunker chunker = new TextChunker(30, 0);

        List<String> result = chunker.chunkText("Första meningen här. Andra meningen kommer sen.");

        assertEquals(List.of("Första meningen här.", "Andra meningen kommer sen."), result);
    }

    @Test
    void shouldSplitAtNewline() {
        TextChunker chunker = new TextChunker(15, 0);

        List<String> result = chunker.chunkText("rad ett här\nrad två");

        assertEquals(List.of("rad ett här", "rad två"), result);
    }

    @Test
    void shouldSplitAtSpaceWhenNoPeriodOrNewline() {
        TextChunker chunker = new TextChunker(10, 0);

        List<String> result = chunker.chunkText("aaaaaa bbbbbb");

        assertEquals(List.of("aaaaaa", "bbbbbb"), result);
    }

    @Test
    void shouldCutHardWhenNoBreakPointExists() {
        TextChunker chunker = new TextChunker(10, 0);

        List<String> result = chunker.chunkText("abcdefghijklmnopqrstuvwxy");

        assertEquals(List.of("abcdefghij", "klmnopqrst", "uvwxy"), result);
    }

    @Test
    void shouldIgnoreBreakPointInFirstHalfOfChunk() {
        TextChunker chunker = new TextChunker(10, 0);

        // Mellanslaget ligger på index 2, alltså inte i andra halvan -> hård klippning
        List<String> result = chunker.chunkText("ab cdefghijklmn");

        assertEquals(List.of("ab cdefghi", "jklmn"), result);
    }

    @Test
    void shouldNotIncludePeriodJustOutsideChunk() {
        TextChunker chunker = new TextChunker(9, 0);

        // Punkten ligger på index 9, alltså precis utanför den första chunken
        List<String> result = chunker.chunkText("abcdefghi.jklmnop");

        assertEquals(List.of("abcdefghi", ".jklmnop"), result);
    }

    @Test
    void chunksShouldNeverExceedChunkSize() {
        int chunkSize = 15;
        TextChunker chunker = new TextChunker(chunkSize, 3);
        String text = "Kort mening ok. Ännu en mening. A.B.C.D.E.F. Slut på texten här.";

        List<String> result = chunker.chunkText(text);

        for (String chunk : result) {
            assertTrue(chunk.length() <= chunkSize,
                    "Chunken '" + chunk + "' är längre än " + chunkSize + " tecken");
        }
    }

    // --- Överlapp ---

    @Test
    void shouldOverlapChunks() {
        TextChunker chunker = new TextChunker(10, 3);

        List<String> result = chunker.chunkText("abcdefghijklmnopqrstuvwxy");

        assertEquals(List.of("abcdefghij", "hijklmnopq", "opqrstuvwx", "vwxy"), result);
    }

    @Test
    void consecutiveChunksShouldShareOverlapCharacters() {
        int overlap = 4;
        TextChunker chunker = new TextChunker(12, overlap);

        List<String> result = chunker.chunkText("abcdefghijklmnopqrstuvwxyz0123456789");

        for (int i = 0; i < result.size() - 1; i++) {
            String current = result.get(i);
            String next = result.get(i + 1);
            assertTrue(next.startsWith(current.substring(current.length() - overlap)),
                    "Chunk " + (i + 1) + " ska börja med de sista " + overlap + " tecknen i chunk " + i);
        }
    }

    // --- Generella egenskaper ---

    @Test
    void shouldNotProduceEmptyOrUntrimmedChunks() {
        TextChunker chunker = new TextChunker(20, 5);
        String text = "Detta är en text. Den har flera meningar.\nOch radbrytningar också. Slut.";

        List<String> result = chunker.chunkText(text);

        assertFalse(result.isEmpty());
        for (String chunk : result) {
            assertFalse(chunk.isBlank());
            assertEquals(chunk.trim(), chunk);
        }
    }

    @Test
    void shouldCoverAllWordsInText() {
        TextChunker chunker = new TextChunker(25, 5);
        String text = "Ett två tre fyra fem sex sju åtta nio tio elva tolv tretton fjorton femton";

        List<String> result = chunker.chunkText(text);
        String joined = String.join(" ", result);

        for (String word : text.split(" ")) {
            assertTrue(joined.contains(word), "Ordet '" + word + "' saknas i chunkarna");
        }
    }

    @Test
    void shouldTerminateForLongText() {
        TextChunker chunker = new TextChunker(50, 49);
        String text = "lorem ipsum dolor sit amet. ".repeat(200);

        List<String> result = assertTimeoutPreemptively(java.time.Duration.ofSeconds(2),
                () -> chunker.chunkText(text));

        assertFalse(result.isEmpty());
    }
}
