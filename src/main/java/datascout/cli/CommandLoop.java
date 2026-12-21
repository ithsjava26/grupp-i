package datascout.cli;
import datascout.document.DocumentIngestionService;
import datascout.document.DocumentRepository;
import datascout.cache.RedisCache;
import com.mongodb.MongoException;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import datascout.cache.CachedSearch;
import java.io.UncheckedIOException;

import datascout.document.SearchResultToFile;
import datascout.model.StoredDocument;
import org.bson.types.ObjectId;
import redis.clients.jedis.exceptions.JedisException;


/*
 * Kommandoloopen för CLI:t. Läser kommandon från terminalen och skriver ut
 * svar eller felmeddelanden. Arbetet görs i andra paket, CLI:t anropar dem.
 * Fungerar: help, exit, import <mapp/fil>, history, stats och count.
 */

public class CommandLoop {

    private final DocumentRepository documentRepository;
    private final RedisCache redisCache;
    private final CachedSearch cachedSearch;
    private final Supplier<CachedSearch> vectorSearchFactory;
    private CachedSearch vectorSearch;
    private Path lastSavedFile;

    // Ett recept för hur DocumentIngestionService skapas (se kommentaren i Main).
    // Det körs först när användaren skriver "import", eftersom tjänsten kräver en API-nyckel som kan saknas.
    private final Supplier<DocumentIngestionService> ingestionServiceFactory;

    public CommandLoop(DocumentRepository documentRepository,
                       RedisCache redisCache,
                       CachedSearch cachedSearch,
                       Supplier<CachedSearch> vectorSearchFactory,
                       Supplier<DocumentIngestionService> ingestionServiceFactory) {
        this.documentRepository = documentRepository;
        this.redisCache = redisCache;
        this.cachedSearch = cachedSearch;
        this.vectorSearchFactory = vectorSearchFactory;
        this.ingestionServiceFactory = ingestionServiceFactory;

    }

    // Läser och kör kommandon tills användaren skriver {@code exit}.

    public void run() {
        IO.println("Välkommen till DataScout! Skriv 'help' för kommandon.");

        while (true) {
            String line = IO.readln("> ");
            if (line == null) {
                break;
            }
            line = line.trim();

            //TODO byt ut stubbar mot riktiga anrop när de andra packages är redo.

            //TODO Stubbar för search och vsearch

            if (line.equals("help")) {
                printHelp();
            } else if (line.equals("exit")) {
                IO.println("Hej då!");
                break;
            } else if (line.equals("import") || line.startsWith("import ")) {
                importDocuments(line);
            } else if (line.equals("search") || line.startsWith("search ")) {
                searchDocuments(line);
            } else if (line.equals("vsearch") || line.startsWith("vsearch ")) {
                vectorSearchDocuments(line);
            } else if (line.equals("history")) {
                printHistory();
            } else if (line.equals("stats")) {
                printStats();
            } else if (line.equals("count")) {
                printCount();
            } else if (!line.isEmpty()) {
                IO.println("Okänt kommando: " + line + ". Skriv 'help'.");
            }
        }
    }

    private void printHelp() {
        IO.println("Kommandon:");
        IO.println("  help:                visa hjälp");
        IO.println("  import  <mapp/fil>:  importera .txt/.md-filer från en fil eller mapp");
        IO.println("  search  <fråga>:     fulltextsökning");
        IO.println("  vsearch <fråga>:     vektorsökning");
        IO.println("  history:             visa sökhistorik");
        IO.println("  stats:               visa statistik");
        IO.println("  count:               visa antal dokument");
        IO.println("  exit:                avsluta");
    }

    private void printCount() {
        try {
            long count = documentRepository.countDocuments();
            IO.println("Antal dokument i databasen: " + count);
        } catch (MongoException e) {
            IO.println("Kunde inte hämta antal dokument: " + e.getMessage());
        }
    }

    // Kommandot "import <mapp/fil>": läser alla .txt- och .md-filer i mappen eller filen och sparar dem i databasen.
    // Själva jobbet görs av DocumentIngestionService. CLI:t tar bara emot mappnamnet och visar fel.

    private void importDocuments(String line) {
        String path = line.substring("import".length()).trim();
        if (path.isEmpty()) {
            IO.println("Användning: import <mapp/fil>");
            return;
        }

        // Här körs receptet från Main och tjänsten skapas på riktigt. Saknas OPENROUTER_API_KEY
        // kastas ett IllegalStateException, och det fångar vi längre ner.

        try {
            DocumentIngestionService ingestionService = ingestionServiceFactory.get();
            ingestionService.ingestPath(path);
        } catch (IllegalStateException e) {
            IO.println("Kunde inte starta importen: " + e.getMessage());
        } catch (MongoException e) {
            IO.println("Databasfel vid import: " + e.getMessage());
        }
    }

