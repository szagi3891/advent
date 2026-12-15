# Lekcja 10: Klasy i konstruktory

## Konstruktor główny: w nagłówku klasy

```kotlin
class Tasma(val data: List<Char> = "roygbv".toList())
```

Ta jedna linijka robi trzy rzeczy naraz:

- deklaruje klasę `Tasma`,
- deklaruje konstruktor z parametrem `data` i wartością domyślną,
- dzięki słowu `val` tworzy **pole** `data` i przypisuje mu wartość parametru.

```kotlin
val a = Tasma()                          // data = [r, o, y, g, b, v]
val b = Tasma("abc".toList())            // data = [a, b, c]
println(a.data)
```

Obiekt tworzy się bez słowa `new`.

## `val` / `var` / nic przy parametrze

```kotlin
class Przyklad(
    val stale: Int,        // pole tylko do odczytu
    var zmienne: Int,      // pole, które można zmieniać
    tymczasowe: Int        // zwykły parametr: dostępny tylko przy tworzeniu obiektu
)
```

## Ciało klasy

Klamry są potrzebne dopiero, gdy klasa ma coś więcej niż pola z konstruktora:

```kotlin
class Tasma(val data: List<Char> = "roygbv".toList()) {

    var pozycja = 0                      // dodatkowe pole z wartością początkową

    val dlugosc: Int                     // pole wyliczane w init
    
    init {                               // kod wykonywany przy tworzeniu obiektu
        require(data.isNotEmpty()) { "Taśma nie może być pusta" }
        dlugosc = data.size
    }

    fun aktualny(): Char = data[pozycja] // metoda

    fun przesun() {
        pozycja = (pozycja + 1) % data.size
    }
}
```

Kolejność przy tworzeniu obiektu: parametry konstruktora, potem pola i bloki `init` w kolejności zapisania w pliku.

## Konstruktor pomocniczy: `constructor(...)` w ciele

Słowo `constructor` wewnątrz klasy deklaruje konstruktor **pomocniczy** (secondary). Służy do dodania drugiego sposobu tworzenia obiektu i musi wywołać główny przez `this(...)`:

```kotlin
class Tasma(val data: List<Char>) {
    constructor(napis: String) : this(napis.toList())
}

Tasma("roygbv")            // przez konstruktor pomocniczy
Tasma(listOf('r', 'o'))    // przez główny
```

Parametry konstruktora pomocniczego nie mogą mieć `val` ani `var`. Stąd błąd:

```
'val' on secondary constructor parameter is prohibited.
```

W praktyce konstruktory pomocnicze są rzadkie, bo wartości domyślne parametrów załatwiają większość przypadków.

## Prywatny konstruktor i funkcja tworząca

Modyfikator konstruktora głównego stoi w nagłówku, między nazwą klasy a nawiasem. Wtedy słowo `constructor` trzeba napisać jawnie:

```kotlin
class Matrix private constructor(val content: List<List<Boolean>>) {

    companion object {
        fun load(path: String): Matrix {
            val content = load_matrix_tree(path)
            return Matrix(content)          // wewnątrz klasy konstruktor jest dostępny
        }
    }
}

val m = Matrix.load("/Day3/sample.txt")     // jedyny sposób utworzenia z zewnątrz
// Matrix(listOf())                         // błąd: konstruktor jest prywatny
```

Po co: gdy obiekt ma powstawać tylko w kontrolowany sposób (z pliku, po walidacji), a bezpośrednie podanie danych ma być niemożliwe.

Bez modyfikatora słowo `constructor` się pomija: `class Matrix(val content: ...)` to skrót od `class Matrix constructor(val content: ...)`.

## `class` kontra `data class`

| | `class` | `data class` |
|---|---|---|
| `println(obiekt)` | `Tasma@1b2c3d` | `Tasma(data=[r, o])` |
| `a == b` | czy to ten sam obiekt | czy pola mają równe wartości |
| `copy()`, rozbicie `val (x, y) = p` | nie | tak |

