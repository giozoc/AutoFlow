package it.autoflow.authentication.dto;

import it.autoflow.authentication.utils.PasswordValida;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordFirstChangeDTO {

    @NotBlank(message = "Il token di sessione è obbligatorio.")
    private String token;          // token di login restituito dal backend

    @NotBlank(message = "La nuova password è obbligatoria.")
    @PasswordValida
    private String nuovaPassword;
}
