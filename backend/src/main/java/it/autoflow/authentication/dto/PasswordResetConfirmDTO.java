package it.autoflow.authentication.dto;

import it.autoflow.authentication.utils.PasswordValida;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordResetConfirmDTO {

    @NotBlank(message = "Il token è obbligatorio.")
    private String token;

    @NotBlank(message = "La nuova password è obbligatoria.")
    @PasswordValida
    private String nuovaPassword;
}