# Lekcja 14: Zbiory (`Set`)

Zbiór trzyma każdy element najwyżej raz i szybko odpowiada na pytanie "czy to już tu jest?".

## Dwie listy → jeden zbiór

```kotlin
val a = listOf(1, 2, 3)
val b = listOf(3, 4)

val razem = a union b              // Set<Int>: [1, 2, 3, 4]
val razem2 = (a + b).toSet()       // to samo: najpierw sklejenie list, potem zbiór
val razem3 = a.toSet() + b         // to samo
```

`union` działa wprost na listach i od razu zwraca zbiór, więc jest najkrótsze.

## Tworzenie

```kotlin
val s = setOf(1, 2, 3)                   // Set<Int>, tylko do odczytu
val ms = mutableSetOf<Int>()             // MutableSet<Int>
val zListy = lista.toSet()               // usuwa duplikaty
val zNapisu = "abca".toSet()             // Set<Char>: [a, b, c]
```

## Podstawowe operacje

```kotlin
3 in s                   // true, czy element jest w zbiorze
s.size

ms.add(5)                // zwraca true, jeśli elementu jeszcze nie było
ms.remove(5)
ms += 7
```

`add` zwracające `Boolean` pozwala jednym wywołaniem sprawdzić i dodać:

```kotlin
if (!odwiedzone.add(pozycja)) {
    // pozycja już była
}
```

## Działania na zbiorach

```kotlin
val x = setOf(1, 2, 3)
val y = setOf(2, 3, 4)

x union y                // [1, 2, 3, 4]   suma
x intersect y            // [2, 3]         część wspólna
x subtract y             // [1]            różnica
x - y                    // [1]            to samo
x + y                    // [1, 2, 3, 4]   to samo co union

x.containsAll(setOf(1, 2))   // true
```

Wszystkie trzy (`union`, `intersect`, `subtract`) działają też na listach i zwracają zbiór.

## Lista bez duplikatów

```kotlin
lista.distinct()         // List, kolejność pierwszych wystąpień
lista.toSet()            // Set
lista.toSet().size       // ile różnych wartości
```

## Kolejność

`setOf` i `mutableSetOf` pamiętają kolejność dodawania. Posortowany zbiór: `s.toSortedSet()` albo `sortedSetOf(...)`.

## Co może być elementem

Elementy są porównywane przez `equals` i `hashCode` (lekcja 10). Dobrze działają liczby, znaki, napisy, `Pair` i `data class`:

```kotlin
data class Punkt(val x: Int, val y: Int)

val odwiedzone = mutableSetOf<Punkt>()
odwiedzone.add(Punkt(1, 2))
Punkt(1, 2) in odwiedzone        // true: porównanie po zawartości
```

Zwykła `class` jest porównywana po tożsamości, więc dwa obiekty o tych samych polach byłyby w zbiorze dwoma różnymi elementami.

## Kiedy zbiór, a kiedy lista

| Potrzeba | Typ |
|---|---|
| kolejność i powtórzenia mają znaczenie | `List` |
| liczy się tylko "jest albo nie ma" | `Set` |
| częste sprawdzanie `x in kolekcja` | `Set` (stały czas; na liście to przejście po wszystkich elementach) |