- `data class`: dla typów, które są po prostu paczką danych (punkt, para liczba-ilość, wpis z inputu).
- `class`: gdy obiekt ma zmienny stan i zachowanie (taśma z pozycją, symulacja, parser).

## Skąd się bierze `toString()`: klasa `Any`

Każda klasa w Kotlinie dziedziczy po `Any`, nawet gdy tego nie zapisano. `class Tasma` znaczy to samo co `class Tasma : Any()`. `Any` ma trzy metody, więc ma je każdy obiekt:

| Metoda | Domyślne zachowanie | Kto jej używa |
|---|---|---|
| `toString()` | `Tasma@1b2c3d` (nazwa klasy i liczba) | `println(x)`, interpolacja `"$x"` |
| `equals(inny)` | czy to ten sam obiekt w pamięci | operator `==`, `assertEquals` |
| `hashCode()` | liczba wyliczona z tożsamości obiektu | klucze w `Map`, elementy `Set` |

Własna wersja wymaga słowa `override`:

```kotlin
class Tasma {
    var pointer = 0
    val data = "roygbv".toList()

    override fun toString(): String = "Tasma(pointer=$pointer, znak=${data[pointer]})"
}

println(Tasma())     // Tasma(pointer=0, znak=r)
```

`data class` generuje wszystkie trzy metody automatycznie na podstawie pól z konstruktora. To cała jej przewaga nad zwykłą klasą.

Odpowiednik w Ruście: `#[derive(Debug, PartialEq, Hash)]`, tyle że w Kotlinie domyślne wersje istnieją zawsze, a `data class` podmienia je na sensowne.

## Kopiowanie obiektów

Przypisanie nie kopiuje. `val b = a` daje drugą nazwę tego samego obiektu, więc zmiana przez `b` jest widoczna przez `a`.

### Kolekcje

```kotlin
val kopia = lista.toList()               // nowa lista tylko do odczytu
val zmienna = lista.toMutableList()      // nowa lista do modyfikacji
val mapa2 = mapa.toMutableMap()
val zbior2 = zbior.toMutableSet()
```

### `data class`: wbudowane `copy()`

```kotlin
data class Punkt(val x: Int, val y: Int)

val a = Punkt(1, 2)
val b = a.copy()             // Punkt(1, 2), osobny obiekt
val c = a.copy(y = 10)       // Punkt(1, 10): kopia ze zmienionym polem
```

`copy()` obejmuje tylko pola z konstruktora. Pola zadeklarowane w ciele klasy dostają w kopii wartości początkowe.

### Zwykła klasa: własna metoda

Zwykła `class` nie ma `copy()`. Pisze się ją samemu:

```kotlin
class Tasma {
    var pointer = 0
    var stepsCounter = 0

    fun kopia(): Tasma {
        val nowa = Tasma()
        nowa.pointer = pointer
        nowa.stepsCounter = stepsCounter
        return nowa
    }
}
```

Alternatywa: przenieść stan do konstruktora i zrobić z klasy `data class`, wtedy `copy()` jest za darmo:

```kotlin
data class Tasma(var pointer: Int = 0, var stepsCounter: Int = 0)
```

### Kopia jest płytka

`copy()` i `toMutableList()` kopiują tylko pierwszy poziom. Jeśli pole albo element jest zmienną kolekcją, kopia i oryginał dzielą ten sam obiekt wewnętrzny:

```kotlin
data class Stan(val liczby: MutableList<Int>)

val a = Stan(mutableListOf(1, 2))
val b = a.copy()
b.liczby.add(3)
println(a.liczby)            // [1, 2, 3]: oryginał też się zmienił

val c = a.copy(liczby = a.liczby.toMutableList())   // tak powstaje niezależna kopia
```

Siatka `List<MutableList<Char>>` wymaga skopiowania każdego wiersza: `siatka.map { it.toMutableList() }`.

Najprostsza obrona: pola `val` i kolekcje tylko do odczytu (`List`, `Map`). Niezmiennego obiektu nie trzeba kopiować, można go bezpiecznie współdzielić.

