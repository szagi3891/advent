# Lekcja 5: Wyjątki

## Rzucanie

```kotlin
throw IllegalArgumentException("Nieznany znak: $c")
```

- Nie ma słowa `new`, obiekt tworzy się zwykłym wywołaniem.
- Funkcja nie deklaruje, jakie wyjątki rzuca (nie ma `throws` jak w Javie ani `Result` w typie jak w Ruście).

Najczęściej używane gotowe klasy:

| Klasa | Kiedy |
|---|---|
| `IllegalArgumentException` | funkcja dostała zły argument |
| `IllegalStateException` | coś jest w stanie, który nie powinien wystąpić |
| `NoSuchElementException` | szukanego elementu nie ma |
| `UnsupportedOperationException` | operacja nieobsługiwana |

## Skróty, których używa się częściej niż `throw`

```kotlin
error("Nie powinno się zdarzyć: $x")     // rzuca IllegalStateException

require(n > 0) { "n musi być dodatnie, a jest $n" }   // IllegalArgumentException, gdy warunek fałszywy
check(stos.isNotEmpty()) { "Pusty stos" }             // IllegalStateException, gdy warunek fałszywy

val wynik = mapa[klucz] ?: error("Brak klucza $klucz")

TODO("część 2")                          // rzuca NotImplementedError, przydatne jako zaślepka
```

W AoC `error("...")` to najwygodniejszy sposób na gałąź "to się nie powinno zdarzyć", np. w `else` przy parsowaniu.

## Pobranie elementu "albo rzuć błąd"

Operator `?:` (Elvis) znaczy: "jeśli po lewej jest `null`, weź to, co po prawej". Po prawej może stać `error(...)` albo `throw`.

```kotlin
// lista: element spod indeksu
val znak = data.getOrNull(pointer) ?: error("Indeks $pointer poza taśmą (rozmiar ${data.size})")
val znak2 = data.getOrElse(pointer) { error("Indeks $it poza taśmą") }

// mapa: wartość spod klucza
val ile = mapa[klucz] ?: error("Brak klucza $klucz")

// wyszukiwanie
val pierwsza = liczby.firstOrNull { it > 100 } ?: error("Nie ma liczby większej od 100")
```

Samo `data[pointer]` też rzuca wyjątek przy złym indeksie (`IndexOutOfBoundsException`), tylko z ogólnym komunikatem. Wariant z `getOrNull` opłaca się wtedy, gdy chcesz własny, konkretny komunikat.

Różnica między listą a mapą: `lista[i]` rzuca wyjątek, a `mapa[k]` zwraca `null`.

## `throw` jest wyrażeniem

Można go użyć tam, gdzie oczekiwana jest wartość:

```kotlin
val kierunek = when (znak) {
    '<' -> -1
    '>' -> 1
    else -> throw IllegalArgumentException("Zły znak: $znak")
}

val pierwszy = lista.firstOrNull() ?: throw NoSuchElementException("Pusta lista")
```

## Łapanie

```kotlin
try {
    val n = tekst.toInt()
    println(n)
} catch (e: NumberFormatException) {
    println("To nie liczba: ${e.message}")
} finally {
    println("zawsze")
}
```

`try` też jest wyrażeniem:

```kotlin
val n = try { tekst.toInt() } catch (e: NumberFormatException) { 0 }
```

Wiele funkcji ma wariant `OrNull`, który zamiast wyjątku zwraca `null`. Zwykle jest wygodniejszy niż `try`:

```kotlin
val n = tekst.toIntOrNull() ?: 0
val pierwszy = lista.firstOrNull()
```

## Własny wyjątek

```kotlin
class BladParsowania(message: String) : Exception(message)

throw BladParsowania("Linia 3: oczekiwano liczby")
```

## Wyjątek w teście

Test, w którym poleci wyjątek, jest nieudany. Żeby sprawdzić, że wyjątek *ma* polecieć:

```kotlin
import kotlin.test.assertFailsWith

@Test
fun `pusta lista rzuca wyjatek`() {
    assertFailsWith<NoSuchElementException> {
        emptyList<Int>().first()
    }
}
```

## `catch` zawsze z parametrem; `try` jako wyrażenie

W Kotlinie nie ma gołego `catch { }`. Trzeba podać nazwę i typ łapanego wyjątku:

```kotlin
try {
    return content[point.y][point.x]
} catch (e: IndexOutOfBoundsException) {
    return null
}
```

`try` jest wyrażeniem, więc `return` można napisać raz:

```kotlin
fun getValue(point: Point): Boolean? =
    try {
        content[point.y][point.x]
    } catch (e: IndexOutOfBoundsException) {
        null
    }
```

Łap możliwie wąski typ. `catch (e: Exception)` złapie też błędy, których się nie spodziewasz, i je ukryje.

### Bez wyjątków: `getOrNull`

Gdy brak elementu jest normalną sytuacją (punkt poza siatką), lepiej w ogóle nie rzucać wyjątku:

```kotlin
fun getValue(point: Point): Boolean? =
    content.getOrNull(point.y)?.getOrNull(point.x)
```

`?.` wywołuje drugie `getOrNull` tylko wtedy, gdy wiersz istnieje; w przeciwnym razie całość daje `null`. Ujemne indeksy też dają `null`.
