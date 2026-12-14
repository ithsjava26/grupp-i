package datascout.model;

import java.time.LocalDateTime;

public class StoredDocument {

    /* Förstod det som att det är olika namnkonventioner i mongoDB och i java, där mongoDB eg är "filename". Men tänker
    att det finns en vinning i att det är samma namn genom hela projektet när det är vårt första inom detta ämne. Vill
    vi ändra till MongoDB-konventionen sen på dess fält går det säkert bra att ändra./T
     */
    private String fileName;
    private String filePath;
    private LocalDateTime timestamp;
    private String hash;
    private String content;

    public StoredDocument(String fileName, String filePath, LocalDateTime timestamp, String hash, String content) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.timestamp = timestamp;
        this.hash = hash;
        this.content = content;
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
