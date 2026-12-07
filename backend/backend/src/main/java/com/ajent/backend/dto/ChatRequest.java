package com.ajent.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequest {
    @NotBlank(message = "a mensagem nao pode ser vazia")
    private String message;
}
