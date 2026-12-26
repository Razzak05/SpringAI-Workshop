package com.razzak.java_ai_workshop.rag.advancedrag.filteringcompression;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/filtering-compression-rag")
public class FilteringCompressionRagController {

    private final FilteringCompressionRagService ragService;

    public FilteringCompressionRagController(
            FilteringCompressionRagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return ragService.chat(message);
    }
}