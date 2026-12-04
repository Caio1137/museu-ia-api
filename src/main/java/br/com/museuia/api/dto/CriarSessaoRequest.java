package br.com.museuia.api.dto;

import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CriarSessaoRequest(
    UUID id,
    @Size(max = 20, message = "deve ter no máximo 20 caracteres") String plataforma,
    @Size(max = 20, message = "deve ter no máximo 20 caracteres") String versaoApp
) {
    public static CriarSessaoRequest vazio() {
        return new CriarSessaoRequest(null, null, null);
    }
}
