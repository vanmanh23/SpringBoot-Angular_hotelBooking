package com.stayhotel.common.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * Shared OpenAPI metadata for every servlet service: title from {@code spring.application.name}, a
 * relative server URL so "Try it out" calls go to whichever host serves the UI (normally the gateway),
 * and a JWT bearer scheme applied globally (public endpoints simply ignore the header).
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(OpenAPI.class)
public class OpenApiAutoConfiguration {

    public static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    @ConditionalOnMissingBean
    public OpenAPI stayHotelOpenApi(@Value("${spring.application.name:service}") String applicationName) {
        return new OpenAPI()
                .info(new Info()
                        .title("Stay Hotel - " + applicationName)
                        .version("v1")
                        .description("""
                                REST API of `%s`. Authenticate with `POST /api/v1/auth/login` (auth-service), \
                                copy `accessToken` from the response, then click **Authorize** and paste it."""
                                .formatted(applicationName)))
                .addServersItem(new Server().url("/").description("Same origin (API gateway)"))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
