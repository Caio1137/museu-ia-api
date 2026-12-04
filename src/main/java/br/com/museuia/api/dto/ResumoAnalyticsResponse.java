package br.com.museuia.api.dto;

import br.com.museuia.api.model.TipoEvento;
import java.util.List;
import java.util.Map;

public record ResumoAnalyticsResponse(
    long totalSessoes,
    long totalInteracoes,
    Map<TipoEvento, Long> eventosPorTipo,
    List<Periodo> periodos,
    List<Desafio> desafios
) {

    public record Periodo(int periodo, long acessos, long respostas, long acertos, double taxaAcerto) {
    }

    public record Desafio(String desafioId, long respostas, long acertos, double taxaAcerto) {
    }
}
