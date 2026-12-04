package br.com.museuia.api.dto;

import java.time.Instant;
import java.util.List;

public record ErroResponse(
    Instant timestamp,
    int status,
    String erro,
    String mensagem,
    String caminho,
    List<CampoInvalido> campos
) {

    public record CampoInvalido(String campo, String mensagem) {
    }
}
