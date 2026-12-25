package it.autoflow.commons.errori;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.Map;

/** Traduce gli errori previsti in risposte HTTP con un messaggio leggibile dal frontend. */
@RestControllerAdvice
public class GestoreErrori {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> datiNonValidi(MethodArgumentNotValidException e) {
        return Map.of("message", e.getBindingResult().getAllErrors().getFirst().getDefaultMessage());
    }

    /** MariaDB: "Record has changed since last read", il conflitto rilevato prima del campo di versione. */
    private static final int MARIADB_RECORD_MODIFICATO = 1020;

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> modificaConcorrente(DataAccessException e) {
        boolean conflitto = e instanceof ConcurrencyFailureException
                || e.getMostSpecificCause() instanceof SQLException sql
                && sql.getErrorCode() == MARIADB_RECORD_MODIFICATO;
        if (!conflitto) {
            throw e; // altri errori del database: gestione predefinita
        }
        return Map.of("message", "Il veicolo è stato appena modificato. Aggiorna la pagina e riprova.");
    }

    @ExceptionHandler({StatoVeicoloNonModificabileException.class, ConfigurazioneNonModificabileException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> nonModificabile(IllegalStateException e) {
        return Map.of("message", e.getMessage());
    }
}
