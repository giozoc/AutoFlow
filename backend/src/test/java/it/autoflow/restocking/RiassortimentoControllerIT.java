package it.autoflow.restocking;

import it.autoflow.authentication.dto.LoginRequestDTO;
import it.autoflow.authentication.service.AuthenticationService;
import it.autoflow.authentication.utils.PasswordHasher;
import it.autoflow.user.entity.AddettoVendite;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.entity.User;
import it.autoflow.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Non è transazionale perché in H2 la creazione di uno schema conferma la transazione. La proprietà
 * dedicata crea un contesto, e quindi un database in memoria, separato da quello degli altri test.
 */
@SpringBootTest(properties = "autoflow.storage.base-path=target/test-storage-riassortimento")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RiassortimentoControllerIT {

    private static final String PASSWORD = "PasswordDiProva2026!";

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository userRepository;
    @Autowired private AuthenticationService authenticationService;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void suggerimenti_soloPerLAmministratoreENellOrdineDellaClassifica() throws Exception {
        richiestaDi(new Cliente(), Ruolo.CLIENTE).andExpect(status().isForbidden());
        richiestaDi(new AddettoVendite(), Ruolo.ADDETTO_VENDITE).andExpect(status().isForbidden());
        String admin = login(new AddettoVendite(), Ruolo.AMMINISTRATORE);

        // Lo scoring non è ancora stato eseguito
        richiesta(admin).andExpect(status().isServiceUnavailable());

        jdbc.execute("CREATE SCHEMA autoflow_analytics");
        jdbc.execute("CREATE TABLE autoflow_analytics.suggerimenti AS SELECT 2 AS \"posizione\", "
                + "'Fiat 500 Benzina' AS \"modello\" UNION ALL SELECT 1, 'Fiat Panda Benzina'");
        // H2 distingue le maiuscole nei nomi tra virgolette, MariaDB no: la colonna calcolata serve all'ordinamento
        jdbc.execute("ALTER TABLE autoflow_analytics.suggerimenti ADD COLUMN posizione INT AS (\"posizione\")");
        richiesta(admin).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].modello").value("Fiat Panda Benzina"));
    }

    private ResultActions richiestaDi(User u, Ruolo ruolo) throws Exception {
        return richiesta(login(u, ruolo));
    }

    private ResultActions richiesta(String token) throws Exception {
        return mvc.perform(get("/api/riassortimento").header("Authorization", token));
    }

    private String login(User u, Ruolo ruolo) {
        u.setUsername(ruolo.name().toLowerCase() + "@example.com");
        u.setPassword(PasswordHasher.hash(PASSWORD));
        u.setRuolo(ruolo);
        userRepository.save(u);
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(u.getUsername());
        dto.setPassword(PASSWORD);
        return "Bearer " + authenticationService.login(dto).getToken();
    }
}
