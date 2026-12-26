
package com.razzak.java_ai_workshop.rag.advancedrag.compression;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compression-rag")
public class CompressionRagController {

    private final CompressionRagService compressionRagService;

    public CompressionRagController(
            CompressionRagService compressionRagService) {

        this.compressionRagService = compressionRagService;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {

        return compressionRagService.chat(message);
    }
}
