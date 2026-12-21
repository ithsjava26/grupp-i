package datascout.document;

import datascout.model.StoredDocument;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Tanken är att du kan skapa ett objekt av den här klassen med resultatet du får av din sökning som parameter.
 * Sen kan du anropa metoden saveResultLocally() för att spara resultatet lokalt på datorn.
 */
public class SearchResultToFile {
    private StoredDocument SearchResult;

    public SearchResultToFile(StoredDocument SearchResult) {
        this.SearchResult = SearchResult;
    }
    // här är tänkte jag kanske att det är bättre i CommandLooop att fråga användaren om den vill skapa en mapp och lägga
    // filen i datorn innan man anropar denna metod eftersom du redan har en loop med inläsning där. annars gör jag det
    //här no problemo!
    public Optional<Path> saveResultLocally() {
        String homeFolder = System.getProperty("user.home");
        Path homePath = Path.of(homeFolder);
        Path savePath = homePath.resolve("nedladdat_från_data-scout");
        Path filePath = savePath.resolve(SearchResult.getFileName());
        try {
            // TODO fixa bättre loggning
            Files.createDirectories(savePath);
            Files.writeString(filePath, SearchResult.getContent());
            IO.println("Sparade dokumentet: " + filePath);
            return Optional.of(filePath);
        } catch (Exception e) {
            IO.println("Fel vid nedladdning av fil till datorn: " + e.getMessage());
            return Optional.empty();
        }
    }

}