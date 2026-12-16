import kotlin.test.Test
import kotlin.test.assertEquals

class Day3 {
    
    @Test
    fun test() {
        println("bla bla bla")
        
        val matrix = Matrix.new()
        println(matrix)
        println("udane wczytanie matrixa")
    }
}

class Matrix private constructor(val content: List<List<Boolean>>) {
    
    val width: Int
    val height: Int

    init {
        val height = this.content.size
        
        val sizes = this.content.map{ it.size }
        val widthMin = sizes.min()
        val widthMax = sizes.max()
        
        if (widthMin == widthMax) {
            this.width = widthMin
            this.height = height
            
            require(this.width > 0) { "Oczekiwano szerokości" }
            require(this.height > 0) { "Oczekiwano wysokości" }
        } else {
            error("Nieprawidłowe wymiary matrix-a")
        }
    }
    
    companion object {
        fun new(): Matrix {
            val content = load_matrix_tree("/Day2/map.txt")
            return Matrix(content)
        }
        
        fun fake(size: Int): Matrix {
            fun line(): List<Boolean> {
                
                var result = mutableListOf<Boolean>()
                
                for (_ in 1..size) {
                    result.add(false)
                }
                    
                return result
            }
            
            var matrix = mutableListOf<List<Boolean>>()
            
            for (_ in 1..size) {
                matrix.add(line())
            }
            
            return Matrix(matrix)
        }
    }
    
    fun pointsLeftTop2(): Sequence<Point> = sequence {        
        for (x in 0..<width) {
            for (y in 0..<height) {
                yield(Point(x, y))
            }
        }
    }

    fun rectanglesOnDiagonal2(leftTop: Point): Sequence<Rect> = sequence {        
        for (offset in offset(1)) {
            val rightBottom = leftTop.nextPoint(offset)
            val isSet = getFromPoint(rightBottom)
            
            when (isSet) {
                false -> {}
                true -> {
                    yield(Rect(leftTop, rightBottom))
                }
                null -> {
                    break
                }
            }
        }
    }

    // fun pointsLeftTop(): Sequence<Point> = sequence {        
    //     for (x in 0..<width) {
    //         yield(Point(x, 0))
    //     }
        
    //     for (y in 0..<height) {
    //         if (y == 0) {
    //             //ignore
    //         } else {
    //             yield(Point(0, y))
    //         }
    //     }
    // }
    
    // fun rectanglesOnDiagonal(startPoint: Point): Sequence<Rect> = sequence {
    //     var allPoints = mutableListOf<Point>()
        
    //     for (offset in offset(0)) {
    //         val newPoint = startPoint.nextPoint(offset)
    //         val isSet = getFromPoint(newPoint)
            
    //         when (isSet) {
    //             false -> {}
    //             true -> {
    //                 allPoints.add(newPoint)
    //             }
    //             null -> {
    //                 break
    //             }
    //         }
    //     }
        
    //     val pary = allPoints.flatMapIndexed { i, a ->
    //         allPoints.drop(i + 1).map { b -> a to b }
    //     }
        
    //     for ([leftTop, rightBottom] in pary) {
    //         yield(Rect(leftTop, rightBottom))
    //     }
    // }
    
    fun counter(): Int {
       
        val gen: Sequence<Boolean> = sequence {
            
            for (point in pointsLeftTop2()) {
                println("point left top = $point")
                
                for (rect in rectanglesOnDiagonal2(point)) {
                // for (rect in rectanglesOnDiagonal(point)) {

                    val value = getValue(rect)
                    
                    when (value) {
                        null -> error("to nie powinno wystąpić")
                        false -> {
                            // yield(false)
                        }
                        true -> {
                            yield(true)
                        }
                    }
                }
            }            
        }
        
        var counter = 0

        for (value in gen) {
            if (value) {
                counter += 1
            }
        }
        
        return counter
    }

    private fun getFromPoint(point: Point): Boolean? {
        return this.content.getOrNull(point.y)?.getOrNull(point.x)
    }
    
    private fun isContain(point: Point): Boolean {
        return getFromPoint(point) != null
    }
    
    private fun getValue(rect: Rect): Boolean? {
        val rightTopPoint = Point(rect.rightBottom.x, rect.leftTop.y)
        val leftBottomPoint = Point(rect.leftTop.x, rect.rightBottom.y)
            
        val leftTop = this.getFromPoint(rect.leftTop) ?: return null
        val rightTop = this.getFromPoint(rightTopPoint) ?: return null
        val leftBottom = this.getFromPoint(leftBottomPoint) ?: return null
        val rightBottom = this.getFromPoint(rect.rightBottom) ?: return null
        
        return leftTop && rightTop && leftBottom && rightBottom
    }
}

fun offset(from: Int) = sequence {
    var i = from
    
    yield(i)
    
    while (true) {
        i += 1
        yield(i)
    }
}

data class Rect (
    val leftTop: Point,
    val rightBottom: Point,
)

data class Square(
    val leftTop: Point,
    val rightTop: Point,
    val leftBottom: Point,
    val rightBottom: Point,
)

class MatrixTest {
    
    @Test
    fun test_iteracji() {
        val matrix = Matrix.fake(3)
        
        val list = matrix.pointsLeftTop2().toList()
        println("list = $list")
        // for (point in matrix.pointsLeftTop()) {
            
        // }
    }
    
    @Test
    fun test_counter() {
        val matrix = Matrix.new()
        assertEquals(349, matrix.counter())
    }
}

data class Point(
    val x: Int,
    val y: Int
) {
    fun toSquare(offset: Int): Square {
        return Square(
            leftTop = Point(
                x = this.x,
                y = this.y
            ),
            rightTop = Point(
                x = this.x + offset,
                y = this.y
            ),
            leftBottom = Point(
                x = this.x,
                y = this.y + offset
            ),
            rightBottom = Point(
                x = this.x + offset,
                y = this.y + offset
            )
        )
    }
    
    fun nextPoint(offset: Int): Point {
        return Point(
            x = x + offset,
            y = y + offset
        )
    }
}

class PointTest {
    

    @Test
    fun test_set() {
        val list1 = listOf(
            Point(0, 0),
            Point(0, 1),
            Point(0, 2),
            Point(0, 3),
        )
        
        val list2 = listOf(
            Point(0, 0),
            Point(1, 0),
            Point(2, 0),
            Point(3, 0),
        )
        
        val sum = list1 union list2
        
        println("aaaa")
        println(sum)
        println("bbbb")
    }
}