# Lekcja 1: Szkielet projektu

Cel: działający projekt Gradle z Kotlinem, w którym `./gradlew run` wypisuje tekst, a `./gradlew test` przechodzi.

Pliki piszemy ręcznie zamiast `gradle init`, bo generator tworzy podprojekt `app` i katalog wersji, których tu nie potrzebujesz, a ręcznie zrozumiesz każdą linijkę.

## Czym jest Gradle

Gradle to narzędzie do budowania projektów na JVM (Java, Kotlin, Android) połączone z menedżerem zależności. Pobiera biblioteki, kompiluje kod, uruchamia testy i program, pakuje wynik do `.jar`.

Najbliżej mu do **cargo**: jedno narzędzie do zależności, budowania, testów i uruchamiania. **npm** to głównie menedżer pakietów i uruchamiacz skryptów, samo budowanie robi tam zwykle coś innego (tsc, vite).

| | cargo | npm | Gradle |
|---|---|---|---|
| Plik projektu | `Cargo.toml` | `package.json` | `build.gradle.kts` (+ `settings.gradle.kts`) |
| Rejestr bibliotek | crates.io | npmjs.com | Maven Central |
| Budowanie | `cargo build` | `npm run build` | `./gradlew build` |
| Uruchomienie | `cargo run` | `npm start` | `./gradlew run` |
| Testy | `cargo test` | `npm test` | `./gradlew test` |
| Katalog wyników | `target/` | `dist/` | `build/` |
| Dodanie biblioteki | `cargo add` | `npm install x` | ręczny wpis w `dependencies { }` |

Różnice, które zaskakują po cargo i npm:

- **Konfiguracja to kod, nie dane.** `build.gradle.kts` jest skryptem Kotlina, a nie plikiem TOML/JSON. Stąd bloki `plugins { }` i `dependencies { }` zamiast par klucz-wartość.
- **Sam Gradle prawie nic nie umie.** Kompilację Kotlina, zadanie `run` i resztę dodają wtyczki. Dlatego `build.gradle.kts` zaczyna się od `plugins { }`.
- **Pracuje na zadaniach (tasks).** `build`, `run`, `test` to zadania zależne od siebie nawzajem. `./gradlew build` uruchamia też testy, a `./gradlew tasks` pokazuje listę dostępnych.
- **Biblioteki nie lądują w projekcie.** Nie ma odpowiednika `node_modules`, pobrane pliki trafiają do wspólnego cache w `~/.gradle`.
- **Brak pliku lock domyślnie.** Wersje bibliotek podajesz dokładnie w `build.gradle.kts`, więc odpowiednik `Cargo.lock` jest opcjonalny.
- **Wrapper (`gradlew`).** Skrypt w repozytorium, który pobiera przypiętą wersję Gradle. Dzięki niemu projekt buduje się tak samo na każdej maszynie (krok 5).

## Postęp

- [x] 1. Zainstaluj Gradle
- [x] 2. Zainicjuj repozytorium
- [x] 3. Utwórz `settings.gradle.kts`
- [x] 4. Utwórz `build.gradle.kts`
- [x] 5. Wygeneruj wrapper
- [x] 6. Utwórz `.gitignore`
- [x] 7. Utwórz foldery
- [x] 8. Utwórz `Main.kt`
- [x] 9. Uruchom
- [x] 10. Sprawdź, że działają testy
- [ ] 11. Pierwszy commit

## 1. Zainstaluj Gradle

```bash
brew install gradle
```

## 2. Zainicjuj repozytorium

```bash
cd /Users/grzegorz/Desktop/Projekty/advent
git init
```

## 3. Utwórz `settings.gradle.kts`

W głównym katalogu projektu:

```kotlin
rootProject.name = "advent"
```

### Czym jest ten plik

Gradle ma dwa rodzaje plików konfiguracyjnych:

