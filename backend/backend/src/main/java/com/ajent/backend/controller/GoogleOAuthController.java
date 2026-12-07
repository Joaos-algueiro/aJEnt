package com.ajent.backend.controller;

import com.ajent.backend.service.GoogleCalendarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Conexao com a conta Google (feita uma vez, pelo navegador do PC).
 */
@RestController
@RequestMapping("/oauth/google")
@RequiredArgsConstructor
public class GoogleOAuthController {

    private final GoogleCalendarService agenda;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> conectar() throws Exception {
        if (!agenda.configurado()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("<h2>Falta configurar GOOGLE_CLIENT_ID e GOOGLE_CLIENT_SECRET no .env do backend.</h2>");
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(agenda.urlDeAutorizacao()))
                .build();
    }

    @GetMapping(value = "/callback", produces = MediaType.TEXT_HTML_VALUE)
    public String callback(@RequestParam(name = "code", required = false) String code,
                           @RequestParam(name = "error", required = false) String error) throws Exception {
        if (error != null || code == null) {
            return "<h2>A conexao com o Google foi cancelada.</h2><p>Tente de novo em /oauth/google.</p>";
        }
        agenda.concluirAutorizacao(code);
        return "<h2>aJEnt conectado ao Google Agenda!</h2><p>Pode fechar esta aba e voltar pro app.</p>";
    }

    @GetMapping(value = "/status", produces = MediaType.TEXT_PLAIN_VALUE)
    public String status() throws Exception {
        if (!agenda.configurado()) {
            return "nao configurado (falta GOOGLE_CLIENT_ID e GOOGLE_CLIENT_SECRET no .env)";
        }
        return agenda.conectado() ? "conectado" : "configurado, mas a conta ainda nao foi conectada";
    }
}
