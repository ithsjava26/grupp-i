package datascout.document;

import datascout.model.DocumentChunk;
import datascout.model.StoredDocument;
import datascout.search.EmbeddingService;
import org.bson.types.ObjectId;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;


public class DocumentIngestionService {
    private final DocumentRepository documentRepository;
    private final ChunkRepository chunkRepository;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private static final List<String> ALLOWED_EXTENSIONS = List.of(".txt", ".md");

    public DocumentIngestionService(DocumentRepository documentRepository,
                                    ChunkRepository chunkRepository,
                                    TextChunker textChunker,
                                    EmbeddingService embeddingService) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
    }

    public void ingestDirectory(String folderPath) {
        Path rootPath = Path.of(folderPath).normalize();

        if (!Files.exists(rootPath) || !Files.isDirectory(rootPath)) {
            System.err.println("Mappen hittades inte: " + rootPath.toAbsolutePath());
            return;
        }

        try (Stream<Path> paths = Files.walk(rootPath)) {
            paths.filter(Files::isRegularFile)
                    .forEach(filePath -> ingestFile(rootPath, filePath));
        } catch (IOException e) {
            System.err.println("Fel vid läsning av mapp: " + e.getMessage());
        }
    }

    // Alex, tar emot en sökväg och väljer: saknas -> felmeddelande, mapp -> ingestDirectory, fil -> ingestFile

    public void ingestPath(String path) {
        Path rootPath = Path.of(path).normalize();
        if (isDirectory(rootPath)) {
            if (isConfirmedWithUser(rootPath)) {
                ingestDirectory(path);
            } else {
                IO.println("Import avbruten.(endast stort Y bekräftar)");
            }
        } else if (isFile(rootPath)) {
            if (isConfirmedWithUser(rootPath)) {
                Path normalizedFile = rootPath.toAbsolutePath().normalize();
                ingestFile(normalizedFile.getParent(), normalizedFile);
            } else {
                IO.println("Import avbruten.(endast stort Y bekräftar)");
            }
        } else {
            System.err.println("Sökvägen hittades inte: " + rootPath.toAbsolutePath());
            String homeFolder = System.getProperty("user.home");
            Path homePath = Path.of(homeFolder);
            System.err.println("Testa att börja med: " + homePath + "<mapp/fil>");

        }
    }

    private void ingestFile(Path rootPath, Path filePath) {
        String fileName = filePath.getFileName().toString();

        // 1. Filtrera på .txt och .md
        boolean isSupported = ALLOWED_EXTENSIONS.stream()
                .anyMatch(ext -> fileName.toLowerCase().endsWith(ext));
        if (!isSupported) {
            System.err.println("Ej stödda filtyper, endast .txt och .md-filer stöds: " + fileName);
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
            Path normalizedFile = filePath.toAbsolutePath().normalize();
            String normalizedRelativePath;

            if (rootPath != null) {
                Path normalizedRoot = rootPath.toAbsolutePath().normalize();
                Path relative = normalizedRoot.relativize(normalizedFile);
                Path rootName = normalizedRoot.getFileName();
                String prefix = (rootName != null) ? rootName + "/" : "";
                normalizedRelativePath = prefix + relative.toString().replace("\\", "/");
            } else {
                normalizedRelativePath = fileName;
            }

            if (documentRepository.existsWithHash(normalizedRelativePath, hash)) {
                System.out.println("Oförändrad (hoppar över): " + normalizedRelativePath);
                return;
            }

            // 4. Delar upp i chunks och hämtar embeddings Innan dokumentet sparas i DB
            List<String> textParts = textChunker.chunkText(content);
            List<List<Double>> embeddings = embeddingService.createEmbeddings(textParts);

            // 5. Skapa modellobjekt och spara huvud-dokumentet
            StoredDocument storedDoc = new StoredDocument(
                    fileName,
                    normalizedRelativePath,
                    LocalDateTime.now(),
                    hash,
                    content
            );
            ObjectId savedId = documentRepository.save(storedDoc);

            // 6. Spara alla chunks med sina embeddings
            chunkRepository.deleteByDocumentId(savedId);

            List<DocumentChunk> chunks = new ArrayList<>();
            for (int i = 0; i < textParts.size(); i++) {
                chunks.add(new DocumentChunk(
                        savedId,
                        fileName,
                        i,
                        textParts.get(i),
                        embeddings.get(i)
                ));
            }

            chunkRepository.saveChunks(chunks);
            System.out.println("Sparade '" + normalizedRelativePath + "' (" + chunks.size() + " chunks)");

        } catch (IOException e) {
            System.err.println("Fel vid läsning eller embedding-anrop för " + fileName + ": " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Embedding-anropet avbröts för " + fileName + ": " + e.getMessage());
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

    private boolean isDirectory(Path path) {
        return Files.isDirectory(path);
    }

    private boolean isFile(Path path) {
        return Files.isRegularFile(path);
    }

    private boolean isConfirmedWithUser(Path path) {
        String choice = IO.readln
                ("OBSERVERA: Innehållet i följande mapp/fil : " + path + "\n" +
                        " kommer att skickas till en extern API-tjänst (OpenRouter) och sparas i en molndatabas (MongoDB Atlas).\n" +
                        "Är du säker på att du vill fortsätta?: (Y/N)");
        return choice != null && choice.trim().equals("Y");
    }
}