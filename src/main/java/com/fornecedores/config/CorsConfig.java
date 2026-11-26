package com.fornecedores.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Permite que as telas da pasta {@code telas/} consumam a API tanto quando são
 * servidas pelo Spring Boot (mesma origem) quanto quando são abertas
 * diretamente no navegador (origem {@code file://}).
 *
 * <p>Necessário para conectar o front (Etapa 1) ao back-end e ao banco sem
 * reescrever as telas.</p>
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
