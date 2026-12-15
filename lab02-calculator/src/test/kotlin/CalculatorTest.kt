import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class CalculatorTest {

    @Test
    fun `add returns sum of two numbers`() {
        assertEquals(8.0, add(5.0, 3.0))
        assertEquals(-1.5, add(-3.5, 2.0))
    }

    @Test
    fun `subtract returns difference of two numbers`() {
        assertEquals(6.0, subtract(10.0, 4.0))
        assertEquals(-5.0, subtract(2.0, 7.0))
    }

    @Test
    fun `multiply returns product of two numbers`() {
        assertEquals(14.0, multiply(7.0, 2.0))
        assertEquals(0.0, multiply(99.0, 0.0))
    }

    @Test
    fun `divide returns quotient for non-zero divisor`() {
        assertEquals(5.0, divide(15.0, 3.0))
        assertEquals(2.5, divide(5.0, 2.0))
    }

    @Test
    fun `divide throws IllegalArgumentException when dividing by zero`() {
        val ex = assertFailsWith<IllegalArgumentException> {
            divide(5.0, 0.0)
        }
        assertEquals("Cannot divide by zero", ex.message)
    }

    @Test
    fun `parseNumber safely parses valid, trimmed, and invalid inputs`() {
        assertEquals(42.5, parseNumber(" 42.5 "))
        assertEquals(-10.0, parseNumber("-10"))
        assertNull(parseNumber("abc"))
        assertNull(parseNumber(""))
        assertNull(parseNumber(null))
    }

    @Test
    fun `calculate dispatches operators and rejects unknown operator`() {
        assertEquals(8.0, calculate(5.0, "+", 3.0))
        assertFailsWith<IllegalArgumentException> {
            calculate(5.0, "^", 3.0)
        }
    }
}
