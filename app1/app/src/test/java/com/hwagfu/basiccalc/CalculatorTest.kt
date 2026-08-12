package com.hwagfu.basiccalc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The arithmetic itself. Runs on the JVM, so no device or emulator is needed. */
class CalculatorTest {

    private fun value(result: CalcResult) = (result as CalcResult.Success).value
    private fun error(result: CalcResult) = (result as CalcResult.Failure).error

    @Test
    fun add_returnsSum() {
        assertEquals(7.0, value(Calculator.calculate(3.0, 4.0, Operation.ADD)), 0.0001)
    }

    @Test
    fun subtract_returnsDifference() {
        assertEquals(-1.0, value(Calculator.calculate(3.0, 4.0, Operation.SUBTRACT)), 0.0001)
    }

    @Test
    fun multiply_returnsProduct() {
        assertEquals(12.0, value(Calculator.calculate(3.0, 4.0, Operation.MULTIPLY)), 0.0001)
    }

    @Test
    fun divide_returnsQuotient() {
        assertEquals(2.5, value(Calculator.calculate(5.0, 2.0, Operation.DIVIDE)), 0.0001)
    }

    @Test
    fun divisionByZero_isRejected() {
        assertEquals(
            CalcError.DIVIDE_BY_ZERO,
            error(Calculator.calculate(3.0, 0.0, Operation.DIVIDE))
        )
    }

    @Test
    fun zeroSecondOperand_isOnlyRejectedForDivision() {
        assertEquals(3.0, value(Calculator.calculate(3.0, 0.0, Operation.ADD)), 0.0001)
        assertEquals(0.0, value(Calculator.calculate(3.0, 0.0, Operation.MULTIPLY)), 0.0001)
    }

    @Test
    fun wholeResults_areFormattedWithoutDecimalPart() {
        assertEquals("20", Calculator.format(20.0))
        assertEquals("2.5", Calculator.format(2.5))
    }
}

/**
 * The keypad rules: what each key press does to the display, and which presses are
 * rejected. These are the "check valid input" requirement of the exercise.
 */
class CalculatorStateTest {

    private val state = CalculatorState()

    private fun type(keys: String) {
        keys.forEach { key ->
            when (key) {
                in '0'..'9' -> state.digit(key)
                '+' -> state.operation(Operation.ADD)
                '-' -> state.operation(Operation.SUBTRACT)
                '*' -> state.operation(Operation.MULTIPLY)
                '/' -> state.operation(Operation.DIVIDE)
                '=' -> state.equals()
                'C' -> state.clear()
                else -> error("unknown key $key")
            }
        }
    }

    @Test
    fun digitsBuildUpTheNumber() {
        type("123")
        assertEquals("123", state.display)
        assertNull(state.error)
    }

    @Test
    fun theExpressionIsShownAsItIsEntered() {
        type("12")
        assertEquals("12", state.display)
        type("+")
        assertEquals("12 +", state.display)
        type("8")
        assertEquals("12 + 8", state.display)
    }

    @Test
    fun equalsEvaluatesTheTwoOperands() {
        type("12+8=")
        assertEquals("20", state.display)
        assertNull(state.error)
    }

    @Test
    fun allFourOperatorsWorkFromTheKeypad() {
        type("9-4=");   assertEquals("5", state.display)
        type("C6*7=");  assertEquals("42", state.display)
        type("C9/2=");  assertEquals("4.5", state.display)
        type("C5+5=");  assertEquals("10", state.display)
    }

    @Test
    fun operatorPressedFirst_isRejected() {
        type("+")
        assertEquals(CalcError.EMPTY_INPUT, state.error)
    }

    @Test
    fun equalsOnAnIncompleteExpression_isRejected() {
        type("=")
        assertEquals(CalcError.INCOMPLETE_EXPRESSION, state.error)

        state.clear()
        type("12+=")
        assertEquals(CalcError.INCOMPLETE_EXPRESSION, state.error)
    }

    @Test
    fun divisionByZero_isRejectedAtTheKeypad() {
        type("12/0=")
        assertEquals(CalcError.DIVIDE_BY_ZERO, state.error)
    }

    @Test
    fun clearResetsEverything() {
        type("12+8C")
        assertEquals("", state.display)
        assertNull(state.error)
    }

    @Test
    fun theNextValidPressClearsTheErrorMessage() {
        type("=")
        assertEquals(CalcError.INCOMPLETE_EXPRESSION, state.error)
        type("5")
        assertNull(state.error)
        assertEquals("5", state.display)
    }

    @Test
    fun aDigitAfterEqualsStartsANewCalculation() {
        type("12+8=")
        assertEquals("20", state.display)
        type("7")
        assertEquals("7", state.display)
    }

    @Test
    fun anOperatorAfterEqualsContinuesFromTheResult() {
        type("12+8=")
        type("+5=")
        assertEquals("25", state.display)
    }

    @Test
    fun pressingASecondOperatorEvaluatesThePairAlreadyOnScreen() {
        type("2+3+")
        assertEquals("5 +", state.display)
    }

    @Test
    fun leadingZerosAreNotKept() {
        type("007")
        assertEquals("7", state.display)
    }

    @Test
    fun aTypedOperandIsLengthLimited() {
        type("123456789012345")
        assertEquals(10, state.display.length)
    }
}
