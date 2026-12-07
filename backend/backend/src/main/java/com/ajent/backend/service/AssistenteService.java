package com.ajent.backend.service;

import com.ajent.backend.dto.Intencao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

/**
 * Decide o que fazer com o pedido: so conversar ou agendar no Google Agenda.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssistenteService {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    private final GeminiService gemini;
    private final GoogleCalendarService agenda;

    public String responderTexto(String texto) {
        return executar(gemini.interpretar(texto));
    }

    public String responderAudio(byte[] audio, String mimeType) {
        return executar(gemini.interpretarAudio(audio, mimeType));
    }

    private String executar(Intencao intencao) {
        if (!"agendar".equalsIgnoreCase(intencao.getAcao())) {
            return textoOu(intencao.getResposta(), "Nao entendi, pode repetir?");
        }

        if (!agenda.configurado()) {
            return "O Google Agenda ainda nao esta configurado no servidor. Falta colocar as credenciais do Google no arquivo .env.";
        }

        try {
            if (!agenda.conectado()) {
                return "Antes preciso que voce conecte sua conta do Google. Abra localhost:8080/oauth/google no navegador do computador.";
            }

            LocalDateTime inicio = lerInicio(intencao.getInicio());
            int duracao = (intencao.getDuracaoMinutos() != null && intencao.getDuracaoMinutos() > 0)
                    ? intencao.getDuracaoMinutos() : 60;
            String titulo = textoOu(intencao.getTitulo(), "Compromisso");

            String link = agenda.criarEvento(titulo, inicio, duracao);
            log.info("Evento criado no Google Agenda: {} em {} ({})", titulo, inicio, link);

            return textoOu(intencao.getResposta(), "Pronto, agendei " + titulo + ".");
        } catch (DateTimeParseException | NullPointerException e) {
            return "Nao consegui entender o dia e o horario. Pode falar de novo?";
        } catch (Exception e) {
            log.error("Erro ao criar evento no Google Agenda", e);
            return "Tive um problema pra salvar na sua agenda. Da uma olhada no console do backend.";
        }
    }

    private LocalDateTime lerInicio(String inicio) {
        try {
            return LocalDateTime.parse(inicio);
        } catch (DateTimeParseException e) {
            // caso o Gemini mande com fuso, tipo 2026-12-07T15:00:00-03:00
            return OffsetDateTime.parse(inicio).atZoneSameInstant(ZONA).toLocalDateTime();
        }
    }

    private String textoOu(String texto, String padrao) {
        return (texto == null || texto.isBlank()) ? padrao : texto;
    }
}
