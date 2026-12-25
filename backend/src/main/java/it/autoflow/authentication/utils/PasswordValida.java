package it.autoflow.authentication.utils;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

/** Regola unica per le nuove password. Un valore assente è ammesso: l'obbligatorietà spetta a @NotBlank. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValida.Controllo.class)
public @interface PasswordValida {

    String message() default "La password deve avere almeno 15 caratteri e occupare al massimo 72 byte.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Controllo implements ConstraintValidator<PasswordValida, String> {

        /** BCrypt considera al massimo 72 byte. */
        public static boolean accettabile(String password) {
            return password != null && password.length() >= 15
                    && password.getBytes(StandardCharsets.UTF_8).length <= 72;
        }

        @Override
        public boolean isValid(String password, ConstraintValidatorContext contesto) {
            return password == null || password.isBlank() || accettabile(password);
        }
    }
}
