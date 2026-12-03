package br.com.museuia.api.controller;

import br.com.museuia.api.dto.ResumoAnalyticsResponse;
import br.com.museuia.api.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics", description = "Indicadores agregados de uso")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/resumo")
    @Operation(summary = "Eventos por tipo, acessos e acertos por era e taxa de acerto por desafio")
    public ResumoAnalyticsResponse resumo() {
        return analyticsService.resumo();
    }
}
