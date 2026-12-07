package com.ajent.backend.controller;

import com.ajent.backend.dto.ChatRequest;
import com.ajent.backend.dto.ChatResponse;
import com.ajent.backend.service.AssistenteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/gemini")
@RequiredArgsConstructor
public class GeminiController {

    private final AssistenteService assistente;

    @PostMapping("/ask")
    public ChatResponse askGeminiAPI(@Valid @RequestBody ChatRequest request) {
        return new ChatResponse(assistente.responderTexto(request.getMessage()));
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ChatResponse askGeminiVoice(@RequestParam("audio") MultipartFile audio) throws IOException {
        String mime = (audio.getContentType() != null) ? audio.getContentType() : "audio/mp4";
        return new ChatResponse(assistente.responderAudio(audio.getBytes(), mime));
    }

    @GetMapping("/ping")
    public String ping() {
        return "aJEnt online";
    }
}
