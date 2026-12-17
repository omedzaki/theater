# Kotlin Spring Boot och JPA – Inlämningsuppgift

## Del 1 – Kotlin och Spring Boot

### 1. MainController och Spring MVC

MainController hanterar anrop från användaren och fungerar som
en koppling mellan vyn och applikationens logik.

Model används för att skicka information från controllern
till HTML-sidan. I vårt projekt skickas ett objekt av typen
CheckAvailabilityBackingBean med attributnamnet bean.

Thymeleaf använder informationen från modellen för att visa
platsnummer, rader och resultatet av kontrollen.

TheaterService används för att hitta den plats som användaren
har valt. BookingService används sedan för att kontrollera
om platsen är ledig.

När användaren skickar formuläret sker ett POST-anrop till
/checkAvailability. Spring kopplar formulärets värden till
CheckAvailabilityBackingBean med hjälp av @ModelAttribute.

Controllern hämtar platsen, kontrollerar tillgängligheten
och sparar resultatet i bean.result. Därefter visas
seatBooking.html igen med resultatet.


### 2. Kotlin jämfört med Java

Kotlin har flera fördelar jämfört med Java.

1. Mindre kod

I Kotlin behöver man inte skriva lika mycket kod för exempelvis
konstruktorer, getters och setters.

Exempel från projektet:

```kotlin
class CheckAvailabilityBackingBean {
    var selectedSeatNum: Int = 1
    var selectedSeatRow: Char = 'A'
}
```

2. Nullsäkerhet

Kotlin skiljer mellan variabler som får innehålla null
och variabler som inte får innehålla null.

Exempel:

```kotlin
var id: Long? = null
```

Frågetecknet innebär att variabeln får innehålla null.
Det hjälper utvecklaren att undvika NullPointerException.

3. Enklare konstruktorinjektion

I Kotlin kan beroenden deklareras direkt i klassens konstruktor.

```kotlin
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
)
```

Det gör att vi slipper skriva separata fält och en längre
konstruktor som vi ofta behöver göra i Java.


### 3. Förbättra find()-funktionen

#### a. Problemet med den ursprungliga implementationen

Om find() använder first() för att hitta en plats i listan
kan ett NoSuchElementException uppstå om platsen inte finns.

Applikationen kan då ge ett fel i stället för att visa ett
meddelande till användaren.

#### b. Förbättrad funktion

Genom att använda firstOrNull() i stället för first()
kan funktionen returnera null om ingen plats hittas.

```kotlin
fun find(num: Int, row: Char): Seat? {
    return hiddenSeats.firstOrNull {
        it.num == num && it.seatRow == row
    }
}
```

#### c. Vilka andra delar påverkas?

Eftersom returtypen ändras från Seat till Seat? måste
MainController kontrollera om resultatet är null innan
platsen används.

BookingService behöver inte ändras eftersom den fortfarande
ska ta emot en giltig Seat.

#### d. Uppdaterad kod i MainController

```kotlin
@PostMapping("/checkAvailability")
fun checkAvailability(
    @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
    model: Model
): String {

    val seat = theaterService.find(
        bean.selectedSeatNum,
        bean.selectedSeatRow
    )

    bean.result = if (seat == null) {
        "The selected seat does not exist."
    } else if (bookingService.isSeatFree(seat)) {
        "Seat ${seat.seatRow}-${seat.num} is available."
    } else {
        "The seat is already booked."
    }

    model.addAttribute("bean", bean)
    return "seatBooking"
}
```

På detta sätt kan applikationen hantera både platser som
finns och platser som inte finns.

Detta exempel gäller den tidigare listbaserade versionen
av TheaterService. I slutprojektet används i stället
SeatRepository och returtypen Seat. Där hanteras en saknad
plats genom EmptyResultDataAccessException.


## Del 2 – Kotlin JPA

### 1. Seat och SeatRepository

Seat är en JPA-entitet som representerar en plats i teatern.
Den innehåller information om platsens rad, nummer, pris,
beskrivning och ID.

Med annoteringen @Entity kan Hibernate hantera klassen
som en entitet i databasen.

```kotlin
@Entity
@Table(name = "seats")
class Seat(
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
)
```

SeatRepository används för att kommunicera med databasen.

```kotlin
interface SeatRepository : JpaRepository<Seat, Long>
```

Genom JpaRepository får vi tillgång till färdiga metoder
som saveAll(), findAll() och count().

Spring Data JPA tillhandahåller implementationen av
repositoryt. Hibernate hanterar sedan kopplingen mellan
Kotlin-objekten och databasen samt genererar de SQL-frågor
som behövs.

