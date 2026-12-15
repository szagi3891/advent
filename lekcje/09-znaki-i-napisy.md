# Lekcja 9: Znaki (`Char`) i napisy (`String`)

## Typ `Char`

```kotlin
val c: Char = 'a'          // pojedynczy cudzysłów = znak
val s: String = "a"        // podwójny = napis; to różne typy
```

`Char` to jedna 16-bitowa jednostka UTF-16. Zwykłe litery, cyfry i znaki z inputów AoC mieszczą się w jednym `Char`; emoji zajmują dwa.

## Napis jako ciąg znaków

```kotlin
val napis = "abc123"

napis[0]                   // 'a'  (Char)
napis.length               // 6
napis.first()              // 'a'
napis.last()               // '3'

for (c in napis) { }       // przejście znak po znaku
for ((i, c) in napis.withIndex()) { }

napis.toList()             // List<Char>: [a, b, c, 1, 2, 3]
```

Na napisie działają te same operacje co na liście: `map`, `filter`, `count`, `any`, `all`, `groupingBy`:

```kotlin
napis.count { it.isDigit() }           // 3
napis.filter { it.isLetter() }         // "abc"  (wynik to String)
napis.map { it.uppercaseChar() }       // List<Char>
napis.groupingBy { it }.eachCount()    // Map<Char, Int>: ile razy który znak
```

## Sprawdzanie znaku

```kotlin
c.isDigit()
c.isLetter()
c.isWhitespace()
c.isUpperCase()
c.isLowerCase()

c == 'a'
c in 'a'..'z'              // zakres znaków
c in "aeiou"               // czy jest jednym z tych znaków
```

## Znak ↔ liczba

`Char` nie jest liczbą i nie zamienia się na nią sam, inaczej niż w C czy Javie.

```kotlin
'7'.digitToInt()           // 7    wartość cyfry
'7'.code                   // 55   kod znaku (Unicode)
'a'.code                   // 97

'7' - '0'                  // 7    różnica kodów, też daje wartość cyfry
'c' - 'a'                  // 2    pozycja litery w alfabecie

'a' + 1                    // 'b'  przesunięcie znaku
97.toChar()                // 'a'
7.digitToChar()            // '7'
```

**Pułapka:** do zamiany cyfry na liczbę służy `digitToInt()`. Dla znaku niebędącego cyfrą rzuca wyjątek; wariant `digitToIntOrNull()` zwraca wtedy `null`.

## Znak ↔ napis

```kotlin
'a'.toString()                         // "a"
"wynik: $c"                            // wstawienie znaku w napis

listOf('a', 'b').joinToString("")      // "ab"
"abc".reversed()                       // "cba"
```

## Interpolacja napisów

Znak dolara wstawia wartość do napisu:

```kotlin
val x = 5
val lista = listOf(1, 2, 3)

"x = $x"                         // sama nazwa zmiennej: wystarczy $
"rozmiar: ${lista.size}"         // cokolwiek więcej (kropka, wywołanie, działanie): ${ }
"licznik: ${this.stepsCounter}"
"suma: ${x + 1}"
"największa: ${lista.max()}"
```

Zasada: `$nazwa` działa tylko dla pojedynczej nazwy. Przy `$lista.size` wstawiona zostanie cała lista, a `.size` zostanie zwykłym tekstem.

Same klamry bez dolara (`"{x}"`) to zwykły tekst. Tak wygląda interpolacja w Ruście i Pythonie, ale nie w Kotlinie.

Dosłowny znak dolara: `"\$x"` albo `"${'$'}x"`.

Napis wieloliniowy, bez znaków ucieczki:

```kotlin
val tekst = """
    linia 1
    wartość: $x
""".trimIndent()
```

Formatowanie liczb:

```kotlin
"%.2f".format(3.14159)           // "3.14"
"%5d".format(42)                 // "   42"
42.toString().padStart(5, '0')   // "00042"
```

## Siatka znaków

Częsty format inputu w AoC to prostokąt znaków. Lista linii już jest siatką:

```kotlin
val siatka: List<String> = tekst.trimEnd().lines()

siatka[y][x]               // znak w wierszu y, kolumnie x
siatka.size                // liczba wierszy
siatka[0].length           // liczba kolumn
```

Gdy siatkę trzeba modyfikować:

```kotlin
val zmienna = siatka.map { it.toCharArray() }    // List<CharArray>
zmienna[y][x] = '#'
```

Napisy w Kotlinie są niezmienne, więc `napis[0] = 'x'` się nie skompiluje.
