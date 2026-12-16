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


        this.documentId = documentId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.text = text;
        this.score = score;
        this.chunkIndex = chunkIndex;
    }
}
