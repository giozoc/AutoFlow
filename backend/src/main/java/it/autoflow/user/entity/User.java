package it.autoflow.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;  // già hashata

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Ruolo ruolo;

    @Column(nullable = false)
    private boolean attivo = true;

    /**
     * true se al prossimo accesso va scelta una nuova password. È distinto da "attivo", così un
     * account disattivato non può riattivarsi da solo. Nullable per i record già esistenti.
     */
    private Boolean cambioPasswordObbligatorio = false;

    public boolean deveCambiarePassword() {
        return Boolean.TRUE.equals(cambioPasswordObbligatorio);
    }
}
