package br.com.museuia.api.dto;

import br.com.museuia.api.model.Eixo;
import br.com.museuia.api.model.Interacao;
import br.com.museuia.api.model.TipoEvento;
import java.time.Instant;
import java.util.UUID;

public record InteracaoResponse(
    Long id,
    UUID sessaoId,
    TipoEvento tipoEvento,
    String tela,
    Integer periodo,
    Eixo eixo,
    String conteudoId,
    String desafioId,
    String resposta,
    Boolean correta,
    Integer pontuacao,
    Long duracaoMs,
    Instant ocorridoEm,
    Instant recebidoEm
) {

    public static InteracaoResponse de(Interacao i) {
        return new InteracaoResponse(
            i.getId(), i.getSessao().getId(), i.getTipoEvento(), i.getTela(), i.getPeriodo(), i.getEixo(),
            i.getConteudoId(), i.getDesafioId(), i.getResposta(), i.getCorreta(), i.getPontuacao(),
            i.getDuracaoMs(), i.getOcorridoEm(), i.getRecebidoEm());
    }
}
