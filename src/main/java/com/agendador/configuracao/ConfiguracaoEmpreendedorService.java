package com.agendador.configuracao;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConfiguracaoEmpreendedorService {
    private final ConfiguracaoEmpreendedorRepository configuracaoEmpreendedorRepository;

    public ConfiguracaoEmpreendedorService(ConfiguracaoEmpreendedorRepository configuracaoEmpreendedorRepository) {
        this.configuracaoEmpreendedorRepository = configuracaoEmpreendedorRepository;
    }

    public ConfiguracaoEmpreendedor buscarConfiguracao() {
        ConfiguracaoEmpreendedor configuracao = configuracaoEmpreendedorRepository.buscarConfiguracao();
        if (configuracao == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Configuracao de atendimento nao encontrada.");
        }
        return configuracao;
    }

    public ConfiguracaoEmpreendedor salvarConfiguracao(String horaInicio, String horaFinal, String intervaloAtendimento,
                                                       String telefoneWhatszap, Long idEmpreendedor) {
        if (isBlank(horaInicio) || isBlank(horaFinal) || isBlank(intervaloAtendimento) || isBlank(telefoneWhatszap)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preencha todos os campos da configuracao.");
        }
        if (idEmpreendedor == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessao de administrador invalida. Faca login novamente.");
        }
        String telefoneNumeros = telefoneWhatszap.replaceAll("\\D", "");
        if (telefoneNumeros.length() != 10 && telefoneNumeros.length() != 11) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um telefone com DDD e 10 ou 11 digitos.");
        }
        String telefoneFormatado = "(" + telefoneNumeros.substring(0, 2) + ") "
                + telefoneNumeros.substring(2, telefoneNumeros.length() - 4) + "-"
                + telefoneNumeros.substring(telefoneNumeros.length() - 4);
        return configuracaoEmpreendedorRepository.inserir(
                horaInicio.trim(),
                horaFinal.trim(),
                intervaloAtendimento.trim(),
                telefoneFormatado,
                idEmpreendedor
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
