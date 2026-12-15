import kotlin.test.Test
import kotlin.test.assertEquals

class Day2 {
    
    
    @Test
    fun steep1_sample() {
        var tasma = Tasma()
        
        tasma.play_program("obbvb".toList())
        assertEquals(16, tasma.stepsCounter)
    }
    
    @Test
    fun steep1_data() {
        var tasma = Tasma()
        
        tasma.play_program("ovrvgogrovygooyoggoyyygvyvgogorygrggooyogyrrvggggroogggogrvvgggyvygvogrvvooovggryoooggorgogoygrrrrogvoooyovvvoorvyggyygrooogoooyygyygyvrrvyovgryvggvoryyogvvovyvgryorrrggovygvyvyorrogoroovvyoggyoyyoyovvgovoorgvrrrgooogvgvyrvvvoyyggyvgrvgvryyoyyryvggvrvoryogggogroogvygyorgyyyogrygogyyvoogrgvggoovvgoovygrggyoyrrvogooyrgygogygggogoyvyovoggryvogyovyorggggoggrygooyyooyyygryrvgogggovoororggyogorygggvyryrogoyovgyrvoygogoyvrvvyooyooogvoovvvyoogrroovorrgooggggggovrgoovooryvyyryrorvgvyrgrgrgooygygorogygggovyrvygogyygrrrgggygrooorgovygoryyoyoooyvgygvrvrvgoyoyogygrogyogrogoyvgoroggygvgvoroyvroyrgvoyorrorroygrgovgvooyrrvyrrvgvyovyyoryogrygrrgvygogvyrogvvogyovoygrgvoyggoogovyyygyvyroryrvvvyyyorvygooggrvggrryoyvrrrrgygyoroorgrygyrrgrvgovyoooygrroovyvogyvvvrgvryggyyggryoovyvygrryoroggvrygggoogogyvyrgoggrgoyorrggvgorgvorrorogrovvvoyyygogvggrovvyyvrooyygoygryrgrgrgyogvogoggyovovovrrygrvoogyvrgyvrryvyoyygvvyogyryroyrryvogvogvygyyrvgoovrgoogygyyvogoovorrgyyyyvgggvrovgooovvrororvvoyrvogvgovovryvgygoygogggggvgvygooyovyr".toList())
        assertEquals(3660, tasma.stepsCounter)
    }
}



class Tasma {
    
    var pointer: Int = 0
    var stepsCounter: Int = 0
    
    val data: List<Char> = "roygbv".toList()

    fun current(): Char {
        val char = this.data[this.pointer]
        return char
    }
    
    fun play_program(program: List<Char>) {
        for (char in program) {
            this.next(char)
        }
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
        var tasma = Tasma()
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

