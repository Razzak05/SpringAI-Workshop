
package com.razzak.java_ai_workshop.rag.advancedrag.queryexpansion;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/query-expansion")
public class QueryExpansionRagController {

    private final QueryExpansionRagService queryExpansionService;

    public QueryExpansionRagController(
            QueryExpansionRagService queryExpansionService) {
        this.queryExpansionService = queryExpansionService;
    }

    @GetMapping("/expand")
    public List<String> expand(@RequestParam String message) {
        return queryExpansionService.expand(message);
    }
}
