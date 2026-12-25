package it.autoflow.proposal.service;

import it.autoflow.proposal.entity.StatoProposta;
import it.autoflow.proposal.dto.PropostaDTO;

import java.util.List;

public interface PropostaService {

    List<PropostaDTO> findAll();

    PropostaDTO findById(Long id);

    List<PropostaDTO> findByClienteId(Long clienteId);

    List<PropostaDTO> findByAddettoVenditeId(Long addettoVenditeId);

    PropostaDTO create(PropostaDTO dto);

    /** Creazione online: stato, prezzo e addetto sono decisi dal sistema e non dai dati ricevuti. */
    PropostaDTO createDaCliente(PropostaDTO dto);

    /** Conferma (COMPLETATA) o rifiuto (RIFIUTATA) da parte del cliente. */
    PropostaDTO rispondi(Long id, StatoProposta risposta);

    PropostaDTO update(Long id, PropostaDTO dto);

    void delete(Long id);

    /** Porta a SCADUTA le proposte aperte oltre la data di scadenza e libera i veicoli. */
    void chiudiProposteScadute();
}