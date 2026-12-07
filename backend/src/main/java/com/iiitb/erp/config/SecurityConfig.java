package com.iiitb.erp.config;

import com.iiitb.erp.security.ErpOidcUserService;
import com.iiitb.erp.security.JsonSecurityHandlers;
import com.iiitb.erp.security.Roles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * URL rules (first match wins) + @PreAuthorize on controllers = defence in depth.
 * Login state lives in the server-side HttpSession; the browser only holds the JSESSIONID cookie.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ErpOidcUserService oidcUserService)
            throws Exception {
        http
                // Session cookie + same-origin Vite proxy; the API only reads data.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        .requestMatchers("/api/placement-history", "/api/placement-history/**").hasRole(Roles.ADMIN)
                        .requestMatchers("/api/organisations/*/history").hasRole(Roles.ADMIN)
                        .requestMatchers("/api/me/placement").hasRole(Roles.USER)
                        .requestMatchers("/api/**").hasAnyRole(Roles.ADMIN, Roles.USER)
                        .anyRequest().authenticated())

                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(u -> u.oidcUserService(oidcUserService))
                        .defaultSuccessUrl(frontendUrl + "/", true)
                        .failureHandler((req, res, ex) -> {
                            String code = (ex instanceof OAuth2AuthenticationException o)
                                    ? o.getError().getErrorCode() : "login_failed";
                            res.sendRedirect(frontendUrl + "/login?error=" + code);
                        }))

                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK)))

                // /api/** never redirects to Google: it answers 401 / 403 JSON instead
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                JsonSecurityHandlers.unauthorized(),
                                PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                        .accessDeniedHandler(JsonSecurityHandlers.forbidden()));

        return http.build();
    }
}
