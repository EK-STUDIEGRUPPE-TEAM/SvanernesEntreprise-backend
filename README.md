# Svanernes Entreprise – Backend

Backend til den nye hjemmeside for **Svanernes Entreprise**, et entreprisefirma inden for tømrer-, murer-, maler-, el- og VVS-arbejde. Projektet er lavet som eksamensprojekt på EK i samarbejde med firmaet.

Hjemmesiden lader kunden få et **vejledende prisestimat** på en opgave. Kunden vælger en opgavetype, svarer på nogle guidede spørgsmål, og en chatbot stiller opfølgende spørgsmål, hvis beskrivelsen er uklar. Ud fra firmaets egne timepriser, standardtider og erfaringer fra tidligere opgaver beregner backenden et prisinterval. Kunden kan derefter sende estimatet videre til firmaet som en henvendelse, og medarbejderne kan følge henvendelserne i et admin-panel.

Frontend findes i et separat repo: [SvanernesEntreprise-frontend](https://github.com/EK-STUDIEGRUPPE-TEAM/SvanernesEntreprise-frontend).

## Teknologier

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation, Security)
- H2 database i hukommelsen
- Lombok
- Maven (via Maven Wrapper)
- JUnit og Spring Boot Test
- GitHub Actions til CI

## Kom i gang

**Krav:** Java 21. Maven behøver ikke at være installeret, da projektet bruger Maven Wrapper.

```bash
git clone https://github.com/EK-STUDIEGRUPPE-TEAM/SvanernesEntreprise-backend.git
cd SvanernesEntreprise-backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Backenden kører derefter på `http://localhost:8080`, som er den adresse frontenden kalder.

Får du `Permission denied` på `./mvnw`, så kør `chmod +x mvnw` først.

### Database

Projektet bruger en H2-database i hukommelsen (`jdbc:h2:mem:svanerne`). Den er tom ved hver opstart, og `InitData` fylder den med testdata: faggrupper og timepriser, opgavetyper, guidede spørgsmål, standardtider, tidligere udførte opgaver, referencer og en admin-bruger.

H2-konsollen er slået til og kan åbnes på `http://localhost:8080/h2-console` med JDBC URL `jdbc:h2:mem:svanerne` og brugernavn og password tomme.

### Admin-login

Ved opstart oprettes en admin-bruger, hvis den ikke findes. Login kan sættes med miljøvariablerne `ADMIN_EMAIL` og `ADMIN_PASSWORD`. Uden dem bruges standardværdierne `admin@svanerne.dk` / `admin123`, som kun er til lokal udvikling.

### Billeder fra kunder

Kunder kan vedhæfte op til 5 billeder pr. henvendelse, højst 10 MB hver. Filerne gemmes i mappen `uploads/` (kan ændres med `upload.dir` i `application.properties`).

## Tests

```bash
./mvnw verify
```

Testene bruger H2 i hukommelsen, så der skal ikke sættes nogen database op. GitHub Actions (`.github/workflows/java.yml`) bygger projektet og kører alle tests ved push og pull request til `master`.

## Sådan beregnes prisestimatet

Logikken ligger i `EstimateService`:

1. Hver opgavetype (`JobType`) har en eller flere standardtider (`TimeEstimate`), fx timer pr. m² for en bestemt faggruppe.
2. Timerne ganges med kundens mængde og faggruppens timepris (`TradeGroup`).
3. Resultatet justeres med en **erfaringsfaktor** fra tidligere udførte opgaver (`CompletedJob`): faktiske timer divideret med standardtimer. Faktoren holdes mellem 0,5 og 2,0, og er 1,0, hvis der ikke er nogen historik.
4. Der lægges 25 % moms til, hvilket giver minimumsprisen. Maksimumsprisen er 15 % højere, da prisen er vejledende.
5. Svaret indeholder også antal timer, forventede arbejdsdage (8 timer pr. dag) og lønnen fordelt på faggrupper.

Har en opgavetype ingen standardtider (fx el og VVS), gives der ingen pris. I stedet får kunden besked om, at opgaven kræver en besigtigelse.

