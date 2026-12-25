package it.autoflow.security;

import java.math.BigDecimal;
import it.autoflow.authentication.dto.LoginRequestDTO;
import it.autoflow.authentication.service.AuthenticationService;
import it.autoflow.authentication.utils.PasswordHasher;
import it.autoflow.commons.registro.Operazione;
import it.autoflow.commons.registro.OperazioneRepository;
import it.autoflow.configuration.entity.Configurazione;
import it.autoflow.configuration.repository.ConfigurazioneRepository;
import it.autoflow.proposal.entity.StatoProposta;
import it.autoflow.proposal.repository.PropostaRepository;
import it.autoflow.proposal.service.PropostaService;
import it.autoflow.user.entity.AddettoVendite;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.entity.User;
import it.autoflow.user.repository.UserRepository;
import it.autoflow.vehicle.entity.StatoVeicolo;
import it.autoflow.vehicle.entity.TransizioneStato;
import it.autoflow.vehicle.entity.Veicolo;
import it.autoflow.vehicle.repository.VeicoloRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verifica gli endpoint con i filtri di sicurezza attivi e l'intero flusso dalla proposta alla fattura. */
@SpringBootTest(properties = "autoflow.storage.base-path=target/test-storage")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SicurezzaEFlussoVenditaIT {

    private static final String PASSWORD = "AutoFlow2025!";

    @Autowired private MockMvc mvc;
    @Autowired private UserRepository userRepository;
    @Autowired private VeicoloRepository veicoloRepository;
    @Autowired private ConfigurazioneRepository configurazioneRepository;
    @Autowired private PropostaRepository propostaRepository;
    @Autowired private AuthenticationService authenticationService;

    @Autowired private PropostaService propostaService;
    @Autowired private OperazioneRepository operazioneRepository;
    @Autowired private EntityManager em;

    private Cliente anna;
    private Cliente bruno;
    private AddettoVendite addetto;
    private AddettoVendite admin;
    private Veicolo veicolo;
    private Configurazione configurazione;

    @BeforeEach
    void dati() {
        anna = utente(new Cliente(), "anna@example.com", Ruolo.CLIENTE);
        bruno = utente(new Cliente(), "bruno@example.com", Ruolo.CLIENTE);
        addetto = utente(new AddettoVendite(), "addetto@example.com", Ruolo.ADDETTO_VENDITE);
        admin = utente(new AddettoVendite(), "admin@example.com", Ruolo.AMMINISTRATORE);

        veicolo = new Veicolo();
        veicolo.setMarca("Fiat");
        veicolo.setModello("Panda");
        veicolo.setPrezzoBase(new BigDecimal("17000.00"));
        veicolo = veicoloRepository.save(veicolo);

        configurazione = new Configurazione();
        configurazione.setCliente(anna);
        configurazione.setVeicolo(veicolo);
        configurazione.setPrezzoBase(new BigDecimal("17000.00"));
        configurazione.setPrezzoTotale(new BigDecimal("18300.00"));
        configurazione.setDataCreazione(LocalDateTime.now());
        configurazione = configurazioneRepository.save(configurazione);
    }

    private <T extends User> T utente(T u, String email, Ruolo ruolo) {
        u.setUsername(email);
        u.setPassword(PasswordHasher.hash(PASSWORD));
        u.setRuolo(ruolo);
        u.setAttivo(true);
        return userRepository.save(u);
    }

    private String login(User u) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(u.getUsername());
        dto.setPassword(PASSWORD);
        return "Bearer " + authenticationService.login(dto).getToken();
    }

    private ResultActions come(User u, MockHttpServletRequestBuilder richiesta) throws Exception {
        return mvc.perform(richiesta.header("Authorization", login(u)));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder r, String corpo) {
        return r.contentType(MediaType.APPLICATION_JSON).content(corpo);
    }

    private String proposta(String stato, double prezzo) {
        return """
                {"clienteId": %d, "configurazioneId": %d, "prezzoProposta": %s, "stato": "%s"}
                """.formatted(anna.getId(), configurazione.getId(), prezzo, stato);
    }

    private Long creaPropostaDiAnna() throws Exception {
        come(anna, json(post("/api/proposte"), proposta("INVIATA", 18_300.0))).andExpect(status().isCreated());
        return propostaRepository.findByCliente_Id(anna.getId()).getFirst().getId();
    }

    @Test
    void senzaToken_soloEndpointPubblici() throws Exception {
        mvc.perform(get("/api/proposte")).andExpect(status().isUnauthorized());
        mvc.perform(get("/clienti")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/proposte").header("Authorization", "Bearer inventato"))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/showroom/search"), "{}")).andExpect(status().isOk());
    }

    @Test
    void ruoli_rispettatiSugliEndpoint() throws Exception {
        come(anna, get("/clienti")).andExpect(status().isForbidden());
        come(anna, get("/api/fatture")).andExpect(status().isForbidden());
        come(anna, get("/api/statistics/dashboard")).andExpect(status().isForbidden());
        come(anna, post("/veicoli/{id}/stato", veicolo.getId()).param("stato", "VENDUTO"))
                .andExpect(status().isForbidden());
        come(addetto, get("/api/statistics/dashboard")).andExpect(status().isOk());
        come(addetto, post("/staff/{id}/toggle-active", admin.getId())).andExpect(status().isForbidden());
        come(admin, post("/staff/{id}/toggle-active", addetto.getId())).andExpect(status().isOk());
    }

    @Test
    void cliente_nonVedeIDatiDiAltri() throws Exception {
        Long id = creaPropostaDiAnna();
        come(bruno, get("/api/proposte/{id}", id)).andExpect(status().isForbidden());
        come(bruno, get("/clienti/{id}", anna.getId())).andExpect(status().isForbidden());
        come(bruno, get("/api/configurazioni/{id}", configurazione.getId())).andExpect(status().isForbidden());
        come(bruno, get("/api/fatture/cliente/{id}", anna.getId())).andExpect(status().isForbidden());
        come(bruno, json(put("/api/proposte/{id}", id), proposta("COMPLETATA", 1.0)))
                .andExpect(status().isForbidden());
        come(bruno, get("/api/proposte")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        come(anna, get("/api/proposte")).andExpect(jsonPath("$.length()").value(1));

        // Le note interne sono visibili al personale, non al cliente
        propostaRepository.findById(id).orElseThrow().setNoteInterne("Riservata");
        come(addetto, get("/api/proposte/{id}", id)).andExpect(jsonPath("$.noteInterne").value("Riservata"));
        come(anna, get("/api/proposte/{id}", id)).andExpect(jsonPath("$.noteInterne").isEmpty());
        come(anna, get("/api/proposte")).andExpect(jsonPath("$[0].noteInterne").isEmpty());
        come(anna, get("/api/proposte/cliente/{id}", anna.getId())).andExpect(jsonPath("$[0].noteInterne").isEmpty());
        come(anna, json(put("/api/proposte/{id}", id), proposta("RIFIUTATA", 1.0)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.noteInterne").isEmpty());
        assertEquals("Riservata", propostaRepository.findById(id).orElseThrow().getNoteInterne());
    }

    @Test
    void addetto_nonPuoPromuoversiAmministratore() throws Exception {
        String corpo = """
                {"nome":"A","cognome":"B","matricola":"1","email":"addetto@example.com","telefono":"3331112222",
                 "attivo":true,"ruolo":"AMMINISTRATORE"}
                """;
        come(addetto, json(put("/staff/{id}", addetto.getId()), corpo)).andExpect(status().isOk());
        assertEquals(Ruolo.ADDETTO_VENDITE, userRepository.findById(addetto.getId()).orElseThrow().getRuolo());
        come(addetto, json(put("/staff/{id}", admin.getId()), corpo)).andExpect(status().isForbidden());
    }

    @Test
    void flussoCompleto_dallaPropostaAllaFattura() throws Exception {
        // Il prezzo inviato dal client viene ignorato: vale quello della configurazione
        come(anna, json(post("/api/proposte"), proposta("COMPLETATA", 1.0)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stato").value("INVIATA"))
                .andExpect(jsonPath("$.prezzoProposta").value(18_300.0));
        Long id = propostaRepository.findByCliente_Id(anna.getId()).getFirst().getId();
        assertEquals(StatoVeicolo.OPZIONATO, veicolo.getStato());

        come(addetto, json(put("/api/proposte/{id}", id), proposta("ACCETTATA", 18_300.0)))
                .andExpect(status().isOk());
        come(anna, json(put("/api/proposte/{id}", id), proposta("COMPLETATA", 1.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prezzoProposta").value(18_300.0));
        assertEquals(StatoVeicolo.VENDUTO, veicolo.getStato());

        come(anna, post("/api/fatture/da-proposta/{id}", id)).andExpect(status().isForbidden());
        come(addetto, post("/api/fatture/da-proposta/{id}", id))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importoTotale").value(18_300.0))
                .andExpect(jsonPath("$.imponibile").value(15_000.0))
                .andExpect(jsonPath("$.iva").value(3_300.0));
    }

    @Test
    void rifiuto_liberaIlVeicolo() throws Exception {
        Long id = creaPropostaDiAnna();
        assertEquals(StatoVeicolo.OPZIONATO, veicolo.getStato());
        come(anna, json(put("/api/proposte/{id}", id), proposta("RIFIUTATA", 1.0))).andExpect(status().isOk());
        assertEquals(StatoVeicolo.DISPONIBILE, veicolo.getStato());
    }

    @Test
    void transizioneNonPrevista_rifiutata() throws Exception {
        Long id = creaPropostaDiAnna();
        // il cliente non può confermare una proposta che l'addetto non ha ancora accettato
        assertThrows(jakarta.servlet.ServletException.class,
                () -> come(anna, json(put("/api/proposte/{id}", id), proposta("COMPLETATA", 1.0))));
        assertEquals(StatoProposta.INVIATA, propostaRepository.findById(id).orElseThrow().getStato());
    }

    @Test
    void logout_invalidaIlToken() throws Exception {
        String token = login(anna);
        mvc.perform(get("/api/proposte").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(post("/auth/logout").header("Authorization", token)).andExpect(content().string("true"));
        mvc.perform(get("/api/proposte").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void accountDisattivato_perdeSubitoLAccesso() throws Exception {
        String token = login(addetto);
        addetto.setAttivo(false);
        mvc.perform(get("/clienti").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void passwordNonValida_rifiutataDaOgniEndpoint() throws Exception {
        String addettoJson = """
                {"nome":"A","cognome":"B","matricola":"1","email":"nuovo@example.com","telefono":"3331112222",
                 "attivo":true,"ruolo":"ADDETTO_VENDITE","password":"%s"}
                """;
        String clienteJson = """
                {"nome":"Carla","cognome":"Neri","email":"carla@example.com","password":"%s","telefono":"3331112222",
                 "indirizzo":"Via Esempio 1","codiceFiscale":"NRECRL90A41H703X","dataNascita":"1990-01-01"}
                """;
        String token = "{\"token\":\"inventato\",\"nuovaPassword\":\"%s\"}";
        for (String password : new String[]{"Abcdefg123456!", "a".repeat(73)}) {
            mvc.perform(json(post("/auth/register/cliente"), clienteJson.formatted(password)))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
            mvc.perform(json(post("/auth/password/reset-confirm"), token.formatted(password)))
                    .andExpect(status().isBadRequest());
            mvc.perform(json(post("/auth/password/first-change"), token.formatted(password)))
                    .andExpect(status().isBadRequest());
            come(admin, json(post("/staff"), addettoJson.formatted(password))).andExpect(status().isBadRequest());
            come(admin, json(put("/staff/{id}", addetto.getId()), addettoJson.formatted(password)))
                    .andExpect(status().isBadRequest());
        }
        assertTrue(userRepository.findByUsername("carla@example.com").isEmpty());
        mvc.perform(json(post("/auth/register/cliente"), clienteJson.formatted("Abcdefg1234567!")))
                .andExpect(status().is2xxSuccessful());
        assertTrue(userRepository.findByUsername("carla@example.com").isPresent());
    }

    @Test
    void statoDelVeicolo_aManoSoloTraDisponibileENonVisibile() throws Exception {
        cambiaStato("NON_VISIBILE").andExpect(status().isOk());
        cambiaStato("DISPONIBILE").andExpect(status().isOk());
        cambiaStato("OPZIONATO").andExpect(status().isConflict());
        cambiaStato("VENDUTO").andExpect(status().isConflict());
        come(addetto, json(post("/veicoli"), veicoloJson("VENDUTO"))).andExpect(status().isConflict());

        for (StatoVeicolo gestito : new StatoVeicolo[]{StatoVeicolo.OPZIONATO, StatoVeicolo.VENDUTO}) {
            veicolo.setStato(gestito);
            cambiaStato("DISPONIBILE").andExpect(status().isConflict()).andExpect(jsonPath("$.message").isNotEmpty());
            come(addetto, json(put("/veicoli/{id}", veicolo.getId()), veicoloJson("DISPONIBILE")))
                    .andExpect(status().isConflict());
            assertEquals(gestito, veicolo.getStato());
            // Gli altri dati restano modificabili se lo stato non cambia
            come(addetto, json(put("/veicoli/{id}", veicolo.getId()), veicoloJson(gestito.name())))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.prezzoBase").value(16_500.0));
        }
    }

    private ResultActions cambiaStato(String stato) throws Exception {
        return come(addetto, post("/veicoli/{id}/stato", veicolo.getId()).param("stato", stato));
    }

    private static String veicoloJson(String stato) {
        return """
                {"marca":"Fiat","modello":"Panda","anno":2024,"prezzoBase":16500.00,"stato":"%s","visibileAlPubblico":true}
                """.formatted(stato);
    }

    @Test
    void erroriPrevisti_rispostaConMessaggio() throws Exception {
        String credenziali = "{\"email\":\"%s\",\"password\":\"%s\"}";
        for (String corpo : new String[]{
                credenziali.formatted("anna@example.com", "PasswordSbagliata!"),
                credenziali.formatted("sconosciuta@example.com", PASSWORD)}) {
            mvc.perform(json(post("/auth/login"), corpo)).andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Credenziali non valide"));
        }
        come(anna, json(put("/clienti/{id}", anna.getId()), "{\"nome\":\"C\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Nome troppo corto"));
    }

    @Test
    void storicoDegliStati_registraOgniTransizione() throws Exception {
        Long id = creaPropostaDiAnna();
        come(anna, json(put("/api/proposte/{id}", id), proposta("RIFIUTATA", 1.0))).andExpect(status().isOk());
        em.flush();
        em.clear();

        List<StatoVeicolo> stati = veicoloRepository.findById(veicolo.getId()).orElseThrow().getStorico().stream()
                .sorted(java.util.Comparator.comparing(TransizioneStato::getData))
                .map(TransizioneStato::getStato).toList();
        assertEquals(List.of(StatoVeicolo.DISPONIBILE, StatoVeicolo.OPZIONATO, StatoVeicolo.DISPONIBILE), stati);
        mvc.perform(json(post("/showroom/search"), "{}")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists()).andExpect(jsonPath("$[0].storico").doesNotExist());
    }

    @Test
    void registroOperazioni_salvaChiHaFattoCheCosa() throws Exception {
        Long id = creaPropostaDiAnna();
        come(anna, get("/api/proposte/{id}", id)).andExpect(status().isOk());
        mvc.perform(json(post("/showroom/search"), "{}")).andExpect(status().isOk());
        assertThrows(jakarta.servlet.ServletException.class,
                () -> come(anna, json(put("/api/proposte/{id}", id), proposta("COMPLETATA", 1.0))));
        mvc.perform(json(post("/auth/password/reset-request"), "{\"email\":\"anna@example.com\"}"));

        List<Operazione> diAnna = operazioneRepository.findByUtenteOrderById("anna@example.com");
        assertEquals(2, diAnna.size()); // letture e ricerche non sono registrate
        assertEquals("POST /api/proposte 201", descrizione(diAnna.get(0)));
        assertEquals("PUT /api/proposte/" + id + " 500", descrizione(diAnna.get(1)));
        assertEquals(1, operazioneRepository.findByUtenteOrderById("anonimo").size());
    }

    private static String descrizione(Operazione o) {
        return o.getMetodo() + " " + o.getPercorso() + " " + o.getEsito();
    }

    @Test
    void preventivoPdf_scaricabileSoloDalProprioCliente() throws Exception {
        Long id = creaPropostaDiAnna();
        byte[] pdf = come(anna, get("/api/proposte/{id}/pdf", id)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();
        assertEquals("%PDF", new String(pdf, 0, 4));
        come(addetto, get("/api/proposte/{id}/pdf", id)).andExpect(status().isOk());
        come(bruno, get("/api/proposte/{id}/pdf", id)).andExpect(status().isForbidden());
    }

    @Test
    void propostaScaduta_chiusaAutomaticamente() throws Exception {
        Long id = creaPropostaDiAnna();
        LocalDateTime scadenza = propostaRepository.findById(id).orElseThrow().getDataScadenza();
        assertTrue(scadenza.isAfter(LocalDateTime.now().plusDays(29)));

        propostaService.chiudiProposteScadute();
        assertEquals(StatoProposta.INVIATA, propostaRepository.findById(id).orElseThrow().getStato());

        propostaRepository.findById(id).orElseThrow().setDataScadenza(LocalDateTime.now().minusDays(1));
        propostaService.chiudiProposteScadute();
        assertEquals(StatoProposta.SCADUTA, propostaRepository.findById(id).orElseThrow().getStato());
        assertEquals(StatoVeicolo.DISPONIBILE, veicolo.getStato());
    }

    /** H2 non produce questo errore: è la forma con cui MariaDB segnala il conflitto sul veicolo. */
    @Test
    void conflittoRilevatoDaMariaDB_trattatoComeModificaConcorrente() {
        var gestore = new it.autoflow.commons.errori.GestoreErrori();
        var conflitto = new org.springframework.jdbc.UncategorizedSQLException(
                "update", null, new java.sql.SQLException("Record has changed since last read", "HY000", 1020));
        var altro = new org.springframework.jdbc.UncategorizedSQLException(
                "update", null, new java.sql.SQLException("Altro errore", "HY000", 1105));
        assertTrue(gestore.modificaConcorrente(conflitto).get("message").contains("appena modificato"));
        assertThrows(org.springframework.dao.DataAccessException.class, () -> gestore.modificaConcorrente(altro));
    }
}
