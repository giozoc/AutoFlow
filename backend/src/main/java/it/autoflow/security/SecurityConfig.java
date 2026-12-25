package it.autoflow.security;

import it.autoflow.authentication.service.AuthenticationService;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private static final String CLIENTE = "CLIENTE";
    private static final String ADDETTO = "ADDETTO_VENDITE";
    private static final String ADMIN = "AMMINISTRATORE";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationService authenticationService) throws Exception {
        http
                // CSRF non necessario: il token viaggia nell'header Authorization, non in un cookie
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        // --- Pubblico ---
                        .requestMatchers("/auth/**", "/showroom/**", "/veicoli/showroom", "/api/health").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        // --- Personale: gestione riservata all'amministratore ---
                        .requestMatchers(HttpMethod.GET, "/staff/**").hasAnyRole(ADDETTO, ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/staff/*").hasAnyRole(ADDETTO, ADMIN)
                        .requestMatchers("/staff/**").hasRole(ADMIN)

                        // --- Operazioni del cliente sui propri dati (proprietà verificata nei controller) ---
                        .requestMatchers(HttpMethod.GET, "/clienti/*", "/veicoli", "/veicoli/*", "/api/optional/**",
                                "/api/configurazioni/**", "/api/proposte", "/api/proposte/*",
                                "/api/proposte/cliente/*", "/api/proposte/*/pdf", "/api/fatture/*", "/api/fatture/*/pdf",
                                "/api/fatture/cliente/*").hasAnyRole(CLIENTE, ADDETTO, ADMIN)
                        .requestMatchers(HttpMethod.POST, "/api/configurazioni", "/api/proposte")
                                .hasAnyRole(CLIENTE, ADDETTO, ADMIN)
                        .requestMatchers(HttpMethod.PUT, "/clienti/*", "/api/configurazioni/*", "/api/proposte/*")
                                .hasAnyRole(CLIENTE, ADDETTO, ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/api/configurazioni/*")
                                .hasAnyRole(CLIENTE, ADDETTO, ADMIN)

                        // --- Suggerimenti di riassortimento: riservati all'amministratore ---
                        .requestMatchers("/api/riassortimento").hasRole(ADMIN)

                        // --- Tutto il resto: personale della concessionaria ---
                        .anyRequest().hasAnyRole(ADDETTO, ADMIN)
                )
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new TokenAuthenticationFilter(authenticationService),
                        UsernamePasswordAuthenticationFilter.class)
                .formLogin(login -> login.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
