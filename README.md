# Svanernes Entreprise – Backend

Backend til den nye hjemmeside for Svanernes Entreprise. Lavet som eksamensprojekt på EK i samarbejde med firmaet.

Frontend: [SvanernesEntreprise-frontend](https://github.com/EK-STUDIEGRUPPE-TEAM/SvanernesEntreprise-frontend)

## Teknologi

Java 21, Spring Boot, Spring Data JPA, Spring Security, H2 og Maven.

## Kør projektet

```bash
./mvnw spring-boot:run
```

Backenden kører på `http://localhost:8080`. Databasen er H2 i hukommelsen og fyldes med testdata ved opstart (`InitData`).

Test-admin: `admin@svanerne.dk` / `admin123` (kan ændres med `ADMIN_EMAIL` og `ADMIN_PASSWORD`).

## Kør tests

```bash
./mvnw verify
```

Testene kører også automatisk med GitHub Actions ved push og pull request til `master`.

## Hvad er lavet

- **Opgavetyper** med guidede spørgsmål til kunden
- **Prisestimat** ud fra firmaets timepriser, standardtider og tidligere opgaver
- **Opfølgende spørgsmål**, hvis kundens beskrivelse er uklar, og afvisning af opgaver firmaet ikke laver
- **Henvendelser** fra kunder, evt. med estimat og op til 5 billeder
- **Referencer** med før- og efterbilleder
- **Admin**: login med rollerne `ADMIN` og `MEDARBEJDER`, se og skift status på henvendelser, rediger referencer, opgavetyper, faggrupper og standardtider, og opret brugere (kun `ADMIN`)
- **Fejlhåndtering** samlet i `GlobalExceptionHandler`
- **Tests** af services og et integrationstest af estimatet

## Struktur

```
src/main/java/com/example/svanernesentreprisebackend/
├── config/       Security
├── controller/   REST-endpoints
├── dto/          Request- og response-objekter
├── exception/    Fejlhåndtering
├── model/        Entiteter
├── repository/   Databaseadgang
├── service/      Logik
└── InitData.java Testdata
```

## UML-klassediagram

![Klassediagram](docs/KlasseDiagram.png)
