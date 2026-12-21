package datascout.model;

import org.bson.types.ObjectId;

import java.util.List;

public class DocumentChunk {

    private final ObjectId documentId;
    private final String fileName;
    private final int chunkIndex;
    private final String text;
    private final List<Double> embedding;

    public DocumentChunk(ObjectId documentId, String fileName, int chunkIndex,
                         String text, List<Double> embedding) {
        validateDocumentId(documentId);
        validateFileName(fileName);
        validateChunkIndex(chunkIndex);
        validateText(text);
        validateEmbedding(embedding);

        this.documentId = documentId;
        this.fileName = fileName;
        this.chunkIndex = chunkIndex;
        this.text = text;
        this.embedding = List.copyOf(embedding);
    }

    private void validateDocumentId(ObjectId documentId) {
        if (documentId == null) {
            throw new IllegalArgumentException("Dokumentets ID får inte saknas.");
        }
    }

    private void validateFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Filnamnet får inte vara tomt.");
        }
    }

    private void validateChunkIndex(int chunkIndex) {
        if (chunkIndex < 0) {
            throw new IllegalArgumentException("Delens index får inte vara negativt.");
        }
    }

    private void validateText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Delens text får inte vara tom.");
        }
    }

    private void validateEmbedding(List<Double> embedding) {
        if (embedding == null || embedding.isEmpty())
            throw new IllegalArgumentException("Embedding får inte vara null eller saknas.");

        for (Double value : embedding) {
            if (value == null || !Double.isFinite(value))
                throw new IllegalArgumentException("Embedding innehåller ett ogiltigt värde");
        }
    }

    public ObjectId getDocumentId() {
        return documentId;
    }

    public String getFileName() {
        return fileName;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public String getText() {
        return text;
    }

    public List<Double> getEmbedding() {
        return embedding;
    }
}
