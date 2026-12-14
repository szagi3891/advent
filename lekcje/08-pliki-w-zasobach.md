# Lekcja 8: Pliki w zasobach (resources)

## Gdzie wrzucić plik

| Katalog | Kto widzi plik |
|---|---|
| `src/test/resources/` | tylko testy |
| `src/main/resources/` | program i testy |

Dla pliku używanego w teście:

```
src/test/resources/day1_example.txt
```

albo w podkatalogu, żeby zachować porządek:

```
src/test/resources/y2026/day01_example.txt
```

Nic nie trzeba konfigurować. Przy budowaniu Gradle kopiuje zawartość `resources` do `build/resources/` i dokłada ją do ścieżki klas (classpath), obok skompilowanego kodu.

## Jak go odczytać

Pliku z zasobów nie otwiera się po ścieżce na dysku, tylko prosi o niego classloader. Dzięki temu działa niezależnie od katalogu, z którego uruchomiono test.

W metodzie klasy testu:

```kotlin
val tekst = javaClass.getResource("/y2026/day01_example.txt")!!.readText()
```

- **Ukośnik na początku** oznacza ścieżkę liczoną od korzenia `resources`. Bez niego ścieżka jest względna do pakietu klasy, co zwykle nie jest tym, czego chcesz.
- **`getResource` zwraca `null`**, gdy pliku nie ma. `!!` zamienia to na wyjątek. Czytelniej jest podać własny komunikat:

```kotlin
val url = javaClass.getResource("/y2026/day01_example.txt")
    ?: error("Brak pliku w zasobach")
val tekst = url.readText()
```

W funkcji top-level (poza klasą) nie ma `javaClass`. Używa się wtedy pustego obiektu jako punktu zaczepienia:

```kotlin
fun wczytaj(sciezka: String): String =
    object {}.javaClass.getResource(sciezka)?.readText()
        ?: error("Brak pliku $sciezka w zasobach")
```

## Tekst → linie → liczby

```kotlin
val linie = tekst.trimEnd().lines()        // List<String>
val liczby = linie.map { it.toInt() }      // List<Int>
```

`trimEnd()` jest po to, żeby znak nowej linii na końcu pliku nie dał dodatkowego, pustego elementu, na którym `toInt()` rzuci wyjątek.

Inne częste rozbicia:

```kotlin
"3 4 5".split(" ")                         // ["3", "4", "5"]
"3,4,5".split(",").map { it.toInt() }      // [3, 4, 5]
"3   4".split(Regex("\\s+"))               // dowolna liczba białych znaków
tekst.trimEnd().split("\n\n")              // bloki oddzielone pustą linią
```

## Gdy plik "nie istnieje"

- Literówka w ścieżce albo brak ukośnika na początku.
- Plik leży w `src/main/kotlin` albo `src/test/kotlin` zamiast w `resources`. Z katalogów `kotlin` kopiowany jest tylko skompilowany kod.
- Wielkość liter: na macOS `Day1.txt` i `day1.txt` to zwykle ten sam plik, ale po spakowaniu do `.jar` albo na Linuksie już nie.
