import kotlin.test.Test
import kotlin.test.assertEquals

class Day2 {
    
    
    @Test
    fun step1_sample() {
        var tasma = Tasma.new()
        
        tasma.play_program("obbvb".toList())
        assertEquals(16, tasma.stepsCounter)
    }
    
    @Test
    fun step1_data() {
        var tasma = Tasma.new()
        
        tasma.play_program(longProgram())
        assertEquals(3660, tasma.stepsCounter)
    }
    
    @Test
    fun step2() {
        val program = longProgram()
        val programReordered = ReorderForMaxReach.reorderForMaxReach(program)
        
        var tasma = Tasma.new()
        tasma.play_program(programReordered)
        assertEquals(6067, tasma.stepsCounter)
        
        // val proces = ReorderForMaxReach()
        // val opt_program = proces.
    }
}

class ReorderForMaxReach {

    companion object {
        fun reorderForMaxReach(program: List<Char>): List<Char> {
            var tasma = Tasma.new()

            var outList = mutableListOf<Char>()
            var dict = this.sortCommand(program)
            
            while (dict.isNotEmpty()) {
                
                //znajdź literę która da najdłuzsze przesunięcie kursora
                val commandToExec = this.findCommandForLongDistance(tasma, dict)
                
                val counter = dict.remove(commandToExec) ?: error("missing command $commandToExec")
                
                for (i in 0..<counter) {
                    println("i = $i , counter = $counter")
                    outList.add(commandToExec)
                }
            }
            
            println("lista po przetasowaniu $outList")
            return outList
        }
        
        
        private fun findCommandForLongDistance(tasma: Tasma, dict: MutableMap<Char, Int>): Char {
            data class Wpis(val komenda: Char, val ile: Int)

            
            val fff = dict.map {
                Wpis(
                    komenda = it.key, 
                    ile = tasma.test_char(it.key)
                )
            }
            // println("fff = $fff")
            val fff2 = fff.maxBy { it.ile }
            
            return fff2.komenda
        }
        
        private fun sortCommand(program: List<Char>): MutableMap<Char, Int> {
            val dict: MutableMap<Char, Int> = mutableMapOf()
            
            for (char in program) {
                dict[char] = (dict[char] ?: 0) + 1
            }
            
            return dict
        }
    }
}

class ReorderForMaxReachTest {
    @Test
    fun simple() {
        val program = ReorderForMaxReach.reorderForMaxReach("ob".toList())
        assertEquals("bo".toList(), program)

        var tasma = Tasma.new()
        tasma.play_program(program)
        
        assertEquals(7, tasma.stepsCounter)
    }
}

// data class Tasma2(var pointer: Int = 0, var stepsCounter: Int = 0)

// class Daaa {
    
//     @Test
//     fun ttt() {
//         val tasma1 = Tasma2(3,5)
//         val tasma2 = tasma1.copy()
        
//         assertEquals(tasma1, tasma2)
//     }
// }


class Tasma {
    
    var pointer: Int = 0
    var stepsCounter: Int = 0
    
    val data: List<Char> = "roygbv".toList()

    private constructor(pointer: Int, stepsCounter: Int) {
        this.pointer = pointer
        this.stepsCounter = stepsCounter
    }
    
    companion object {
        fun new(): Tasma {
            return Tasma(0, 0)
        }
    }
    
    fun copy(): Tasma {
        return Tasma(
            pointer = this.pointer,
            stepsCounter = this.stepsCounter
        )
    }
    
    fun current(): Char {
        val char = this.data[this.pointer]
        return char
    }
    
    fun play_program(program: List<Char>) {
        for (char in program) {
            this.next(char)
        }
    }
    
    fun test_char(nextChar: Char): Int {
        var copy = this.copy()
        val current = copy.stepsCounter
        copy.next(nextChar)
        val next = copy.stepsCounter
        
        return next - current
    }
    
    fun movePointer() {
        this.pointer = (this.pointer + 1) % this.data.size
        this.stepsCounter += 1
    }

    fun next(char: Char) {
        this.movePointer()
        
        for (i in 0..10) {
            if (this.current() == char) {
                return
            }
            
            this.movePointer()
            
            // val counter = this.stepsCounter
            // println("step counter $counter")
        }
        
        error("Problem z przewijaniem taśmy")
    }
}

class TasmaTest {
    @Test
    fun test_next() {
        var tasma = Tasma.new()
        assertEquals('r', tasma.current())
        assertEquals(0, tasma.stepsCounter)
        
        tasma.next('b')
        assertEquals('b', tasma.current())
        assertEquals(4, tasma.stepsCounter)
        
        tasma.next('o')
        assertEquals('o', tasma.current())
        assertEquals(7, tasma.stepsCounter)
    }
}


fun longProgram(): List<Char> {
    return "ovrvgogrovygooyoggoyyygvyvgogorygrggooyogyrrvggggroogggogrvvgggyvygvogrvvooovggryoooggorgogoygrrrrogvoooyovvvoorvyggyygrooogoooyygyygyvrrvyovgryvggvoryyogvvovyvgryorrrggovygvyvyorrogoroovvyoggyoyyoyovvgovoorgvrrrgooogvgvyrvvvoyyggyvgrvgvryyoyyryvggvrvoryogggogroogvygyorgyyyogrygogyyvoogrgvggoovvgoovygrggyoyrrvogooyrgygogygggogoyvyovoggryvogyovyorggggoggrygooyyooyyygryrvgogggovoororggyogorygggvyryrogoyovgyrvoygogoyvrvvyooyooogvoovvvyoogrroovorrgooggggggovrgoovooryvyyryrorvgvyrgrgrgooygygorogygggovyrvygogyygrrrgggygrooorgovygoryyoyoooyvgygvrvrvgoyoyogygrogyogrogoyvgoroggygvgvoroyvroyrgvoyorrorroygrgovgvooyrrvyrrvgvyovyyoryogrygrrgvygogvyrogvvogyovoygrgvoyggoogovyyygyvyroryrvvvyyyorvygooggrvggrryoyvrrrrgygyoroorgrygyrrgrvgovyoooygrroovyvogyvvvrgvryggyyggryoovyvygrryoroggvrygggoogogyvyrgoggrgoyorrggvgorgvorrorogrovvvoyyygogvggrovvyyvrooyygoygryrgrgrgyogvogoggyovovovrrygrvoogyvrgyvrryvyoyygvvyogyryroyrryvogvogvygyyrvgoovrgoogygyyvogoovorrgyyyyvgggvrovgooovvrororvvoyrvogvgovovryvgygoygogggggvgvygooyovyr".toList()
}