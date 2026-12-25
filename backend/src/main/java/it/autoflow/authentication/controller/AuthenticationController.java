package it.autoflow.authentication.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import it.autoflow.authentication.dto.LoginRequestDTO;
import it.autoflow.authentication.dto.LoginResponseDTO;
import it.autoflow.authentication.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authService;

    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }

    /** Stesso messaggio per e-mail sconosciuta e password errata, per non rivelare quali account esistono. */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> credenzialiNonValide() {
        return Map.of("message", "Credenziali non valide");
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> accountNonAttivo(IllegalStateException e) {
        return Map.of("message", e.getMessage());
    }

    @PostMapping("/logout")
    public boolean logout(@RequestHeader("Authorization") String token) {
        return authService.logout(token);
    }
}