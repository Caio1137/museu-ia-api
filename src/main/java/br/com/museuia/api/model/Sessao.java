package br.com.museuia.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

// sessão anônima (LGPD). O id pode vir do app para funcionar offline; Persistable evita um SELECT antes do INSERT
@Entity
@Table(name = "sessao")
public class Sessao implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "iniciada_em", nullable = false)
    private Instant iniciadaEm;

    @Column(length = 20)
    private String plataforma;

    @Column(name = "versao_app", length = 20)
    private String versaoApp;

    @Transient
    private boolean nova = true;

    protected Sessao() {
    }

    public Sessao(UUID id, Instant iniciadaEm, String plataforma, String versaoApp) {
        this.id = id;
        this.iniciadaEm = iniciadaEm;
        this.plataforma = plataforma;
        this.versaoApp = versaoApp;
    }

    @PostLoad
    @PostPersist
    void marcarComoPersistida() {
        this.nova = false;
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return nova;
    }

    public Instant getIniciadaEm() {
        return iniciadaEm;
    }

    public String getPlataforma() {
        return plataforma;
    }

    public String getVersaoApp() {
        return versaoApp;
    }
}
