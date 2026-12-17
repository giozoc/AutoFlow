package it.autoflow.security;

import it.autoflow.authentication.service.AuthenticationService;
import it.autoflow.user.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/** Associa alla richiesta l'utente identificato dal token "Authorization: Bearer ...". */
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationService authenticationService;

    public TokenAuthenticationFilter(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        User user = authenticationService.getUserFromToken(request.getHeader(HttpHeaders.AUTHORIZATION));

        // Chi deve ancora cambiare la password può usare solo gli endpoint pubblici /auth/**
        if (user != null && user.isAttivo() && !user.deveCambiarePassword()) {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(new UsernamePasswordAuthenticationToken(
                    user, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRuolo().name()))));
            SecurityContextHolder.setContext(context);
        }
        chain.doFilter(request, response);
    }
}
