package br.com.museuia.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.museuia.api.dto.InteracaoRequest;
import br.com.museuia.api.dto.InteracaoResponse;
import br.com.museuia.api.exception.RecursoNaoEncontradoException;
import br.com.museuia.api.model.Eixo;
import br.com.museuia.api.model.Interacao;
import br.com.museuia.api.model.Sessao;
import br.com.museuia.api.model.TipoEvento;
import br.com.museuia.api.repository.InteracaoRepository;
import br.com.museuia.api.repository.SessaoRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes de UNIDADE do InteracaoService.
 *
 * <p>Os repositórios são substituídos por dublês (mocks do Mockito) e o relógio é fixo.
 * Assim testamos só a regra de negócio do serviço, sem banco de dados, sem Spring e sem rede,
 * e o teste roda em milissegundos com resultado sempre igual.
 *
 * <p>Cada teste segue o padrão Preparar (Arrange), Agir (Act) e Verificar (Assert).
 */
@ExtendWith(MockitoExtension.class)
class InteracaoServiceTest {

    private static final UUID SESSAO_ID = UUID.fromString("8f3c2a10-5b7e-4c1d-9a2f-000000000001");
    private static final Instant AGORA_NO_SERVIDOR = Instant.parse("2026-12-03T14:22:10Z");
    private static final Instant AGORA_NO_APARELHO = Instant.parse("2026-12-03T14:22:05Z");

    @Mock
    private InteracaoRepository interacaoRepository;

    @Mock
    private SessaoRepository sessaoRepository;

    private InteracaoService service;

    @BeforeEach
    void prepararServico() {
        Clock relogioFixo = Clock.fixed(AGORA_NO_SERVIDOR, ZoneOffset.UTC);
        service = new InteracaoService(interacaoRepository, sessaoRepository, relogioFixo);
    }

    @Test
    @DisplayName("Recusa a interação quando a sessão não existe e não grava nada no banco")
    void deveRecusarInteracaoDeSessaoInexistente() {
        // Preparar: o repositório não encontra a sessão
        when(sessaoRepository.findById(SESSAO_ID)).thenReturn(Optional.empty());

        // Agir + Verificar: o serviço lança a exceção que vira HTTP 404
        assertThatThrownBy(() -> service.registrar(respostaDoQuiz(SESSAO_ID)))
            .isInstanceOf(RecursoNaoEncontradoException.class)
            .hasMessageContaining(SESSAO_ID.toString());

        // Verificar: nenhuma linha foi gravada
        verify(interacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Grava a interação com o horário do servidor e o eixo IA quando o app não informa o eixo")
    void deveGravarComHorarioDoServidorEEixoPadrao() {
        // Preparar: a sessão existe e o save devolve a própria entidade recebida
        Sessao sessao = new Sessao(SESSAO_ID, AGORA_NO_SERVIDOR.minusSeconds(300), "web", "1.0.0");
        when(sessaoRepository.findById(SESSAO_ID)).thenReturn(Optional.of(sessao));
        when(interacaoRepository.save(any(Interacao.class))).thenAnswer(chamada -> chamada.getArgument(0));

        // Agir
        InteracaoResponse resposta = service.registrar(respostaDoQuiz(SESSAO_ID));

        // Verificar: capturamos exatamente o que foi enviado ao repositório
        ArgumentCaptor<Interacao> captor = ArgumentCaptor.forClass(Interacao.class);
        verify(interacaoRepository).save(captor.capture());
        Interacao gravada = captor.getValue();

        assertThat(gravada.getSessao()).isSameAs(sessao);
        assertThat(gravada.getRecebidoEm()).isEqualTo(AGORA_NO_SERVIDOR);
        assertThat(gravada.getOcorridoEm()).isEqualTo(AGORA_NO_APARELHO);
        assertThat(gravada.getEixo()).isEqualTo(Eixo.IA);
        assertThat(resposta.correta()).isTrue();
        assertThat(resposta.pontuacao()).isEqualTo(100);
    }

    /** Uma resposta certa no quiz da era 2, sem eixo informado. */
    private static InteracaoRequest respostaDoQuiz(UUID sessaoId) {
        return new InteracaoRequest(
            sessaoId, TipoEvento.RESPOSTA_ENVIADA, "ERA_2_QUIZ", 2, null,
            "era2-p1", "era2-quiz", "0", true, 100, 4_200L, AGORA_NO_APARELHO);
    }
}
