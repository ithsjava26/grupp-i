package datascout.document;

import datascout.model.StoredDocument;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Tanken är att du kan skapa ett objekt av den här klassen med resultatet du får av din sökning som parameter.
 * Sen kan du anropa metoden saveResultLocally() för att spara resultatet lokalt på datorn.
 */
public class SearchResultToFile {
    private StoredDocument searchResult;

    public SearchResultToFile(StoredDocument SearchResult) {
        this.searchResult = SearchResult;
    }
    // här är tänkte jag kanske att det är bättre i CommandLooop att fråga användaren om den vill skapa en mapp och lägga
    // filen i datorn innan man anropar denna metod eftersom du redan har en loop med inläsning där. annars gör jag det
    //här no problemo!
    public Optional<Path> saveResultLocally() {
        Path savePath = Path.of(System.getProperty("user.home"), "nedladdat_från_data-scout");

        try {
            Files.createDirectories(savePath);
        } catch (IOException e) {
            IO.println("Kunde inte skapa mappen '" + savePath + "': " + e.getMessage());
            return Optional.empty();
        }

        Path filePath = savePath.resolve(searchResult.getFileName());
        try {
            Files.writeString(filePath, searchResult.getContent());
            IO.println("Sparade dokumentet: " + filePath);
            return Optional.of(filePath);
        } catch (AccessDeniedException e) {
            IO.println("Saknar rättigheter att skriva filen '" + filePath + "': " + e.getMessage());
        } catch (FileAlreadyExistsException e) {
            IO.println("Kan inte skriva filen – det finns redan en mapp med namnet: " + filePath);
        } catch (IOException e) {
            IO.println("Kunde inte spara filen '" + filePath + "': " + e.getMessage());
        }
        return Optional.empty();
    }


}