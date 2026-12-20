
package com.razzak.java_ai_workshop.multimodal.image;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class ImageController {

    private final ChatClient chatClient;
    private final ImageModel imageModel;

    @Value("classpath:/images/hot-air-ballon.jpg")
    private Resource sampleImage;

    public ImageController(ChatClient.Builder builder,
                           ImageModel imageModel) {

        this.chatClient = builder.build();
        this.imageModel = imageModel;
    }

    // 1. Describe an existing image
    @GetMapping("/image-to-text")
    public String imageToText() {

        return chatClient.prompt()
                .user(u -> u.text("Can you please describe what you see in the following image?")
                                .media(MimeTypeUtils.IMAGE_JPEG, sampleImage)
                )
                .call()
                .content();
    }

    // 2. Generate a new image
    @PostMapping("/generate-image")
    public Map generateImage(
            @RequestParam String message) {

        ImagePrompt imagePrompt = new ImagePrompt(message);

        ImageResponse imageResponse = imageModel.call(
                new ImagePrompt(message)
        );

        return Map.of("images", imageResponse);
    }
}
