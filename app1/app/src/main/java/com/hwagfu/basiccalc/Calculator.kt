package com.hwagfu.basiccalc

/** The four operators required by the exercise, with the symbol shown on the display. */
enum class Operation(val symbol: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("*"),
    DIVIDE("/")
}

/**
 * The ways a calculation can be rejected.
 *
 * Because the numbers are entered with the app's own keypad rather than the system
 * keyboard, the digits themselves are always well formed — so the checks that matter
 * are about the *expression* being complete and about dividing by zero.
 */
enum class CalcError {
    /** An operator was pressed before any number had been entered. */
    EMPTY_INPUT,

    /** "=" was pressed before both operands and an operator were given. */
    INCOMPLETE_EXPRESSION,

    /** The second operand of a division is zero. */
    DIVIDE_BY_ZERO
}

sealed interface CalcResult {
    data class Success(val value: Double) : CalcResult
    data class Failure(val error: CalcError) : CalcResult
}

/** The arithmetic itself, kept free of Android types so it can be unit tested. */
object Calculator {

    fun calculate(first: Double, second: Double, operation: Operation): CalcResult {
        if (operation == Operation.DIVIDE && second == 0.0) {
            return CalcResult.Failure(CalcError.DIVIDE_BY_ZERO)
        }

        val value = when (operation) {
            Operation.ADD -> first + second
            Operation.SUBTRACT -> first - second
            Operation.MULTIPLY -> first * second
            Operation.DIVIDE -> first / second
        }
        return CalcResult.Success(value)
    }

    /** Drops the trailing ".0" so whole results read as "20" rather than "20.0". */
    fun format(value: Double): String =
        if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
}
