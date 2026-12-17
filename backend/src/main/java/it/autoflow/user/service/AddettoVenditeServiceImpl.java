package it.autoflow.user.service;

import it.autoflow.authentication.service.AuthenticationService;
import it.autoflow.authentication.utils.PasswordHasher;
import it.autoflow.commons.service.CrudService;
import it.autoflow.user.entity.AddettoVendite;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.repository.AddettoVenditeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddettoVenditeServiceImpl implements AddettoVenditeService, CrudService<AddettoVendite, Long> {

    private final AddettoVenditeRepository addettoVenditeRepository;
    private final AuthenticationService authenticationService;

    @Override
    public AddettoVendite create(AddettoVendite entity) {

        // username = email per assicurare lo stesso login degli altri utenti
        entity.setUsername(entity.getEmail());

        // Senza password esplicita se ne genera una casuale: l'addetto la imposta con il recupero password.
        // Se la sceglie l'amministratore, l'addetto deve cambiarla al primo accesso.
        boolean impostataDaAdmin = entity.getPassword() != null && !entity.getPassword().isBlank();
        String password = impostataDaAdmin ? entity.getPassword() : UUID.randomUUID().toString();
        entity.setPassword(PasswordHasher.hash(password));
        entity.setCambioPasswordObbligatorio(impostataDaAdmin);

        // Ruolo obbligatorio: addetto vendite
        if (entity.getRuolo() == null) {
            entity.setRuolo(Ruolo.ADDETTO_VENDITE);
        }

        // Attivo di default
        entity.setAttivo(true);

        return addettoVenditeRepository.save(entity);
    }

    @Override
    public AddettoVendite getById(Long id) {
        return addettoVenditeRepository.findById(id).orElse(null);
    }

    @Override
    public AddettoVendite update(Long id, AddettoVendite updatedData) {

        AddettoVendite existing = addettoVenditeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Addetto non trovato"));

        // Aggiorna campi base
        existing.setNome(updatedData.getNome());
        existing.setCognome(updatedData.getCognome());
        existing.setMatricola(updatedData.getMatricola());
        existing.setEmail(updatedData.getEmail());
        existing.setTelefono(updatedData.getTelefono());
        existing.setAttivo(updatedData.isAttivo());
        existing.setRuolo(updatedData.getRuolo());

        // PASSWORD: aggiorna solo se presente
        if (updatedData.getPassword() != null && !updatedData.getPassword().isBlank()) {
            existing.setPassword(PasswordHasher.hash(updatedData.getPassword()));
            existing.setCambioPasswordObbligatorio(true);
        }

        return addettoVenditeRepository.save(existing);
    }

    @Override
    public boolean delete(Long id) {
        if (!addettoVenditeRepository.existsById(id)) {
            return false;
        }
        addettoVenditeRepository.deleteById(id);
        return true;
    }

    @Override
    public List<AddettoVendite> findAll() {
        return addettoVenditeRepository.findAll();
    }

    @Override
    public boolean resetPassword(Long addettoId) {
        // Invia all'addetto il link per scegliere una nuova password
        return addettoVenditeRepository.findById(addettoId).map(addetto -> {
            authenticationService.requestPasswordReset(addetto.getUsername());
            return true;
        }).orElse(false);
    }

    @Override
    public AddettoVendite deactivateAddetto(Long addettoId) {
        return addettoVenditeRepository.findById(addettoId).map(addetto -> {
            addetto.setAttivo(!addetto.isAttivo());
            return addettoVenditeRepository.save(addetto);
        }).orElse(null);
    }
}