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

## `class` kontra `data class`

| | `class` | `data class` |
|---|---|---|
| `println(obiekt)` | `Tasma@1b2c3d` | `Tasma(data=[r, o])` |
| `a == b` | czy to ten sam obiekt | czy pola mają równe wartości |
| `copy()`, rozbicie `val (x, y) = p` | nie | tak |

- `data class`: dla typów, które są po prostu paczką danych (punkt, para liczba-ilość, wpis z inputu).
- `class`: gdy obiekt ma zmienny stan i zachowanie (taśma z pozycją, symulacja, parser).

## Widoczność

Domyślnie wszystko jest publiczne. `private` ogranicza dostęp do wnętrza klasy:

```kotlin
class Tasma(private val data: List<Char>) {
    private var pozycja = 0
}
```
