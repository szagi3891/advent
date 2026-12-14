# Lekcja 3: Uruchamianie testów

## Błąd `NoClassDefFoundError: junit/textui/TestRunner` w VS Code

Pojawia się po kliknięciu "Run" przy teście w edytorze. To nie jest błąd w kodzie ani w `build.gradle.kts`: te same testy przechodzą przez `./gradlew test`.

Co się dzieje: przycisk w edytorze nie używa Gradle do uruchomienia testu. Rozszerzenie "Kotlin by JetBrains" buduje projekt Gradle'em, a potem samo startuje test własnym programem (`com.intellij.rt.junit.JUnitStarter`). Ten nie rozpoznał, że projekt używa JUnit 5, i spróbował uruchomić test przez JUnit 3, którego w projekcie nie ma. `junit.textui.TestRunner` to właśnie klasa z JUnit 3.

Rozszerzenie jest we wczesnej wersji (0.0.x) i samo nie przekazuje runnerowi informacji "to jest JUnit 5".

### Obejście: przycisk "Run" w VS Code

Rozszerzenie pomija dwie rzeczy, które IntelliJ dodaje przy JUnit 5:

1. informację dla runnera, że ma działać w trybie JUnit 5 (bez niej: `NoClassDefFoundError: junit/textui/TestRunner`),
2. własny plik `intellij.junit.v5.rt.jar` na ścieżce klas (bez niego: `!!! JUnit Platform is not available on the classpath`).

Biblioteki JUnit z Gradle są na ścieżce klas poprawnie, więc `build.gradle.kts` nie wymaga zmian.

Obie rzeczy da się dopisać przez ustawienie `java.test.config` w `.vscode/settings.json`:

```json
{
  "java.test.config": {
    "name": "junit5",
    "vmArgs": ["-Didea.is.junit5=true"],
    "classPaths": [
      "/Users/grzegorz/.vscode/extensions/jetbrains.kotlin-server-0.0.162-darwin-arm64/server/plugins/junit/lib/intellij.junit.v5.rt.jar"
    ]
  },
  "java.test.defaultConfig": "junit5"
}
```

Po zmianie: `Cmd+Shift+P` → `Developer: Reload Window`.

Stan sprawdzenia (14.12.2026, rozszerzenie 0.0.162): dokładne polecenie, którym rozszerzenie uruchamia test, z dopisanym tym plikiem wykonuje testy poprawnie.

**Uwaga przy aktualizacji rozszerzenia.** Ścieżka zawiera numer wersji (`0.0.162`), więc po aktualizacji przestanie istnieć. Wtedy najpierw usuń całe ustawienie i sprawdź, czy błąd nie został naprawiony; jeśli nie, popraw numer wersji w ścieżce.

Jak to zostało zdiagnozowane: `java.test.config` ma też pole `javaExec`. Podstawiony tam skrypt zapisał argumenty i przekazał je do prawdziwej Javy, co pokazało dokładną ścieżkę klas i argumenty uruchomienia.

## Uruchamianie z terminala

```bash
./gradlew test                                  # wszystkie testy
./gradlew test --tests "SmokeTest"              # jedna klasa
./gradlew test --tests "SmokeTest.day1_1"       # jeden test
./gradlew test --tests "*day1*"                 # wzorzec
```

Gdy test jest w pakiecie, nazwa klasy musi być pełna: `--tests "y2026.Day01Test"`.

## Dlaczego nie widać `println` z testu

Gradle domyślnie pokazuje tylko testy, które się nie powiodły, a to, co test wypisał, trafia do raportu `build/reports/tests/test/index.html`.

Żeby widzieć wynik każdego testu i jego `println` w terminalu, rozszerz blok `tasks.test` w `build.gradle.kts`:

```kotlin
tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = true
    }
}
```

## Dlaczego test czasem się nie uruchamia

Jeśli od ostatniego razu nie zmienił się ani kod, ani testy, Gradle uznaje zadanie `test` za aktualne (`UP-TO-DATE`) i go nie powtarza. Wymuszenie:

```bash
./gradlew test --rerun
```
