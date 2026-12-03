package br.com.museuia.api.controller;

import br.com.museuia.api.dto.CriarSessaoRequest;
import br.com.museuia.api.dto.ProgressoResponse;
import br.com.museuia.api.dto.SessaoResponse;
import br.com.museuia.api.service.SessaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessoes")
@Tag(name = "Sessões", description = "Sessões anônimas de visitantes")
public class SessaoController {

    private final SessaoService sessaoService;

    public SessaoController(SessaoService sessaoService) {
        this.sessaoService = sessaoService;
    }

    @PostMapping
    @Operation(summary = "Abre uma sessão anônima",
        description = "201 quando cria; 200 quando o id enviado já existe (o app pode reenviar com segurança).")
    public ResponseEntity<SessaoResponse> abrir(@Valid @RequestBody(required = false) CriarSessaoRequest pedido) {
        SessaoService.ResultadoAbertura resultado =
            sessaoService.abrir(pedido != null ? pedido : CriarSessaoRequest.vazio());
        if (resultado.criada()) {
            URI local = URI.create("/api/sessoes/" + resultado.sessao().id());
            return ResponseEntity.created(local).body(resultado.sessao());
        }
        return ResponseEntity.ok(resultado.sessao());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma sessão")
    public SessaoResponse buscar(@PathVariable UUID id) {
        return sessaoService.buscar(id);
    }

    @GetMapping("/{id}/progresso")
    @Operation(summary = "Progresso da sessão por era, calculado a partir das interações gravadas")
    public ProgressoResponse progresso(@PathVariable UUID id) {
        return sessaoService.progresso(id);
    }
}
