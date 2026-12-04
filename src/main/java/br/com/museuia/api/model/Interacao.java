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

    @Column(nullable = false, length = 80)
    private String tela;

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

    @Column(name = "ocorrido_em", nullable = false)
    private Instant ocorridoEm;

    @Column(name = "recebido_em", nullable = false)
    private Instant recebidoEm;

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
