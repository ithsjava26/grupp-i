package datascout.model;

import java.time.LocalDateTime;

public class StoredDocument {

    /* Förstod det som att det är olika namnkonventioner i mongoDB och i java, där mongoDB eg är "filename". Men tänker
    att det finns en vinning i att det är samma namn genom hela projektet när det är vårt första inom detta ämne. Vill
    vi ändra till MongoDB-konventionen sen på dess fält går det säkert bra att ändra./T
     */
    private final String fileName;
    private final String filePath;
    private final LocalDateTime timestamp;
    private final String hash;
    private final String content;

    public StoredDocument(String fileName, String filePath, LocalDateTime timestamp, String hash, String content) {
        validateFileName(fileName);
        validateFilePath(filePath);
        validateTimestamp(timestamp);
        validateHash(hash);
        validateContent(content);

        this.fileName = fileName;
        this.filePath = filePath;
        this.timestamp = timestamp;
        this.hash = hash;
        this.content = content;
    }

    private void validateContent(String content) {
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("Dokumentet får inte vara tomt.");
    }

    private void validateHash(String hash) {
        if (hash == null || hash.isBlank())
            throw new IllegalArgumentException("Hashvärdet får inte vara tom.");

        if (!hash.matches("[a-fA-F0-9]{64}"))
            throw new IllegalArgumentException("Det är inte angivet en korrekt hash-kod.");
    }

    private void validateTimestamp(LocalDateTime timestamp) {
        if (timestamp == null)
            throw new IllegalArgumentException("Datumet får inte vara tom.");
    }

    private void validateFilePath(String filePath) {
        if (filePath == null || filePath.isBlank())
            throw new IllegalArgumentException("Filens sökväg får inte vara tom.");
    }

    private void validateFileName(String fileName) {
        if (fileName == null || fileName.isBlank())
            throw new IllegalArgumentException("Dokumentets namn får inte vara tomt.");
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getHash() {
        return hash;
    }

    public String getContent() {
        return content;
    }
}