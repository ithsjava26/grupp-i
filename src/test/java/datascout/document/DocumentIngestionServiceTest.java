package datascout.document;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
 @Testcontainers
class DocumentIngestionServiceTest {

        @Container
        private static final MongoDBContainer mongoDBContainer = new MongoDBContainer(
                "mongo:latest");

        @BeforeAll
        static void setup() {
          //  DocumentIngestionService documentIngestionService = new DocumentIngestionService();
        }

        @Test
        void IngestingFilesShouldNotThrowException(){


        }

         @Test
         void ingestPathShouldReportMissingPath() {
                 DocumentIngestionService service = new DocumentIngestionService(null, null, null, null);

                 PrintStream originalErr = System.err;
                 ByteArrayOutputStream err = new ByteArrayOutputStream();
                 System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
                 try {
                         service.ingestPath("finnsinte.txt");
                 } finally {
                         System.setErr(originalErr);
                 }

                 assertTrue(err.toString(StandardCharsets.UTF_8).contains("Sökvägen hittades inte"));
         }



}