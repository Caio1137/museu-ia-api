package br.com.museuia.api.dto;

import br.com.museuia.api.model.Eixo;
import br.com.museuia.api.model.TipoEvento;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

/**
 * Evento enviado pelo app. As anotações de Bean Validation garantem que só dados
 * consistentes cheguem ao banco; se algo estiver errado, a API responde 400 com a lista de campos.
 */
public record InteracaoRequest(
    @NotNull(message = "é obrigatório") UUID sessaoId,
    @NotNull(message = "é obrigatório") TipoEvento tipoEvento,
    @NotBlank(message = "é obrigatório") @Size(max = 80, message = "deve ter no máximo 80 caracteres") String tela,
    @Min(value = 1, message = "deve estar entre 1 e 5") @Max(value = 5, message = "deve estar entre 1 e 5") Integer periodo,
    Eixo eixo,
    @Size(max = 100, message = "deve ter no máximo 100 caracteres") String conteudoId,
    @Size(max = 100, message = "deve ter no máximo 100 caracteres") String desafioId,
    @Size(max = 2000, message = "deve ter no máximo 2000 caracteres") String resposta,
    Boolean correta,
    @PositiveOrZero(message = "não pode ser negativa") Integer pontuacao,
    @PositiveOrZero(message = "não pode ser negativa") Long duracaoMs,
    @NotNull(message = "é obrigatório") Instant ocorridoEm
) {

    /** Regra de negócio: entrar numa era sempre informa qual era. */
    @JsonIgnore
    @AssertTrue(message = "ERA_ACESSADA precisa informar o período")
    public boolean isPeriodoInformadoQuandoNecessario() {
        return tipoEvento != TipoEvento.ERA_ACESSADA || periodo != null;
    }

    /** Regra de negócio: toda resposta diz se estava certa, para calcular a taxa de acerto. */
    @JsonIgnore
    @AssertTrue(message = "RESPOSTA_ENVIADA precisa informar se a resposta está correta")
    public boolean isResultadoInformadoQuandoNecessario() {
        return tipoEvento != TipoEvento.RESPOSTA_ENVIADA || correta != null;
    }
}
