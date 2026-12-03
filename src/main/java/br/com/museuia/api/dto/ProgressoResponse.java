package br.com.museuia.api.dto;

import java.util.List;
import java.util.UUID;

/**
 * Progresso de uma sessão, calculado a partir das interações gravadas.
 *
 * @param erasConcluidas quantas das cinco eras tiveram o desafio concluído
 * @param pontuacaoTotal soma dos pontos das respostas
 * @param jogoConcluido  se o desafio final foi concluído
 */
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
