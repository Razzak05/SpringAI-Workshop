
package com.razzak.java_ai_workshop.multimodal.audio;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.tts.Speech;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.google.genai.transcription.GoogleGenAiTranscriptionModel;
import org.springframework.ai.google.genai.tts.GoogleGenAiTextToSpeechModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.List;

@RestController
public class AudioController {

    private final GoogleGenAiTranscriptionModel transcriptionModel;
    private final GoogleGenAiTextToSpeechModel ttsModel;

    @Value("classpath:/audio/sample-audio.mp3")
    private Resource audioFile;

    public AudioController(GoogleGenAiTranscriptionModel transcriptionModel, GoogleGenAiTextToSpeechModel ttsModel) {
        this.transcriptionModel = transcriptionModel;
        this.ttsModel = ttsModel;
    }

    @GetMapping("/transcription")
    public String transcribe() {

        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(audioFile);
        AudioTranscriptionResponse response = transcriptionModel.call(prompt);
        return response.getResult().getOutput();
    }

    @GetMapping(value = "/tts", produces = "audio/wav")
    public ResponseEntity<byte[]> synthesize(@RequestParam String text) {

        TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt(text);
        TextToSpeechResponse response = ttsModel.call(ttsRequest);

        byte[] audioBytes = response.getResult().getOutput();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/wav"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"speech.wav\"")
                .body(audioBytes);
    }
}
