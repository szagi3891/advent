# Lekcja 12: Wartości logiczne (`Boolean`)

## Typ i literały

```kotlin
val gotowe: Boolean = true
val pusty = false              // typ wywnioskowany

fun czyParzysta(n: Int): Boolean = n % 2 == 0
```

Wartości to `true` i `false`, małymi literami.

## Operatory

```kotlin
a && b         // i
a || b         // lub
!a             // nie

x == y         // równe (porównuje zawartość, wywołuje equals)
x != y
x < y          // także <=, >, >=
x === y        // ten sam obiekt w pamięci; potrzebne rzadko
```

`&&` i `||` są leniwe: prawa strona nie jest obliczana, gdy lewa już rozstrzyga wynik. Dzięki temu działa zapis `lista.isNotEmpty() && lista[0] == 5`.

`==` porównuje zawartość, także dla napisów, list i `data class`. Nie ma tu pułapki znanej z Javy, gdzie `==` na obiektach porównuje adresy.

## Brak "prawdziwości" innych typów

Warunek musi być typu `Boolean`. Liczba, napis ani `null` nie zamieniają się na `true`/`false`:

```kotlin
// if (lista.size) { }         // błąd kompilacji
// if (napis) { }              // błąd kompilacji

if (lista.isNotEmpty()) { }
if (napis.isNotEmpty()) { }
if (liczba != 0) { }
if (wynik != null) { }
```

## Sprawdzanie przynależności i zakresów

```kotlin
x in 1..10                     // czy w zakresie
x !in 1..10
c in "aeiou"                   // czy znak jest w napisie
klucz in mapa                  // czy mapa ma taki klucz
element in lista
```

## Warunki na kolekcjach

```kotlin
liczby.any { it > 100 }        // czy choć jeden spełnia
liczby.all { it > 0 }          // czy wszystkie spełniają
liczby.none { it < 0 }         // czy żaden nie spełnia
liczby.count { it % 2 == 0 }   // ile spełnia

liczby.isEmpty()
liczby.isNotEmpty()
```

## `if` jako wyrażenie

```kotlin
val opis = if (x > 0) "dodatnia" else "niedodatnia"
```

Operatora `warunek ? a : b` w Kotlinie nie ma, zastępuje go powyższy zapis.

## `when` zamiast łańcucha `if`

```kotlin
val opis = when {
    x < 0 -> "ujemna"
    x == 0 -> "zero"
    x in 1..9 -> "cyfra"
    else -> "duża"
}
```

## `when` z wartością: zamiast `if / else if / else`

Gdy wszystkie gałęzie porównują tę samą wartość, podaje się ją w nawiasie:

```kotlin
return when (cell) {
    '#' -> true
    '.' -> false
    else -> error("Nieznany znak: $cell")
}
```

`when` jest wyrażeniem: jego wartością jest wynik wybranej gałęzi, więc `return` pisze się raz, przed całością. Gałąź `else` jest wtedy obowiązkowa, bo wynik musi istnieć dla każdej wartości.

Możliwości po lewej stronie strzałki:

```kotlin
when (x) {
    0 -> "zero"
    1, 2, 3 -> "mało"                  // kilka wartości naraz
    in 4..9 -> "cyfra"                 // zakres
    !in 0..100 -> "poza skalą"
    else -> "dużo"
}

when (znak) {
    in 'a'..'z' -> "mała litera"
    in "+-*/" -> "operator"            // znak należący do napisu
    else -> "inne"
}
```

Gałąź z kilkoma instrukcjami bierze się w klamry; wynikiem jest ostatnie wyrażenie:

```kotlin
when (cell) {
    '#' -> {
        licznik += 1
        true
    }
    else -> false
}
```

## `Boolean?`: trzy stany

Typ z pytajnikiem może być `true`, `false` albo `null`, np. wynik `mapa[klucz]` dla `Map<Char, Boolean>`. Nie można go użyć wprost w `if`:

```kotlin
val flaga: Boolean? = mapa[klucz]

// if (flaga) { }              // błąd kompilacji
if (flaga == true) { }         // prawda tylko dla true; null i false odpadają
if (flaga ?: false) { }        // to samo, z wartością domyślną
```

## Tablica flag

```kotlin
val odwiedzone = BooleanArray(10)          // dziesięć razy false
odwiedzone[3] = true
```

Przydaje się w AoC do oznaczania odwiedzonych pól lub pozycji.
