package br.com.museuia.api.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.museuia.api.dto.ProgressoResponse;
import br.com.museuia.api.model.Eixo;
import br.com.museuia.api.model.Interacao;
import br.com.museuia.api.model.Sessao;
import br.com.museuia.api.model.TipoEvento;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Teste de unidade da função pura que calcula o progresso a partir dos eventos. */
class ProgressoCalculadoraTest {

    private static final UUID ID = UUID.fromString("00000000-0000-4000-8000-0000000000aa");
    private static final Sessao SESSAO = new Sessao(ID, Instant.parse("2026-12-03T10:00:00Z"), "android", "1.0.0");

    @Test
    @DisplayName("Conta acessos, fichas, respostas, acertos e pontos por era")
    void deveResumirOProgressoPorEra() {
        List<Interacao> eventos = List.of(
            evento(TipoEvento.ERA_ACESSADA, 2, null, null),
            evento(TipoEvento.FICHA_ABERTA, 2, null, null),
            evento(TipoEvento.RESPOSTA_ENVIADA, 2, true, 100),
            evento(TipoEvento.RESPOSTA_ENVIADA, 2, false, 0),
            evento(TipoEvento.RESPOSTA_ENVIADA, 2, true, 75),
            evento(TipoEvento.DESAFIO_CONCLUIDO, 2, null, null),
            evento(TipoEvento.ERA_ACESSADA, 3, null, null));

        ProgressoResponse progresso = ProgressoCalculadora.calcular(ID, eventos);

        ProgressoResponse.Periodo era2 = progresso.periodos().get(1);
        assertThat(era2.acessado()).isTrue();
        assertThat(era2.fichasAbertas()).isEqualTo(1);
        assertThat(era2.respostas()).isEqualTo(3);
        assertThat(era2.acertos()).isEqualTo(2);
        assertThat(era2.concluido()).isTrue();

        assertThat(progresso.periodos().get(2).acessado()).isTrue();
        assertThat(progresso.periodos().get(2).concluido()).isFalse();
        assertThat(progresso.periodos().get(0).acessado()).isFalse();

        assertThat(progresso.erasConcluidas()).isEqualTo(1);
        assertThat(progresso.pontuacaoTotal()).isEqualTo(175);
        assertThat(progresso.jogoConcluido()).isFalse();
    }

    @Test
    @DisplayName("Sem eventos, devolve as cinco eras zeradas")
    void deveDevolverEraZeradaSemEventos() {
        ProgressoResponse progresso = ProgressoCalculadora.calcular(ID, List.of());

        assertThat(progresso.periodos()).hasSize(5).allSatisfy(p -> {
            assertThat(p.acessado()).isFalse();
            assertThat(p.respostas()).isZero();
        });
        assertThat(progresso.pontuacaoTotal()).isZero();
    }

    private static Interacao evento(TipoEvento tipo, Integer periodo, Boolean correta, Integer pontos) {
        Instant t = Instant.parse("2026-12-03T10:05:00Z");
        return new Interacao(SESSAO, tipo, "TESTE", periodo, Eixo.IA, null, null, null, correta, pontos, null, t, t);
    }
}
