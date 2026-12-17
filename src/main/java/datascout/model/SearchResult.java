package datascout.model;

import org.bson.types.ObjectId;

public class SearchResult {

    private final ObjectId documentId;
    private final String fileName;
    private final String filePath;
    private final String text;
    private final double score;
    private final Integer chunkIndex;

    public SearchResult(ObjectId documentId, String fileName,
                        String filePath, String text,
                        double score, Integer chunkIndex) {

        validateDocumentId(documentId);
        validateFileName(fileName);
        validateFilePath(filePath);
        validateText(text);
        validateScore(score);
        validateChunkIndex(chunkIndex);

        this.documentId = documentId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.text = text;
        this.score = score;
        this.chunkIndex = chunkIndex;
    }

    private void validateDocumentId(ObjectId documentId) {
        if (documentId == null)
            throw new IllegalArgumentException("Document ID får inte saknas.");
    }

    private void validateFileName(String fileName) {
        if (fileName == null || fileName.isBlank())
            throw new IllegalArgumentException("Filnamn får inte vara tomt.");
    }

    private void validateFilePath(String filePath) {
        if (filePath == null || filePath.isBlank())
            throw new IllegalArgumentException("Sökväg får inte vara tom.");
    }

    private void validateText(String text) {
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Text får inte vara tom.");
    }

    private void validateScore(double score) {
        if (!Double.isFinite(score) || score < 0)
            throw new IllegalArgumentException("Score måste vara ett giltigt, positivt värde.");
    }

    private void validateChunkIndex(Integer chunkIndex) {
        if (chunkIndex != null && chunkIndex < 0)
            throw new IllegalArgumentException("Chunk index får inte vara negativt.");
    }

    public ObjectId getDocumentId() {
        return documentId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getText() {
        return text;
    }

    public double getScore() {
        return score;
    }

    public Integer getChunkIndex() {
        return chunkIndex;
    }
}
