package br.com.museuia.api.service;

import br.com.museuia.api.dto.CriarSessaoRequest;
import br.com.museuia.api.dto.ProgressoResponse;
import br.com.museuia.api.dto.SessaoResponse;
import br.com.museuia.api.exception.RecursoNaoEncontradoException;
import br.com.museuia.api.model.Sessao;
import br.com.museuia.api.repository.InteracaoRepository;
import br.com.museuia.api.repository.SessaoRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessaoService {

    private final SessaoRepository sessaoRepository;
    private final InteracaoRepository interacaoRepository;
    private final Clock clock;

    public SessaoService(SessaoRepository sessaoRepository, InteracaoRepository interacaoRepository, Clock clock) {
        this.sessaoRepository = sessaoRepository;
        this.interacaoRepository = interacaoRepository;
        this.clock = clock;
    }

    // se o id já existe devolve a sessão existente, então reenviar não duplica
    @Transactional
    public ResultadoAbertura abrir(CriarSessaoRequest pedido) {
        Optional<Sessao> existente = Optional.ofNullable(pedido.id()).flatMap(sessaoRepository::findById);
        if (existente.isPresent()) {
            return new ResultadoAbertura(SessaoResponse.de(existente.get()), false);
        }
        UUID id = pedido.id() != null ? pedido.id() : UUID.randomUUID();
        Sessao nova = sessaoRepository.save(new Sessao(id, Instant.now(clock), pedido.plataforma(), pedido.versaoApp()));
        return new ResultadoAbertura(SessaoResponse.de(nova), true);
    }

    @Transactional(readOnly = true)
    public SessaoResponse buscar(UUID id) {
        return sessaoRepository.findById(id)
            .map(SessaoResponse::de)
            .orElseThrow(() -> sessaoNaoEncontrada(id));
    }

    @Transactional(readOnly = true)
    public ProgressoResponse progresso(UUID id) {
        if (!sessaoRepository.existsById(id)) {
            throw sessaoNaoEncontrada(id);
        }
        return ProgressoCalculadora.calcular(id, interacaoRepository.findBySessaoIdOrderByOcorridoEmAsc(id));
    }

    static RecursoNaoEncontradoException sessaoNaoEncontrada(UUID id) {
        return new RecursoNaoEncontradoException("Sessão " + id + " não encontrada");
    }

    public record ResultadoAbertura(SessaoResponse sessao, boolean criada) {
    }
}
