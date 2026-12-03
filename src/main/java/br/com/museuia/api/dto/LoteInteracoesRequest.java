package br.com.museuia.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Vários eventos de uma vez: o app usa para reenviar o que ficou guardado sem conexão. */
public record LoteInteracoesRequest(
    @NotEmpty(message = "deve ter ao menos um evento")
    @Size(max = 100, message = "deve ter no máximo 100 eventos por lote")
    List<@Valid @NotNull(message = "não pode ser nulo") InteracaoRequest> interacoes
) {
}
