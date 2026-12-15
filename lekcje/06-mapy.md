# Lekcja 6: Mapy (`Map<Int, Int>`)

Mapa to słownik klucz → wartość. Tak jak przy listach są dwa typy: `Map` tylko do odczytu i `MutableMap` do modyfikacji.

## Tworzenie

```kotlin
val m = mapOf(1 to 10, 2 to 20)              // Map<Int, Int>, tylko do odczytu
val mm = mutableMapOf(1 to 10)               // MutableMap<Int, Int>
val pusta = mutableMapOf<Int, Int>()         // pusta: typy trzeba podać
```

`1 to 10` tworzy parę (`Pair`), nie jest to specjalna składnia mapy.

## Odczyt

```kotlin
m[1]                    // 10
m[99]                   // null, bo klucza nie ma
```

**Najważniejsze:** `m[klucz]` ma typ `Int?`, a nie `Int`, bo klucza może nie być. Kompilator nie pozwoli użyć wyniku jak zwykłej liczby, dopóki nie obsłużysz `null`:

```kotlin
val a = m[99] ?: 0                  // wartość domyślna
val b = m.getOrDefault(99, 0)       // to samo
val c = m.getValue(1)               // Int, ale rzuca wyjątek, gdy klucza nie ma
val d = m[1] ?: error("brak klucza")
```

Sprawdzanie i rozmiar:

```kotlin
1 in m                  // true, czy jest taki klucz
m.containsValue(20)     // true
m.size                  // 2
m.isEmpty()
```

## Modyfikacja (tylko `MutableMap`)

```kotlin
mm[3] = 30              // dodanie albo nadpisanie
mm.remove(1)
mm.clear()

mm.getOrPut(5) { 0 }    // zwraca wartość, a gdy klucza nie ma, najpierw wstawia wynik lambdy
```

Zliczanie, czyli najczęstszy wzorzec w AoC:

```kotlin
val licznik = mutableMapOf<Int, Int>()
for (x in liczby) {
    licznik[x] = (licznik[x] ?: 0) + 1
}
```

## Przeglądanie

```kotlin
for ((klucz, wartosc) in m) {
    println("$klucz -> $wartosc")
}

m.keys                  // zbiór kluczy
m.values                // kolekcja wartości
m.entries               // pary klucz-wartość
```

## Przekształcanie

Każda z tych operacji zwraca nową kolekcję, oryginał się nie zmienia.

```kotlin
m.filter { (k, v) -> v > 10 }        // Map: tylko pasujące wpisy
m.mapValues { (k, v) -> v * 2 }      // Map: te same klucze, nowe wartości
m.map { (k, v) -> k + v }            // List: uwaga, wynik to lista, nie mapa

m.maxByOrNull { it.value }           // wpis z największą wartością (albo null dla pustej mapy)
m.values.max()                       // największa wartość
m.values.sum()

m.toList()                           // List<Pair<Int, Int>>
m.entries.sortedByDescending { it.value }   // wpisy posortowane po wartości
```

Wpis ma pola `.key` i `.value`.

## Mapowanie wpisów i iteratory

`map` działa bezpośrednio na mapie; nie trzeba jej najpierw zamieniać na listę ani iterator. Lambda dostaje wpis, który można od razu rozbić na klucz i wartość:

```kotlin
val wynik = m.map { (klucz, wartosc) -> "$klucz=$wartosc" }     // List<String>
```

Gdy potrzebne są same pary:

```kotlin
m.toList()                 // List<Pair<K, V>>, pola .first i .second
m.entries                  // Set wpisów, pola .key i .value
```

Operacje `map`, `filter`, `sortedBy` wykonują się od razu i każda tworzy nową listę. To odwrotnie niż iteratory w Ruście, które są leniwe. Leniwy odpowiednik w Kotlinie to sekwencja:

```kotlin
m.asSequence()                         // Sequence wpisów, nic jeszcze nie liczy
    .filter { (_, v) -> v > 1 }
    .map { (k, v) -> k to v * 2 }
    .toList()                          // dopiero tu wykonuje się całość
```

Sekwencje opłacają się przy dużych danych i długich łańcuchach albo gdy wynik ma być przerwany wcześnie (`first`, `take`). Przy małych mapach zwykłe `map` jest prostsze i równie szybkie.

Surowy iterator też istnieje (`m.iterator()`, z `hasNext()` i `next()`), ale używa się go rzadko, głównie do usuwania elementów w trakcie przechodzenia.

Wynik z powrotem do mapy:

```kotlin
m.map { (k, v) -> k to v * 2 }.toMap()          // lista par -> mapa
m.mapValues { (_, v) -> v * 2 }                 // krócej, gdy zmieniają się tylko wartości
```

## Budowanie mapy z listy

```kotlin
val liczby = listOf(57, 57, 55, 57, 76)

liczby.groupingBy { it }.eachCount()     // {57=3, 55=1, 76=1}  ile razy co wystąpiło
liczby.groupBy { it % 2 }                // {1=[57, 57, 55, 57], 0=[76]}  Map<Int, List<Int>>
liczby.associateWith { it * 2 }          // {57=114, 55=110, 76=152}  element -> coś
liczby.associateBy { it % 10 }           // {7=57, 5=55, 6=76}  coś -> element (ostatni wygrywa)
```

`groupingBy { it }.eachCount()` robi w jednej linii to samo, co pętla zliczająca wyżej.

## Kolejność

`mapOf` i `mutableMapOf` pamiętają kolejność wstawiania, więc pętla po mapie idzie w tej kolejności, w jakiej dodawałeś klucze.

## Sortowanie po kluczach

Mapy nie sortuje się w miejscu. Tworzy się nową, posortowaną:

```kotlin
val m = mapOf(3 to 30, 1 to 10, 2 to 20)

val rosnaco = m.toSortedMap()                    // {1=10, 2=20, 3=30}
val malejaco = m.toSortedMap(reverseOrder())     // {3=30, 2=20, 1=10}

for ((k, v) in m.toSortedMap()) { }              // przejście w kolejności kluczy
```

Wynik ma typ `SortedMap` (pod spodem javowy `TreeMap`). Dodatkowo ma `firstKey()` i `lastKey()`, czyli najmniejszy i największy klucz.

Gdy potrzebna jest lista wpisów, a nie mapa:

```kotlin
m.entries.sortedBy { it.key }                    // List wpisów po kluczu
m.entries.sortedByDescending { it.value }        // po wartości, malejąco
m.keys.sorted()                                  // same klucze
```

Mapa, która od początku trzyma klucze posortowane, także po każdym dodaniu:

```kotlin
val s = sortedMapOf<Int, Int>()
s[3] = 30
s[1] = 10
println(s)                                       // {1=10, 3=30}
```
