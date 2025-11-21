# TeamBoard (JavaFX + Spring Boot + SQLite)

Tento projekt obsahuje jednoduchú ukážku serverovej REST API vrstvy a desktopového JavaFX klienta.

## Štruktúra
- `server`: Spring Boot aplikácia so SQLite databázou, REST API a WebSocketom pre notifikácie.
- `client`: JavaFX aplikácia, ktorá sa pripája k serveru cez REST API a počúva WebSocket notifikácie.

### Databázový model
- `USERS`: prihlasovacie meno (unique), heslo (bcrypt), zobrazované meno, čas vytvorenia.
- `GROUPS`: názov (unique), popis, čas vytvorenia.
- `TASKS`: názov, popis, stav (`OPEN/IN_PROGRESS/DONE`), väzba na skupinu, poverený používateľ, termín dokončenia, čas vytvorenia/aktualizácie.
- `MEMBERSHIPS`: prepojenie používateľ–skupina, rola (`OWNER/MEMBER`), čas priradenia.
- `RESOURCES`: názov, URL, popis, väzba na skupinu, používateľ ktorý pridal materiál, čas vytvorenia.
- `ACTIVITY_LOG`: záznam akcií (aktor, skupina, typ cieľa a jeho ID, textový popis, čas).

## Spustenie servera
```
cd server
mvn spring-boot:run
```
Server beží na porte `8080` a uloží SQLite databázu do `app.db`.

## Spustenie klienta
```
cd client
mvn javafx:run
```
Klient očakáva bežiaci server na `http://localhost:8080`.

## Funkcie
- Registrácia a prihlasovanie používateľov (heslá uložené pomocou bcrypt).
- CRUD pre skupiny, úlohy, členstvá a zdieľané materiály.
- Štatistiky úloh podľa stavu.
- WebSocket notifikácie pre udalosti (nové skupiny, úlohy, zdroje).

Predvyplnené konto: používateľ `demo` s heslom `demo`.
