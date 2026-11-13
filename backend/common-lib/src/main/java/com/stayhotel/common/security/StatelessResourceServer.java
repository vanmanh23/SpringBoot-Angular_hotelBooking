package com.stayhotel.common.security;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

/**
 * Baseline for every business service: stateless, bearer-JWT only, uniform 401/403 bodies,
 * health endpoints and API docs (OpenAPI spec + Swagger UI) public. Each service then declares its own
 * authorization rules; matchers added here are evaluated first.
 */
public final class StatelessResourceServer {

    public static final String[] PUBLIC_ACTUATOR = {"/actuator/health", "/actuator/health/**", "/actuator/info"};

    /** OpenAPI spec and Swagger UI. Disable in production with {@code SWAGGER_ENABLED=false}. */
    public static final String[] PUBLIC_API_DOCS = {"/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"};

    private StatelessResourceServer() {
    }

    public static HttpSecurity apply(HttpSecurity http, ApiErrorAuthenticationEntryPoint entryPoint,
                                     ApiErrorAccessDeniedHandler deniedHandler) throws Exception {
        return http
                // No cookies are used for authentication on these endpoints (Authorization header only), so CSRF is not applicable.
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler))
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint).accessDeniedHandler(deniedHandler))
                .authorizeHttpRequests(auth -> auth.requestMatchers(PUBLIC_API_DOCS).permitAll());
    }
}
