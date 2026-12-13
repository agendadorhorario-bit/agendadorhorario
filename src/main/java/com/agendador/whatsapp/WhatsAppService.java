package com.agendador.whatsapp;

import com.agendador.agenda.Agenda;
import com.agendador.configuracao.ConfiguracaoEmpreendedor;
import com.agendador.configuracao.ConfiguracaoEmpreendedorService;
import com.agendador.configuracao.WhatsAppConfiguracao;
import com.agendador.usuario.Usuario;
import com.agendador.usuario.UsuarioService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class WhatsAppService {
    private static final String GRAPH_API_VERSION = "v23.0";
    private static final DateTimeFormatter DATA_FORMATADA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA_FORMATADA = DateTimeFormatter.ofPattern("HH:mm");

    private final RestClient restClient;
    private final WhatsAppConfiguracao whatsappConfiguracao;
    private final UsuarioService usuarioService;
    private final ConfiguracaoEmpreendedorService configuracaoEmpreendedorService;

    public WhatsAppService(
            RestClient.Builder restClientBuilder,
            WhatsAppConfiguracao whatsappConfiguracao,
            UsuarioService usuarioService,
            ConfiguracaoEmpreendedorService configuracaoEmpreendedorService) {
        this.restClient = restClientBuilder.build();
        this.whatsappConfiguracao = whatsappConfiguracao;
        this.usuarioService = usuarioService;
        this.configuracaoEmpreendedorService = configuracaoEmpreendedorService;
    }

    public void notificarNovoAgendamento(Agenda agenda) {
        if (agenda.getIdUsuario() == null) {
            throw new IllegalArgumentException("Agendamento sem usuario solicitante.");
        }

        Usuario usuario = usuarioService.buscarPorId(agenda.getIdUsuario());
        ConfiguracaoEmpreendedor configuracao = configuracaoEmpreendedorService.buscarConfiguracao();
        String nomeUsuario = usuario.getNomeUsuario();
        if (nomeUsuario == null || nomeUsuario.isBlank()) {
            throw new IllegalStateException("Usuario do agendamento sem nome cadastrado.");
        }

        String telefoneDestino = formatarTelefoneDestino(configuracao.getTelefoneWhatszap());
        String data = LocalDate.parse(agenda.getDataAgenda()).format(DATA_FORMATADA);
        String horario = LocalTime.parse(agenda.getHorarioAgenda()).format(HORA_FORMATADA);

        enviarTemplateAgendamento(telefoneDestino, nomeUsuario, data, horario);
    }

    private void enviarTemplateAgendamento(String telefoneDestino, String nomeUsuario, String data, String horario) {
        String accessToken = whatsappConfiguracao.getAccessToken();
        String phoneNumberId = whatsappConfiguracao.getPhoneNumberId();
        String templateName = whatsappConfiguracao.getBookingTemplate();
        if (accessToken == null || accessToken.isBlank()
                || phoneNumberId == null || phoneNumberId.isBlank()
                || templateName == null || templateName.isBlank()) {
            throw new IllegalStateException("Configuracao da API WhatsApp incompleta.");
        }

        Map<String, Object> corpo = Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", telefoneDestino,
                "type", "template",
                "template", Map.of(
                        "name", templateName,
                        "language", Map.of("code", "pt_BR"),
                        "components", List.of(Map.of(
                                "type", "body",
                                "parameters", List.of(
                                        Map.of("type", "text", "text", nomeUsuario),
                                        Map.of("type", "text", "text", data),
                                        Map.of("type", "text", "text", horario)
                                )
                        ))
                )
        );

        restClient.post()
                .uri("https://graph.facebook.com/" + GRAPH_API_VERSION + "/"
                        + phoneNumberId + "/messages")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(corpo)
                .retrieve()
                .toBodilessEntity();
    }

    private String formatarTelefoneDestino(String telefone) {
        if (telefone == null) {
            throw new IllegalStateException("Telefone WhatsApp do empreendedor nao configurado.");
        }

        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.length() != 10 && digitos.length() != 11) {
            throw new IllegalStateException("Telefone WhatsApp do empreendedor invalido.");
        }
        return "55" + digitos;
    }
}
