# Cinema Management System

## Projektübersicht

Eine Spring-Boot-Webanwendung zur Verwaltung von Kinos und ihrem Betrieb. Das Datenmodell umfasst `Theatre`, `Hall`, `Seat`, `Movie`, `Screening`, `Customer`, `Ticket`, `SupportStaff`, `TechnicalOperator` und `StaffAssignment`.

Die Anwendung ist in Schichten aufgebaut:

```text
Model -> Repository -> Service -> Controller -> Thymeleaf View
```

Die serverseitig gerenderten Thymeleaf-Seiten liegen unter `src/main/resources/templates/`; Java-Code befindet sich unter `src/main/java/com/example/moviemanagement/`.

## Voraussetzungen

- Java 17 (konfiguriert in `pom.xml`)
- Maven; alternativ kann der mitgelieferte Maven Wrapper (`./mvnw`) verwendet werden
- MySQL Server nur für das Profil `mysql`

Das Projekt verwendet Spring Boot 4.1.2.

## Speicherarten und Spring-Profile

| Profil | Implementierung | Speicherung |
|---|---|---|
| `file` (Standard) | `InFileRepository` | JSON-Dateien unter `src/main/resources/data/` |
| `memory` | `InMemoryRepository` | Nur im Arbeitsspeicher des laufenden Prozesses |
| `mysql` | `InDataBaseRepository` | MySQL über JPA/Hibernate |

Die Profile `file` und `memory` schließen die Datenbank-Autokonfiguration aus und funktionieren daher auch, wenn der MySQL-Server nicht läuft. Änderungen bleiben bei `file` und `mysql` nach einem Neustart erhalten. `memory` startet dagegen mit neuen Repositorys und damit wieder mit den Initialdaten.

`DataInitializer` legt für jedes Entity 10 Initialdatensätze an, sofern das jeweilige Repository leer ist. Vorhandene Daten in `file` und `mysql` werden nicht zurückgesetzt. Das aktive Profil lässt sich außerdem über den Profilumschalter auf dem Dashboard unter `/home` wechseln (`POST /home/switch-profile`). Nach dem Wechsel kann es einige Sekunden dauern, bis die Anwendung wieder erreichbar ist.

## Konfiguration und Einrichtung

Das Profil `mysql` verwendet die in `src/main/resources/application-mysql.properties` konfigurierte Datenbank:

- Datenbank: `movie_db`
- JDBC-URL: `jdbc:mysql://localhost:3306/movie_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- Benutzername: `movie_user`
- Passwort: `movie_password`

Datenbank und Benutzer können in einer MySQL-Sitzung mit ausreichenden Rechten angelegt werden:

```sql
CREATE DATABASE movie_db;
CREATE USER 'movie_user'@'localhost' IDENTIFIED BY 'movie_password';
GRANT ALL PRIVILEGES ON movie_db.* TO 'movie_user'@'localhost';
FLUSH PRIVILEGES;
```

Hibernate aktualisiert das Schema beim Start (`spring.jpa.hibernate.ddl-auto=update`). Der MySQL-Server muss lokal auf Port `3306` erreichbar sein.

## Anwendung starten

Führe die Befehle im Projektstammverzeichnis aus.

### Standard- bzw. Datei-Profil

Ohne Angabe eines Profils wird `file` verwendet:

```bash
./mvnw spring-boot:run
```

Das Profil kann auch explizit gesetzt werden:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=file
```

### Arbeitsspeicher-Profil

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=memory
```

### MySQL-Profil

Richte zuerst MySQL wie oben beschrieben ein und starte dann:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

### Start als JAR

Baue das ausführbare JAR und starte es mit dem gewünschten Profil:

```bash
./mvnw clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=file
```

Ersetze `file` bei Bedarf durch `memory` oder `mysql`. Die Anwendung wertet `--spring.profiles.active=<profile>` beim Start aus.

Öffne anschließend **http://localhost:8080/home** im Browser.

## Implementierte Funktionen

- Vollständige CRUD-Verwaltung aller 10 Entities über die Thymeleaf-Oberfläche.
- Serverseitige Sortierung auf- und absteigend (mindestens zwei Attribute pro Entity).
- Kombinierbare Mehrfachfilter; aktive Sortierung und Filter bleiben beim Wechsel zwischen Filtern und Sortierung erhalten.
- Feld- und Geschäftsvalidierungen, darunter Altersbeschränkungen für Filme ab 18 Jahren, Vermeidung zeitlicher Überschneidungen von Vorstellungen und Verhinderung doppelter Sitzplatzbuchungen.
- Verfügbarkeits- und Löschregeln mit kaskadierenden Auswirkungen sowie automatische Kennzeichnung vergangener Vorstellungen als nicht verfügbar.
