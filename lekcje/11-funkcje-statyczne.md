# Lekcja 11: "Statyczne" funkcje w Kotlinie

W Kotlinie nie ma słowa `static`. Zastępują je trzy mechanizmy.

## 1. Funkcja top-level: domyślny wybór

Funkcja nie musi należeć do klasy. Zapisana bezpośrednio w pliku jest dostępna wszędzie po samej nazwie:

```kotlin
fun reorderForMaxReach(program: List<Char>): List<Char> {
    TODO()
}

class Day2 {
    @Test
    fun simple() {
        val program = reorderForMaxReach("ob".toList())
    }
}
```

To zastępuje większość zastosowań metod statycznych z Javy. Jeśli funkcja nie korzysta z pól żadnego obiektu, powinna być top-level.

Funkcja top-level widoczna tylko w swoim pliku: `private fun ...`.

## 2. `companion object`: statyczne składniki klasy

Gdy funkcja logicznie należy do klasy (np. alternatywny sposób jej tworzenia) i ma być wołana przez `NazwaKlasy.funkcja()`:

```kotlin
class Tasma(val data: List<Char>) {

    companion object {
        const val DOMYSLNE = "roygbv"

        fun domyslna(): Tasma = Tasma(DOMYSLNE.toList())
        fun zNapisu(napis: String): Tasma = Tasma(napis.toList())
    }
}

val t = Tasma.domyslna()
val u = Tasma.zNapisu("abc")
println(Tasma.DOMYSLNE)
```

Kod w `companion object` nie ma dostępu do `this` ani pól konkretnego obiektu, tak jak metoda statyczna.

## 3. `object`: singleton

Klasa, która ma dokładnie jeden egzemplarz, tworzony automatycznie:

```kotlin
object Narzedzia {
    fun reorderForMaxReach(program: List<Char>): List<Char> = TODO()
}

Narzedzia.reorderForMaxReach(program)
```

Przydaje się do grupowania funkcji pod wspólną nazwą albo gdy obiekt ma implementować interfejs.

## Co wybrać

| Sytuacja | Rozwiązanie |
|---|---|
| zwykła funkcja pomocnicza | top-level |
| stała używana w wielu miejscach | top-level `const val` |
| tworzenie obiektu klasy na inny sposób | `companion object` |
| grupa powiązanych funkcji pod jedną nazwą | `object` |

## Testy a funkcje

Metody z `@Test` muszą być zwykłymi metodami klasy (lekcja 3), ale funkcje, które testują, mogą leżeć gdziekolwiek. Typowy układ pliku:

```kotlin
class Day2 {                      // tylko testy
    @Test fun simple() { ... }
}

fun reorderForMaxReach(...) { }   // kod rozwiązania, top-level

class Tasma { ... }               // klasy rozwiązania
```
