# Test di sistema (TC1-TC3)

Ultima esecuzione: 25/12/2026, Mozilla Firefox 162.0.2, Google Chrome 159 e Microsoft Edge 159, 28 casi superati su 28 con tutti e tre.

Backend su `localhost:8080`, frontend su `localhost:5173`. Clienti da preparare in un database di prova:

| E-mail | Password | Condizione |
|---|---|---|
| chiara.verdi@example.com | AutoFlow2025! | attivo |
| chiara.nonattiva@example.com | Cliente123! | `users.attivo = 0` |
| chiara.temporanea@example.com | Cliente123! | `users.cambio_password_obbligatorio = 1` |
| chiara.reset@example.com | qualsiasi | attivo |

Per TC3_04 chiedere prima il recupero password per `chiara.reset@example.com`, copiare il token dal log del backend
e sostituirlo a `INCOLLA_QUI_IL_TOKEN` nel primo comando. Il token vale 30 minuti e una sola volta.
