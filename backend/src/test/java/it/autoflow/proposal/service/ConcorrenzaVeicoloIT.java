package it.autoflow.proposal.service;

import it.autoflow.configuration.entity.Configurazione;
import it.autoflow.configuration.repository.ConfigurazioneRepository;
import it.autoflow.proposal.dto.PropostaDTO;
import it.autoflow.proposal.entity.StatoProposta;
import it.autoflow.proposal.repository.PropostaRepository;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.repository.ClienteRepository;
import it.autoflow.vehicle.entity.StatoVeicolo;
import it.autoflow.vehicle.entity.Veicolo;
import it.autoflow.vehicle.repository.VeicoloRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/** Due transazioni sovrapposte sullo stesso veicolo: solo la prima può riservarlo. */
@SpringBootTest
@ActiveProfiles("test")
class ConcorrenzaVeicoloIT {

    @Autowired private PropostaService propostaService;
    @Autowired private PropostaRepository propostaRepository;
    @Autowired private ConfigurazioneRepository configurazioneRepository;
    @Autowired private VeicoloRepository veicoloRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private PlatformTransactionManager transactionManager;

    private Veicolo veicolo;
    private Configurazione prima;
    private Configurazione seconda;

    @BeforeEach
    void dati() {
        veicolo = new Veicolo();
        veicolo.setMarca("Ford");
        veicolo.setModello("Puma");
        veicolo.setPrezzoBase(new BigDecimal("27500.00"));
        veicolo = veicoloRepository.save(veicolo);
        prima = configurazione("prima@example.com");
        seconda = configurazione("seconda@example.com");
    }

    @AfterEach
    void pulizia() {
        propostaRepository.deleteAll();
        configurazioneRepository.deleteAll();
        clienteRepository.deleteAll();
        veicoloRepository.deleteAll();
    }

    private Configurazione configurazione(String email) {
        Cliente c = new Cliente();
        c.setUsername(email);
        c.setPassword("non usata");
        c.setRuolo(Ruolo.CLIENTE);
        c.setAttivo(true);
        Configurazione conf = new Configurazione();
        conf.setCliente(clienteRepository.save(c));
        conf.setVeicolo(veicolo);
        conf.setPrezzoBase(new BigDecimal("27500.00"));
        conf.setPrezzoTotale(new BigDecimal("27500.00"));
        conf.setDataCreazione(LocalDateTime.now());
        return configurazioneRepository.save(conf);
    }

    private PropostaDTO proposta(Configurazione conf, StatoProposta stato) {
        PropostaDTO dto = new PropostaDTO();
        dto.setClienteId(conf.getCliente().getId());
        dto.setConfigurazioneId(conf.getId());
        dto.setPrezzoProposta(conf.getPrezzoTotale());
        dto.setStato(stato);
        return dto;
    }

    /** Legge il veicolo, lascia concludere l'altra transazione e solo dopo prova a modificarlo. */
    private void sovrapponi(Runnable vincente, Runnable perdente) {
        new TransactionTemplate(transactionManager).executeWithoutResult(tx -> {
            assertEquals(StatoVeicolo.DISPONIBILE,
                    veicoloRepository.findById(veicolo.getId()).orElseThrow().getStato());
            CompletableFuture.runAsync(vincente).join();
            perdente.run();
        });
    }

    @Test
    void secondaModificaConcorrenteRifiutata() {
        assertThrows(OptimisticLockingFailureException.class, () -> sovrapponi(
                () -> propostaService.create(proposta(prima, StatoProposta.INVIATA)),
                () -> propostaService.create(proposta(seconda, StatoProposta.INVIATA))));

        assertEquals(1, propostaRepository.count());
        assertEquals(StatoVeicolo.OPZIONATO, veicoloRepository.findById(veicolo.getId()).orElseThrow().getStato());
    }

    @Test
    void dueBozzeInviateInsieme_soloUnaRiservaIlVeicolo() {
        PropostaDTO a = propostaService.create(proposta(prima, StatoProposta.BOZZA));
        PropostaDTO b = propostaService.create(proposta(seconda, StatoProposta.BOZZA));
        a.setStato(StatoProposta.INVIATA);
        b.setStato(StatoProposta.INVIATA);

        assertThrows(OptimisticLockingFailureException.class, () -> sovrapponi(
                () -> propostaService.update(a.getId(), a),
                () -> propostaService.update(b.getId(), b)));

        assertEquals(StatoProposta.INVIATA, propostaRepository.findById(a.getId()).orElseThrow().getStato());
        assertEquals(StatoProposta.BOZZA, propostaRepository.findById(b.getId()).orElseThrow().getStato());
    }
}
