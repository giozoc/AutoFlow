package it.autoflow.invoice.repository;

import java.math.BigDecimal;
import it.autoflow.invoice.entity.Fattura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FatturaRepository extends JpaRepository<Fattura, Long> {

    Optional<Fattura> findByNumeroFattura(String numeroFattura);

    List<Fattura> findByCliente_Id(Long clienteId);

    @Query("select coalesce(sum(f.importoTotale), 0) from Fattura f")
    BigDecimal sumImportoTotale();

    @Query("""
           select coalesce(sum(f.importoTotale), 0)
           from Fattura f
           where year(f.dataEmissione) = :anno
           """)
    BigDecimal sumImportoTotaleByAnno(@Param("anno") int anno);

    @Query("""
           select coalesce(sum(f.importoTotale), 0)
           from Fattura f
           where year(f.dataEmissione) = :anno
             and month(f.dataEmissione) = :mese
           """)
    BigDecimal sumImportoTotaleByAnnoAndMese(@Param("anno") int anno,
                                         @Param("mese") int mese);

    long countByDataPagamentoIsNull();

    /** Prima la lunghezza: in ordine alfabetico AF-2026-999 seguirebbe AF-2026-1000. */
    @Query("""
           select f from Fattura f
           where f.numeroFattura like concat(:prefisso, '%')
           order by length(f.numeroFattura) desc, f.numeroFattura desc
           limit 1
           """)
    Fattura findUltimaPerPrefisso(@Param("prefisso") String prefisso);
}