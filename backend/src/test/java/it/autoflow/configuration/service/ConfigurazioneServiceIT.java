package it.autoflow.configuration.service;

import it.autoflow.commons.errori.ConfigurazioneNonModificabileException;
import it.autoflow.configuration.dto.ConfigurazioneDTO;
import it.autoflow.configuration.entity.Configurazione;
import it.autoflow.configuration.repository.ConfigurazioneRepository;
import it.autoflow.proposal.dto.PropostaDTO;
import it.autoflow.proposal.entity.StatoProposta;
import it.autoflow.proposal.service.PropostaService;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.repository.ClienteRepository;
import it.autoflow.vehicle.entity.Veicolo;
import it.autoflow.vehicle.repository.VeicoloRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** La catena fattura-proposta-configurazione-veicolo non deve cambiare dopo l'invio della proposta. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ConfigurazioneServiceIT {

    @Autowired private ConfigurazioneService configurazioneService;
    @Autowired private ConfigurazioneRepository configurazioneRepository;
    @Autowired private PropostaService propostaService;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private VeicoloRepository veicoloRepository;

    private Veicolo altroVeicolo;
    private ConfigurazioneDTO configurazione;

    @BeforeEach
    void dati() {
        Cliente cliente = new Cliente();
        cliente.setUsername("cliente@example.com");
        cliente.setPassword("non usata");
        cliente.setRuolo(Ruolo.CLIENTE);
        cliente.setAttivo(true);
        cliente = clienteRepository.save(cliente);
        altroVeicolo = veicolo("Kuga");

        ConfigurazioneDTO dto = new ConfigurazioneDTO();
        dto.setClienteId(cliente.getId());
        dto.setVeicoloId(veicolo("Puma").getId());
        configurazione = configurazioneService.creaConfigurazione(dto);
    }

    private Veicolo veicolo(String modello) {
        Veicolo v = new Veicolo();
        v.setMarca("Ford");
        v.setModello(modello);
        v.setPrezzoBase(new BigDecimal("27500.00"));
        return veicoloRepository.save(v);
    }

    private void creaProposta(StatoProposta stato) {
        PropostaDTO dto = new PropostaDTO();
        dto.setClienteId(configurazione.getClienteId());
        dto.setConfigurazioneId(configurazione.getId());
        dto.setPrezzoProposta(configurazione.getPrezzoTotale());
        dto.setStato(stato);
        propostaService.create(dto);
    }

    @Test
    void conPropostaInBozza_siModificaESiRegistraLaData() {
        creaProposta(StatoProposta.BOZZA);
        Configurazione salvata = configurazioneRepository.findById(configurazione.getId()).orElseThrow();
        assertNotNull(salvata.getUltimaModifica());
        LocalDateTime passato = LocalDateTime.of(2020, 1, 1, 0, 0);
        salvata.setUltimaModifica(passato);

        configurazione.setVeicoloId(altroVeicolo.getId());
        configurazioneService.update(configurazione.getId(), configurazione);

        assertEquals(altroVeicolo.getId(), salvata.getVeicolo().getId());
        assertTrue(salvata.getUltimaModifica().isAfter(passato));
    }

    @Test
    void conPropostaInviata_nonSiModificaNeSiElimina() {
        Long veicoloTrattato = configurazione.getVeicoloId();
        creaProposta(StatoProposta.INVIATA);

        configurazione.setVeicoloId(altroVeicolo.getId());
        assertThrows(ConfigurazioneNonModificabileException.class,
                () -> configurazioneService.update(configurazione.getId(), configurazione));
        assertThrows(ConfigurazioneNonModificabileException.class,
                () -> configurazioneService.delete(configurazione.getId()));

        assertEquals(veicoloTrattato, configurazioneRepository.findById(configurazione.getId())
                .orElseThrow().getVeicolo().getId());
    }
}
