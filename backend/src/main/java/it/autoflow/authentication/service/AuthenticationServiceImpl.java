package it.autoflow.authentication.service;

import it.autoflow.authentication.utils.PasswordHasher;
import it.autoflow.authentication.utils.TokenStore;
import it.autoflow.authentication.dto.*;
import it.autoflow.user.entity.Cliente;
import it.autoflow.user.entity.Ruolo;
import it.autoflow.user.entity.User;
import it.autoflow.user.repository.ClienteRepository;
import it.autoflow.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final ClienteRepository clienteRepository;

    private final NotificaService notificaService;

    private final TokenStore sessionTokens = new TokenStore(Duration.ofHours(8));
    private final TokenStore activationTokens = new TokenStore(Duration.ofDays(1));
    private final TokenStore passwordResetTokens = new TokenStore(Duration.ofMinutes(30));

    public AuthenticationServiceImpl(UserRepository userRepository,
                                     ClienteRepository clienteRepository,
                                     NotificaService notificaService) {
        this.userRepository = userRepository;
        this.clienteRepository = clienteRepository;
        this.notificaService = notificaService;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {
        if (request == null || request.getEmail() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("Credenziali non valide");
        }

        User user = userRepository.findByUsername(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));

        // Un account disattivato non può accedere, nemmeno con la password corretta
        if (!user.isAttivo()) {
            throw new IllegalStateException("Account non attivo");
        }

        if (!PasswordHasher.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Password errata");
        }

        // Migrazione trasparente degli hash SHA-512 delle versioni precedenti
        if (PasswordHasher.isLegacy(user.getPassword())) {
            user.setPassword(PasswordHasher.hash(request.getPassword()));
            userRepository.save(user);
        }

        LoginResponseDTO response = new LoginResponseDTO();
        response.setToken(sessionTokens.crea(user.getId()));
        response.setUserId(user.getId());
        response.setRuolo(user.getRuolo().name());
        response.setMustChangePassword(user.deveCambiarePassword());
        return response;
    }

    @Override
    public boolean logout(String token) {
        return sessionTokens.consuma(senzaPrefisso(token)).isPresent();
    }

    /** Il frontend invia il token nella forma "Bearer token". */
    private static String senzaPrefisso(String token) {
        if (token == null) {
            return null;
        }
        return token.startsWith("Bearer ") ? token.substring(7) : token;
    }

    @Override
    public void registerCliente(RegisterClienteDTO dto) {
        if (dto == null || dto.getEmail() == null || dto.getPassword() == null) {
            throw new IllegalArgumentException("Dati di registrazione non validi");
        }

        // Controllo che username/email non sia già usato
        if (userRepository.findByUsername(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email già registrata");
        }

        Cliente cliente = new Cliente();
        // Campi di User
        cliente.setUsername(dto.getEmail());                      // usiamo l'email come username
        cliente.setPassword(PasswordHasher.hash(dto.getPassword()));
        cliente.setRuolo(Ruolo.CLIENTE);
        cliente.setAttivo(true);                                 // TODO da mettere false quando si implementerà email

        // Campi specifici Cliente
        cliente.setNome(dto.getNome());
        cliente.setCognome(dto.getCognome());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefono(dto.getTelefono());
        cliente.setIndirizzo(dto.getIndirizzo());
        cliente.setCodiceFiscale(dto.getCodiceFiscale());
        cliente.setDataNascita(dto.getDataNascita());

        cliente = clienteRepository.save(cliente);

        // Genero token di attivazione
        /*String activationToken = UUID.randomUUID().toString();
        activationTokens.put(activationToken, cliente.getId());*/

        // TODO: invio email con activationToken
        // Per ora non implementiamo l'invio, ma il token è registrato in memoria.
    }

    @Override
    public boolean activateAccount(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        Long userId = activationTokens.consuma(token).orElse(null);
        if (userId == null) {
            return false;
        }

        Optional<User> optUser = userRepository.findById(userId);
        if (optUser.isEmpty()) {
            return false;
        }

        User user = optUser.get();
        user.setAttivo(true);
        userRepository.save(user);
        return true;
    }

    @Override
    public PasswordResetResultDTO requestPasswordReset(String email) {
        PasswordResetResultDTO result = new PasswordResetResultDTO();
        if (email == null || email.isBlank()) {
            result.setSuccess(false);
            return result;
        }

        userRepository.findByUsername(email)
                .filter(User::isAttivo)
                .ifPresent(user -> {
                    passwordResetTokens.revocaUtente(user.getId());
                    notificaService.inviaResetPassword(email, passwordResetTokens.crea(user.getId()));
                });

        // Stessa risposta in ogni caso, per non rivelare se l'e-mail è registrata
        result.setSuccess(true);
        return result;
    }

    @Override
    public boolean confirmPasswordReset(PasswordResetConfirmDTO dto) {
        if (dto == null || dto.getToken() == null || !passwordAccettabile(dto.getNuovaPassword())) {
            return false;
        }

        return passwordResetTokens.consuma(dto.getToken())
                .flatMap(userRepository::findById)
                .filter(User::isAttivo)
                .map(user -> aggiornaPassword(user, dto.getNuovaPassword()))
                .orElse(false);
    }

    @Override
    public User getUserFromToken(String token) {
        return sessionTokens.trova(senzaPrefisso(token))
                .flatMap(userRepository::findById)
                .orElse(null);
    }

    @Override
    public boolean changePasswordAfterReset(PasswordFirstChangeDTO dto) {
        if (dto == null || dto.getToken() == null || !passwordAccettabile(dto.getNuovaPassword())) {
            return false;
        }

        return sessionTokens.trova(senzaPrefisso(dto.getToken()))
                .flatMap(userRepository::findById)
                .filter(user -> user.isAttivo() && user.deveCambiarePassword())
                .map(user -> aggiornaPassword(user, dto.getNuovaPassword()))
                .orElse(false);
    }

    private static boolean passwordAccettabile(String password) {
        // BCrypt considera al massimo 72 byte
        return password != null && password.length() >= 8
                && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }

    private boolean aggiornaPassword(User user, String nuovaPassword) {
        user.setPassword(PasswordHasher.hash(nuovaPassword));
        user.setCambioPasswordObbligatorio(false);
        userRepository.save(user);
        // Le sessioni aperte con la vecchia password non sono più valide
        sessionTokens.revocaUtente(user.getId());
        return true;
    }
}
