package it.autoflow.configuration.service;

import java.math.BigDecimal;
import it.autoflow.commons.errori.ConfigurazioneNonModificabileException;
import it.autoflow.configuration.dto.ConfigurazioneDTO;
import it.autoflow.configuration.entity.Configurazione;
import it.autoflow.configuration.entity.OptionalAccessorio;
import it.autoflow.configuration.repository.ConfigurazioneRepository;
import it.autoflow.configuration.repository.OptionalAccessorioRepository;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.repository.ClienteRepository;
import it.autoflow.vehicle.entity.Veicolo;
import it.autoflow.vehicle.repository.VeicoloRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConfigurazioneServiceImpl implements ConfigurazioneService {

    private final ConfigurazioneRepository configurazioneRepository;
    private final OptionalAccessorioRepository optionalAccessorioRepository;
    private final ClienteRepository clienteRepository;
    private final VeicoloRepository veicoloRepository;
    private final UsoConfigurazione usoConfigurazione;

    @Override
    public ConfigurazioneDTO creaConfigurazione(ConfigurazioneDTO dto) {
        Configurazione configurazione = new Configurazione();

        // Cliente
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente non trovato con id: " + dto.getClienteId()));
        configurazione.setCliente(cliente);

        // Veicolo
        Veicolo veicolo = veicoloRepository.findById(dto.getVeicoloId())
                .orElseThrow(() -> new EntityNotFoundException("Veicolo non trovato con id: " + dto.getVeicoloId()));
        configurazione.setVeicolo(veicolo);

        // Prezzo base dal veicolo
        BigDecimal prezzoBase = veicolo.getPrezzoBase();
        if (prezzoBase == null) {
            prezzoBase = BigDecimal.ZERO;
        }
        configurazione.setPrezzoBase(prezzoBase);

        // Optional
        Set<OptionalAccessorio> opzionali = new HashSet<>();
        BigDecimal totaleOptional = BigDecimal.ZERO;

        if (dto.getOptionalIds() != null && !dto.getOptionalIds().isEmpty()) {
            opzionali = new HashSet<>(optionalAccessorioRepository.findAllById(dto.getOptionalIds()));

            for (OptionalAccessorio opt : opzionali) {
                if (opt.getPrezzo() != null) {
                    totaleOptional = totaleOptional.add(opt.getPrezzo());
                }
            }

            configurazione.setOptional(opzionali);
        }

        // Prezzo totale = base + optional
        BigDecimal prezzoTotale = prezzoBase.add(totaleOptional);
        configurazione.setPrezzoTotale(prezzoTotale);

        // Data creazione
        configurazione.setDataCreazione(
                dto.getDataCreazione() != null ? dto.getDataCreazione() : LocalDateTime.now()
        );
        configurazione.setUltimaModifica(LocalDateTime.now());

        configurazione.setNote(dto.getNote());

        Configurazione saved = configurazioneRepository.save(configurazione);
        return toDto(saved);
    }

    @Override
    public ConfigurazioneDTO getById(Long id) {
        Configurazione configurazione = configurazioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Configurazione non trovata con id: " + id));
        return toDto(configurazione);
    }

    @Override
    public List<ConfigurazioneDTO> getAll() {
        return configurazioneRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ConfigurazioneDTO update(Long id, ConfigurazioneDTO dto) {
        Configurazione configurazione = configurazioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Configurazione non trovata con id: " + id));
        verificaModificabile(id);

        // Cliente
        if (dto.getClienteId() != null &&
                (configurazione.getCliente() == null ||
                        !dto.getClienteId().equals(configurazione.getCliente().getId()))) {

            Cliente cliente = clienteRepository.findById(dto.getClienteId())
                    .orElseThrow(() -> new EntityNotFoundException("Cliente non trovato con id: " + dto.getClienteId()));
            configurazione.setCliente(cliente);
        }

        // Veicolo
        if (dto.getVeicoloId() != null &&
                (configurazione.getVeicolo() == null ||
                        !dto.getVeicoloId().equals(configurazione.getVeicolo().getId()))) {

            Veicolo veicolo = veicoloRepository.findById(dto.getVeicoloId())
                    .orElseThrow(() -> new EntityNotFoundException("Veicolo non trovato con id: " + dto.getVeicoloId()));
            configurazione.setVeicolo(veicolo);
            configurazione.setPrezzoBase(veicolo.getPrezzoBase() != null ? veicolo.getPrezzoBase() : BigDecimal.ZERO);
        }

        // Optional
        Set<OptionalAccessorio> opzionali = new HashSet<>();
        BigDecimal totaleOptional = BigDecimal.ZERO;

        if (dto.getOptionalIds() != null) {
            opzionali = new HashSet<>(optionalAccessorioRepository.findAllById(dto.getOptionalIds()));
            for (OptionalAccessorio opt : opzionali) {
                if (opt.getPrezzo() != null) {
                    totaleOptional = totaleOptional.add(opt.getPrezzo());
                }
            }
            configurazione.setOptional(opzionali);
        }

        // Prezzo base (se non è già settato, prendo da veicolo)
        BigDecimal prezzoBase = configurazione.getPrezzoBase();
        if (prezzoBase == null) {
            if (configurazione.getVeicolo() != null && configurazione.getVeicolo().getPrezzoBase() != null) {
                prezzoBase = configurazione.getVeicolo().getPrezzoBase();
            } else {
                prezzoBase = BigDecimal.ZERO;
            }
            configurazione.setPrezzoBase(prezzoBase);
        }

        // Prezzo totale
        BigDecimal prezzoTotale = prezzoBase.add(totaleOptional);
        configurazione.setPrezzoTotale(prezzoTotale);

        // Data + note
        if (dto.getDataCreazione() != null) {
            configurazione.setDataCreazione(dto.getDataCreazione());
        }
        configurazione.setNote(dto.getNote());

        configurazione.setUltimaModifica(LocalDateTime.now());

        Configurazione updated = configurazioneRepository.save(configurazione);
        return toDto(updated);
    }

    @Override
    public void delete(Long id) {
        if (!configurazioneRepository.existsById(id)) {
            throw new EntityNotFoundException("Configurazione non trovata con id: " + id);
        }
        verificaModificabile(id);
        configurazioneRepository.deleteById(id);
    }

    /** Dopo l'invio della proposta la configurazione deve continuare a descrivere il veicolo trattato. */
    private void verificaModificabile(Long id) {
        if (usoConfigurazione.inPropostaInviata(id)) {
            throw new ConfigurazioneNonModificabileException();
        }
    }

    // -------------------- MAPPING --------------------

    private ConfigurazioneDTO toDto(Configurazione entity) {
        ConfigurazioneDTO dto = new ConfigurazioneDTO();

        dto.setId(entity.getId());
        dto.setClienteId(entity.getCliente() != null ? entity.getCliente().getId() : null);
        dto.setVeicoloId(entity.getVeicolo() != null ? entity.getVeicolo().getId() : null);
        dto.setPrezzoBase(entity.getPrezzoBase());
        dto.setPrezzoTotale(entity.getPrezzoTotale());
        dto.setDataCreazione(entity.getDataCreazione());
        dto.setNote(entity.getNote());

        if (entity.getOptional() != null) {
            dto.setOptionalIds(
                    entity.getOptional().stream()
                            .map(OptionalAccessorio::getId)
                            .collect(Collectors.toSet())
            );
        }

        return dto;
    }
}