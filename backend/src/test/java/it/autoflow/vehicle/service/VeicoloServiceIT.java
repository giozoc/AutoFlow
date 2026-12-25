package it.autoflow.vehicle.service;

import it.autoflow.vehicle.entity.StatoVeicolo;
import it.autoflow.vehicle.entity.Veicolo;
import it.autoflow.vehicle.repository.VeicoloRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VeicoloServiceIT {

    @Autowired private VeicoloService veicoloService;
    @Autowired private VeicoloRepository veicoloRepository;

    /** Dalla data di inserimento si ricostruisce lo stock storico: non deve mancare né cambiare. */
    @Test
    void dateDelVeicolo_valorizzateDalSistema() {
        Veicolo dati = new Veicolo();
        dati.setMarca("Ford");
        dati.setModello("Puma");
        dati.setPrezzoBase(new BigDecimal("27500.00"));
        Veicolo v = veicoloService.create(dati);
        LocalDateTime inserimento = v.getDataInserimento();
        assertNotNull(inserimento);
        assertEquals(inserimento, v.getDataUltimoAggiornamento());

        LocalDateTime passato = LocalDateTime.of(2020, 1, 1, 0, 0);
        v.setDataUltimoAggiornamento(passato);
        veicoloService.changeState(v.getId(), StatoVeicolo.NON_VISIBILE);
        veicoloRepository.flush();

        assertEquals(inserimento, v.getDataInserimento());
        assertTrue(v.getDataUltimoAggiornamento().isAfter(passato));
    }
}
