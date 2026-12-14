import kotlin.test.Test
import kotlin.test.assertEquals

data class Wystapienia(
    val liczba: Int,
    val ilosc: Int
)

class Day1 {
    // @Test
    // fun testy_dzialaja() {
    //     println(listOf(3,44,4,4,55,5,6,7,8,9,99))
    //     assertEquals(4, 2+2)
    // }

    @Test
    fun steep1_sample() {
        
        val liczby = load_data("/Day1/step1_sample.txt")
        
        println(liczby)
        
        val countSorted2 = find_max(liczby)
        assertEquals(listOf(57, 43, 76), countSorted2)
        // println(countSorted2)
        
        assertEquals(186276, mul_list(countSorted2))
        
    }
    
    
    //............................


    @Test
    fun test_mul_list() {
        // val data: List<Int> = listOf(2,3)
        // val mul = mul_list(data)
        
        assertEquals(6, mul_list(listOf(2,3)))
        // assertEquals(6, mul)
    }
    
    @Test
    fun test_mapy() {
        var mapa: MutableMap<Int, Int> = mutableMapOf()
        
        val ff = mapa[1]
        mapa[2] = 4
        mapa[3] = (mapa[3] ?: 0) + 1
        println(ff)
        println(mapa)
    }
}

fun load_data(path: String): List<Int> {
    val tekst = object {}.javaClass.getResource(path)
        ?.readText()
        ?: error("Brak pliku /Day1/step1_sample.txt")

    val liczby: List<Int> = tekst.trimEnd().lines().map { it.toInt() }
    
    return liczby
}

fun mul_list(input: List<Int>): Int {
    var result = 1
    
    for (aa in input) {
        result *= aa
    }
    
    return result
}

fun find_max(input: List<Int>): List<Int> {
    val countSorted2 = count_numbers(input)
        .map { Wystapienia(it.key, it.value) }
        .sortedByDescending { it.ilosc }.take(3)
        .map { it.liczba }
        
    return countSorted2
}

fun count_numbers(input: List<Int>): Map<Int, Int> {
    var result: MutableMap<Int, Int> = mutableMapOf()
    
    for (number in input) {
        result[number] = (result[number] ?: 0) + 1
    }
    
    return result
}
