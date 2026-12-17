# Theater Booking

## Om projektet

Detta projekt är ett enkelt teaterbokningssystem utvecklat
med Kotlin, Spring Boot och Spring Data JPA.

Användaren kan välja en rad och ett platsnummer för att
kontrollera om platsen är ledig. Applikationen visar även
platsens pris och beskrivning.

Teatern består av 15 rader (A–O) med 36 platser per rad,
vilket ger totalt 540 platser.

Informationen sparas i en filbaserad H2-databas.


## Tekniker och versioner

- Java 21
- Kotlin 2.2.21
- Spring Boot 4.0.10
- Spring MVC
- Spring Data JPA
- Hibernate
- Thymeleaf
- H2 Database 2.4.240
- Maven
- Visual Studio Code


## Förberedelser

För att köra projektet behöver Java JDK 21 vara installerat.

Projektet innehåller Maven Wrapper, vilket innebär att
Maven inte behöver installeras separat.

Kontrollera Java-versionen genom att köra:

```bash
java -version
```


## Starta applikationen

1. Klona projektet från GitHub.
2. Öppna projektmappen i VS Code eller IntelliJ IDEA.
3. Öppna terminalen i mappen som innehåller pom.xml.
4. Kör följande kommando.

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS och Linux:

```bash
./mvnw spring-boot:run
```

5. Öppna följande adress i webbläsaren:

http://localhost:8080/

6. För att skapa teaterns platser i databasen, öppna:

http://localhost:8080/bootstrap

Databasen fylls då med 540 platser om den är tom.


## H2-databasen

H2 Console finns på följande adress:

http://localhost:8080/h2-console

Använd följande anslutningsuppgifter:

| Inställning | Värde |
|---|---|
| Driver Class | org.h2.Driver |
| JDBC URL | jdbc:h2:file:./theater |
| User Name | sa |
| Password | Lämnas tomt |

Klicka på Connect.

För att visa samtliga platser, kör:

```sql
SELECT * FROM SEATS;
```

För att kontrollera antalet platser, kör:

```sql
SELECT COUNT(*) FROM SEATS;
```

Förväntat resultat är 540 platser efter bootstrap.

För att visa alla platser i rad A, kör:

```sql
SELECT * FROM SEATS WHERE SEAT_ROW = 'A';
```


## Testa funktionaliteten

### Test 1 – Hello World

Öppna:

http://localhost:8080/helloworld

Förväntat resultat:

Hello World!


### Test 2 – Kontrollera en plats

1. Öppna http://localhost:8080/bootstrap
2. Välj platsnummer 10.
3. Välj rad A.
4. Klicka på Check availability.

Förväntat resultat:

Seat A-10 is available. Price: 21.00 (Best View)


### Test 3 – Kontrollera en ogiltig plats

Öppna en ny terminal medan applikationen körs.

Kör följande kommando i Windows:

```powershell
curl.exe -s -X POST -d "selectedSeatNum=99&selectedSeatRow=A" http://localhost:8080/checkAvailability
```

Förväntat meddelande i HTML-svaret:

The selected seat does not exist.


### Test 4 – Kontrollera databasen

Öppna H2 Console och kör:

```sql
SELECT * FROM SEATS;
```

Kontrollera att det finns 540 platser och att varje
plats har ett automatiskt genererat ID.


## Projektstruktur

- control – Controller och formulärhantering.
- domain – Seat-entiteten.
- services – Teaterlogik och tillgänglighetskontroll.
- data – Repository för databashantering.
- templates – HTML-filer som används av Thymeleaf.
- application.properties – Databaskonfiguration.
- pom.xml – Beroenden och projektkonfiguration.
- answers.md – Svar på inlämningsuppgiftens frågor.


## Begränsningar

BookingService returnerar true för befintliga platser
enligt övningens instruktioner.

Applikationen kontrollerar därför platsernas tillgänglighet
men innehåller ännu ingen riktig bokningsfunktion.


## Frågor och svar

Samtliga frågor från del 1 och del 2 finns i answers.md.