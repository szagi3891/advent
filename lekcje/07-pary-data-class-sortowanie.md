# Lekcja 7: Pary, data class i sortowanie list

## Mapa → lista par

```kotlin
val m = mapOf(57 to 3, 55 to 1, 76 to 2)

val pary = m.toList()          // List<Pair<Int, Int>>: [(57, 3), (55, 1), (76, 2)]
```

`Pair` to wbudowana krotka dwuelementowa. Pola nazywają się `first` i `second`:

```kotlin
val p = Pair(57, 3)            // to samo co: 57 to 3
p.first                        // 57
p.second                       // 3

val (liczba, ile) = p          // rozbicie na dwie zmienne
```

Jest też `Triple` (trzy pola). Większych krotek nie ma, wtedy robi się własną klasę.

## Mapa → lista własnych obiektów

`first` i `second` szybko robią się nieczytelne. Własny typ z nazwanymi polami to jedna linijka:

```kotlin
data class Wystapienie(val liczba: Int, val ile: Int)

val lista = m.map { (k, v) -> Wystapienie(k, v) }    // List<Wystapienie>
```

`data class` dostaje automatycznie:

- czytelne `toString()`: `Wystapienie(liczba=57, ile=3)`,
- porównywanie po zawartości (`==`),
- `copy()`: `w.copy(ile = 5)`,
- rozbicie: `val (liczba, ile) = w`.

Deklarację umieszcza się poza funkcją i poza klasą testu, na poziomie pliku.

## Sortowanie

`sortedBy` zwraca **nową** listę, oryginał się nie zmienia.

```kotlin
pary.sortedBy { it.first }                 // po pierwszym polu, rosnąco
pary.sortedByDescending { it.second }      // po drugim polu, malejąco

lista.sortedBy { it.ile }
lista.sortedByDescending { it.ile }
```

Po kilku polach naraz, np. najpierw po `ile` malejąco, a przy remisie po `liczba` rosnąco:

```kotlin
lista.sortedWith(compareByDescending<Wystapienie> { it.ile }.thenBy { it.liczba })
```

Gdy oba kierunki są rosnące, wystarczy:

```kotlin
lista.sortedWith(compareBy({ it.ile }, { it.liczba }))
```

Lista zwykłych liczb:

```kotlin
liczby.sorted()
liczby.sortedDescending()
```

## Sortowanie w miejscu

Działa tylko na `MutableList` i zmienia tę listę, nic nie zwraca:

```kotlin
val ml = lista.toMutableList()
ml.sortBy { it.ile }
ml.sortByDescending { it.ile }
```

Reguła nazw w całej bibliotece: `sorted...` (imiesłów) zwraca nową kolekcję, `sort...` (rozkaz) zmienia istniejącą.

## Po posortowaniu

```kotlin
val posortowane = lista.sortedByDescending { it.ile }

posortowane.first()            // element z największym "ile"
posortowane.take(3)            // trzy pierwsze
posortowane.map { it.liczba }  // same liczby, w tej kolejności
```

Gdy potrzebny jest tylko jeden, największy element, sortowanie jest zbędne:

```kotlin
lista.maxByOrNull { it.ile }
```
