-- Accesso di autoflow-analytics: sola lettura sui dati operativi, scrittura solo nel proprio database.
-- Sostituire la password prima di eseguire.
CREATE DATABASE IF NOT EXISTS autoflow_analytics;
CREATE USER IF NOT EXISTS analytics@localhost IDENTIFIED BY 'scegli_una_password';
GRANT SELECT ON autoflow.* TO analytics@localhost;
GRANT ALL ON autoflow_analytics.* TO analytics@localhost;
GRANT SELECT ON autoflow_analytics.* TO autoflow_user@localhost;
