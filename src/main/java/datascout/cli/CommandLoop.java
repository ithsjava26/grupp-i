package datascout.cli;
import datascout.document.DocumentRepository;
import com.mongodb.MongoException;

/*
 * Kommandoloopen för CLI:t. Läser kommandon från terminalen och skriver ut
 * svar eller felmeddelanden. Arbetet görs i andra paket, CLI:t anropar dem.
 * Stöder just nu {@code help} och {@code exit}. Stubbar finns för import, search, vsearch, history och stats.
 */

public class CommandLoop {

    private final DocumentRepository documentRepository;

    public CommandLoop(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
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

            if (line.equals("help")) {
                printHelp();
            } else if (line.equals("exit")) {
                IO.println("Hej då!");
                break;
            } else if (line.equals("import")) {
                IO.println("import: inte implementerat än.");
            } else if (line.equals("search")) {
                IO.println("search: inte implementerat än.");
            } else if (line.equals("vsearch")) {
                IO.println("vsearch: inte implementerat än.");
            } else if (line.equals("history")) {
                IO.println("history: inte implementerat än.");
            } else if (line.equals("stats")) {
                IO.println("stats: inte implementerat än.");
            } else if (line.equals("count")) {
                printCount();
            } else if (!line.isEmpty()) {
                IO.println("Okänt kommando: " + line + ". Skriv 'help'.");
            }
        }
    }

    private void printHelp() {
        IO.println("Kommandon:");
        IO.println("  help:      visa hjälp");
        IO.println("  import:    importera .txt/.md-filer");
        IO.println("  search:    fulltextsökning");
        IO.println("  vsearch:   vektorsökning");
        IO.println("  history:   visa sökhistorik");
        IO.println("  stats:     visa statistik");
        IO.println("  count:     visa antal dokument");
        IO.println("  exit:      avsluta");
    }

    private void printCount() {
        try {
            long count = documentRepository.countDocuments();
            IO.println("Antal dokument i databasen: " + count);
        } catch (MongoException e) {
            IO.println("Kunde inte hämta antal dokument: " + e.getMessage());
        }
    }
}
