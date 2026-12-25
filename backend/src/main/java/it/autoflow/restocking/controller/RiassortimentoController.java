package it.autoflow.restocking.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** Suggerimenti di riassortimento calcolati da autoflow-analytics, letti senza modificarli. */
@RestController
@RequiredArgsConstructor
public class RiassortimentoController {

    private final JdbcTemplate jdbc;

    @GetMapping("/api/riassortimento")
    public List<Map<String, Object>> suggerimenti() {
        try {
            return jdbc.queryForList("SELECT * FROM autoflow_analytics.suggerimenti ORDER BY posizione");
        } catch (DataAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Suggerimenti non disponibili: eseguire prima scoring.py", e);
        }
    }
}
