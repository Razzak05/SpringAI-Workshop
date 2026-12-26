package com.razzak.java_ai_workshop.rag.advancedrag.parentchild;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/parent-child-rag")
public class ParentChildRagController {

    private final ParentChildRagService ragService;
    private final ParentChildIngestionService ingestionService;

    public ParentChildRagController(
            ParentChildRagService ragService,
            ParentChildIngestionService ingestionService) {

        this.ragService = ragService;
        this.ingestionService = ingestionService;
    }

    @PostMapping("/ingest")
    public Map<String, Object> ingest() throws Exception {
        return ingestionService.ingestDocuments();
    }

    @GetMapping("/chat")
    public String askQuestion(@RequestParam String message) {
        return ragService.askQuestion(message);
    }
}