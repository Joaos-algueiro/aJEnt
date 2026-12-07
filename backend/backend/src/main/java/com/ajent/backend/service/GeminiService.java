package com.ajent.backend.service;

import com.ajent.backend.config.GeminiProperties;
import com.ajent.backend.dto.Intencao;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    private static final Gson GSON = new Gson();

    private final Client client;
    private final GeminiProperties props;

    /** Entende um pedido digitado. */
    public Intencao interpretar(String textoDoUsuario) {
        Content conteudo = Content.fromParts(
                Part.fromText(instrucoes()),
                Part.fromText("Pedido do usuario: " + textoDoUsuario));
        return gerarIntencao(conteudo);
    }

    /** Entende um pedido falado (o Gemini ouve o audio direto). */
    public Intencao interpretarAudio(byte[] audio, String mimeType) {
        Content conteudo = Content.fromParts(
                Part.fromText(instrucoes() + "\nO pedido do usuario esta no audio a seguir."),
                Part.fromBytes(audio, mimeType));
        return gerarIntencao(conteudo);
    }

    private Intencao gerarIntencao(Content conteudo) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .build();

        GenerateContentResponse resposta = client.models.generateContent(props.getModel(), conteudo, config);
        String texto = resposta.text();

        try {
            Intencao intencao = GSON.fromJson(limparJson(texto), Intencao.class);
            if (intencao != null) {
                return intencao;
            }
        } catch (JsonSyntaxException ignorado) {
            // cai no fallback abaixo
        }

        Intencao fallback = new Intencao();
        fallback.setAcao("conversar");
        fallback.setResposta(texto);
        return fallback;
    }

    private String limparJson(String texto) {
        if (texto == null) {
            return "{}";
        }
        String t = texto.trim();
        if (t.startsWith("```")) {
            t = t.replaceFirst("^```(json)?", "").replaceFirst("```$", "").trim();
        }
        return t;
    }

    private String instrucoes() {
        String agora = ZonedDateTime.now(ZONA)
                .format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy HH:mm", Locale.of("pt", "BR")));

        return """
                Voce e o aJEnt, um assistente pessoal por voz no estilo JARVIS. Responda sempre em portugues do Brasil, \
                de forma curta e natural, porque a resposta vai ser falada em voz alta.
                Agora e %s, no horario de Brasilia.

                Analise o pedido do usuario e responda SOMENTE com um JSON neste formato:
                {"acao": "agendar" ou "conversar", "titulo": "texto", "inicio": "AAAA-MM-DDTHH:MM:SS", "duracaoMinutos": numero, "resposta": "texto"}

                Regras:
                - Se o usuario pedir para marcar, agendar ou anotar um compromisso com dia e horario (consulta, reuniao, prova, aula), \
                use "acao": "agendar". Em "titulo" coloque um nome curto do evento. Em "inicio" coloque a data e a hora no horario de \
                Brasilia, resolvendo expressoes como "amanha", "sexta que vem" ou "daqui a duas horas" a partir de agora. \
                Em "duracaoMinutos" coloque a duracao, ou 60 se ele nao disser. Em "resposta" confirme o agendamento, \
                por exemplo "Pronto, agendei sua consulta para amanha as 15h".
                - Se ele quiser agendar mas faltar o dia ou o horario, use "acao": "conversar" e pergunte em "resposta" o que falta.
                - Para qualquer outro pedido, use "acao": "conversar", responda em "resposta" e deixe "titulo" e "inicio" vazios.
                """.formatted(agora);
    }
}
