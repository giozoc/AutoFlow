package it.autoflow.proposal.controller;

import it.autoflow.security.UtenteCorrente;
import it.autoflow.proposal.dto.PropostaDTO;
import it.autoflow.proposal.service.PropostaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proposte")
public class PropostaController {

    private final PropostaService propostaService;
    private final UtenteCorrente utenteCorrente;

    public PropostaController(PropostaService propostaService, UtenteCorrente utenteCorrente) {
        this.propostaService = propostaService;
        this.utenteCorrente = utenteCorrente;
    }

    @GetMapping
    public List<PropostaDTO> getAll() {
        if (utenteCorrente.isCliente()) {
            return propostaService.findByClienteId(utenteCorrente.get().getId());
        }
        return propostaService.findAll();
    }

    @GetMapping("/{id}")
    public PropostaDTO getById(@PathVariable Long id) {
        PropostaDTO dto = propostaService.findById(id);
        utenteCorrente.verificaAccessoCliente(dto.getClienteId());
        return dto;
    }

    @GetMapping("/cliente/{clienteId}")
    public List<PropostaDTO> getByCliente(@PathVariable Long clienteId) {
        utenteCorrente.verificaAccessoCliente(clienteId);
        return propostaService.findByClienteId(clienteId);
    }

    @GetMapping("/addetto/{addettoId}")
    public List<PropostaDTO> getByAddettoVendite(@PathVariable("addettoId") Long addettoId) {
        return propostaService.findByAddettoVenditeId(addettoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropostaDTO create(@Valid @RequestBody PropostaDTO dto) {
        utenteCorrente.verificaAccessoCliente(dto.getClienteId());
        return utenteCorrente.isCliente()
                ? propostaService.createDaCliente(dto)
                : propostaService.create(dto);
    }

    @PutMapping("/{id}")
    public PropostaDTO update(@PathVariable Long id,
                              @Valid @RequestBody PropostaDTO dto) {
        if (utenteCorrente.isCliente()) {
            // Il cliente può solo confermare o rifiutare: gli altri campi ricevuti vengono ignorati
            utenteCorrente.verificaAccessoCliente(propostaService.findById(id).getClienteId());
            return propostaService.rispondi(id, dto.getStato());
        }
        return propostaService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        propostaService.delete(id);
    }
}