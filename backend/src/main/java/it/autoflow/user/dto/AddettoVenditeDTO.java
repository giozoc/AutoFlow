package it.autoflow.user.dto;

import it.autoflow.authentication.utils.PasswordValida;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AddettoVenditeDTO {

    private Long id;

    @NotBlank(message = "Il nome è obbligatorio.")
    private String nome;

    @NotBlank(message = "Il cognome è obbligatorio.")
    private String cognome;

    @NotBlank(message = "La matricola è obbligatoria.")
    private String matricola;

    @NotBlank(message = "L'email è obbligatoria.")
    @Email(message = "Formato email non valido.")
    private String email;

    @NotBlank(message = "Il telefono è obbligatorio.")
    @Pattern(regexp = "^[0-9\\+ ]{7,20}$", message = "Numero di telefono non valido.")
    private String telefono;

    /** Facoltativa: se manca, in creazione ne viene generata una casuale e in modifica resta quella attuale. */
    @PasswordValida
    private String password;

    private boolean attivo;

    @NotBlank(message = "Il ruolo è obbligatorio.")
    private String ruolo;
}