Det innebär att vi inte behöver skriva SQL manuellt för
vanliga databasoperationer.


### 2. Nullsäkerhet i Kotlin och JPA

En non-nullable variabel får inte innehålla null.

```kotlin
var selectedSeatNum: Int = 1
```

En nullable variabel får innehålla null och deklareras
med ett frågetecken efter datatypen.

```kotlin
var id: Long? = null
```

ID:t i Seat behöver kunna vara null eftersom platsen
ännu inte har fått något ID när objektet skapas.

Databasen genererar ID:t när platsen sparas.

Man kan hantera nullable värden med exempelvis en
if-sats:

```kotlin
if (seat.id != null) {
    println("The seat has an ID")
}
```

Man kan också använda safe call-operatorn och
Elvis-operatorn.

```kotlin
val seatId = seat.id?.toString() ?: "No ID"
```

Om ID:t är null används texten No ID i stället.


### 3. Skapa initial data

Funktionen createInitialData() används för att fylla
databasen med teaterns platser.

```kotlin
@GetMapping("/bootstrap")
fun createInitialData(model: Model): String {

    if (seatRepository.count() == 0L) {
        seatRepository.saveAll(theaterService.seats)
    }

    return homePage(model)
}
```

När användaren öppnar /bootstrap sker följande:

1. TheaterService innehåller en lista med 540 platser,
   fördelade på 15 rader och 36 platser per rad.

2. Controllern kontrollerar om databasen är tom.

3. seatRepository.saveAll() sparar samtliga platser
   från listan.

4. Hibernate utför SQL-anrop för att spara platserna
   i tabellen SEATS. Varje plats får ett genererat ID.

5. homePage(model) anropas och skapar ett nytt
   CheckAvailabilityBackingBean som läggs till i modellen.

6. Användaren får se bokningssidan igen.

Kontrollen med count() förhindrar att platserna sparas
på nytt när databasen redan innehåller platser.


### 4. Hämta platser från databasen

För att hämta alla platser i en viss rad kan vi skapa
följande metod i SeatRepository:

```kotlin
fun findAllBySeatRow(seatRow: Char): List<Seat>
```

Exempel på användning:

```kotlin
val seats = seatRepository.findAllBySeatRow('A')
```

Spring Data JPA tolkar metodens namn och ser att
SeatRow motsvarar egenskapen seatRow i Seat-entiteten.

Utifrån metodens namn skapas en databasfråga som hämtar
alla platser där seatRow motsvarar det värde som skickas in.

Frågan motsvarar ungefär följande SQL:

```sql
SELECT * FROM SEATS WHERE SEAT_ROW = 'A';
```

Vi behöver därför inte skriva SQL-frågan själva.


### 5. Vanlig klass eller data class?

En vanlig Kotlin-klass är ofta ett bättre val för
JPA-entiteter eftersom Hibernate hanterar objektens
identitet och livscykel.

En data class kan skapa problem av flera anledningar.

1. equals() och hashCode()

En data class genererar automatiskt equals() och
hashCode() utifrån egenskaperna i primärkonstruktorn.

Om exempelvis ID:t ändras från null till ett genererat
värde kan även objektets hashCode ändras. Det kan orsaka
problem om objektet finns i en HashSet eller HashMap.

2. copy()

En data class genererar automatiskt en copy()-funktion.
Om en JPA-entitet kopieras kan kopian få samma ID som
originalet, vilket kan skapa problem eftersom ID:t ska
representera en unik entitet i databasen.

3. toString()

En automatiskt genererad toString() kan också skapa
problem om entiteten har relationer som laddas först
när de används.

Kotlin-klasser är dessutom normalt final. I projektet
används Kotlin-plugins för att göra JPA-entiteter öppna
och skapa de konstruktorer som Hibernate behöver.


### 6. Databasgenererade ID:n

I Seat används följande annoteringar:

```kotlin
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
var id: Long? = null
```

@Id markerar att egenskapen är entitetens primärnyckel.
Den används för att identifiera varje plats i databasen.

@GeneratedValue innebär att ID:t genereras automatiskt.

GenerationType.IDENTITY innebär att databasen genererar
ID:t när en ny rad läggs till i tabellen.

När ett Seat-objekt skapas har det ännu inte sparats
i databasen. Därför är ID:t null från början.

När objektet sparas och en INSERT utförs får det sitt
genererade ID.

Datatypen Long? används eftersom den både kan innehålla
ett numeriskt ID och null.