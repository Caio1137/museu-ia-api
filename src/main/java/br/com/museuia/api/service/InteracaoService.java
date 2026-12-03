package br.com.museuia.api.service;

import br.com.museuia.api.dto.InteracaoRequest;
import br.com.museuia.api.dto.InteracaoResponse;
import br.com.museuia.api.exception.RecursoNaoEncontradoException;
import br.com.museuia.api.model.Eixo;
import br.com.museuia.api.model.Interacao;
import br.com.museuia.api.model.Sessao;
import br.com.museuia.api.model.TipoEvento;
import br.com.museuia.api.repository.InteracaoRepository;
import br.com.museuia.api.repository.SessaoRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de registro e consulta das interações do visitante. */
@Service
public class InteracaoService {

    /** Eixo deste jogo; usado quando o app não informa o eixo. */
    static final Eixo EIXO_PADRAO = Eixo.IA;

    private final InteracaoRepository interacaoRepository;
    private final SessaoRepository sessaoRepository;
    private final Clock clock;

    public InteracaoService(InteracaoRepository interacaoRepository, SessaoRepository sessaoRepository, Clock clock) {
        this.interacaoRepository = interacaoRepository;
        this.sessaoRepository = sessaoRepository;
        this.clock = clock;
    }

    /** Grava um evento. A sessão precisa existir; senão, 404. */
    @Transactional
    public InteracaoResponse registrar(InteracaoRequest pedido) {
        Sessao sessao = buscarSessao(pedido.sessaoId());
        Interacao salva = interacaoRepository.save(paraEntidade(pedido, sessao, Instant.now(clock)));
        return InteracaoResponse.de(salva);
    }

    /** Grava vários eventos numa transação só: ou todos entram, ou nenhum. */
    @Transactional
    public List<InteracaoResponse> registrarLote(List<InteracaoRequest> pedidos) {
        Map<UUID, Sessao> sessoes = pedidos.stream()
            .map(InteracaoRequest::sessaoId)
            .distinct()
            .collect(Collectors.toMap(Function.identity(), this::buscarSessao));
        Instant agora = Instant.now(clock);
        List<Interacao> entidades = pedidos.stream()
            .map(p -> paraEntidade(p, sessoes.get(p.sessaoId()), agora))
            .toList();
        return interacaoRepository.saveAll(entidades).stream().map(InteracaoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public InteracaoResponse buscar(Long id) {
        return interacaoRepository.findById(id)
            .map(InteracaoResponse::de)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Interação " + id + " não encontrada"));
    }

    /** Lista as interações mais recentes, com filtros opcionais. */
    @Transactional(readOnly = true)
    public List<InteracaoResponse> listar(UUID sessaoId, TipoEvento tipo, Integer periodo, int limite) {
        Specification<Interacao> filtro = (root, query, cb) -> {
            List<Predicate> condicoes = new ArrayList<>();
            if (sessaoId != null) {
                condicoes.add(cb.equal(root.get("sessao").get("id"), sessaoId));
            }
            if (tipo != null) {
                condicoes.add(cb.equal(root.get("tipoEvento"), tipo));
            }
            if (periodo != null) {
                condicoes.add(cb.equal(root.get("periodo"), periodo));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
        PageRequest pagina = PageRequest.of(0, limite, Sort.by(Sort.Direction.DESC, "recebidoEm", "id"));
        return interacaoRepository.findAll(filtro, pagina).map(InteracaoResponse::de).getContent();
    }

    private Sessao buscarSessao(UUID id) {
        return sessaoRepository.findById(id).orElseThrow(() -> SessaoService.sessaoNaoEncontrada(id));
    }

    private static Interacao paraEntidade(InteracaoRequest p, Sessao sessao, Instant recebidoEm) {
        return new Interacao(
            sessao,
            p.tipoEvento(),
            p.tela().trim(),
            p.periodo(),
            p.eixo() != null ? p.eixo() : EIXO_PADRAO,
            p.conteudoId(),
            p.desafioId(),
            p.resposta(),
            p.correta(),
            p.pontuacao(),
            p.duracaoMs(),
            p.ocorridoEm(),
            recebidoEm);
    }
}