    private void searchDocuments(String line) {
        String query = line.substring("search".length()).trim();
        if (query.isEmpty()) {
            IO.println("Användning: search <fråga>");
            return;
        }

        try {
            String output = cachedSearch.search(query);
            IO.println(output);
            resultMenu(output);
        } catch (MongoException e) {
            IO.println("Databasfel vid sökning: " + e.getMessage());
        } catch (JedisException e) {
            IO.println("Cachefel vid sökning: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            IO.println("Kunde inte söka: " + e.getMessage());
        }
    }

    private void vectorSearchDocuments(String line) {
        String query = line.substring("vsearch".length()).trim();
        if (query.isEmpty()) {
            IO.println("Användning: vsearch <fråga>");
            return;
        }

        try {
            // Receptet körs bara första gången. Saknas OPENROUTER_API_KEY kastas IllegalStateException.
            if (vectorSearch == null) {
                vectorSearch = vectorSearchFactory.get();
            }
            String output = vectorSearch.search(query);
            IO.println(output);
            resultMenu(output);
        } catch (IllegalStateException e) {
            IO.println("Kunde inte starta vektorsökningen: " + e.getMessage());
        } catch (UncheckedIOException e) {
            IO.println("Kunde inte nå embedding-tjänsten: " + e.getMessage());
        } catch (MongoException e) {
            IO.println("Databasfel vid sökning: " + e.getMessage());
        } catch (JedisException e) {
            IO.println("Cachefel vid sökning: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            IO.println("Kunde inte söka: " + e.getMessage());
        }
    }

    // Undermeny efter search/vsearch: get <nummer> sparar hela dokumentet som fil.
    private void resultMenu(String searchOutput) {
        if (!searchOutput.contains("id: ")) {
            return;
        }

        IO.println("Alternativ:");
        IO.println("  get <nummer>   spara hela dokumentet som fil på datorn");
        IO.println("  open           öppna den senast sparade filen");
        IO.println("  Enter          gå tillbaka till kommandomenyn");

        while (true) {
            String input = IO.readln("get> ");
            if (input == null || input.isBlank()) {
                return;
            }
            input = input.trim();
            if (input.equals("open")) {
                openLastSavedFile();
            } else if (input.startsWith("get ")) {
                saveHit(searchOutput, input.substring("get".length()).trim());
            } else {
                IO.println("Okänt kommando. Skriv 'get <nummer>' för att spara, 'open' för att öppna eller tryck Enter för att gå tillbaka till kommandomenyn.");
            }
        }
    }

    private void saveHit(String searchOutput, String numberText) {
        int number;
        try {
            number = Integer.parseInt(numberText);
        } catch (NumberFormatException e) {
            IO.println("Användning: get <nummer>, till exempel get 1");
            return;
        }

        Optional<String> id = ResultFormatter.findDocumentId(searchOutput, number);
        if (id.isEmpty()) {
            IO.println("Ingen träff med nummer " + number + ".");
            return;
        }

        try {
            Optional<StoredDocument> document = documentRepository.findById(new ObjectId(id.get()));
            if (document.isEmpty()) {
                IO.println("Dokumentet hittades inte i databasen.");
                return;
            }
            new SearchResultToFile(document.get()).saveResultLocally()
                    .ifPresent(path -> lastSavedFile = path);
        } catch (MongoException e) {
            IO.println("Databasfel vid hämtning: " + e.getMessage());
        } catch (RuntimeException e) {
            IO.println("Kunde inte läsa dokumentet: " + e.getMessage());
        }
    }

    private void openLastSavedFile() {
        if (lastSavedFile == null) {
            IO.println("Spara först ett dokument med get <nummer>.");
            return;
        }
        if (!Desktop.isDesktopSupported()) {
            IO.println("Det går inte att öppna filer automatiskt här. Filen finns här: " + lastSavedFile);
            return;
        }
        try {
            Desktop.getDesktop().open(lastSavedFile.toFile());
            IO.println("Öppnar " + lastSavedFile);
        } catch (IOException | RuntimeException e) {
            IO.println("Kunde inte öppna filen: " + e.getMessage());
        }
    }

    private void printHistory() {
        try {
            List<String> history = redisCache.getHistory();
            if (history.isEmpty()) {
                IO.println("Ingen sökhistorik än.");
                return;
            }
            IO.println("Senaste sökningar:");
            for (String query : history) {
                IO.println("  " + query);
            }
        } catch (JedisException e) {
            IO.println("Kunde inte hämta sökhistoriken: " + e.getMessage());
        }
    }

    private void printStats() {
        try {
            IO.println("Statistik:");
            IO.println("  Sökningar:  " + redisCache.getCount(RedisCache.STATS_SEARCHES));
            IO.println("  Cache HIT:  " + redisCache.getCount(RedisCache.STATS_CACHE_HITS));
            IO.println("  Cache MISS: " + redisCache.getCount(RedisCache.STATS_CACHE_MISSES));
        } catch (JedisException e) {
            IO.println("Kunde inte hämta statistiken: " + e.getMessage());
        }
    }
}
