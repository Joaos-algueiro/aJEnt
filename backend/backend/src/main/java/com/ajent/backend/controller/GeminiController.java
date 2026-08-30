package com.ajent.backend.controller;

import com.ajent.backend.dto.ChatRequest;
import com.ajent.backend.dto.ChatResponse;
import com.ajent.backend.service.GeminiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gemini")
@RequiredArgsConstructor
public class GeminiController {

    private final GeminiService geminiService;

    @PostMapping("/ask")
    public ChatResponse askGeminiAPI(@Valid @RequestBody ChatRequest request){
        String reply = geminiService.askGemini(request.getMessage());
        return new ChatResponse(reply);
    }

    @GetMapping("/ping")
    public String ping() {
        return "aJEnt online";
    }
}
