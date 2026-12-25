package it.autoflow.vehicle.service;

import it.autoflow.vehicle.dto.VeicoloDTO;
import it.autoflow.vehicle.entity.StatoVeicolo;
import it.autoflow.vehicle.entity.Veicolo;
import it.autoflow.vehicle.repository.VeicoloRepository;
import it.autoflow.commons.errori.StatoVeicoloNonModificabileException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class VeicoloServiceImpl implements VeicoloService {

    /** Gli altri stati (OPZIONATO e VENDUTO) cambiano solo insieme alla proposta. */
    private static final Set<StatoVeicolo> STATI_MANUALI =
            EnumSet.of(StatoVeicolo.DISPONIBILE, StatoVeicolo.NON_VISIBILE);

    private final VeicoloRepository veicoloRepository;

    @Override
    public Veicolo create(Veicolo entity) {
        entity.setId(null);
        if (entity.getStato() == null) {
            entity.setStato(StatoVeicolo.DISPONIBILE);
        }
        if (!STATI_MANUALI.contains(entity.getStato())) {
            throw new StatoVeicoloNonModificabileException();
        }
        return veicoloRepository.save(entity);
    }

    @Override
    public Veicolo getById(Long id) {
        return veicoloRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Veicolo update(Long id, Veicolo dati) {
        Veicolo v = veicoloRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Veicolo non trovato con id: " + id));
        cambiaStatoManuale(v, dati.getStato());
        v.setMarca(dati.getMarca());
        v.setModello(dati.getModello());
        v.setAnno(dati.getAnno());
        v.setTarga(dati.getTarga());
        v.setVin(dati.getVin());
        v.setPrezzoBase(dati.getPrezzoBase());
        v.setChilometraggio(dati.getChilometraggio());
        v.setAlimentazione(dati.getAlimentazione());
        v.setCambio(dati.getCambio());
        v.setColoreEsterno(dati.getColoreEsterno());
        v.setVisibileAlPubblico(dati.isVisibileAlPubblico());
        return veicoloRepository.save(v);
    }

    @Override
    public boolean delete(Long id) {
        if (!veicoloRepository.existsById(id)) return false;
        veicoloRepository.deleteById(id);
        return true;
    }

    @Override
    public List<Veicolo> findAll() {
        return veicoloRepository.findAll();
    }

    @Override
    @Transactional
    public Veicolo changeState(Long veicoloId, StatoVeicolo nuovoStato) {
        Veicolo v = getById(veicoloId);
        if (v == null) return null;
        cambiaStatoManuale(v, nuovoStato);
        return veicoloRepository.save(v);
    }

    private static void cambiaStatoManuale(Veicolo v, StatoVeicolo nuovo) {
        if (nuovo == null || nuovo == v.getStato()) {
            return;
        }
        if (!STATI_MANUALI.contains(v.getStato()) || !STATI_MANUALI.contains(nuovo)) {
            throw new StatoVeicoloNonModificabileException();
        }
        v.setStato(nuovo);
    }


    @Override
    public Veicolo duplicate(Long veicoloId) {
        Veicolo originale = getById(veicoloId);
        if (originale == null) return null;

        Veicolo nuovo = new Veicolo();
        nuovo.setMarca(originale.getMarca());
        nuovo.setModello(originale.getModello());
        nuovo.setAnno(originale.getAnno());
        nuovo.setPrezzoBase(originale.getPrezzoBase());
        nuovo.setChilometraggio(originale.getChilometraggio());
        nuovo.setAlimentazione(originale.getAlimentazione());
        nuovo.setCambio(originale.getCambio());
        nuovo.setColoreEsterno(originale.getColoreEsterno());
        nuovo.setStato(StatoVeicolo.DISPONIBILE);
        nuovo.setVisibileAlPubblico(originale.isVisibileAlPubblico());

        // NON duplicare targa e VIN
        nuovo.setTarga(null);
        nuovo.setVin(null);

        return veicoloRepository.save(nuovo);
    }

    @Override
    public boolean checkUnicitaTargaVin(String targa, String vin) {
        return !veicoloRepository.existsByTargaOrVin(targa, vin);
    }

    @Override
    public List<VeicoloDTO> listShowroom() {
        return veicoloRepository
                .findByVisibileAlPubblicoTrueAndStato(StatoVeicolo.DISPONIBILE)
                .stream()
                .map(this::toDto)
                .toList();
    }


    private VeicoloDTO toDto(Veicolo v) {
        VeicoloDTO dto = new VeicoloDTO();
        dto.setId(v.getId());
        dto.setMarca(v.getMarca());
        dto.setModello(v.getModello());
        dto.setAnno(v.getAnno());
        dto.setTarga(v.getTarga());
        dto.setVin(v.getVin());
        dto.setPrezzoBase(v.getPrezzoBase());
        dto.setChilometraggio(v.getChilometraggio());
        dto.setAlimentazione(v.getAlimentazione());
        dto.setCambio(v.getCambio());
        dto.setColoreEsterno(v.getColoreEsterno());
        dto.setStato(v.getStato());
        dto.setVisibileAlPubblico(v.isVisibileAlPubblico());
        return dto;
    }
}