## Obiekty niezmienne (immutable)

Kotlin nie ma słowa, które czyni obiekt niezmiennym. Niezmienność buduje się z dwóch elementów: pól `val` i typów, które same nie dają się zmienić.

```kotlin
data class Stan(val pointer: Int, val steps: Int, val historia: List<Char>)
```

- `val` zamiast `var`: pola nie da się przypisać ponownie.
- `List` / `Map` / `Set` zamiast `MutableList` / `MutableMap` / `MutableSet`: typ nie ma metod zmieniających zawartość.
- typy proste (`Int`, `Char`, `String`) są niezmienne z natury.

"Zmiana" takiego obiektu to utworzenie nowego:

```kotlin
val a = Stan(0, 0, emptyList())
val b = a.copy(pointer = 4, steps = a.steps + 4)
val c = b.copy(historia = b.historia + 'x')     // + na List tworzy nową listę
```

`a` pozostaje nietknięte. Dzięki temu obiekt można przekazywać dalej i przechowywać bez obawy, że ktoś go zmieni; nie trzeba go też kopiować.

### Dwie rzeczy, które `val` nie gwarantuje

`val` blokuje tylko przypisanie do pola, nie zawartość obiektu, na który pole wskazuje:

```kotlin
class Pudelko(val liczby: MutableList<Int>)

val p = Pudelko(mutableListOf(1))
p.liczby.add(2)            // działa: lista jest zmienna, choć pole to val
```

`List` to widok tylko do odczytu, a nie gwarancja niezmienności. Jeśli ktoś ma tę samą listę jako `MutableList`, zmiany będą widoczne:

```kotlin
val zmienna = mutableListOf(1, 2)
val widok: List<Int> = zmienna       // ten sam obiekt, inny typ
zmienna.add(3)
println(widok)                       // [1, 2, 3]
```

Obrona: przy przyjmowaniu listy z zewnątrz zrobić kopię (`lista.toList()`).

### Porównanie z Rustem

| | Rust | Kotlin |
|---|---|---|
| domyślnie | niezmienne, `mut` włącza zmiany | `val` / `var` wybierane przy każdej deklaracji |
| zakres | cała wartość, w głąb | tylko dane przypisanie; zawartość zależy od typu |
| kto pilnuje | kompilator (borrow checker) | typy (`List` kontra `MutableList`) i dyscyplina |

### Kiedy stosować

- Typy danych (punkt, wpis, stan w przeszukiwaniu): niezmienne `data class`. Nadają się na klucze map i elementy zbiorów, bo ich `hashCode` się nie zmienia.
- Obiekt, który z natury ma zmienny stan i żyje lokalnie (licznik, symulacja krok po kroku): `var` jest w porządku.

## `this` przy polach i metodach

`this.` jest opcjonalne: `pointer` i `this.pointer` znaczą to samo. Kompilator Kotlina nie ma opcji, która wymuszałaby jawne `this`.

Konieczne jest tylko wtedy, gdy nazwa lokalna zasłania pole:

```kotlin
class Tasma {
    var pointer = 0

    fun ustaw(pointer: Int) {
        this.pointer = pointer      // this.pointer to pole, pointer to parametr
    }
}
```

Co jest dostępne zamiast wymuszenia:

- IntelliJ IDEA ma inspekcję "Implicit 'this'" (Settings → Editor → Inspections → Kotlin → Style issues), domyślnie wyłączoną. Po włączeniu podkreśla każde odwołanie bez `this`. To tylko podpowiedź w edytorze, nie blokuje kompilacji.
- Kolorowanie składni: edytory pokazują pola innym kolorem niż zmienne lokalne, co rozwiązuje ten sam problem bez dopisywania `this`.

## Widoczność

Domyślnie wszystko jest publiczne. `private` ogranicza dostęp do wnętrza klasy:

```kotlin
class Tasma(private val data: List<Char>) {
    private var pozycja = 0
}
```
