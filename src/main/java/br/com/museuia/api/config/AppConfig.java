package br.com.museuia.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    private final String[] origensPermitidas;

    public AppConfig(@Value("${museu.cors.origens}") String[] origensPermitidas) {
        this.origensPermitidas = origensPermitidas;
    }

    /** Relógio injetável: em produção é o do sistema; nos testes, um relógio fixo. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /** Libera o app web (Expo) a chamar a API a partir de outra porta. */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOriginPatterns(origensPermitidas)
            .allowedMethods("GET", "POST", "OPTIONS")
            .allowedHeaders("*")
            .maxAge(3600);
    }

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI().info(new Info()
            .title("Museu IA - API de Interações")
            .version("0.1.0")
            .description("Registra as interações do visitante no jogo do eixo Inteligência Artificial "
                + "do Museu Interativo da Computação, para uso futuro em Analytics."));
    }
}
