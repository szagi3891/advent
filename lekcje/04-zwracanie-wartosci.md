# Lekcja 4: Zwracanie wartości z funkcji

Krótko: w zwykłej funkcji **nie**, ostatnie wyrażenie nie jest zwracane. W lambdach i w `if`/`when` **tak**. To inaczej niż w Ruście, gdzie ta zasada działa wszędzie.

## Funkcja z blokiem `{ }`: potrzebny `return`

```kotlin
fun suma(a: Int, b: Int): Int {
    return a + b        // bez return: błąd kompilacji
}
```

Samo `a + b` w ostatniej linii zostałoby obliczone i wyrzucone, a kompilator zgłosi brak `return`.

## Funkcja jako wyrażenie: `=` zamiast bloku

Gdy funkcja to jedno wyrażenie, zapisuje się ją ze znakiem `=`, bez klamer i bez `return`:

```kotlin
fun suma(a: Int, b: Int): Int = a + b
fun suma(a: Int, b: Int) = a + b          // typ zwracany można wtedy pominąć

fun lista(): List<Int> = listOf(57, 57, 55)
```

To najbliższy odpowiednik "ostatnie wyrażenie jest wynikiem".

## Lambda: ostatnie wyrażenie jest wynikiem

```kotlin
val podwojone = liczby.map { it * 2 }

val opisy = liczby.map {
    val x = it * 2
    "wartość $x"        // to jest wynik lambdy
}
```

W lambdzie nie pisze się `return`. Napisane tam `return` wychodzi z całej otaczającej funkcji, a nie z lambdy, co bywa niespodzianką.

## `if`, `when`, `try` są wyrażeniami

Ich wartością jest ostatnie wyrażenie wybranej gałęzi:

```kotlin
val znak = if (x >= 0) "plus" else "minus"

val nazwa = when (x) {
    0 -> "zero"
    1 -> "jeden"
    else -> {
        println("inna")
        "dużo"          // wynik tej gałęzi
    }
}
```

Łączy się to z funkcją-wyrażeniem:

```kotlin
fun znak(x: Int) = if (x >= 0) "plus" else "minus"
```

Operatora `? :` w Kotlinie nie ma, zastępuje go `if ... else ...`.

## Funkcja, która nic nie zwraca

Typ zwracany to `Unit` i się go pomija:

```kotlin
fun wypisz(x: Int) {
    println(x)
}
```
