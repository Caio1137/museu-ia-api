package br.com.museuia.api.dto;

import java.util.List;
import java.util.UUID;

public record ProgressoResponse(
    UUID sessaoId,
    int erasConcluidas,
    int pontuacaoTotal,
    boolean jogoConcluido,
    List<Periodo> periodos
) {

    public record Periodo(
        int periodo,
        boolean acessado,
        long fichasAbertas,
        long respostas,
        long acertos,
        boolean concluido
    ) {
    }
}
