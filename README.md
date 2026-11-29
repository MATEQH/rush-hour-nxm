# 🚗 Rush Hour NxM (Command Line Edition)

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.8+-blue?style=flat-square&logo=apachemaven)
![JUnit5](https://img.shields.io/badge/JUnit-5.11.3-25A162?style=flat-square&logo=junit5)
![Mockito](https://img.shields.io/badge/Mockito-5.14.2-78A641?style=flat-square)
![H2 Database](https://img.shields.io/badge/Database-H2_2.3.232-003545?style=flat-square)
![Checkstyle](https://img.shields.io/badge/Checkstyle-Passed-brightgreen?style=flat-square)
![JaCoCo](https://img.shields.io/badge/JaCoCo-80%25+_Coverage-success?style=flat-square)

> **🎓 Egyetemi beadandó projekt:** Ez a projekt a **Nyíregyházi Egyetem** *Programozási technológiák* tantárgyának féléves beadandó feladataként készült.

A klasszikus **Rush Hour** csúszó-blokk logikai játék kétszemélyes (**Humán vs. AI**), parancssoros **Java 21** implementációja, amely egy $N \times M$-es (alapértelmezetten $6 \times 12$-es) rácstáblán játszódik. A projekt tiszta, rétegzett architektúrára, immutábilis adatmodellekre, JSON-alapú pálya- és álláskezelésre, beágyazott H2 JDBC ranglistára, valamint szigorú kódminőségi és tesztlefedettségi ellenőrzésekre épül.

---

## 📑 Tartalomjegyzék

- [Játékmenet és Szabályok](#-játékmenet-és-szabályok)
- [Konzolos Megjelenítés](#-konzolos-megjelenítés)
- [Parancsok és Irányítás](#-parancsok-és-irányítás)
- [Architektúra és Modulok](#-architektúra-és-modulok)
- [Pályafájl (JSON) Formátum](#-pályafájl-json-formátum)
- [Adatbázis és Naplózás](#-adatbázis-és-naplózás)
- [Telepítés, Build és Futtatás](#-telepítés-build-és-futtatás)
- [Kódminőség és Tesztelés](#-kódminőség-és-tesztelés)
- [Projekt Struktúra](#-projekt-struktúra)
- [Technológiák és Függőségek](#-technológiák-és-függőségek)

---

## 🎮 Játékmenet és Szabályok

* **Cél:** A két játékos egy-egy dedikált céljárművet próbál eljuttatni a tábla szélén található saját kijáratához (`ExitPoint`):
  * **Humán játékos (`A`):** a jobb oldali kijáratot (`> [A kijárat]`, alapértelmezetten a 3. sor jobb szélén, `row: 2, col: 11`) próbálja elérni.
  * **Gépi ellenfél (`B`):** a bal oldali kijáratot (`[B kijárat] <`, alapértelmezetten a 4. sor bal szélén, `row: 3, col: 0`) próbálja elérni.
* **Lépésszabályok:**
  * A soron lévő játékos **bármelyik a pályán lévő járművet** (a sajátját, az ellenfélét vagy egy semleges akadályt) elcsúsztathatja annak rögzített orientációja mentén:
    * `HORIZONTAL`: csak balra (`LEFT`) vagy jobbra (`RIGHT`) mozoghat.
    * `VERTICAL`: csak felfelé (`UP`) vagy lefelé (`DOWN`) mozoghat.
  * **Többlépéses csúsztatás:** Egy jármű egy körben több egybefüggő üres mezőt is haladhat (`steps >= 1`), de a szabálymotor lépésről lépésre ellenőrzi az útvonalat: nem ugorhat át más járműveket, és nem léphet le a tábláról.
* **Körök menete:**
  1. Induláskor a játékos megadja a nevét (üres Enter esetén alapértelmezett: `Jatekos`), majd kiválasztja a kezdőpályát (fájlból betöltés vagy véletlenszerű generálás).
  2. A humán játékos lépése után a rendszer azonnal ellenőrzi, hogy valamelyik céljármű elérte-e a kijáratát.
  3. Ha még nincs győztes, a gépi ellenfél (`RandomAiPlayer`) végrehajt egy érvényes lépést, majd a következő kör elején ismét megtörténik a tábla kirajzolása és a győzelem ellenőrzése.
  4. Győzelem esetén a nyertes neve és győzelme bekerül a H2 adatbázisba, majd megjelenik az aktuális High Score ranglista.

---

## 🖥️ Konzolos Megjelenítés

A `ConsoleRenderer` az oszlopokat betűkkel (`a`–`l`), a sorokat 1-től indexelt számokkal (`1`–`6`) jelöli, az üres mezőket `.` karakterrel, a járműveket pedig a saját egykarakteres azonosítójukkal (`A`, `B`, `C`, `D`, ...) jeleníti meg.

Példa az alapértelmezett `board.json` pálya kezdőállására:

```text
                a b c d e f g h i j k l 
              +-------------------------+
             1| . . . . . . . . . . . . |
             2| . . . . C . . . . . . . |
             3| . A A . C . . D . . . . > [A kijárat]
[B kijárat]  4< . . . . C . . D . B B . |
             5| . . . . . . . D . . . . |
             6| . . . . . . . . . . . . |
              +-------------------------+
```

---

## ⚡ Parancsok és Irányítás

A játék során a következő parancsok használhatók (a parancsok és iránykódok kis- és nagybetű-függetlenek):

| Parancs | Leírás | Elfogadott értékek / Példa |
| :--- | :--- | :--- |
| `<Jármű> <Irány> <Lépés>` | Jármű elcsúsztatása a megadott irányba és lépésszámmal | Irányok: `U`/`UP`/`FEL`, `D`/`DOWN`/`LE`, `L`/`LEFT`/`BAL`, `R`/`RIGHT`/`JOBB`<br>Példa: `A R 3` vagy `c d 2` |
| `SAVE <fájlnév.json>` | Az aktuális táblaállás elmentése JSON fájlba | `SAVE mentes.json` |
| `LOAD <fájlnév.json>` | Korábban elmentett táblaállás visszatöltése JSON fájlból | `LOAD mentes.json` |
| `SCORES` | A H2 adatbázisban tárolt High Score ranglista megjelenítése | `SCORES` |
| `EXIT` | Azonnali kilépés a játékból | `EXIT` |

---

## 🏗️ Architektúra és Modulok

A projekt tiszta felelősségi körökre bontott csomagszerkezetet követ, ahol a függőségek példányosítása és összekötése (Dependency Injection) a `Main` osztályban történik.

### 1. Adatmodell (`me.matthew.rushhour.model`)
Minden modellosztály immutábilis Value Object vagy Java `record`:
* **`BoardState`**: A tábla teljes állapotát írja le (`rows`, `cols`, `vehicles` módosíthatatlan `Map<Character, Vehicle>`, `humanExit`, `aiExit`). Lombok `@Value`, `@Builder(toBuilder = true)` és `@Jacksonized` annotációkkal rendelkezik.
* **`Vehicle`**: Java `record` (`id`, `start`, `length`, `orientation`). Kiszámítja az általa elfoglalt koordinátákat (`getOccupiedCoordinates()`), és új példányt ad vissza elmozgatáskor (`movedBy(Direction, int)`).
* **`Coordinate`**: 0-indexelt `(row, col)` rácskoordináta `record`, Jackson `@JsonCreator` támogatással.
* **`ExitPoint`**: Összerendeli a céljármű azonosítóját (`targetVehicleId`) a célkoordinátával (`exitCoordinate`).
* **`Orientation`**: `HORIZONTAL` vagy `VERTICAL`.
* **`Direction`**: `UP`, `DOWN`, `LEFT`, `RIGHT` enum, irányvektorokkal (`deltaRow`, `deltaCol`) és a magyar/angol parancskódok feldolgozásával (`fromCode`).

### 2. Üzleti logika (`me.matthew.rushhour.service`)
* **`Game`**: A fő interaktív játékciklust vezérli (`start()`), kezeli a pálya kiválasztását (`selectInitialBoard`), beolvassa a konzolról érkező parancsokat, meghívja a motort, az AI-t és a perzisztencia réteget.
* **`GameEngine`**: Állapotmentes szabálymotor.
  * `isValidMove(...)`: Ellenőrzi a pozitív lépésszámot, a jármű létezését, az orientációnak megfelelő irányt, valamint lépésenként (`1..steps`) a pályahatárt és az ütközéseket.
  * `applyMove(...)`: Érvényes lépés esetén új, immutábilis `BoardState` példányt ad vissza; érvénytelen lépésnél figyelmeztetést naplóz és `IllegalArgumentException`-t dob.
  * `getValidMovesForVehicle(...)`: Összegyűjti egy adott jármű összes érvényes lépésopcióját (`MoveOption` record).
  * `checkWinner(...)`: Megvizsgálja, hogy a humán vagy az AI céljárműve lefedi-e a saját kijárati koordinátáját.
* **`RandomAiPlayer`**: A táblán található járművek azonosítóit véletlenszerűen megkeveri, majd az első olyan járműhöz, amelynek van érvényes lépése, véletlenszerűen választ egyet a `GameEngine.getValidMovesForVehicle()` által visszaadott opciók közül.
* **`RandomBoardGenerator`**: Garantáltan ütközésmentes, alapértelmezett $6 \times 12$-es pályát generál (`generate6x12Board()`):
  * Elhelyezi a humán (`A`, 2. indexű sor) és az AI (`B`, 3. indexű sor) 2 hosszúságú horizontális céljárművét.
  * Elhelyez eléjük 1-1 függőleges akadályt (`C`, `D`, hossz: 3).
  * Hozzáad további 3–5 véletlenszerű (2 vagy 3 hosszú, horizontális vagy vertikális) akadályjárművet úgy, hogy a céljárművek sorában (`row = 2` és `row = 3`) ne blokkolja őket újabb horizontális járművel.

### 3. Perzisztencia és Megjelenítés (`persistence`, `ui`)
* **`BoardJsonRepository`**: Jackson `ObjectMapper` segítségével (`INDENT_OUTPUT`) olvassa és írja a JSON pálya- és mentésfájlokat (`loadFromJson`, `saveToJson`). A `loadOrDefault` metódus hiányzó vagy hibás fájl esetén automatikusan egy beépített, 6 járműből álló (`A`–`F`) alapértelmezett $6 \times 12$-es táblát hoz létre (`createDefault6x12Board()`).
* **`HighScoreRepository`**: Beágyazott H2 JDBC adatbázisban tárolja a győzelmeket `PreparedStatement` és `MERGE INTO` lekérdezések segítségével.
* **`ConsoleRenderer`**: Szöveges ASCII táblát és formázott High Score ranglistát állít elő (`render`, `renderHighScores`).

---

## 📄 Pályafájl (JSON) Formátum

A pályák és mentett játékállások JSON formátumban tárolódnak, 0-indexelt `(row, col)` koordinátákkal. A gyökérkönyvtárban található `board.json` felépítése:

```json
{
  "rows" : 6,
  "cols" : 12,
  "vehicles" : {
    "A" : {
      "id" : "A",
      "start" : { "row" : 2, "col" : 1 },
      "length" : 2,
      "orientation" : "HORIZONTAL"
    },
    "B" : {
      "id" : "B",
      "start" : { "row" : 3, "col" : 9 },
      "length" : 2,
      "orientation" : "HORIZONTAL"
    },
    "C" : {
      "id" : "C",
      "start" : { "row" : 1, "col" : 4 },
      "length" : 3,
      "orientation" : "VERTICAL"
    },
    "D" : {
      "id" : "D",
      "start" : { "row" : 2, "col" : 7 },
      "length" : 3,
      "orientation" : "VERTICAL"
    }
  },
  "humanExit" : {
    "targetVehicleId" : "A",
    "exitCoordinate" : { "row" : 2, "col" : 11 }
  },
  "aiExit" : {
    "targetVehicleId" : "B",
    "exitCoordinate" : { "row" : 3, "col" : 0 }
  }
}
```

---

## 💾 Adatbázis és Naplózás

### H2 Adatbázis
* **Kapcsolati URL:** `jdbc:h2:./rushhour_db;AUTO_SERVER=TRUE` (felhasználó: `sa`, jelszó üres).
* **Séma:** A `HighScoreRepository` induláskor automatikusan létrehozza a táblát, ha még nem létezik:
  ```sql
  CREATE TABLE IF NOT EXISTS high_scores (
      player_name VARCHAR(100) PRIMARY KEY,
      wins INT NOT NULL
  )
  ```
* **Lekérdezés:** A ranglista a győzelmek száma szerint csökkenő, egyenlőség esetén név szerint növekvő sorrendben jelenik meg (`ORDER BY wins DESC, player_name ASC`).
* Az adatbázis fájl (`rushhour_db.mv.db`) a munkakönyvtárban jön létre.

### Naplózás (SLF4J + Logback)
* A naplózás konfigurációja a `src/main/resources/logback.xml` fájlban található.
* Annak érdekében, hogy a konzolos játékfelület tiszta maradjon, minden `INFO` és magasabb szintű esemény (lépések, érvénytelen próbálkozások, fájlbeolvasás/mentés, adatbázis-hibák) kizárólag a **`rushhour.log`** fájlba íródik hozzáfűző (`append=true`) módban.

---

## 🚀 Telepítés, Build és Futtatás

### Előfeltételek
* **JDK 21** vagy újabb
* **Apache Maven 3.8+**
* **Git** (a repository klónozásához)

### 1. Repository klónozása
```bash
git clone https://github.com/MATEQH/rush-hour-nxm.git
cd rush-hour-nxm
```

### 2. Build és ellenőrzések (Maven)
A teljes ellenőrzési lánc (Checkstyle + JUnit 5 tesztek + 80%-os JaCoCo kódlefedettség-ellenőrzés + Fat JAR csomagolás) futtatása:

```bash
mvn clean install
```

Hasznos további Maven parancsok:
* `mvn validate` – Csak a Checkstyle kódminőség-ellenőrzés futtatása.
* `mvn test` – Egységtesztek futtatása és JaCoCo riport generálása.
* `mvn verify` – Tesztek + a minimum 80%-os utasítás-lefedettségi küszöb (`jacoco:check`) ellenőrzése.
* `mvn package` – Gyors újracsomagolás módosítás után.

### 3. Indítás a generált JAR fájlból
A `maven-assembly-plugin` a `target/` mappában hozza létre az összes függőséget tartalmazó futtatható JAR fájlt:

```bash
java -jar target/rush-hour-nxm-1.0.0-jar-with-dependencies.jar
```

*(Megjegyzés: Amennyiben több Java verzió van telepítve a rendszerre, ellenőrizd a `java -version` kimenetével, hogy legalább Java 21 aktív-e. A játék közvetlenül IDE-ből, például IntelliJ IDEA-ból is indítható a `me.matthew.rushhour.Main` osztály futtatásával.)*

---

## 🧪 Kódminőség és Tesztelés

### Checkstyle
A `checkstyle.xml` konfiguráció a Maven `validate` fázisában automatikusan lefut (`failsOnError=true`), és az alábbi szabályokat kényszeríti ki UTF-8 kódolás mellett:
* `UnusedImports` – Felesleges importok tiltása
* `NeedBraces` – Kötelező kapcsos zárójelek vezérlési szerkezeteknél
* `EmptyBlock` – Üres kódblokkok tiltása
* `EqualsHashCode` – Konzisztens `equals`/`hashCode` felüldefiniálás
* `SimplifyBooleanReturn` – Felesleges `if-else` logikai visszatérések egyszerűsítése

### Egységtesztek és Lefedettség (JUnit 5 + Mockito + JaCoCo)
* **`GameEngineTest`**: Érvényes és érvénytelen lépések, ütközésvizsgálat, pályahatárok, immutabilitás és győzelmi feltételek tesztelése.
* **`GameTest`**: A teljes játékciklus, a parancsok (`SCORES`, `SAVE`, `LOAD`, hibás bemenet), az AI lépés és a győzelmi folyamat tesztelése `Mockito` mockokkal és `@TempDir` segítségével.
* **`RandomAiPlayerTest`**: AI döntéshozatalának és lépés nélküli állapotának tesztelése `GameEngine` mockolásával.
* **`RandomBoardGeneratorTest`**: A generált $6 \times 12$-es táblák méretének, átfedésmentességének és érvényes kezdőállapotának ellenőrzése.

A **JaCoCo** a `verify` fázisban ellenőrzi, hogy az üzleti logika (`service` csomag) elérje a **minimum 80%-os utasítás-lefedettséget (`INSTRUCTION COVEREDRATIO >= 0.80`)** *(kizárva: `Main`, `model/**`, `ui/**`, `persistence/**`)*. A részletes HTML riport a `mvn test` vagy `mvn verify` után megtekinthető a `target/site/jacoco/index.html` fájlban.

---

## 📁 Projekt Struktúra

```text
rush-hour-nxm/
├── .gitignore                                   # Git kizárások (target/, *.log, *.mv.db, IDE fájlok)
├── pom.xml                                      # Maven konfiguráció, függőségek és pluginok
├── checkstyle.xml                               # Kódformázási és Clean Code szabályrendszer
├── board.json                                   # Alapértelmezett 6x12-es kezdőpálya JSON formátumban
├── README.md                                    # Projekt dokumentáció
└── src/
    ├── main/
    │   ├── java/me/matthew/rushhour/
    │   │   ├── Main.java                        # Belépési pont, függőségek példányosítása (DI)
    │   │   ├── model/                           # Immutábilis Value Objectek, recordok és enumok
    │   │   │   ├── BoardState.java              # A teljes tábla pillanatnyi állapota
    │   │   │   ├── Coordinate.java              # 0-indexelt (row, col) rácspozíció
    │   │   │   ├── Direction.java               # Mozgási irányok (UP, DOWN, LEFT, RIGHT)
    │   │   │   ├── ExitPoint.java               # Céljármű és kijárati koordináta összerendelése
    │   │   │   ├── Orientation.java             # Jármű orientáció (HORIZONTAL, VERTICAL)
    │   │   │   └── Vehicle.java                 # Jármű record (id, start, length, orientation)
    │   │   ├── service/                         # Üzleti logika és játékvezérlés
    │   │   │   ├── Game.java                    # Fő játékciklus és felhasználói parancsok kezelése
    │   │   │   ├── GameEngine.java              # Szabálymotor (validáció, mozgatás, győzelem ellenőrzése)
    │   │   │   ├── RandomAiPlayer.java          # Véletlenszerű érvényes lépéseket választó gépi ellenfél
    │   │   │   └── RandomBoardGenerator.java    # Ütközésmentes 6x12-es véletlen pályák generálása
    │   │   ├── persistence/                     # Adatmegőrzés (JSON és SQL)
    │   │   │   ├── BoardJsonRepository.java     # Pályák és mentések olvasása/írása Jacksonnal
    │   │   │   └── HighScoreRepository.java     # Győzelmek tárolása beágyazott H2 JDBC adatbázisban
    │   │   └── ui/                              # Megjelenítési réteg
    │   │       └── ConsoleRenderer.java         # Konzolos tábla- és ranglista-kirajzolás
    │   └── resources/
    │       └── logback.xml                      # Logback fájlalapú naplózás konfigurációja (rushhour.log)
    └── test/
        └── java/me/matthew/rushhour/service/    # Egységtesztek (JUnit 5 + Mockito)
            ├── GameTest.java                    # Játékciklus és parancsfeldolgozás integrált tesztje
            ├── GameEngineTest.java              # Szabálymotor és ütközésvizsgálat tesztjei
            ├── RandomAiPlayerTest.java          # AI viselkedés tesztelése Mockito mockolással
            └── RandomBoardGeneratorTest.java    # Pályagenerálás validációs tesztjei
```

---

## 🔧 Technológiák és Függőségek

| Technológia / Könyvtár | Verzió | Szerep a projektben |
| :--- | :--- | :--- |
| **Java** | 21 | Alapnyelv (`record`, `switch` expression, text blocks) |
| **Apache Maven** | 3.8+ | Build és függőségkezelés (`jar` 3.4.2, `assembly` 3.7.1, `compiler` 3.13.0) |
| **Lombok** | 1.18.36 | Boilerplate-csökkentés (`@Value`, `@Builder`, `@Jacksonized`, `@RequiredArgsConstructor`, `@Getter`, `@Slf4j`) |
| **Jackson Databind** | 2.18.1 | JSON alapú pálya- és játékállás-szerializáció |
| **H2 Database** | 2.3.232 | Beágyazott JDBC SQL adatbázis a High Score tárolásához |
| **SLF4J + Logback Classic** | 1.5.12 | Fájlalapú alkalmazásnaplózás (`rushhour.log`) |
| **JUnit Jupiter** | 5.11.3 | Egységtesztelés (`maven-surefire-plugin` 3.5.2) |
| **Mockito** | 5.14.2 | Függőségek mockolása a tesztekben |
| **JaCoCo** | 0.8.12 | Kódlefedettség-mérés és minőségi kapu (min. 80%) |
| **Maven Checkstyle Plugin** | 3.6.0 | Automatikus kódstílus- és szabályellenőrzés |
