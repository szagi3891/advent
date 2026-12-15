# Lekcja 16: `null` i operatory do jego obsługi

## Typ z pytajnikiem

```kotlin
val a: Int = 5          // nigdy null
val b: Int? = null      // Int albo null
```

Wartości typu `Int?` nie da się użyć jak liczby, dopóki nie obsłużysz `null`. Kompilator tego pilnuje.

## Propagowanie `null` w górę: `?: return null`

Odpowiednik operatora `?` z Rusta:

```kotlin
fun suma(p1: Point, p2: Point): Int? {
    val a = getValue(p1) ?: return null    // null: wychodzimy z funkcji
    val b = getValue(p2) ?: return null
    return a + b                           // tu a i b mają typ Int, bez pytajnika
}
```

`?:` (operator Elvisa) mówi: "weź lewą stronę, a gdy jest `null`, wykonaj prawą". Po prawej może stać wartość albo instrukcja przerywająca:

```kotlin
val x = f() ?: 0                  // wartość domyślna
val x = f() ?: return null        // wyjście z funkcji
val x = f() ?: return false
val x = f() ?: continue           // następny obrót pętli
val x = f() ?: break
val x = f() ?: error("brak")      // wyjątek
```

## Łańcuch wywołań: `?.`

`?.` wywołuje to, co po prawej, tylko gdy lewa strona nie jest `null`; inaczej wynik całego łańcucha to `null`:

```kotlin
val znak = content.getOrNull(y)?.getOrNull(x)
val dlugosc = napis?.trim()?.length        // Int?
```

## Blok tylko dla wartości nie-null: `?.let`

```kotlin
getValue(point)?.let { wartosc ->
    println("jest: $wartosc")
}

val wynik = getValue(point)?.let { if (it) 1 else 0 }    // Int?
```

## Sprawdzenie `if` też wystarcza

Po sprawdzeniu kompilator sam zawęża typ (smart cast):

```kotlin
val v = getValue(point)
if (v == null) return null
// od tej linii v ma typ Boolean
```

## `!!`: "wiem, że nie null"

```kotlin
val v = getValue(point)!!     // rzuca NullPointerException, gdy null
```

Używaj rzadko. Lepsze jest `?: error("konkretny komunikat")`, bo mówi, co poszło nie tak.

## Porównanie z Rustem

| Rust | Kotlin |
|---|---|
| `Option<T>` | `T?` |
| `x?` | `x ?: return null` |
| `x.unwrap_or(0)` | `x ?: 0` |
| `x.unwrap()` | `x!!` |
| `x.expect("...")` | `x ?: error("...")` |
| `x.map(\|v\| ...)` | `x?.let { v -> ... }` |
| `if let Some(v) = x` | `if (x != null)` albo `x?.let { }` |
