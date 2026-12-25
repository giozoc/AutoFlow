package it.autoflow.commons.registro;

import it.autoflow.user.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Registra ogni richiesta di modifica che raggiunge un controller.
 * Il corpo e i parametri della richiesta non vengono mai salvati: possono contenere password e token.
 */
@Component
@RequiredArgsConstructor
public class RegistroOperazioni implements HandlerInterceptor, WebMvcConfigurer {

    private static final Set<String> MODIFICHE = Set.of("POST", "PUT", "DELETE");
    /** È una ricerca, anche se usa POST. */
    private static final String RICERCA = "/showroom/search";

    private final OperazioneRepository repository;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse res, Object handler, Exception ex) {
        if (!MODIFICHE.contains(req.getMethod()) || RICERCA.equals(req.getRequestURI())) {
            return;
        }
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        String utente = a != null && a.getPrincipal() instanceof User u && u.getUsername() != null
                ? u.getUsername() : "anonimo";
        // Con un'eccezione non gestita lo stato della risposta non è ancora stato impostato
        int esito = ex != null ? HttpStatus.INTERNAL_SERVER_ERROR.value() : res.getStatus();
        repository.save(new Operazione(LocalDateTime.now(), utente, req.getMethod(), req.getRequestURI(), esito));
    }
}
