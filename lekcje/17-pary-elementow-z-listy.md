# Lekcja 17: Pary elementów z listy (kombinacje, wariacje)

Biblioteka standardowa Kotlina nie ma gotowej funkcji na kombinacje ani wariacje. Pisze się je samemu, zwykle w dwóch-trzech linijkach.

Przykłady dla `val lista = listOf('a', 'b', 'c')`.

## Kombinacje po dwa (kolejność bez znaczenia)

Każda para raz: `ab, ac, bc`.

```kotlin
val pary = lista.flatMapIndexed { i, a ->
    lista.drop(i + 1).map { b -> a to b }
}
```

To samo pętlami:

```kotlin
for (i in lista.indices) {
    for (j in i + 1..<lista.size) {
        val a = lista[i]
        val b = lista[j]
    }
}
```

## Wariacje po dwa bez powtórzeń (kolejność ma znaczenie)

`ab, ac, ba, bc, ca, cb`.

```kotlin
val pary = lista.flatMapIndexed { i, a ->
    lista.filterIndexed { j, _ -> j != i }.map { b -> a to b }
}
```

Porównuj indeksy, nie wartości: przy `a != b` zgubiłyby się pary z elementów, które są równe, ale stoją na różnych pozycjach.

## Wariacje z powtórzeniami (iloczyn kartezjański)

`aa, ab, ac, ba, ...`: wszystkie 9 par.

```kotlin
val pary = lista.flatMap { a -> lista.map { b -> a to b } }
```

## Własna funkcja rozszerzająca

Gdy przydaje się częściej, warto zrobić z tego funkcję dostępną na każdej liście:

```kotlin
fun <T> List<T>.pairs(): List<Pair<T, T>> =
    flatMapIndexed { i, a -> drop(i + 1).map { b -> a to b } }

lista.pairs()
```

Wersja leniwa, dla dużych list (nie tworzy wszystkich par naraz):

```kotlin
fun <T> List<T>.pairs(): Sequence<Pair<T, T>> = sequence {
    for (i in indices) {
        for (j in i + 1..<size) {
            yield(get(i) to get(j))
        }
    }
}
```

## Co jest wbudowane: sąsiedzi

```kotlin
lista.zipWithNext()                 // [(a, b), (b, c)]  sąsiednie pary
lista.windowed(2)                   // [[a, b], [b, c]]  okna o długości 2
lista.chunked(2)                    // [[a, b], [c]]     kawałki rozłączne
lista.zip(inna)                     // pary z dwóch list, element z elementem
```

## Ile tego będzie

Dla listy o `n` elementach: kombinacji `n * (n - 1) / 2`, wariacji `n * (n - 1)`, z powtórzeniami `n * n`. Przy `n = 1000` to już ok. pół miliona kombinacji, więc przy dużych danych lepsza jest wersja z `Sequence` albo zwykłe pętle.
