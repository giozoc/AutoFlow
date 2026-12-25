package it.autoflow.proposal.controller;

import it.autoflow.commons.entity.DocumentoPDF;
import it.autoflow.commons.service.FileStorageService;
import it.autoflow.commons.service.PdfDocumentService;
import it.autoflow.security.UtenteCorrente;
import it.autoflow.proposal.dto.PropostaDTO;
import it.autoflow.proposal.service.PropostaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api/proposte")
public class PropostaController {

    private final PropostaService propostaService;
    private final UtenteCorrente utenteCorrente;
    private final PdfDocumentService pdfDocumentService;
    private final FileStorageService fileStorageService;

    public PropostaController(PropostaService propostaService, UtenteCorrente utenteCorrente,
                             PdfDocumentService pdfDocumentService, FileStorageService fileStorageService) {
        this.propostaService = propostaService;
        this.utenteCorrente = utenteCorrente;
        this.pdfDocumentService = pdfDocumentService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public List<PropostaDTO> getAll() {
        if (utenteCorrente.isCliente()) {
            return perUtente(propostaService.findByClienteId(utenteCorrente.get().getId()));
        }
        return propostaService.findAll();
    }

    @GetMapping("/{id}")
    public PropostaDTO getById(@PathVariable Long id) {
        PropostaDTO dto = propostaService.findById(id);
        utenteCorrente.verificaAccessoCliente(dto.getClienteId());
        return perUtente(dto);
    }

    /** Preventivo in PDF, generato con i dati attuali della proposta. */
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public byte[] pdf(@PathVariable Long id) throws IOException {
        utenteCorrente.verificaAccessoCliente(propostaService.findById(id).getClienteId());
        DocumentoPDF documento = pdfDocumentService.generateProposalPdf(id);
        return Files.readAllBytes(fileStorageService.load(documento.getPath()).toPath());
    }

    @GetMapping("/cliente/{clienteId}")
    public List<PropostaDTO> getByCliente(@PathVariable Long clienteId) {
        utenteCorrente.verificaAccessoCliente(clienteId);
        return perUtente(propostaService.findByClienteId(clienteId));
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
            return perUtente(propostaService.rispondi(id, dto.getStato()));
        }
        return propostaService.update(id, dto);
    }

    /** Le note interne sono riservate al personale: non vengono inviate al cliente. */
    private PropostaDTO perUtente(PropostaDTO dto) {
        if (utenteCorrente.isCliente()) {
            dto.setNoteInterne(null);
        }
        return dto;
    }

    private List<PropostaDTO> perUtente(List<PropostaDTO> proposte) {
        proposte.forEach(this::perUtente);
        return proposte;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        propostaService.delete(id);
    }
}