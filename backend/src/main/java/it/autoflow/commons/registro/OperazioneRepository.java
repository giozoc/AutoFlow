package it.autoflow.commons.registro;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperazioneRepository extends JpaRepository<Operazione, Long> {

    List<Operazione> findByUtenteOrderById(String utente);
}
