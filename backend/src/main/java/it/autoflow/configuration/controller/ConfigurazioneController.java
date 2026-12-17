package it.autoflow.configuration.controller;

import it.autoflow.security.UtenteCorrente;
import it.autoflow.configuration.dto.ConfigurazioneDTO;
import it.autoflow.configuration.service.ConfigurazioneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/configurazioni")
@RequiredArgsConstructor
public class ConfigurazioneController {

    private final ConfigurazioneService configurazioneService;
    private final UtenteCorrente utenteCorrente;

    @PostMapping
    public ResponseEntity<ConfigurazioneDTO> creaConfigurazione(@RequestBody @Valid ConfigurazioneDTO dto) {
        utenteCorrente.verificaAccessoCliente(dto.getClienteId());
        ConfigurazioneDTO created = configurazioneService.creaConfigurazione(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConfigurazioneDTO> getById(@PathVariable Long id) {
        ConfigurazioneDTO dto = configurazioneService.getById(id);
        utenteCorrente.verificaAccessoCliente(dto.getClienteId());
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<ConfigurazioneDTO>> getAll() {
        List<ConfigurazioneDTO> tutte = configurazioneService.getAll();
        if (utenteCorrente.isCliente()) {
            Long clienteId = utenteCorrente.get().getId();
            tutte = tutte.stream().filter(c -> clienteId.equals(c.getClienteId())).toList();
        }
        return ResponseEntity.ok(tutte);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConfigurazioneDTO> update(@PathVariable Long id,
                                                    @RequestBody @Valid ConfigurazioneDTO dto) {
        utenteCorrente.verificaAccessoCliente(configurazioneService.getById(id).getClienteId());
        utenteCorrente.verificaAccessoCliente(dto.getClienteId());
        return ResponseEntity.ok(configurazioneService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        utenteCorrente.verificaAccessoCliente(configurazioneService.getById(id).getClienteId());
        configurazioneService.delete(id);
        return ResponseEntity.noContent().build();
    }
}