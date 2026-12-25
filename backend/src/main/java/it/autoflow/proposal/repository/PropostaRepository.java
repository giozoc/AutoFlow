package it.autoflow.proposal.repository;

import it.autoflow.proposal.entity.Proposta;
import it.autoflow.proposal.entity.StatoProposta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface PropostaRepository extends JpaRepository<Proposta, Long> {

    List<Proposta> findByCliente_Id(Long clienteId);

    List<Proposta> findByAddettoVendite_Id(Long addettoVenditeId);

    long countByStato(StatoProposta stato);

    boolean existsByConfigurazione_IdAndStatoNot(Long configurazioneId, StatoProposta stato);

    List<Proposta> findByStatoInAndDataScadenzaBefore(Collection<StatoProposta> stati, LocalDateTime data);
}