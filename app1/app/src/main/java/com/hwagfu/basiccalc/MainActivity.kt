package com.hwagfu.basiccalc

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.hwagfu.basiccalc.databinding.ActivityMainBinding

/**
 * The calculator screen: one display and the app's own keypad, laid out as in
 * Figure 1 of the coursework brief. The system keyboard is never used, so the
 * only characters that can reach the calculation are the ones on these keys.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val state = CalculatorState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        wireDigitKeys()

        binding.buttonAdd.setOnClickListener { press { state.operation(Operation.ADD) } }
        binding.buttonSubtract.setOnClickListener { press { state.operation(Operation.SUBTRACT) } }
        binding.buttonMultiply.setOnClickListener { press { state.operation(Operation.MULTIPLY) } }
        binding.buttonDivide.setOnClickListener { press { state.operation(Operation.DIVIDE) } }
        binding.buttonEquals.setOnClickListener { press { state.equals() } }
        binding.buttonClear.setOnClickListener { press { state.clear() } }

        render()
    }

    /** Each digit key sends its own label to the state, so one handler serves all ten. */
    private fun wireDigitKeys() {
        val digitKeys: List<Button> = listOf(
            binding.button0, binding.button1, binding.button2, binding.button3, binding.button4,
            binding.button5, binding.button6, binding.button7, binding.button8, binding.button9
        )
        digitKeys.forEachIndexed { digit, button ->
            button.setOnClickListener { press { state.digit('0' + digit) } }
        }
    }

    private inline fun press(action: () -> Unit) {
        action()
        render()
    }

    /** Shows either the rejection message or the expression built so far. */
    private fun render() {
        val error = state.error
        if (error != null) {
            binding.textDisplay.text = getString(messageOf(error))
            binding.textDisplay.setTextColor(getColor(R.color.error_text))
            return
        }

        binding.textDisplay.text = state.display.ifEmpty { getString(R.string.display_hint) }
        binding.textDisplay.setTextColor(
            if (state.display.isEmpty()) getColor(R.color.hint_text) else getColor(R.color.display_text)
        )
    }

    /** Error codes are mapped to resources here so [CalculatorState] stays Android-free. */
    private fun messageOf(error: CalcError): Int = when (error) {
        CalcError.EMPTY_INPUT -> R.string.error_empty_input
        CalcError.INCOMPLETE_EXPRESSION -> R.string.error_incomplete
        CalcError.DIVIDE_BY_ZERO -> R.string.error_divide_by_zero
    }
}
