# AutoFlow
[![Swagger](https://img.shields.io/badge/Swagger-Online-brightgreen)](https://localhost:8080/swagger-ui/index.html)
[![Architettura](https://img.shields.io/badge/Architecture-Three--Tier-blue)](#architettura)
[![Licenza](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](#licenza)
[![GitHub Release](https://img.shields.io/github/v/release/giozoc/AutoFlow)](https://github.com/giozoc/AutoFlow/releases)

<div align="center">
  <img src="Deliverables/logo.png" alt="AutoFlow Logo" width="200" height="200">
</div>

---

## Documentazione

AutoFlow fornisce una documentazione completa sia a livello di API che di progettazione del sistema.

- **Swagger API Documentation**  
  Documentazione interattiva delle API REST, utilizzabile per esplorare e testare gli endpoint.  
  👉 https://localhost:8080/swagger-ui/index.html

- **Documentazione di progetto (Deliverables)**:
  - Requirements Analysis Document (RAD)
  - System Design Document (SDD)
  - Object Design Document (ODD)
  - Test Plan, Test Case Specification e Test Report

---

## Panoramica del Progetto

AutoFlow è una piattaforma web progettata per **digitalizzare e centralizzare** i processi operativi di concessionarie automobilistiche di piccole e medie dimensioni, offrendo:

- gestione dello showroom (fisico e virtuale)
- configurazione dei veicoli e creazione di proposte commerciali
- tracciamento del flusso di vendita
- generazione e archiviazione di documenti PDF (preventivi e fatture)
- gestione degli accessi basata sui ruoli (admin, venditore, cliente)

---

## Stack Tecnologico

- **Backend**: Java 25 + Spring Boot (REST)
- **Frontend**: React + TypeScript
- **Database**: MariaDB / MySQL
- **Sicurezza**: HTTPS (TLS) e controllo degli accessi basato sui ruoli
- **Documentazione API**: OpenAPI / Swagger

---

## Architettura

AutoFlow adotta un’**architettura three-tier**, suddivisa nei seguenti livelli:

1. **Presentation Layer** – interfaccia utente web
2. **Application Layer** – logica applicativa (Controller e Service)
3. **Data Management Layer** – gestione dei dati persistenti e dei file PDF

---

## Avvio dell’Applicazione

Il backend viene normalmente **avviato tramite IntelliJ IDEA**, eseguendo la classe principale Spring Boot.  
Maven viene utilizzato per la build e l’esecuzione dei test.

### Aggiornamento di un database esistente

Avviare una volta il backend, che crea la tabella `storico_stati_veicolo`, poi eseguire
`backend/db/2026-12-25_storico_stati.sql`, che la riempie con lo stato attuale dei veicoli già presenti.

### E-mail

In sviluppo i messaggi sono scritti nel log. Con il profilo `prod` sono inviati tramite SMTP, configurato con le
variabili `AUTOFLOW_SMTP_HOST`, `AUTOFLOW_SMTP_PORT`, `AUTOFLOW_SMTP_USER`, `AUTOFLOW_SMTP_PASSWORD`,
`AUTOFLOW_MAIL_MITTENTE` e `AUTOFLOW_FRONTEND_URL`.

### HTTPS

```bash
brew install caddy
cd frontend && npm install && VITE_API_URL=https://localhost:8443 npx vite build && cd ..
caddy run        # sito su https://localhost:5443, API su https://localhost:8443, solo TLS 1.3
caddy trust      # una sola volta, per far riconoscere il certificato al browser
```

### Suggerimenti di riassortimento

La pagina `/admin/riassortimento` mostra la classifica calcolata da
[autoflow-analytics](https://github.com/giozoc/autoflow-analytics). `backend/db/analytics.sql` crea l’utente in sola
lettura e lo schema dei risultati; poi si eseguono l’estrazione e lo scoring descritti nel README di quel repository.

---

## Licenza

Questo progetto è distribuito sotto licenza **GNU GPL v3.0**.