- **`settings.gradle.kts`** opisuje *cały build*: jak się nazywa i z jakich projektów (modułów) się składa. Jest jeden, w katalogu głównym, i Gradle czyta go jako pierwszy. Po nim rozpoznaje też, gdzie jest korzeń projektu.
- **`build.gradle.kts`** opisuje *jeden projekt*: wtyczki, zależności, zadania. W buildzie wielomodułowym każdy moduł ma własny.

To zwykły skrypt Kotlina (stąd `.kts`), a `rootProject.name = "advent"` to przypisanie do właściwości obiektu.

Bez `rootProject.name` nazwą projektu byłaby nazwa folderu, czyli zmieniałaby się po sklonowaniu repozytorium pod inną nazwą. Nazwa trafia m.in. do nazw budowanych plików (`advent.jar`) i do IDE.

### Co jeszcze można tu wrzucić

U nas wystarczy jedna linijka. Reszta przydaje się w większych projektach:

```kotlin
// 1. Lista modułów (podprojektów) w buildzie wielomodułowym
include("app", "common")

// 2. Skąd pobierać wtyczki Gradle i w jakich wersjach
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

// 3. Wtyczki działające na poziomie całego buildu,
//    np. automatyczne pobieranie brakującego JDK
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// 4. Repozytoria bibliotek wspólne dla wszystkich modułów
//    (zamiast powtarzać repositories { } w każdym build.gradle.kts)
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

// 5. Dołączenie innego, osobnego buildu z dysku (composite build)
includeBuild("../moja-biblioteka")
```

Czego tu **nie** ma: zależności projektu, wersji Kotlina, konfiguracji testów. To wszystko należy do `build.gradle.kts`.

## 4. Utwórz `build.gradle.kts`

W głównym katalogu projektu:

```kotlin
plugins {
    kotlin("jvm") version "2.5.0"
    application
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass = "MainKt"
}

tasks.test {
    useJUnitPlatform()
}
```

Co tu jest:

