package br.com.museuia.api.dto;

import br.com.museuia.api.model.Sessao;
import java.time.Instant;
import java.util.UUID;

public record SessaoResponse(UUID id, Instant iniciadaEm, String plataforma, String versaoApp) {

    public static SessaoResponse de(Sessao sessao) {
        return new SessaoResponse(sessao.getId(), sessao.getIniciadaEm(), sessao.getPlataforma(), sessao.getVersaoApp());
    }
}
