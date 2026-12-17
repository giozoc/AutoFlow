package it.autoflow.security;

import it.autoflow.authentication.utils.PasswordHasher;
import it.autoflow.user.entity.AddettoVendite;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Crea il primo amministratore se non ne esiste nessuno. Serve perché gli endpoint di gestione
 * del personale sono riservati agli amministratori. Le credenziali si passano con le variabili
 * d'ambiente AUTOFLOW_ADMIN_EMAIL e AUTOFLOW_ADMIN_PASSWORD.
 */
@Component
public class AmministratoreIniziale implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AmministratoreIniziale.class);

    private final UserRepository userRepository;
    private final String email;
    private final String password;

    public AmministratoreIniziale(UserRepository userRepository,
                                  @Value("${autoflow.admin.email:}") String email,
                                  @Value("${autoflow.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByRuolo(Ruolo.AMMINISTRATORE)) {
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            log.warn("Nessun amministratore presente: impostare AUTOFLOW_ADMIN_EMAIL e AUTOFLOW_ADMIN_PASSWORD");
            return;
        }
        // L'area "Staff" e la pagina profilo lavorano su AddettoVendite anche per gli amministratori
        AddettoVendite admin = new AddettoVendite();
        admin.setNome("Amministratore");
        admin.setCognome("AutoFlow");
        admin.setMatricola("ADMIN");
        admin.setEmail(email);
        admin.setUsername(email);
        admin.setPassword(PasswordHasher.hash(password));
        admin.setRuolo(Ruolo.AMMINISTRATORE);
        admin.setAttivo(true);
        admin.setCambioPasswordObbligatorio(true);
        userRepository.save(admin);
        log.info("Creato l'amministratore iniziale {}", email);
    }
}
