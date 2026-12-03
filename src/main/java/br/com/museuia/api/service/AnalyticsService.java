package br.com.museuia.api.service;

import br.com.museuia.api.dto.ResumoAnalyticsResponse;
import br.com.museuia.api.model.TipoEvento;
import br.com.museuia.api.repository.InteracaoRepository;
import br.com.museuia.api.repository.InteracaoRepository.ContagemPorPeriodo;
import br.com.museuia.api.repository.SessaoRepository;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Consultas agregadas para o painel do professor e para a demonstração. */
@Service
public class AnalyticsService {

    private final InteracaoRepository interacaoRepository;
    private final SessaoRepository sessaoRepository;

    public AnalyticsService(InteracaoRepository interacaoRepository, SessaoRepository sessaoRepository) {
        this.interacaoRepository = interacaoRepository;
        this.sessaoRepository = sessaoRepository;
    }

    @Transactional(readOnly = true)
    public ResumoAnalyticsResponse resumo() {
        Map<TipoEvento, Long> porTipo = new EnumMap<>(TipoEvento.class);
        Arrays.stream(TipoEvento.values()).forEach(t -> porTipo.put(t, 0L));
        interacaoRepository.contarPorTipo().forEach(c -> porTipo.put(c.getTipoEvento(), c.getTotal()));

        Map<Integer, Long> acessos = porPeriodo(interacaoRepository.contarPorPeriodo(TipoEvento.ERA_ACESSADA));
        Map<Integer, Long> respostas = porPeriodo(interacaoRepository.contarPorPeriodo(TipoEvento.RESPOSTA_ENVIADA));
        Map<Integer, Long> acertos = porPeriodo(interacaoRepository.contarAcertosPorPeriodo(TipoEvento.RESPOSTA_ENVIADA));

        List<ResumoAnalyticsResponse.Periodo> periodos = IntStream.rangeClosed(1, ProgressoCalculadora.TOTAL_PERIODOS)
            .mapToObj(p -> {
                long r = respostas.getOrDefault(p, 0L);
                long a = acertos.getOrDefault(p, 0L);
                return new ResumoAnalyticsResponse.Periodo(p, acessos.getOrDefault(p, 0L), r, a, taxa(a, r));
            })
            .toList();

        List<ResumoAnalyticsResponse.Desafio> desafios = interacaoRepository
            .contarRespostasPorDesafio(TipoEvento.RESPOSTA_ENVIADA).stream()
            .map(c -> new ResumoAnalyticsResponse.Desafio(
                c.getDesafioId(), c.getRespostas(), c.getAcertos(), taxa(c.getAcertos(), c.getRespostas())))
            .toList();

        long totalInteracoes = porTipo.values().stream().mapToLong(Long::longValue).sum();
        return new ResumoAnalyticsResponse(sessaoRepository.count(), totalInteracoes, porTipo, periodos, desafios);
    }

    private static Map<Integer, Long> porPeriodo(List<ContagemPorPeriodo> contagens) {
        return contagens.stream().collect(Collectors.toMap(ContagemPorPeriodo::getPeriodo, ContagemPorPeriodo::getTotal));
    }

    /** Percentual com uma casa decimal; 0 quando ainda não há respostas. */
    static double taxa(long acertos, long respostas) {
        return respostas == 0 ? 0.0 : Math.round(acertos * 1000.0 / respostas) / 10.0;
    }
}
