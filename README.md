# FIFA World Cup App

Java Spring Boot webapplicatie voor het bijhouden van FIFA World Cup toernooi data en het ingeven van prognoses.

## Tech Stack
- Java 17+
- Spring Boot
- Thymeleaf
- MySQL

## Opstarten

1. Kloon de repo: `git clone https://github.com/irisplas/fifa-worldcup-app.git`
2. Maak een database aan in MySQL
3. Pas `src/main/resources/application.properties` aan met jouw DB-gegevens
4. Start de applicatie: `mvn spring-boot:run`
5. Open `http://localhost:8080`

## Features
FIFA World Cup App is een Spring Boot webapplicatie waar gebruikers WK-wedstrijden kunnen bekijken en scores kunnen voorspellen.
Ingelogde gebruikers geven hun prognose in (verwachte score per wedstrijd) en verdienen punten op basis van hoe goed hun voorspelling klopt.
Een scorebord toont de top 10 beste voorspellers. Admins kunnen wedstrijden beheren en de officiële scores invoeren. De app toont ook een overzicht van deelnemende teams.
