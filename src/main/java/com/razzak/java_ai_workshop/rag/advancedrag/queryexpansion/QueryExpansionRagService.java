
package com.razzak.java_ai_workshop.rag.advancedrag.queryexpansion;

import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueryExpansionRagService {

    private final QueryExpander queryExpander;

    public QueryExpansionRagService(QueryExpander queryExpander) {
        this.queryExpander = queryExpander;
    }

    public List<String> expand(String message) {

        Query originalQuery = new Query(message);
        List<Query> expandedQueries = queryExpander.expand(originalQuery);

        return expandedQueries.stream()
                .map(Query::text)
                .toList();
    }
}
