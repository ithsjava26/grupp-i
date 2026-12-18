package datascout.document;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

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


}