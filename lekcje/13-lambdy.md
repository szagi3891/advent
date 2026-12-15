# Lekcja 13: Lambdy

## Zapis

Lambda to kod w klamrach. Parametry stoją przed strzałką, a wynikiem jest ostatnie wyrażenie:

```kotlin
linie.map { linia -> linia.toInt() }
```

Gdy parametr jest jeden, można go nie nazywać i użyć `it`:

```kotlin
linie.map { it.toInt() }
```

Z jawnym typem parametru:

```kotlin
linie.map { linia: String -> linia.toInt() }
```

Kilka linii, wynikiem jest ostatnia:

```kotlin
linie.map { linia ->
    val czysta = linia.trim()
    val liczba = czysta.toInt()
    liczba * 2                      // to jest wartość zwracana
}
```

## Typ zwracany

W lambdzie nie zapisuje się typu zwracanego; wynika z ostatniego wyrażenia. Typ wyniku całego `map` widać po przypisaniu:

```kotlin
val liczby: List<Int> = linie.map { it.toInt() }
```

Gdy typ zwracany ma być zapisany wprost, są dwie drogi.

Zmienna z typem funkcyjnym:

```kotlin
val parsuj: (String) -> Int = { linia -> linia.toInt() }

linie.map(parsuj)
```

Funkcja anonimowa, czyli zwykła składnia `fun` bez nazwy:

```kotlin
linie.map(fun(linia: String): Int {
    return linia.toInt()
})
```

## `return` w lambdzie

Samo `return` w lambdzie wychodzi z **całej otaczającej funkcji**, nie z lambdy. Żeby wcześniej zakończyć samą lambdę, używa się etykiety z nazwą funkcji, do której lambda trafia:

```kotlin
linie.map { linia ->
    if (linia.isEmpty()) return@map 0
    linia.toInt()
}
```

W funkcji anonimowej (`fun(...)`) `return` działa zwyczajnie i kończy tylko ją.

## Kilka parametrów

```kotlin
lista.mapIndexed { indeks, element -> "$indeks: $element" }
lista.fold(0) { suma, element -> suma + element }
```

Rozbicie pary lub wpisu mapy wymaga dodatkowych nawiasów:

```kotlin
mapa.map { (klucz, wartosc) -> "$klucz=$wartosc" }     // jeden parametr, rozbity na dwa
pary.map { (a, b) -> a + b }
```

Nieużywany parametr zastępuje podkreślnik: `{ _, element -> element }`.

## Gotowa funkcja zamiast lambdy

Jeśli lambda tylko wywołuje jedną funkcję, można podać referencję:

```kotlin
linie.map(String::toInt)            // to samo co { it.toInt() }
liczby.map(::podwoj)                // funkcja top-level: fun podwoj(x: Int) = x * 2
liczby.forEach(::println)
```

## Dlaczego klamry stoją za nawiasem

Gdy lambda jest ostatnim argumentem, pisze się ją za nawiasami, a puste nawiasy się pomija. Te trzy zapisy znaczą to samo:

```kotlin
linie.map({ it.toInt() })
linie.map() { it.toInt() }
linie.map { it.toInt() }            // forma używana w praktyce
```

Stąd zapisy typu `repeat(3) { ... }` czy `lista.fold(0) { a, b -> a + b }`.

## Typy funkcyjne

| Zapis | Znaczenie |
|---|---|
| `(Int) -> Int` | jeden parametr `Int`, zwraca `Int` |
| `(Int, Int) -> Boolean` | dwa parametry, zwraca `Boolean` |
| `() -> Unit` | bez parametrów, nic nie zwraca |
| `(String) -> Int?` | zwraca `Int` albo `null` |

Własna funkcja przyjmująca lambdę:

```kotlin
fun zastosuj(liczby: List<Int>, operacja: (Int) -> Int): List<Int> {
    return liczby.map(operacja)
}

zastosuj(listOf(1, 2, 3)) { it * 10 }      // [10, 20, 30]
```
