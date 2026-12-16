package datascout.document;

import datascout.model.StoredDocument;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;


public class DocumentIngestionService {
    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;
    private final TextChunker textChunker;
    private static final List<String> ALLOWED_EXTENSIONS = List.of(".txt", ".md");

    public DocumentIngestionService(DocumentRepository documentRepository,
                                    ChunkRepository chunkRepository,
                                    TextChunker textChunker) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.textChunker = textChunker;
    }

    public void ingestDirectory(String folderPath) {
        Path rootPath = Paths.get(folderPath);

        if (!Files.exists(rootPath) || !Files.isDirectory(rootPath)) {
            System.err.println("Mappen hittades inte: " + rootPath.toAbsolutePath());
            return;
        }

        try (Stream<Path> paths = Files.walk(rootPath)) {
            paths.filter(Files::isRegularFile)
                    .forEach(this::ingestFile);
        } catch (IOException e) {
            System.err.println("Fel vid läsning av mapp: " + e.getMessage());
        }
    }

    private void ingestFile(Path filePath) {
        String fileName = filePath.getFileName().toString();

        // 1. Filtrera på .txt och .md
        boolean isSupported = ALLOWED_EXTENSIONS.stream()
                .anyMatch(ext -> fileName.toLowerCase().endsWith(ext));
        if (!isSupported) {
            return;
        }

        try {
            // 2. Läser filens text och hoppa över tomma filer
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            if (content.isBlank()) {
                System.out.println("Hoppar över tom fil: " + fileName);
                return;
            }

            // 3. Räknar ut SHA-256 och skapa en enhetlig relativ sökväg (fungerar lika på Windows & Mac)
            String hash = calculateSha256(content);
            String normalizedRelativePath = filePath.normalize().toString().replace("\\", "/");

            if (documentRepository.existsWithHash(normalizedRelativePath, hash)) {
                System.out.println("Oförändrad (hoppar över): " + normalizedRelativePath);
                return;
            }

            // 4. Skapa modellobjekt och spara via repositoryt
            StoredDocument storedDoc = new StoredDocument(
                    fileName,
                    normalizedRelativePath,
                    LocalDateTime.now(),
                    hash,
                    content
            );

            ObjectId savedId = documentRepository.save(storedDoc);



            //5. Använder textChunker för att dela upp texten i delar
            chunkRepository.deleteByDocumentId(savedId);
            List<String> textParts = textChunker.chunkText(content);
            chunkRepository.saveChunks(savedId, fileName, textParts);
            //TODO generera och lägga till embeddings!

            System.out.println("Sparade '" + normalizedRelativePath + "' (" + textParts.size() + " chunks)");

        } catch (IOException e) {
            System.err.println("Kunde inte läsa " + fileName + ": " + e.getMessage());
        }
    }

    private String calculateSha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 saknas i Java", e);
        }
    }
}