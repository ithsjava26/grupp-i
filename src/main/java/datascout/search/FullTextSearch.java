package datascout.search;


import datascout.document.DocumentRepository;
import datascout.model.SearchResult;

import java.util.List;

public class FullTextSearch {

    private final DocumentRepository repository;

    public FullTextSearch(DocumentRepository repository) {
        this.repository = repository;
    }

    public List<SearchResult> search(String query) {

        return List.of();
    }
}
