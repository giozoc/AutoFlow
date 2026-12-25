-- Da eseguire una volta, dopo il primo avvio con la tabella storico_stati_veicolo (creata da ddl-auto: update).
-- Per i veicoli già presenti lo storico parte dallo stato attuale.
INSERT INTO storico_stati_veicolo (veicolo_id, stato, data)
SELECT id, stato, COALESCE(data_ultimo_aggiornamento, NOW()) FROM veicoli
WHERE id NOT IN (SELECT veicolo_id FROM storico_stati_veicolo);
