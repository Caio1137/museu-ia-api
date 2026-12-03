package br.com.museuia.api.dto;

import java.time.Instant;
import java.util.List;

/** Formato único de erro devolvido pela API, sempre em português. */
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
