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

## Zapis typu: `List<Int>`

W Kotlinie nie ma jednego typu "number" jak w TypeScripcie. Typ listy liczb zależy od rodzaju liczb:

| Typ | Co trzyma | Literał |
|---|---|---|
| `List<Int>` | liczby całkowite 32-bit | `1` |
| `List<Long>` | liczby całkowite 64-bit | `1L` |
| `List<Double>` | liczby zmiennoprzecinkowe | `1.0` |

Typ pisze się po dwukropku, za nazwą:

```kotlin
val liczby: List<Int> = listOf(3, 4, 5)       // zmienna z jawnym typem
val pusta: List<Int> = emptyList()            // tu typ jest potrzebny

fun suma(liczby: List<Int>): Int {            // parametr i typ zwracany
    return liczby.sum()
}
```

Przy zmiennych z wartością typ można pominąć, kompilator go wywnioskuje. Przy parametrach funkcji jest obowiązkowy.

Istnieje też typ `Number`, wspólny przodek `Int`, `Long` i `Double`, ale `List<Number>` prawie się nie używa: na `Number` nie działa `+` ani porównywanie, trzeba najpierw zamienić na konkretny typ (`.toInt()`, `.toDouble()`).

Typy nie mieszają się same. `val x: Long = 5` działa, bo literał dopasowuje się do typu, ale `val a: Int = 5; val b: Long = a` to błąd; trzeba napisać `a.toLong()`.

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

## Indeks poza zakresem: wyjątek, nie `null`

`lista[i]` ma typ elementu (`Int`, `Char`), a nie typ z `null`. Kompilator nie sprawdza indeksów; przy złym indeksie program rzuca `IndexOutOfBoundsException` w czasie działania.

| Zapis | Typ wyniku | Gdy elementu nie ma |
|---|---|---|
| `lista[i]` | `T` | wyjątek |
| `lista.getOrNull(i)` | `T?` | `null` |
| `lista.getOrElse(i) { ... }` | `T` | wynik lambdy |
| `mapa[klucz]` | `V?` | `null` |
| `mapa.getValue(klucz)` | `V` | wyjątek |

W Ruście odpowiada temu `v[i]` (panika) kontra `v.get(i)` (`Option`).

## Składnia pętli `for`

Nawiasy są obowiązkowe, inaczej niż w Ruście:

```kotlin
for (x in liczby) {        // dobrze
    println(x)
}

// for x in liczby { }     // błąd kompilacji
```

To samo dotyczy `if (...)`, `while (...)` i `when (...)`.

Zakresy liczb:

```kotlin
for (i in 0..4) { }            // 0, 1, 2, 3, 4
for (i in 0..<5) { }           // 0, 1, 2, 3, 4 (bez górnej granicy)
for (i in liczby.indices) { }  // indeksy listy
for (i in 10 downTo 0 step 2) { }
```

## Pułapka: `Int` kontra `Long`

`Int` ma 32 bity i przy przepełnieniu **po cichu** się zawija, bez błędu. W AoC wyniki często przekraczają 2 miliardy, więc gdy odpowiedź wychodzi podejrzanie mała albo ujemna, zmień typ na `Long`:

```kotlin
val duze = listOf(3_000_000_000L, 1L)   // List<Long>, literał z L na końcu
val suma = linie.sumOf { it.toLong() }
```
