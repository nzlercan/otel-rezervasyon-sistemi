package com.otel.rezervasyon.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 dokumantasyon ve Bearer JWT yetkilendirme yapilandirmasi.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI otelOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Otel Rezervasyon ve Konaklama Yonetim Sistemi API")
                        .description("Oda arama, rezervasyon, check-in/check-out, ek hizmet ve aylik raporlama REST API")
                        .version("v1.0.0")
                        .contact(new Contact().name("Otel Yonetim Ekibi")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Giris (/api/auth/login) sonucunda alinan JWT token degerini giriniz.")));
    }
}
