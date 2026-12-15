package datascout.cli;

/*
 * Kommandoloopen för CLI:t. Läser kommandon från terminalen och skriver ut
 * svar eller felmeddelanden. Arbetet görs i andra paket, CLI:t anropar dem.
 * Stöder just nu {@code help} och {@code exit}. Nya kommandon läggs till i {@link #run()}.
 */

public class CommandLoop {

    // Läser och kör kommandon tills användaren skriver {@code exit}.

    public void run() {
        IO.println("Välkommen till DataScout! Skriv 'help' för kommandon.");

        while (true) {
            String line = IO.readln("> ");
            if (line == null) {
                break;
            }
            line = line.trim();

            if (line.equals("help")) {
                printHelp();
            } else if (line.equals("exit")) {
                IO.println("Hej då!");
                break;
            } else if (!line.isEmpty()) {
                IO.println("Okänt kommando: " + line + ". Skriv 'help'.");
            }
        }
    }

    private void printHelp() {
        IO.println("Kommandon:");
        IO.println("  help   visa hjälp");
        IO.println("  exit   avsluta");
    }
}
