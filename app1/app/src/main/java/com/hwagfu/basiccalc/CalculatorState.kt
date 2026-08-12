package com.hwagfu.basiccalc

/**
 * What the keypad has been asked to do so far, and what the display should read.
 *
 * The exercise calculates "between two numbers at a time", so the state only ever
 * holds one stored operand and one pending operator. Pressing a second operator
 * finishes the pair already on screen before starting the next one, which is how a
 * pocket calculator behaves.
 *
 * This class holds no Android types, so every rule below is covered by JVM unit tests.
 */
class CalculatorState {

    /** The text the display should show, e.g. "12", "12 +", "12 + 8". */
    var display: String = ""
        private set

    /** Set when the last key press was rejected; cleared by the next valid press. */
    var error: CalcError? = null
        private set

    private var storedOperand: Double? = null
    private var pendingOperation: Operation? = null
    private var typedDigits: String = ""
    private var showingResult: Boolean = false

    /** Appends a digit to the number being typed. */
    fun digit(digit: Char) {
        error = null

        // A digit pressed straight after "=" starts a new calculation rather than
        // appending to the result that is still on screen.
        if (showingResult) clear()

        if (typedDigits == "0") typedDigits = ""
        if (typedDigits.length < MAX_DIGITS) typedDigits += digit

        refreshDisplay()
    }

    /** Applies an operator, evaluating the pair already on screen if there is one. */
    fun operation(operation: Operation) {
        error = null

        if (showingResult) {
            // Continue from the result just produced.
            storedOperand = display.toDoubleOrNull()
            typedDigits = ""
            showingResult = false
        }

        if (typedDigits.isEmpty() && storedOperand == null) {
            error = CalcError.EMPTY_INPUT
            return
        }

        if (typedDigits.isNotEmpty()) {
            val typed = typedDigits.toDouble()
            val stored = storedOperand
            val pending = pendingOperation

            if (stored == null || pending == null) {
                storedOperand = typed
            } else {
                when (val result = Calculator.calculate(stored, typed, pending)) {
                    is CalcResult.Failure -> {
                        error = result.error
                        return
                    }

                    is CalcResult.Success -> storedOperand = result.value
                }
            }
            typedDigits = ""
        }

        pendingOperation = operation
        refreshDisplay()
    }

    /** Evaluates the expression, provided both operands and an operator are present. */
    fun equals() {
        error = null

        val stored = storedOperand
        val pending = pendingOperation
        if (stored == null || pending == null || typedDigits.isEmpty()) {
            error = CalcError.INCOMPLETE_EXPRESSION
            return
        }

        when (val result = Calculator.calculate(stored, typedDigits.toDouble(), pending)) {
            is CalcResult.Failure -> error = result.error

            is CalcResult.Success -> {
                display = Calculator.format(result.value)
                storedOperand = null
                pendingOperation = null
                typedDigits = ""
                showingResult = true
            }
        }
    }

    /** The "C" key: back to an empty display. */
    fun clear() {
        storedOperand = null
        pendingOperation = null
        typedDigits = ""
        showingResult = false
        error = null
        display = ""
    }

    private fun refreshDisplay() {
        val stored = storedOperand
        display = if (stored == null) {
            typedDigits
        } else {
            listOf(Calculator.format(stored), pendingOperation?.symbol.orEmpty(), typedDigits)
                .filter { it.isNotEmpty() }
                .joinToString(" ")
        }
    }

    private companion object {
        /** Keeps a typed operand short enough to stay readable on the display. */
        const val MAX_DIGITS = 10
    }
}
