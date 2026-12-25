-- Da eseguire una volta sui database creati prima del 25/12/2026, dopo un backup.
-- ddl-auto: update aggiunge le colonne nuove, ma non cambia il tipo di quelle esistenti.
ALTER TABLE veicoli ADD COLUMN IF NOT EXISTS versione BIGINT NOT NULL DEFAULT 0;

ALTER TABLE veicoli        MODIFY prezzo_base     DECIMAL(12,2) NOT NULL;
ALTER TABLE `optional`     MODIFY prezzo          DECIMAL(12,2) NOT NULL;
ALTER TABLE configurazioni MODIFY prezzo_base     DECIMAL(12,2) NOT NULL,
                           MODIFY prezzo_totale   DECIMAL(12,2) NOT NULL;
ALTER TABLE proposte       MODIFY prezzo_proposta DECIMAL(12,2) NOT NULL;
ALTER TABLE fatture        MODIFY importo_totale  DECIMAL(12,2) NOT NULL;
