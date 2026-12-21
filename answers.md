# Answers

## Del 1: Kotlin och Spring Boot
### 1.1 MainController & Spring MVC
#### 1.1.a 
I denna applikation är MainController en layer som "pratar" med html filen seatBooking.html samt service layern. 
BookingService och TheaterService innehåller affärslogik. MainController får information från service och skickar vidare till vyn som presenteras för användaren. 

i. Model innehåller den data som vyn behöver för att genomföra korrekt rendering, vilket MainController ser till att fylla i.

ii. Vyn är html-sidorna (delveis genererade av Thymeleaf), som interagerar med MainController genom att

iii. MainController är den del av programmet som ansvarar för hur sidan skall agera, baserat på vad som görs i vyn. MainController tolkar kallelser från vyn och kontollerar vad som skall ske i backend genom att använda de service som finns tillgängliga. 

iv. service innehåller själva affärslogiken, och kontrollern är den som bestämmer när affärslogiken skall utföras, vilket den gör baserat på hur vyn är interagerad med. 

#### 1.1.b

Användaren klickar på Check availability. Vyn skickar till MainController-endpointen en bean som innehåller den data som fylldes i av användaren. I kontrollern kan vi då accessa informationen som bean innehåller, i detta fall selectedSeatNum och selectedSeatRow. MainController kallar på theaterService metoden find() som i sin tur söker platsen i seat listan coh returnerar den platsen. Det som händer näst beror på vad som returneras av theaterService metoden find(). Null indikerar att platsen inte hittades. Då skickas användaren meddelandet "Seat not found". Om platsen finns, kontrolleras om platsen är ledig genom att kalla på bookingService metoden isSeatFree(). Beroende på svaret vi får från denna metod, skickas ett passande meddelande till användaren genom bean. 


### 1.2 Kotlin jämfört med Java
- Kortare syntax och mindre boilerplate. Ju mindre kod, desto färre buggar - åtminstonde i teorin...

Exempel: Java vs Kotlin
```Java 
    public class Seat {
        private char seatRow;
        
        public Seat(char seatRow) {
            this.seatRow = seatRow;
        }
        
        public char getSeatRow() {
            return seatRow;
        }
}
```

```Kotlin
    class Seat(
        var seatRow: Char = 'A'
    )

```

- Null-säkerhet

Variabler kan inte vara null som standard vilket förhindrar NullPointerException.
Exempel: Här kan seatRow inte vara null. Vi kan göra det till nullable med ?-tecknet men här kan det vara bra att det inte är det så att man inte råkar skapa en Seat som inte har något seatRow.
```Kotlin
    var seatRow: Char = 'A'
```

- Namngivna argument

I Kotlin kan man ange argument när man anropar en funktion eller konstruktor. Detta kan göra koden mer lättläst.
I detta exemepel vill vi skapa en Seat objket utan att ange ID-värde. ID:t har default värde null. Att namnge argument kan vi tydligt visa vilka värden vi vill skicka till konstruktorn.
```Kotlin
    for (row in 'A'..'O') {
        for (num in 1..36) {
            hiddenSeats.add(Seat(seatRow = row, num = num, price = getPrice(row, num), description = getDescription(row, num)))
        }
    }
```

### 1.3 Förbättra find()-funktionen
#### 1.3.a-b
Den ursprungliga implementationen hanterar inte null-fallet. Med Kotlin och Jpa så får man antingen kasta ett exception
eller göra Seat nullable. 

```Kotlin
    // gör Seat nullable med ?-tecknet
    fun find(seatNum : Int, row : Char) : Seat? {
        for ( seat in seats) {
            if (seat.seatRow == row && seat.num == seatNum) {
                return seat
            }
        }

        return null
    }
```
#### 1.3.c-d
MainController kallar på find() funktionen så vi behöver ta hand om det eventuella null-värdet där. Om platsen inte finns, dvs. funktionen returnerar null, får vi skicka ett  meddelande till användaren. 
```Kotlin
    // kontrollera om platsen finns
    bean.result = if (selectedSeat == null) {
        "Seat not found"
    } else {
        // bookingService kontrollerar om platsen är ledig
        val available = bookingService.isSeatFree(selectedSeat)
        "Seat $selectedSeat is ${
        if (available) "available" else "booked"
        }"
    }
```