- **`kotlin("jvm") version "..."`**: wtyczka kompilująca Kotlina na JVM. Aktualną wersję sprawdzasz na [kotlinlang.org](https://kotlinlang.org/docs/releases.html) (14.12.2026: 2.5.0). Minimum to 2.3.0, bo dopiero ona obsługuje Javę 25.
- **`application`**: wtyczka dodająca zadanie `run`.
- **`mavenCentral()`**: skąd Gradle pobiera biblioteki.
- **`testImplementation(kotlin("test"))`**: biblioteka do testów, dostępna tylko w kodzie testowym.
- **`jvmToolchain(25)`**: której Javy używać do kompilacji i uruchamiania (masz zainstalowaną 25).
- **`mainClass = "MainKt"`**: funkcje top-level z pliku `Main.kt` Kotlin kompiluje do klasy `MainKt`. Jeśli później dodasz w pliku `package foo`, zmień to na `foo.MainKt`.
- **`useJUnitPlatform()`**: testy uruchamia JUnit 5.

### Jak działa `testImplementation`

To nie jest warunek sprawdzany w czasie budowania. To deklaracja: "dopisz tę bibliotekę do listy o nazwie `testImplementation`". Odpowiednik `[dev-dependencies]` w cargo i `devDependencies` w npm.

Takie nazwane listy zależności Gradle nazywa **konfiguracjami**. Biorą się z podziału kodu na **source sety**:

| Source set | Katalog | Kompiluje zadanie | Widzi biblioteki z |
|---|---|---|---|
| `main` | `src/main/kotlin` | `compileKotlin` | `implementation` |
| `test` | `src/test/kotlin` | `compileTestKotlin` | `implementation` + `testImplementation` + kod z `main` |

Każdy source set jest kompilowany osobno, z własnym classpathem. Gradle zawsze rejestruje obie listy, a o tym, która zostanie użyta, decyduje to, *które zadanie* się wykonuje, a nie tryb kompilacji:

- `./gradlew run` kompiluje tylko `main`, więc `kotlin("test")` w ogóle nie jest potrzebne ani pobierane.
- `./gradlew test` kompiluje `main`, potem `test`, i dopiero tu sięga po `testImplementation`.

Skutki praktyczne:

- W `src/main/kotlin` nie zaimportujesz `kotlin.test.*`, kompilator zgłosi błąd.
- Biblioteki testowe nie trafiają do zbudowanego programu (`.jar`, dystrybucja).

Różnica względem cargo: na JVM w Gradle nie ma domyślnie trybów debug/release. Podział idzie po source setach, czyli po tym, *który kod* jest kompilowany.

Najczęstsze konfiguracje:

| Konfiguracja | Kiedy biblioteka jest dostępna |
|---|---|
| `implementation` | kompilacja i uruchomienie `main` (oraz testów) |
| `testImplementation` | kompilacja i uruchomienie tylko testów |
| `compileOnly` | tylko kompilacja `main`, nie ma jej w czasie działania |
| `runtimeOnly` | tylko uruchomienie, kod nie może jej importować (np. sterownik bazy) |
| `api` | jak `implementation`, ale widoczna też dla modułów zależnych od tego (biblioteki wielomodułowe) |

Od strony składni `testImplementation(...)` to zwykłe wywołanie funkcji w skrypcie Kotlina. Funkcje o tych nazwach dodaje wtyczka `kotlin("jvm")`, dlatego bez bloku `plugins { }` nie istnieją.

## 5. Wygeneruj wrapper

```bash
gradle wrapper
```

Powstaną `gradlew`, `gradlew.bat` i folder `gradle/`. Od teraz używaj zawsze `./gradlew` zamiast `gradle`, bo wrapper przypina wersję Gradle do projektu. Te pliki commituje się do repozytorium.

### Po co wrapper

Wrapper przypina **wersję samego Gradle** do projektu. Najbliższy odpowiednik to `rust-toolchain.toml` z rustup albo pole `packageManager` z corepack w npm: repozytorium samo mówi, jakim narzędziem ma być budowane, i samo je pobiera.

Co powstaje:

| Plik | Rola |
|---|---|
| `gradlew`, `gradlew.bat` | skrypty startowe (macOS/Linux i Windows) |
| `gradle/wrapper/gradle-wrapper.properties` | która wersja Gradle (`distributionUrl`) |
| `gradle/wrapper/gradle-wrapper.jar` | mały program, który tę wersję pobiera i uruchamia |

`./gradlew run` czyta wersję z `.properties`, przy pierwszym użyciu pobiera ją do `~/.gradle/wrapper/dists/`, a potem przekazuje jej polecenie. Gradle zainstalowany przez brew nie bierze już w tym udziału.

Co to daje:

- **Projekt nie psuje się sam.** `brew upgrade` za rok podniesie systemowego Gradle o kilka wersji, a pliki builda i wtyczka Kotlina są zgodne tylko z pewnym zakresem. Z wrapperem projekt dalej buduje się wersją, na której działał.
- **Nie trzeba instalować Gradle.** Na innym komputerze albo w CI wystarczy Java i `./gradlew`.
- **IDE z niego korzysta.** IntelliJ przy imporcie projektu domyślnie bierze wersję z wrappera.
- **Różne projekty, różne wersje.** Każde repozytorium ma własną, nie kolidują ze sobą.

W jednoosobowym projekcie główny zysk to pierwszy punkt. Poza tym to konwencja tak powszechna, że projekt Gradle bez wrappera wygląda na niedokończony.

Zmiana wersji Gradle w przyszłości:

```bash
./gradlew wrapper --gradle-version 9.3.0
```

## 6. Utwórz `.gitignore`

```gitignore
.gradle/
.kotlin/
build/
.idea/
*.iml
.DS_Store
```

### Inputy a publikacja repozytorium

**Decyzja: to repozytorium jest prywatne, więc inputy trzymamy w gicie i nie ignorujemy `src/main/resources/`.** Poniższe ma znaczenie tylko wtedy, gdybyś kiedyś chciał je upublicznić (wtedy inputy trzeba by też usunąć z historii).

Prosi o to autor Advent of Code. W FAQ na [adventofcode.com/about](https://adventofcode.com/about) pisze, że AoC jest darmowe w użyciu, ale nie do kopiowania, i żeby w publicznych repozytoriach nie umieszczać treści zadań ani swoich inputów.

Powód: inputy nie są losowe dla każdego, tylko pochodzą z ograniczonej puli przygotowanej ręcznie dla każdego zadania. Zebranie ich z wielu repozytoriów pozwoliłoby odtworzyć serwis.

Ściśle biorąc, przykłady z treści zadań (`src/test/resources/`) też są częścią treści. Są krótkie i wiele osób je commituje, ale w publicznym repozytorium najbezpieczniej dopisać do `.gitignore` także ten katalog.

## 7. Utwórz foldery

```bash
mkdir -p src/main/kotlin/common
mkdir -p src/main/kotlin/y2026
mkdir -p src/main/resources/y2026
mkdir -p src/test/kotlin/y2026
mkdir -p src/test/resources/y2026
```

Układ `src/main/kotlin`, `src/main/resources`, `src/test/kotlin` to konwencja Gradle. Dzięki niej nie trzeba nigdzie konfigurować, gdzie leży kod.

### Gdzie ląduje kod

Ścieżka składa się z trzech części: `src/<source set>/<język>/`.

| Katalog | Co tam trafia |
|---|---|
| `src/main/kotlin/` | kod programu |
| `src/main/resources/` | pliki niebędące kodem (inputy), dostępne w czasie działania |
| `src/test/kotlin/` | testy |
| `src/test/resources/` | pliki dla testów (przykłady z zadań) |

Poniżej `src/main/kotlin/` podfoldery odpowiadają pakietom: plik z `package y2026` na górze leży w `src/main/kotlin/y2026/`. W Kotlinie to konwencja, kompilator tego nie wymusza (w Javie jest to obowiązkowe), ale warto się jej trzymać, bo oczekują jej IDE i inni programiści.

Plik `.kt` nie musi zawierać klasy. Funkcje i stałe mogą stać bezpośrednio w pliku (top-level), a jeden plik może mieć wiele klas. Nazwa pliku też nie musi zgadzać się z nazwą klasy.

## 8. Utwórz `src/main/kotlin/Main.kt`

```kotlin
fun main() {
    println("Advent of Code!")
}
```

## 9. Uruchom

```bash
./gradlew run
```

Pierwsze uruchomienie pobiera Gradle i kompilator, więc chwilę potrwa. Na końcu powinieneś zobaczyć `Advent of Code!`.

### Gdy pobieranie się nie udaje

Błąd w rodzaju `Could not download kotlin-compiler-embeddable-...jar` z dopiskiem `Remote host terminated the handshake` oznacza zerwane połączenie z Maven Central, a nie błąd w projekcie. Kompilator Kotlina to ok. 60 MB, więc na wolnym łączu pierwsze pobranie trwa.

- Uruchom `./gradlew run` ponownie. To, co się już pobrało, zostaje w cache `~/.gradle`.
- Jeśli się powtarza, sprawdź VPN i Wi-Fi.
- Na wolnym łączu można wydłużyć limity czasu, dopisując do `gradle.properties` w katalogu projektu (wartości w milisekundach):

```properties
systemProp.org.gradle.internal.http.connectionTimeout=120000
systemProp.org.gradle.internal.http.socketTimeout=120000
```

### Gdy build trwa kilkadziesiąt sekund, choć nic nie robi

Objaw: `./gradlew run` wypisuje wynik od razu, ale `BUILD SUCCESSFUL in 49s` pojawia się dopiero po długiej pauzie.

Przyczyna u nas (14.12.2026): katalog `~/.gradle/kotlin-profile/` miał ponad 600 tys. plików (1,2 GB). Wtyczka Kotlina zapisuje tam po każdym buildzie mały plik ze statystykami użycia, a na koniec builda przegląda i sortuje cały katalog. Normalnie sprząta go IntelliJ IDEA; bez niej pliki się tylko odkładają, ze wszystkich projektów Kotlin/Android na komputerze.

Naprawa, to tylko statystyki, więc można je usunąć:

```bash
rm -rf ~/.gradle/kotlin-profile
```

Żeby pliki nie odkładały się na nowo, w `~/.gradle/gradle.properties` (globalnym, bo dotyczy wszystkich projektów):

```properties
kotlin.internal.collectFUSMetrics=false
```

Jak to znaleźć samemu: `./gradlew run --debug` pokazuje znaczniki czasu każdej operacji, a `jstack <pid demona>` w trakcie pauzy pokazuje, co demon Gradle właśnie robi (pid podaje `./gradlew --status`).

### Configuration cache

Po udanym buildzie Gradle podpowiada: `Consider enabling configuration cache`.

Każde uruchomienie Gradle ma dwie fazy:

1. **Konfiguracja**: wykonanie `settings.gradle.kts` i `build.gradle.kts`, ustalenie, jakie zadania istnieją i w jakiej kolejności mają pójść.
2. **Wykonanie**: faktyczna kompilacja, testy, uruchomienie programu.

Configuration cache zapamiętuje wynik fazy 1. Dopóki nie zmienisz plików builda, Gradle ją pomija. Nie ma to nic wspólnego z cache kompilacji, czyli z `up-to-date` przy zadaniach; ten działa zawsze.

Flaga `--configuration-cache` włącza go tylko na jedno wywołanie. Na stałe włącza się go w `gradle.properties`:

```properties
org.gradle.configuration-cache=true
```

Jak poznać, że działa:

- pierwsze uruchomienie danego zadania kończy się linijką `Configuration cache entry stored.`
- kolejne zaczyna się od `Reusing configuration cache.`

Wpisy są osobne dla każdego zestawu zadań (`run` i `test` mają własne) i leżą w `.gradle/configuration-cache/`. W tak małym projekcie zysk to ułamek sekundy, ale włączenie nic nie kosztuje.

## 10. Sprawdź, że działają testy

Utwórz `src/test/kotlin/SmokeTest.kt`:

```kotlin
import kotlin.test.Test
import kotlin.test.assertEquals

class SmokeTest {
    @Test
    fun `testy dzialaja`() {
        assertEquals(4, 2 + 2)
    }
}
```

```bash
./gradlew test
```

Oczekiwany wynik to `BUILD SUCCESSFUL`. Zmień na chwilę `4` na `5`, żeby zobaczyć, jak wygląda nieudany test, a potem ten plik możesz usunąć.

### Gdy VS Code nie podpowiada symboli

Podpowiedzi daje rozszerzenie "Kotlin by JetBrains". Żeby wiedzieć, jakie biblioteki ma projekt, musi go najpierw **zaimportować przez Gradle**. Robi to przy otwarciu okna; jeśli import się nie uda (brak sieci, brak plików builda w tym momencie), nie ponawia go sam i edytor nie zna ani `kotlin.test`, ani Twojego kodu z innych plików.

- Stan importu: panel **Output**, na liście wybierz `Kotlin by JetBrains — Build`.
- Ponowienie importu: `Cmd+Shift+P` → `Developer: Reload Window`.
- Po zmianach w `build.gradle.kts` (nowa biblioteka) też trzeba przeładować okno, jeśli podpowiedzi jej nie widzą.

## 11. Pierwszy commit

```bash
git add .
git commit -m "Szkielet projektu"
```

## Co dalej

Lekcja 2: `src/main/kotlin/common/Input.kt`, czyli funkcja wczytująca dane wejściowe z `resources`.
