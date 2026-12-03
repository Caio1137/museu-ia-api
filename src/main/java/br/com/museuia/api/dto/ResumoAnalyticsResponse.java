package br.com.museuia.api.dto;

import br.com.museuia.api.model.TipoEvento;
import java.util.List;
import java.util.Map;

/**
 * Visão geral para o painel do professor e para a demonstração: volume de eventos,
 * acessos e acertos por era e taxa de acerto de cada desafio.
 */
public record ResumoAnalyticsResponse(
    long totalSessoes,
    long totalInteracoes,
    Map<TipoEvento, Long> eventosPorTipo,
    List<Periodo> periodos,
    List<Desafio> desafios
) {

    /** @param taxaAcerto percentual de 0 a 100, com uma casa decimal */
    public record Periodo(int periodo, long acessos, long respostas, long acertos, double taxaAcerto) {
    }

    /** @param taxaAcerto percentual de 0 a 100, com uma casa decimal */
    public record Desafio(String desafioId, long respostas, long acertos, double taxaAcerto) {
    }
}
