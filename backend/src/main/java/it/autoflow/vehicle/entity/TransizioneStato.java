package it.autoflow.vehicle.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Stato assunto da un veicolo e momento in cui è iniziato. */
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TransizioneStato {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatoVeicolo stato;

    @Column(nullable = false)
    private LocalDateTime data;
}
