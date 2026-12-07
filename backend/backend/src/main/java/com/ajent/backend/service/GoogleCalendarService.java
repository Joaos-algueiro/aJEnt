package com.ajent.backend.service;

import com.ajent.backend.config.GoogleOAuthProperties;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

@Service
@RequiredArgsConstructor
public class GoogleCalendarService {

    private static final String USUARIO = "ajent-usuario";
    private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

    private final GoogleOAuthProperties props;

    private NetHttpTransport transport;
    private GoogleAuthorizationCodeFlow flow;

    public boolean configurado() {
        return props.getClientId() != null && !props.getClientId().isBlank()
                && props.getClientSecret() != null && !props.getClientSecret().isBlank();
    }

    private synchronized GoogleAuthorizationCodeFlow flow() throws IOException, GeneralSecurityException {
        if (flow == null) {
            transport = GoogleNetHttpTransport.newTrustedTransport();
            flow = new GoogleAuthorizationCodeFlow.Builder(
                    transport,
                    GsonFactory.getDefaultInstance(),
                    props.getClientId(),
                    props.getClientSecret(),
                    List.of(CalendarScopes.CALENDAR_EVENTS))
                    .setDataStoreFactory(new FileDataStoreFactory(new File(props.getTokensDir())))
                    .setAccessType("offline")
                    .build();
        }
        return flow;
    }

    /** Link do Google pra o usuario autorizar o aJEnt a mexer na agenda. */
    public String urlDeAutorizacao() throws IOException, GeneralSecurityException {
        return flow().newAuthorizationUrl()
                .setRedirectUri(props.getRedirectUri())
                .set("prompt", "consent")
                .build();
    }

    /** Troca o codigo que o Google devolveu por tokens e salva em disco. */
    public void concluirAutorizacao(String code) throws IOException, GeneralSecurityException {
        GoogleTokenResponse tokens = flow().newTokenRequest(code)
                .setRedirectUri(props.getRedirectUri())
                .execute();
        flow().createAndStoreCredential(tokens, USUARIO);
    }

    public boolean conectado() throws IOException, GeneralSecurityException {
        Credential credencial = flow().loadCredential(USUARIO);
        return credencial != null && credencial.getRefreshToken() != null;
    }

    /** Cria o evento na agenda principal e devolve o link dele. */
    public String criarEvento(String titulo, LocalDateTime inicio, int duracaoMinutos)
            throws IOException, GeneralSecurityException {
        Credential credencial = flow().loadCredential(USUARIO);
        if (credencial == null) {
            throw new IllegalStateException("Conta Google nao conectada");
        }

        Calendar agenda = new Calendar.Builder(transport, GsonFactory.getDefaultInstance(), credencial)
                .setApplicationName("aJEnt")
                .build();

        ZonedDateTime comeco = inicio.atZone(ZONA);
        ZonedDateTime fim = comeco.plusMinutes(duracaoMinutos);
        TimeZone fuso = TimeZone.getTimeZone(ZONA);

        Event evento = new Event()
                .setSummary(titulo)
                .setStart(new EventDateTime()
                        .setDateTime(new DateTime(Date.from(comeco.toInstant()), fuso))
                        .setTimeZone(ZONA.getId()))
                .setEnd(new EventDateTime()
                        .setDateTime(new DateTime(Date.from(fim.toInstant()), fuso))
                        .setTimeZone(ZONA.getId()));

        Event criado = agenda.events().insert("primary", evento).execute();
        return criado.getHtmlLink();
    }
}
