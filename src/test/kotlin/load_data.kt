
fun load_content(path: String): String {
    val tekst = object {}.javaClass.getResource(path)
        ?.readText()
        ?: error("Brak pliku $path")
    
    return tekst
}

fun load_data(path: String): List<Int> {
    val tekst = load_content(path)

    val liczby: List<Int> = tekst.trimEnd().lines().map { it.toInt() }
    
    return liczby
}

fun load_matrix(path: String): List<List<Char>> {
    
    val data = load_content(path)
    
    val lines = data
        .split("\n")
        .map { it.trim().toList()}
        
    return lines
}

fun load_matrix_tree(path: String): List<List<Boolean>> {
    val data = load_matrix(path)
    
    val dataMapped = data.map(fun (line: List<Char>): List<Boolean> {
        return line.map(fun (cell: Char): Boolean {
            
            return when (cell) {
                '#' -> true
                '.' -> false
                else -> error("hola hola")
            }
            // if (cell == '#') {
            //     return true
            // } else if (cell == '.') {
            //     return false
            // } else {            
            //     error("coś poszło nie tak")
            // }
        })
    })

    return dataMapped
}