# Lekcja 15: Generatory i sekwencje

Odpowiednikiem generatora (`function*` w JavaScripcie, `yield` w Pythonie) jest w Kotlinie blok `sequence { }`.

## `sequence { }` z `yield`

```kotlin
fun punktyNaSkosie(dx: Int, dy: Int): Sequence<Point> = sequence {
    var x = 0
    var y = 0
    while (true) {
        yield(Point(x, y))          // oddaje wartość i wstrzymuje się do następnego żądania
        x += dx
        y += dy
    }
}
```

Kod w bloku wykonuje się leniwie: dopiero gdy ktoś poprosi o kolejny element, i tylko do najbliższego `yield`. Dlatego nieskończona pętla jest tu w porządku.

```kotlin
punktyNaSkosie(3, 1).take(5).toList()
// [Point(0, 0), Point(3, 1), Point(6, 2), Point(9, 3), Point(12, 4)]

for (p in punktyNaSkosie(3, 1)) {
    if (p.y >= height) break
    // ...
}
```

`yieldAll(kolekcja)` oddaje po kolei wszystkie elementy kolekcji albo innej sekwencji.

## `this` wewnątrz `sequence { }`

W bloku `sequence { }` słowo `this` nie oznacza obiektu klasy, tylko obiekt sterujący generatorem (`SequenceScope`). To z niego pochodzą `yield` i `yieldAll`; zapis `yield(x)` to skrót od `this.yield(x)`.

Dlatego w metodzie klasy:

```kotlin
class Matrix(val width: Int) {

    fun punkty(): Sequence<Point> = sequence {
        // this.width                 // błąd: SequenceScope nie ma pola width
        val a = width                 // dobrze: bez this, nazwa znajdzie się w klasie
        val b = this@Matrix.width     // dobrze: jawne wskazanie, o które this chodzi

        for (x in 0..<width) {
            yield(Point(x, 0))
        }
    }
}
```

Bez `this.` kompilator szuka nazwy kolejno: w bloku, w `SequenceScope`, w otaczającej klasie. Z `this.` szuka tylko w najbliższym odbiorcy.

Ten sam mechanizm ("lambda z odbiorcą") działa w `apply { }`, `with(x) { }`, `buildList { }` i `buildString { }`: wewnątrz bloku `this` to obiekt, na którym blok operuje.

```kotlin
val lista = buildList {
    add(1)              // this.add(1), gdzie this to budowana lista
    add(2)
}
```

## `generateSequence`: następny element z poprzedniego

Gdy każdy element wynika z poprzedniego, nie potrzeba `yield`:

```kotlin
val potegi = generateSequence(1) { it * 2 }            // 1, 2, 4, 8, ...
potegi.take(5).toList()                                 // [1, 2, 4, 8, 16]

val skos = generateSequence(Point(0, 0)) { Point(it.x + 3, it.y + 1) }
```

Sekwencja kończy się, gdy lambda zwróci `null`:

```kotlin
val wDol = generateSequence(10) { if (it > 0) it - 3 else null }   // 10, 7, 4, 1, -2
```

## Ograniczanie nieskończonej sekwencji

```kotlin
seq.take(10)                      // pierwsze 10
seq.takeWhile { it.y < height }   // dopóki warunek jest spełniony
seq.first { it.x > 100 }          // pierwszy pasujący
seq.drop(1)                       // bez pierwszego
```

Na nieskończonej sekwencji nie wolno wołać operacji, które potrzebują wszystkich elementów (`toList()`, `count()`, `sum()`, `last()`), dopóki nie zostanie ograniczona. Program się wtedy nie zakończy.

## Sekwencja kontra lista

Operacje na liście wykonują się od razu, każda tworzy nową listę. Na sekwencji są leniwe: nic się nie dzieje, dopóki nie padnie operacja końcowa.

```kotlin
lista.map { ... }.filter { ... }.first()                // map i filter przechodzą całą listę
lista.asSequence().map { ... }.filter { ... }.first()   // liczy tylko tyle, ile trzeba do pierwszego wyniku
```

| Operacje pośrednie (leniwe) | Operacje końcowe (uruchamiają obliczenia) |
|---|---|
| `map`, `filter`, `take`, `takeWhile`, `drop`, `zip`, `windowed` | `toList`, `toSet`, `first`, `count`, `sum`, `forEach`, `any`, `fold` |

Przejście w obie strony: `lista.asSequence()` i `sekwencja.toList()`.

## Kiedy używać

- Ciąg potencjalnie nieskończony albo o nieznanej z góry długości (kolejne pozycje, kolejne stany symulacji).
- Szukanie pierwszego elementu spełniającego warunek w długim łańcuchu przekształceń.
- Duże dane, gdy listy pośrednie byłyby kosztowne.

Dla małych kolekcji o znanym rozmiarze zwykła lista jest prostsza.

## Pokrewne

`iterator { yield(...) }` buduje w ten sam sposób `Iterator` zamiast `Sequence`. Różnica praktyczna: sekwencję można przejść wielokrotnie (blok uruchamia się od nowa), iterator tylko raz.
