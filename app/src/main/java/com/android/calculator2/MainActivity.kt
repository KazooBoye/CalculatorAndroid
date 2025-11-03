package com.android.calculator2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    
    private lateinit var displayTextView: TextView
    private lateinit var operatorTextView: TextView
    private lateinit var firstDigitTextView: TextView
    private var currentInput = "0"
    private var previousInput = ""
    private var operator = ""
    private var waitingForOperand = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        displayTextView = findViewById(R.id.displayTextView)
        operatorTextView = findViewById(R.id.operatorTextView)
        firstDigitTextView = findViewById(R.id.firstDigitTextView)
        setupButtons()
        updateDisplay()
    }
    
    private fun setupButtons() {
        // Number buttons
        findViewById<Button>(R.id.btn0).setOnClickListener { onNumberClick("0") }
        findViewById<Button>(R.id.btn1).setOnClickListener { onNumberClick("1") }
        findViewById<Button>(R.id.btn2).setOnClickListener { onNumberClick("2") }
        findViewById<Button>(R.id.btn3).setOnClickListener { onNumberClick("3") }
        findViewById<Button>(R.id.btn4).setOnClickListener { onNumberClick("4") }
        findViewById<Button>(R.id.btn5).setOnClickListener { onNumberClick("5") }
        findViewById<Button>(R.id.btn6).setOnClickListener { onNumberClick("6") }
        findViewById<Button>(R.id.btn7).setOnClickListener { onNumberClick("7") }
        findViewById<Button>(R.id.btn8).setOnClickListener { onNumberClick("8") }
        findViewById<Button>(R.id.btn9).setOnClickListener { onNumberClick("9") }
        
        // Operation buttons
        findViewById<Button>(R.id.btnAdd).setOnClickListener { onOperatorClick("+") }
        findViewById<Button>(R.id.btnSubtract).setOnClickListener { onOperatorClick("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperatorClick("x") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperatorClick("/") }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClick() }
        
        // Special buttons
        findViewById<Button>(R.id.btnCE).setOnClickListener { onCEClick() }
        findViewById<Button>(R.id.btnC).setOnClickListener { onCClick() }
        findViewById<Button>(R.id.btnBS).setOnClickListener { onBSClick() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { onDotClick() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { onPlusMinusClick() }
    }
    
    private fun onNumberClick(number: String) {
        // Clear the expression display if we're starting a new number after equals
        if (operatorTextView.text == "=") {
            firstDigitTextView.text = ""
            operatorTextView.text = ""
        }
        
        if (waitingForOperand) {
            currentInput = number
            waitingForOperand = false
        } else {
            if (currentInput == "0") {
                currentInput = number
            } else {
                currentInput += number
            }
        }
        updateDisplay()
    }
    
    private fun onOperatorClick(op: String) {
        if (previousInput.isNotEmpty() && operator.isNotEmpty() && !waitingForOperand) {
            calculate()
        }
        
        previousInput = currentInput
        operator = op
        currentInput = "0"  // Clear current input to show we're waiting for new number
        waitingForOperand = true
        updateDisplay()
    }
    
    private fun onEqualsClick() {
        if (previousInput.isNotEmpty() && operator.isNotEmpty() && !waitingForOperand) {
            val expression = "$previousInput $operator $currentInput"
            calculate()
            
            // Show the expression in the first digit display and "=" in operator display
            firstDigitTextView.text = expression
            operatorTextView.text = "="
            
            operator = ""
            previousInput = ""
        }
    }
    
    // CE: Clear current operand to 0 (keep previous calculation state)
    private fun onCEClick() {
        currentInput = "0"
        updateDisplay()
    }
    
    // C: Clear all operation, start over
    private fun onCClick() {
        currentInput = "0"
        previousInput = ""
        operator = ""
        waitingForOperand = false
        updateDisplay()
    }
    
    // BS: Backspace - remove last digit
    private fun onBSClick() {
        if (currentInput.isNotEmpty() && currentInput != "0") {
            currentInput = if (currentInput.length == 1) {
                "0"
            } else {
                currentInput.dropLast(1)
            }
            updateDisplay()
        }
    }
    
    private fun onDotClick() {
        if (waitingForOperand) {
            currentInput = "0."
            waitingForOperand = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        updateDisplay()
    }
    
    private fun onPlusMinusClick() {
        if (currentInput.isNotEmpty() && currentInput != "0") {
            currentInput = if (currentInput.startsWith("-")) {
                currentInput.substring(1)
            } else {
                "-$currentInput"
            }
            updateDisplay()
        }
    }
    
    private fun calculate() {
        try {
            val prev = previousInput.toDouble()
            val current = currentInput.toDouble()
            
            val result = when (operator) {
                "+" -> prev + current
                "-" -> prev - current
                "x" -> prev * current
                "/" -> {
                    if (current != 0.0) {
                        prev / current
                    } else {
                        Double.NaN
                    }
                }
                else -> current
            }
            
            if (result.isNaN() || result.isInfinite()) {
                currentInput = "Error"
            } else {
                // Format result to remove unnecessary decimal places for integers
                currentInput = if (result == result.toInt().toDouble()) {
                    result.toInt().toString()
                } else {
                    result.toString()
                }
            }
            waitingForOperand = true
            updateDisplay()
        } catch (e: NumberFormatException) {
            currentInput = "Error"
            updateDisplay()
        }
    }
    
    private fun updateDisplay() {
        // Main display (current number)
        displayTextView.text = currentInput
        
        // Update first digit and operator displays based on state
        if (operator.isNotEmpty() && waitingForOperand) {
            // Show previous number and operator when waiting for operand
            firstDigitTextView.text = previousInput
            operatorTextView.text = operator
        } else if (operator.isEmpty() && previousInput.isEmpty()) {
            // Clear state - no operation in progress
            firstDigitTextView.text = ""
            operatorTextView.text = ""
        }
        // Note: equals case is handled in onEqualsClick()
    }
}