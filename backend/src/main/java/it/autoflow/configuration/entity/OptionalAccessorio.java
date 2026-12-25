package it.autoflow.configuration.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Getter @Setter
@Entity
@Table(name = "optional")
public class OptionalAccessorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codice;

    @Column(nullable = false)
    private String nome;

    private String descrizione;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal prezzo;
}