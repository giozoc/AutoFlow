package it.autoflow.proposal.service;

import java.math.BigDecimal;
import it.autoflow.authentication.service.NotificaService;
import it.autoflow.configuration.entity.Configurazione;
import it.autoflow.configuration.repository.ConfigurazioneRepository;
import it.autoflow.proposal.dto.PropostaDTO;
import it.autoflow.proposal.entity.Proposta;
import it.autoflow.proposal.entity.StatoProposta;
import it.autoflow.proposal.repository.PropostaRepository;
import it.autoflow.proposal.service.PropostaService;
import it.autoflow.user.entity.AddettoVendite;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.repository.AddettoVenditeRepository;
import it.autoflow.user.repository.ClienteRepository;
import it.autoflow.vehicle.entity.StatoVeicolo;
import it.autoflow.vehicle.entity.Veicolo;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PropostaServiceImpl implements PropostaService {

    private static final Logger log = LoggerFactory.getLogger(PropostaServiceImpl.class);

    /** Validità di una proposta creata senza data di scadenza. */
    private static final int GIORNI_VALIDITA = 30;

    private final PropostaRepository propostaRepository;
    private final ClienteRepository clienteRepository;
    private final AddettoVenditeRepository addettoVenditeRepository;
    private final ConfigurazioneRepository configurazioneRepository;
    private final NotificaService notificaService;

    public PropostaServiceImpl(PropostaRepository propostaRepository,
                               ClienteRepository clienteRepository,
                               AddettoVenditeRepository addettoVenditeRepository,
                               ConfigurazioneRepository configurazioneRepository,
                               NotificaService notificaService) {
        this.propostaRepository = propostaRepository;
        this.clienteRepository = clienteRepository;
        this.addettoVenditeRepository = addettoVenditeRepository;
        this.configurazioneRepository = configurazioneRepository;
        this.notificaService = notificaService;
    }

    @Override
    public List<PropostaDTO> findAll() {
        return propostaRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PropostaDTO findById(Long id) {
        Proposta proposta = propostaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proposta non trovata con id: " + id));
        return toDto(proposta);
    }

    @Override
    public List<PropostaDTO> findByClienteId(Long clienteId) {
        return propostaRepository.findByCliente_Id(clienteId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<PropostaDTO> findByAddettoVenditeId(Long addettoVenditeId) {
        return propostaRepository.findByAddettoVendite_Id(addettoVenditeId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PropostaDTO create(PropostaDTO dto) {
        Proposta proposta = new Proposta();

        // --- TC4_02: Cliente non trovato ---
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente non trovato"));

        // --- TC4_05: Operatore non autorizzato (se specificato) ---
        if (dto.getAddettoVenditeId() != null) {
            AddettoVendite addetto = addettoVenditeRepository.findById(dto.getAddettoVenditeId())
                    .orElseThrow(() -> new IllegalStateException("Operatore non autorizzato"));

            if (!addetto.isAttivo()) {
                throw new IllegalStateException("Operatore non autorizzato");
            }

            proposta.setAddettoVendite(addetto);
        } else {
            // creata dal cliente → nessun addetto ancora assegnato
            proposta.setAddettoVendite(null);
        }

        // --- TC4_03: Configurazione non valida ---
        Configurazione configurazione = configurazioneRepository.findById(dto.getConfigurazioneId())
                .orElseThrow(() -> new IllegalArgumentException("Configurazione non valida"));

        // la configurazione deve appartenere allo stesso cliente
        if (configurazione.getCliente() == null ||
                !configurazione.getCliente().getId().equals(cliente.getId())) {
            throw new IllegalArgumentException("Configurazione non valida");
        }

        // --- TC4_04: Veicolo non disponibile ---
        Veicolo veicolo = configurazione.getVeicolo();
        if (veicolo == null ||
                veicolo.getStato() != StatoVeicolo.DISPONIBILE ||
                !veicolo.isVisibileAlPubblico()) {
            throw new IllegalStateException("Veicolo non disponibile");
        }

        StatoProposta stato = dto.getStato() != null ? dto.getStato() : StatoProposta.INVIATA;
        if (stato != StatoProposta.BOZZA && stato != StatoProposta.INVIATA) {
            throw new IllegalArgumentException("Stato iniziale non valido");
        }

        // se tutti i controlli sono passati, setto cliente+configurazione
        proposta.setCliente(cliente);
        proposta.setConfigurazione(configurazione);

        proposta.setPrezzoProposta(dto.getPrezzoProposta());
        proposta.setStato(stato);
        if (stato.riservaVeicolo()) {
            veicolo.setStato(StatoVeicolo.OPZIONATO);
        }

        // se non arriva la data, imposto oggi
        proposta.setDataCreazione(
                dto.getDataCreazione() != null ? dto.getDataCreazione() : LocalDateTime.now()
        );
        proposta.setDataScadenza(
                dto.getDataScadenza() != null ? dto.getDataScadenza() : LocalDateTime.now().plusDays(GIORNI_VALIDITA)
        );
        proposta.setNoteCliente(dto.getNoteCliente());
        proposta.setNoteInterne(dto.getNoteInterne());

        proposta = propostaRepository.save(proposta);
        return toDto(proposta);
    }

    @Override
    public PropostaDTO update(Long id, PropostaDTO dto) {
        Proposta proposta = propostaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proposta non trovata con id: " + id));

        // Cliente e configurazione identificano la trattativa: per cambiarli si crea una nuova proposta
        if (diverso(dto.getClienteId(), proposta.getCliente().getId())
                || diverso(dto.getConfigurazioneId(), proposta.getConfigurazione().getId())) {
            throw new IllegalArgumentException("Cliente e configurazione della proposta non sono modificabili");
        }
        if (proposta.getStato() == StatoProposta.COMPLETATA
                && prezzoDiverso(dto.getPrezzoProposta(), proposta.getPrezzoProposta())) {
            throw new IllegalStateException("Il prezzo di una proposta completata non è modificabile");
        }

        if (dto.getAddettoVenditeId() != null &&
                (proposta.getAddettoVendite() == null || !proposta.getAddettoVendite().getId().equals(dto.getAddettoVenditeId()))) {
            AddettoVendite addetto = addettoVenditeRepository.findById(dto.getAddettoVenditeId())
                    .orElseThrow(() -> new EntityNotFoundException("Addetto vendite non trovato con id: " + dto.getAddettoVenditeId()));
            proposta.setAddettoVendite(addetto);
        }

        StatoProposta precedente = proposta.getStato();
        proposta.setPrezzoProposta(dto.getPrezzoProposta());
        if (dto.getStato() != null) {
            cambiaStato(proposta, dto.getStato());
        }
        if (dto.getDataScadenza() != null) {
            proposta.setDataScadenza(dto.getDataScadenza());
        }
        proposta.setNoteCliente(dto.getNoteCliente());
        proposta.setNoteInterne(dto.getNoteInterne());

        proposta = propostaRepository.save(proposta);
        if (proposta.getStato() != precedente) {
            notificaCliente(proposta);
        }
        return toDto(proposta);
    }

    @Override
    @Scheduled(cron = "0 0 1 * * *")
    public void chiudiProposteScadute() {
        propostaRepository.findByStatoInAndDataScadenzaBefore(
                        List.of(StatoProposta.INVIATA, StatoProposta.ACCETTATA), LocalDateTime.now())
                .forEach(p -> cambiaStato(p, StatoProposta.SCADUTA));
    }

    @Override
    public void delete(Long id) {
        Proposta proposta = propostaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proposta non trovata con id: " + id));
        if (proposta.getStato().riservaVeicolo()) {
            liberaVeicolo(proposta);
        }
        propostaRepository.delete(proposta);
    }

    @Override
    public PropostaDTO createDaCliente(PropostaDTO dto) {
        Configurazione configurazione = configurazioneRepository.findById(dto.getConfigurazioneId())
                .orElseThrow(() -> new IllegalArgumentException("Configurazione non valida"));
        dto.setAddettoVenditeId(null);
        dto.setStato(StatoProposta.INVIATA);
        dto.setPrezzoProposta(configurazione.getPrezzoTotale());
        dto.setDataCreazione(null);
        dto.setNoteInterne(null);
        return create(dto);
    }

    @Override
    public PropostaDTO rispondi(Long id, StatoProposta risposta) {
        if (risposta != StatoProposta.COMPLETATA && risposta != StatoProposta.RIFIUTATA) {
            throw new IllegalArgumentException("Il cliente può solo confermare o rifiutare la proposta");
        }
        Proposta proposta = propostaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Proposta non trovata con id: " + id));
        cambiaStato(proposta, risposta);
        return toDto(propostaRepository.save(proposta));
    }

    // -------- stato della proposta e del veicolo --------

    /** Aggiorna insieme proposta e veicolo, nella stessa transazione. */
    private void cambiaStato(Proposta proposta, StatoProposta nuovo) {
        StatoProposta attuale = proposta.getStato();
        if (attuale == nuovo) {
            return;
        }
        if (!attuale.puoPassareA(nuovo)) {
            throw new IllegalStateException("Transizione non consentita: " + attuale + " -> " + nuovo);
        }

        Veicolo veicolo = proposta.getConfigurazione().getVeicolo();
        if (nuovo == StatoProposta.COMPLETATA) {
            veicolo.setStato(StatoVeicolo.VENDUTO);
        } else if (nuovo.riservaVeicolo() && !attuale.riservaVeicolo()) {
            if (veicolo.getStato() != StatoVeicolo.DISPONIBILE) {
                throw new IllegalStateException("Veicolo non disponibile");
            }
            veicolo.setStato(StatoVeicolo.OPZIONATO);
        } else if (attuale.riservaVeicolo() && !nuovo.riservaVeicolo()) {
            liberaVeicolo(proposta);
        }
        proposta.setStato(nuovo);
    }

    /** Un problema di posta non deve annullare la modifica della proposta. */
    private void notificaCliente(Proposta proposta) {
        try {
            notificaService.inviaStatoProposta(proposta.getCliente().getEmail(), proposta.getId(),
                    proposta.getStato().name());
        } catch (RuntimeException e) {
            log.error("Notifica non inviata per la proposta {}", proposta.getId(), e);
        }
    }

    private void liberaVeicolo(Proposta proposta) {
        Veicolo veicolo = proposta.getConfigurazione().getVeicolo();
        if (veicolo.getStato() == StatoVeicolo.OPZIONATO) {
            veicolo.setStato(StatoVeicolo.DISPONIBILE);
        }
    }

    /** compareTo e non equals: 100.0 e 100.00 sono lo stesso prezzo. */
    private static boolean prezzoDiverso(BigDecimal ricevuto, BigDecimal attuale) {
        return ricevuto != null && (attuale == null || ricevuto.compareTo(attuale) != 0);
    }

    private static boolean diverso(Object ricevuto, Object attuale) {
        return ricevuto != null && !ricevuto.equals(attuale);
    }

    // -------- mapping helper --------

    private PropostaDTO toDto(Proposta entity) {
        PropostaDTO dto = new PropostaDTO();
        dto.setId(entity.getId());
        dto.setClienteId(entity.getCliente() != null ? entity.getCliente().getId() : null);
        dto.setAddettoVenditeId(entity.getAddettoVendite() != null ? entity.getAddettoVendite().getId() : null);
        dto.setConfigurazioneId(entity.getConfigurazione() != null ? entity.getConfigurazione().getId() : null);
        dto.setPrezzoProposta(entity.getPrezzoProposta());
        dto.setStato(entity.getStato());
        dto.setDataCreazione(entity.getDataCreazione());
        dto.setDataScadenza(entity.getDataScadenza());
        dto.setNoteCliente(entity.getNoteCliente());
        dto.setNoteInterne(entity.getNoteInterne());
        return dto;
    }
}