## Del 2: Kotlin JPA exercises
### 2.1 Seat & SeatRepository
#### 2.1.a-b
Seat-entity representerar en plats i applikationen. Vi markerar Seat klassen med @Entity, klassens egenskaper motsvarar kolumner i tabellen och vi markerar primärnyckel med @Id så att Hibernate vet att klassen ska "mappas" till en databastabell och tvärtom med rätt primärnyckel och rätta kolumner. SeatRepository är ansvarig för att kommunicera med databasen genom Hibernate. Hibernate är också ansvarig för att generera rätt SQL-frågor samt att mappa resultatet från databasen tillbaka till Kotlin-objekt. 

### 2.2 Nullsäkerhet i Kotlin och JPA
Variabler i Kotlin är per automatik non-nullable. Om du vill göra en variabel nullable får du använda ? tecknet (ex. Long?)

En JPA-entity behöver ett id och databasen kan autogenerera det åt oss om vi använder oss av @GeneratedValue. Men innan objektet sparas i databasen behöver man skapa objektet och sen spara det i databasen. Om vi vill att databasen autogenererar id:t åt oss kan inte vi själva ge det något värde och då behöver det kunna vara null.

Man kan hantera ett värde som eventuellt är null med en if-sats. Kolla om ett värde är null och agera utfrån det. Man kan också fånga NullPointerException (dock rekommenderas inte). Ett exempel är när MainController kallar på theaterService find() metod som kan returnera null. Då kan man hantera null-värdet med en if-sats. Se exemplet [1.3.c](#13c)

### 2.3 Skapa initial data
1. TheaterService har en mutable lista av seats.
2. I TheaterService constructor instansieras listans objekt. Nu har vi en lista av platser.
3. I MainController createInitialData() kallar theaterService.seats getter för att hämta listan med dess innehåll.
4. seatReposotory.saveAll tar in denna lista som argument.
5. seatRepository.saveAll sparar alla element ur listan in i databasen. 
6. createInitialData() funktionen returnerar resultatet av homePage anropet. 
7. homePage(model) i sin tur returnerar vyn seatBooking

### 2.4 Hämta platser från databasen

Ett exempel på en metod i SeatRepository som hämtar alla platser i en viss rad, till exempel rad A

```Kotlin
    fun findBySeatRow(seatRow: Char): List<Seat>
```

```Kotlin
        seatRepository.findBySeatRow('A')
```

Spring Data JPA har färdiga metoder för CRUD-operationer, exempelvis findAll(), findById(id) och save(entity). Dessa metoder behöver man inte skriva i interfacet som implementerar JpaRepository då de ärvs från JpaRepository. Spring Data kan också skapa SQL utifrån metodnamnet, exempelvis findBy-följd av namnet på propertyn: findBySeatRow(row), findByNum(seatNum), findByPrice(price). Dessa kallas för Derived Query Methods och man behöver alltså inte själv skriva SQL.

### 2.5 Vanlig klass eller data class?
Data klass används när klassens främsta syfte är att representera data. Data klass genererar t.ex. toString(), equals() och hashCode() automatiskt baserad på primärkonstuktorn. Att använda en data klass för Seat kan bli ett problem då ID:t ändras från null till ett Long när objektet sparas i databasen. De automatiskt skapade hashCode(), som är baserat på primärkonstruktorn, kan ändras och skapa problem om objektet har används i HashSet eller HashMap. 

Problem med FetchType.LAZY. Exempel: vi har två entities, Order och OrderDetail, som har en bidirectional one-to-many och many-to-one relation. Vi vill hämnta all data från en order. Med fetch type eager laddar Hibernate upp all data om ordern inklusive order details. Om vi använder oss av fetch type lazy, laddar Hibernate inte upp order detail. Då kan Hibernate skapa en proxy från order klassen. Detta kan bli ett problem om vi använder data klass då data klasser är final så man kan inte ärva från dom.

### 2.6 Databasgenererade ID:n
@Id annoteringen betyder att vi markerar detta entitetens fält som primärnyckel i databasen. Med @GeneratedValue säger 
vi hur vi vill att ID genereras. Om vi vill att ID genereras automatiskt, anger vi t.ex. strategy = IDENTITY. Det betyder att ID genereras automatiskt när entiteten sparas i databasen. Vi använder Long? för ID för att det ska kunna vara antingen en Long eller null. Vi behöver skapa objektet först innan vi kan spara det i databasen. Om vi använder oss av @GeneratedValue kommer databasen generera ID åt oss och då vill vi inte göra det. Då behöver vi kunna sätta ID:t till null när vi skapar objektet, innan det sparas i databasen och tilldelas ett ID. ID:t får sitt värde alltså först när vi sparar objektet i databasen. 