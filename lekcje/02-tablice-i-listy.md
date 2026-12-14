# Lekcja 2: Tablice i listy liczb

W Kotlinie "tablicę liczb" zwykle deklaruje się jako **listę**, a nie tablicę. Tablice istnieją, ale używa się ich rzadziej.

## Lista: domyślny wybór

```kotlin
val liczby = listOf(3, 1, 4, 1, 5)        // List<Int>, tylko do odczytu
val pusta = emptyList<Int>()

val zmienna = mutableListOf(3, 1, 4)      // MutableList<Int>
zmienna.add(1)
zmienna[0] = 10

val pustaZmienna = mutableListOf<Int>()   // typ trzeba podać, bo nie ma z czego go wywnioskować
```

- Typ wynika z wartości, więc nie trzeba go pisać. Jawnie wyglądałoby to tak: `val liczby: List<Int> = listOf(3, 1, 4)`.
- `List` nie ma metod `add` ani `set`. Do modyfikacji służy `MutableList`. To odpowiednik rozróżnienia `&Vec` / `&mut Vec`, tylko zapisany w typie.
- `val` znaczy, że zmiennej nie można przypisać ponownie. Nie mówi nic o zawartości: `val x = mutableListOf(1)` pozwala na `x.add(2)`.

## Tablica: gdy liczy się wydajność albo stały rozmiar

```kotlin
val a = intArrayOf(3, 1, 4)          // IntArray, odpowiednik int[] w Javie
val zera = IntArray(5)               // [0, 0, 0, 0, 0]
val kwadraty = IntArray(5) { it * it } // [0, 1, 4, 9, 16]

a[0] = 10                            // elementy można zmieniać
// a.add(1)                          // nie ma: rozmiar jest stały
```

- `IntArray` (i `LongArray`, `BooleanArray`...) trzyma surowe liczby, bez opakowywania w obiekty.
- `arrayOf(1, 2, 3)` daje `Array<Int>`, czyli tablicę obiektów. Dla liczb prawie zawsze lepszy jest `IntArray`.

## Co wybrać w Advent of Code

| Sytuacja | Typ |
|---|---|
| dane wczytane z inputu, przetwarzane dalej | `List<Int>` |
| zbieranie wyników w pętli | `MutableList<Int>` |
| duża siatka, liczniki, programowanie dynamiczne | `IntArray` / `LongArray` |

## Przydatne od razu

```kotlin
val liczby = listOf(3, 1, 4, 1, 5)

liczby.size          // 5
liczby[0]            // 3
liczby.first()       // 3
liczby.last()        // 5
liczby.sum()         // 14
liczby.sorted()      // [1, 1, 3, 4, 5], nowa lista
liczby.max()         // 5

for (x in liczby) println(x)
for ((i, x) in liczby.withIndex()) println("$i: $x")
```

Zamiana linii tekstu na liczby:

```kotlin
val linie = listOf("10", "20", "30")
val liczby = linie.map { it.toInt() }   // [10, 20, 30]
```

## Pułapka: `Int` kontra `Long`

`Int` ma 32 bity i przy przepełnieniu **po cichu** się zawija, bez błędu. W AoC wyniki często przekraczają 2 miliardy, więc gdy odpowiedź wychodzi podejrzanie mała albo ujemna, zmień typ na `Long`:

```kotlin
val duze = listOf(3_000_000_000L, 1L)   // List<Long>, literał z L na końcu
val suma = linie.sumOf { it.toLong() }
```
