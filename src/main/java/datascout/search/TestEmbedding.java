package datascout.search;

public class TestEmbedding {

    static void main() throws Exception {
        EmbeddingService es = new EmbeddingService();

        var embedding = es.createEmbedding("Java är ett programmeringsspråk");

        IO.println("Antal dimensioner: " + embedding.size());
        IO.println("Första värdet: " + embedding.get(0));
    }
}
