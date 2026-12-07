package com.ajent.backend.dto;

import lombok.Data;

/**
 * O que o Gemini entendeu do pedido do usuario.
 * acao = "agendar" ou "conversar".
 */
@Data
public class Intencao {
    private String acao;
    private String titulo;
    private String inicio;
    private Integer duracaoMinutos;
    private String resposta;
}
