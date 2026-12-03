package br.com.museuia.api.dto;

import jakarta.validation.constraints.Size;
import java.util.UUID;

/**
 * Pedido para abrir uma sessão. Todos os campos são opcionais.
 *
 * @param id         identificador gerado pelo app (permite registrar eventos offline); se ausente, a API gera
 * @param plataforma web, android ou ios
 * @param versaoApp  versão do app que abriu a sessão
 */
public record CriarSessaoRequest(
    UUID id,
    @Size(max = 20, message = "deve ter no máximo 20 caracteres") String plataforma,
    @Size(max = 20, message = "deve ter no máximo 20 caracteres") String versaoApp
) {
    public static CriarSessaoRequest vazio() {
        return new CriarSessaoRequest(null, null, null);
    }
}
