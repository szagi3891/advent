# Lekcja 14: Day 3 — szybszy algorytm na maskach bitowych

To jest zarys pomysłu, bez gotowego kodu rozwiązania.

## Punkt wyjścia: twój algorytm

Dla każdego drzewa traktowanego jako lewy górny róg sprawdzasz kolejne rozmiary kwadratu, czyli idziesz po przekątnej. Dla każdego rozmiaru patrzysz na trzy pozostałe rogi.

Liczba sprawdzeń to mniej więcej:

```
wiersze × kolumny × możliwe rozmiary
```

Każde sprawdzenie dotyczy **jednego** potencjalnego kwadratu.

## Pomysł: sprawdzać wiele kwadratów jedną operacją

Zamiast pytać o każdą kolumnę osobno, zapisz cały wiersz mapy jako ciąg bitów: `1` tam, gdzie jest drzewo, `0` tam, gdzie ziemia.

```
#.#.#   →   10101
```

Procesor wykonuje operacje bitowe na 64 bitach naraz, więc jedna operacja odpowiada na pytanie dla 64 kolumn jednocześnie.

## Kroki

Ustal górny wiersz `r` i rozmiar `d`. Dolny wiersz to `r + d`.

1. **Wspólne kolumny.** Policz `górny AND dolny`. W wyniku bit jest ustawiony w tych kolumnach, w których drzewo stoi i w górnym, i w dolnym wierszu. Nazwijmy to `wspolne`.

2. **Pary kolumn odległe o `d`.** Kwadrat o rozmiarze `d` potrzebuje dwóch takich kolumn: `c` i `c + d`. Policz `wspolne AND (wspolne przesunięte o d)`. W wyniku bit jest ustawiony dokładnie tam, gdzie zaczyna się kwadrat.

3. **Zlicz jedynki** w wyniku. To liczba kwadratów o rozmiarze `d` z górnym bokiem w wierszu `r`.

Powtarzasz to dla każdej pary (wiersz, rozmiar) i sumujesz.

## Przykład

Mapa z zadania, wiersze 0 i 2, rozmiar `d = 2`:

```
wiersz 0:           #.#.#   10101
wiersz 2:           #.#.#   10101
wspolne (AND):              10101
wspolne przesunięte o 2:    00101   (albo 10100, zależnie od kierunku)
AND:                        00101   → 2 jedynki → 2 kwadraty
```

Te dwa kwadraty to lewy górny i prawy górny mały kwadrat z przykładu.

## Ile to daje

Liczba operacji:

```
wiersze × możliwe rozmiary × (kolumny / 64)
```

Czyli ten sam rząd złożoności co u ciebie, ale około 64 razy mniej pracy na szerokich mapach. Dla małej mapy różnica jest niemierzalna.

## Czego szukać w Kotlinie

- `Long` albo `ULong` jako 64 bity; mapa szersza niż 64 kolumny wymaga kilku liczb na wiersz.
- Operatory bitowe pisane słownie: `and`, `or`, `shl`, `shr`, `ushr`.
- `countOneBits()` do liczenia jedynek.
- `java.util.BitSet` jako gotowa klasa na dowolnie długi ciąg bitów (ma `and`, `cardinality`, ale nie ma przesunięcia).

## Na co uważać

- Kierunek przesunięcia i kolejność bitów: ustal, czy kolumna 0 to najmłodszy, czy najstarszy bit, i trzymaj się tego.
- Przy kilku liczbach na wiersz przesunięcie musi przenosić bity między sąsiednimi liczbami.
