package com.ajent.backend.service;

import com.ajent.backend.config.GeminiProperties;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private final Client client;
    private final GeminiProperties props;

    public String askGemini(String prompt) {
        System.out.println(">>> CHAVE LIDA: [" + props.getKey() + "]");
        GenerateContentResponse response =
                client.models.generateContent(
                        props.getModel(),
                        prompt,
                        null);

        return response.text();

    }
}
