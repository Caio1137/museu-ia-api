package br.com.museuia.api.controller;

import br.com.museuia.api.dto.InteracaoRequest;
import br.com.museuia.api.dto.InteracaoResponse;
import br.com.museuia.api.dto.LoteInteracoesRequest;
import br.com.museuia.api.model.TipoEvento;
import br.com.museuia.api.service.InteracaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interacoes")
@Tag(name = "Interações", description = "Registro e consulta das ações do visitante")
public class InteracaoController {

    private final InteracaoService interacaoService;

    public InteracaoController(InteracaoService interacaoService) {
        this.interacaoService = interacaoService;
    }

    @PostMapping
    @Operation(summary = "Registra uma interação", description = "201 se gravou, 400 se os dados são inválidos, 404 se a sessão não existe.")
    public ResponseEntity<InteracaoResponse> registrar(@Valid @RequestBody InteracaoRequest pedido) {
        InteracaoResponse salva = interacaoService.registrar(pedido);
        return ResponseEntity.created(URI.create("/api/interacoes/" + salva.id())).body(salva);
    }

    @PostMapping("/lote")
    @Operation(summary = "Registra várias interações de uma vez (fila offline do app)")
    public ResponseEntity<List<InteracaoResponse>> registrarLote(@Valid @RequestBody LoteInteracoesRequest lote) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interacaoService.registrarLote(lote.interacoes()));
    }

    @GetMapping
    @Operation(summary = "Lista as interações mais recentes", description = "Filtros opcionais por sessão, tipo de evento e período.")
    public List<InteracaoResponse> listar(
        @RequestParam(required = false) UUID sessaoId,
        @RequestParam(required = false) TipoEvento tipo,
        @RequestParam(required = false) @Min(value = 1, message = "deve estar entre 1 e 5")
        @Max(value = 5, message = "deve estar entre 1 e 5") Integer periodo,
        @RequestParam(defaultValue = "100") @Min(value = 1, message = "deve estar entre 1 e 500")
        @Max(value = 500, message = "deve estar entre 1 e 500") int limite) {
        return interacaoService.listar(sessaoId, tipo, periodo, limite);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma interação")
    public InteracaoResponse buscar(@PathVariable Long id) {
        return interacaoService.buscar(id);
    }
}
