# Rush Hour – parancssoros játék (Programozási technológiák beadandó)

Kétszemélyes (ember kontra gép) Rush Hour csúszóblokk-játék egy tetszőleges `N x M` méretű táblán
(alapértelmezés: 6 sor x 12 oszlop). Java 21, Maven, JUnit 5, Mockito, Logback, H2 (JDBC).

## Építés és futtatás

```bash
mvn clean install                                   # fordítás, tesztek, checkstyle, JaCoCo ellenőrzés, futtatható JAR
java -jar target/rush-hour-1.0.0-jar-with-dependencies.jar            # level.txt pályával indul
java -jar target/rush-hour-1.0.0-jar-with-dependencies.jar sajat.txt  # egyedi pályafájllal
```

* Ha a megadott (vagy alapértelmezett `level.txt`) pályafájl hiányzik vagy hibás, a program a beégetett
  alapértelmezett pályán indul (`DefaultLevel`).
* Windows alatt az ékezetes kiírás miatt érdemes előtte a `chcp 65001` parancsot kiadni.
* A naplók a `logs/rushhour.log` fájlba kerülnek, a high score adatbázis a `data/` mappába (H2 fájl).

## A játék

* A tábla soronként számozott (1, 2, 3, ...), az oszlopokat betűk jelölik (a, b, c, ...).
* A járművek 1 dimenziósak, legalább 2 hosszúak, tájolásuk (vízszintes/függőleges) állandó. A pályán
  nagybetű (A-Z) az azonosítójuk.
* A humán játékos (`A` céljármű) kezd. Bármelyik járművet (sajátot, ellenfélét, akadályt) elcsúsztathatod a
  tengelye mentén akárhány egybefüggő szabad mezővel; átugrani, átfedni, a pályáról lelépni nem lehet.
* Győz az, aki előbb kivezeti a saját céljárművét a kijáratán. A kijutáshoz a céljármű útjának a kijáratig
  szabadnak kell lennie, és a szabad mezők számánál nagyobb lépésszámot kell megadni (pl. `A R 9`).
* A gép egyszerű: véletlenszerűen választ egy járművet, annak pedig egy véletlen lehetséges lépését (ha a
  kiválasztott járműnek nincs lépése, másikat választ).

### Parancsok

| Parancs | Jelentés |
| --- | --- |
| `A R 2` vagy `move A right 2` | az A jármű 2 mezőt jobbra (U fel, D le, L balra, R jobbra; a szám elhagyható = 1) |
| `help` | súgó |
| `scores` | high score táblázat |
| `save [fájl]` / `load [fájl]` | az aktuális állás mentése / pálya betöltése szöveges fájlból (alapértelmezés: `save.txt`) |
| `savexml [fájl]` / `loadxml [fájl]` | folyamatban lévő játék mentése / folytatása XML-ből (alapértelmezés: `save.xml`) |
| `quit` | kilépés |

### Pályafájl formátuma

```
# megjegyzés
6 12                  <- sorok oszlopok
..C..EE.....          <- rács: '.' üres, A-Z jármű (hossz és tájolás a rácsból adódik)
...
HUMAN A RIGHT         <- játékos, céljármű, a kijárat iránya (LEFT/RIGHT/UP/DOWN)
MACHINE B LEFT
```

## Felépítés

```
hu.nye.progtech.rushhour
├── Main                    belépési pont, függőségek összekötése
├── model                   immutable VO osztályok: Board, Vehicle, Position, Move, Goal, Level, ...
├── service                 Game (start()), MoveService (szabályok), MachinePlayer, DefaultLevel
├── persistence             TextLevelCodec, XmlGameCodec, JdbcScoreRepository (+ ScoreRepository interfész)
└── ui                      ConsoleUi, CommandParser, Command, BoardRenderer
```

A játékmenet nem a `main` metódusban, hanem a `Game.start()` hívásában zajlik.

## Követelmények teljesítése

| Elvárás | Hol |
| --- | --- |
| Java 21 Maven projekt, .gitignore | `pom.xml`, `.gitignore` |
| jar, assembly, jacoco, checkstyle plugin | `pom.xml` (`config/checkstyle.xml` a szabályokkal) |
| JUnit 5, Mockito, Logback függőség | `pom.xml` |
| VO osztályok (equals/hashCode/toString, immutability) | `model` csomag (record-ok és immutable `Board`) |
| Teljes játékmenet, pálya fájlból / beégetett pálya | `Game`, `TextLevelCodec`, `DefaultLevel` |
| Pálya betöltése / állás kiírása szövegfájlba | `load` / `save` parancs |
| Egységtesztek, 80% lefedettség (JaCoCo check) | `src/test`, `jacoco-maven-plugin` (`verify` fázis) |
| Győzelmek tárolása adatbázisban, high score | `JdbcScoreRepository`, `scores` parancs |
| Opcionális: folyamatban lévő játék XML-be mentése/visszatöltése | `XmlGameCodec`, `savexml` / `loadxml` |
