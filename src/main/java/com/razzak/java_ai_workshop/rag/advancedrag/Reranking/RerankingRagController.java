
package com.razzak.java_ai_workshop.rag.advancedrag.Reranking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reranking-rag")
public class RerankingRagController {

    private final RerankingRagService rerankingRagService;

    public RerankingRagController(RerankingRagService rerankingRagService) {
        this.rerankingRagService = rerankingRagService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return rerankingRagService.chat(message);
    }
}
