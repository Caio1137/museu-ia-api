package br.com.museuia.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Uma interação do visitante com o jogo. É a linha que o Analytics consulta depois:
 * quem (sessão), o quê (tipo de evento, conteúdo, desafio, resposta), onde (tela, período, eixo)
 * e quando (no aparelho e no servidor).
 *
 * <p>A entidade é imutável depois de criada: não há setters, só o construtor e getters.
 */
@Entity
@Table(name = "interacao", indexes = {
    @Index(name = "idx_interacao_sessao", columnList = "sessao_id"),
    @Index(name = "idx_interacao_tipo_periodo", columnList = "tipo_evento, periodo")
})
public class Interacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sessao_id", nullable = false)
    private Sessao sessao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 30)
    private TipoEvento tipoEvento;

    /** Tela ou fase onde a interação aconteceu, por exemplo ERA_2_QUIZ. */
    @Column(nullable = false, length = 80)
    private String tela;

    /** Período histórico de 1 a 5; nulo em telas que não pertencem a uma era. */
    private Integer periodo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Eixo eixo;

    @Column(name = "conteudo_id", length = 100)
    private String conteudoId;

    @Column(name = "desafio_id", length = 100)
    private String desafioId;

    @Column(length = 2000)
    private String resposta;

    private Boolean correta;

    private Integer pontuacao;

    @Column(name = "duracao_ms")
    private Long duracaoMs;

    /** Data e hora no aparelho do visitante. */
    @Column(name = "ocorrido_em", nullable = false)
    private Instant ocorridoEm;

    /** Data e hora em que a API recebeu o evento. */
    @Column(name = "recebido_em", nullable = false)
    private Instant recebidoEm;

    /** Construtor exigido pela JPA. */
    protected Interacao() {
    }

    @SuppressWarnings("java:S107") // muitos parâmetros: é o registro completo de um evento
    public Interacao(Sessao sessao, TipoEvento tipoEvento, String tela, Integer periodo, Eixo eixo,
                     String conteudoId, String desafioId, String resposta, Boolean correta,
                     Integer pontuacao, Long duracaoMs, Instant ocorridoEm, Instant recebidoEm) {
        this.sessao = sessao;
        this.tipoEvento = tipoEvento;
        this.tela = tela;
        this.periodo = periodo;
        this.eixo = eixo;
        this.conteudoId = conteudoId;
        this.desafioId = desafioId;
        this.resposta = resposta;
        this.correta = correta;
        this.pontuacao = pontuacao;
        this.duracaoMs = duracaoMs;
        this.ocorridoEm = ocorridoEm;
        this.recebidoEm = recebidoEm;
    }

    public Long getId() {
        return id;
    }

    public Sessao getSessao() {
        return sessao;
    }

    public TipoEvento getTipoEvento() {
        return tipoEvento;
    }

    public String getTela() {
        return tela;
    }

    public Integer getPeriodo() {
        return periodo;
    }

    public Eixo getEixo() {
        return eixo;
    }

    public String getConteudoId() {
        return conteudoId;
    }

    public String getDesafioId() {
        return desafioId;
    }

    public String getResposta() {
        return resposta;
    }

    public Boolean getCorreta() {
        return correta;
    }

    public Integer getPontuacao() {
        return pontuacao;
    }

    public Long getDuracaoMs() {
        return duracaoMs;
    }

    public Instant getOcorridoEm() {
        return ocorridoEm;
    }

    public Instant getRecebidoEm() {
        return recebidoEm;
    }
}
