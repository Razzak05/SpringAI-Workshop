package com.razzak.java_ai_workshop.rag.advancedrag.multiquery;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/multi-query-rag")
public class MultiQueryRagController {

    private final MultiQueryRagService multiQueryRagService;

    public MultiQueryRagController(
            MultiQueryRagService multiQueryRagService) {
        this.multiQueryRagService = multiQueryRagService;
    }

    @GetMapping("/chat")
    public String askQuestion(@RequestParam String message) {
        return multiQueryRagService.askQuestion(message);
    }
}