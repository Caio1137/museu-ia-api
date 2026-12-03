package br.com.museuia.api.service;

import br.com.museuia.api.dto.ProgressoResponse;
import br.com.museuia.api.model.Interacao;
import br.com.museuia.api.model.TipoEvento;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * Calcula o progresso de uma sessão a partir das suas interações.
 *
 * <p>É uma função pura (programação funcional): recebe uma lista, não altera nada e devolve
 * sempre o mesmo resultado para a mesma entrada. Por isso é fácil de testar sem banco.
 */
public final class ProgressoCalculadora {

    public static final int TOTAL_PERIODOS = 5;

    private ProgressoCalculadora() {
    }

    public static ProgressoResponse calcular(UUID sessaoId, List<Interacao> interacoes) {
        List<ProgressoResponse.Periodo> periodos = IntStream.rangeClosed(1, TOTAL_PERIODOS)
            .mapToObj(p -> resumirPeriodo(p, interacoes))
            .toList();

        int erasConcluidas = (int) periodos.stream().filter(ProgressoResponse.Periodo::concluido).count();

        int pontuacaoTotal = interacoes.stream()
            .filter(doTipo(TipoEvento.RESPOSTA_ENVIADA))
            .map(Interacao::getPontuacao)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();

        boolean jogoConcluido = interacoes.stream().anyMatch(doTipo(TipoEvento.JOGO_CONCLUIDO));

        return new ProgressoResponse(sessaoId, erasConcluidas, pontuacaoTotal, jogoConcluido, periodos);
    }

    private static ProgressoResponse.Periodo resumirPeriodo(int periodo, List<Interacao> interacoes) {
        List<Interacao> doPeriodo = interacoes.stream()
            .filter(i -> Objects.equals(i.getPeriodo(), periodo))
            .toList();

        boolean acessado = doPeriodo.stream().anyMatch(doTipo(TipoEvento.ERA_ACESSADA));
        long fichas = doPeriodo.stream().filter(doTipo(TipoEvento.FICHA_ABERTA)).count();
        long respostas = doPeriodo.stream().filter(doTipo(TipoEvento.RESPOSTA_ENVIADA)).count();
        long acertos = doPeriodo.stream()
            .filter(doTipo(TipoEvento.RESPOSTA_ENVIADA))
            .filter(i -> Boolean.TRUE.equals(i.getCorreta()))
            .count();
        boolean concluido = doPeriodo.stream().anyMatch(doTipo(TipoEvento.DESAFIO_CONCLUIDO));

        return new ProgressoResponse.Periodo(periodo, acessado, fichas, respostas, acertos, concluido);
    }

    private static Predicate<Interacao> doTipo(TipoEvento tipo) {
        return i -> i.getTipoEvento() == tipo;
    }
}