Estimatet er vejledende, og materialer er ikke medregnet.

## Chatbotten (opfølgende spørgsmål)

`ClarificationService` læser kundens fritekst og svar og bestemmer, om der skal stilles flere spørgsmål, før prisen beregnes. Den er regelbaseret:

- Opgaver, firmaet ikke udfører (fx tag, havearbejde, flytning), afvises venligt med en henvisning til kontaktformularen.
- El og VVS kræver altid besigtigelse, så der spørges ikke ind til størrelse.
- Er beskrivelsen meget kort, eller mangler der en størrelse, spørges der ind til det.
- Ved maling spørges der til væggenes stand, og ved gulv spørges der, om det gamle gulv skal fjernes.
- Der stilles højst spørgsmål, indtil kunden har givet 6 svar.

## API

Offentlige endpoints:

| Metode | Sti | Beskrivelse |
|---|---|---|
| GET | `/api/job-types` | Alle opgavetyper |
| GET | `/api/job-types/{id}` | En opgavetype med guidede spørgsmål |
| POST | `/api/inquiries/clarify` | Chatbotten: tjek om der skal stilles opfølgende spørgsmål |
| POST | `/api/estimates` | Beregn og gem et prisestimat |
| POST | `/api/inquiries` | Opret en henvendelse (evt. med tilknyttet estimat) |
| POST | `/api/inquiries/{inquiryId}/attachments` | Upload billeder til en henvendelse |
| GET | `/api/references` | Alle referencer (tidligere projekter) |
| GET | `/api/references/{id}` | En reference med før- og efterbilleder |

Admin-endpoints kræver login med HTTP Basic. Rollen `ADMIN` må alt, og rollen `MEDARBEJDER` må alt undtagen brugeradministration.

| Metode | Sti | Rolle | Beskrivelse |
|---|---|---|---|
| GET | `/api/admin/inquiries` | ADMIN, MEDARBEJDER | Alle henvendelser |
| PUT | `/api/admin/inquiries/{id}/status` | ADMIN, MEDARBEJDER | Skift status (`NEW`, `IN_PROGRESS`, `CLOSED`) |
| GET, POST | `/api/admin/references` | ADMIN, MEDARBEJDER | Se og opret referencer |
| GET, PUT, DELETE | `/api/admin/references/{id}` | ADMIN, MEDARBEJDER | Se, ret og slet en reference |
| GET, POST | `/api/admin/job-types` | ADMIN, MEDARBEJDER | Se og opret opgavetyper |
| PUT | `/api/admin/job-types/{id}` | ADMIN, MEDARBEJDER | Ret en opgavetype |
| GET | `/api/admin/trade-groups` | ADMIN, MEDARBEJDER | Se faggrupper og timepriser |
| PUT | `/api/admin/trade-groups/{id}` | ADMIN, MEDARBEJDER | Ret en faggruppe |
| GET, POST | `/api/admin/time-estimates` | ADMIN, MEDARBEJDER | Se og opret standardtider |
| PUT | `/api/admin/time-estimates/{id}` | ADMIN, MEDARBEJDER | Ret en standardtid |
| GET, POST | `/api/admin/users` | ADMIN | Se og opret brugere |

Passwords gemmes krypteret med BCrypt.

## Projektstruktur

```
src/main/java/com/example/svanernesentreprisebackend/
├── config/        Spring Security (roller, CORS, BCrypt)
├── controller/    REST-endpoints
├── dto/           Request- og response-objekter
├── exception/     Egne exceptions og GlobalExceptionHandler
├── model/         JPA-entiteter (JobType, Estimate, Inquiry, Reference, ...)
├── repository/    Spring Data JPA repositories
├── service/       Forretningslogik (estimat, chatbot, henvendelser, ...)
└── InitData.java  Testdata ved opstart
src/main/resources/
├── application.properties
└── static/images/references/   Billeder til referencer
src/test/java/     Unit- og integrationstests
docs/              Projektdokumentation og UML-klassediagram
```

## UML-klassediagram

![Klassediagram](docs/KlasseDiagram.png)
