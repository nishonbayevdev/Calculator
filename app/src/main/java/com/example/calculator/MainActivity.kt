package com.example.calculator // Agar loyihangiz paketi boshqacha bo'lsa, shu qatorni o'zgartiring

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.MathContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                CalculatorScreen()
            }
        }
    }
}

private val BgColor = Color(0xFF121212)
private val NumberColor = Color(0xFF2A2A2A)
private val FunctionColor = Color(0xFF4A4A4F)
private val OperatorColor = Color(0xFFFF9500)

@Composable
fun CalculatorScreen() {
    var current by rememberSaveable { mutableStateOf("0") }
    var previous by rememberSaveable { mutableStateOf<String?>(null) }
    var op by rememberSaveable { mutableStateOf<String?>(null) }
    var resetNext by rememberSaveable { mutableStateOf(false) }

    fun clearAll() {
        current = "0"; previous = null; op = null; resetNext = false
    }

    fun compute(a: Double, b: Double, o: String): Double? = when (o) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) null else a / b
        else -> b
    }

    fun format(v: Double): String =
        BigDecimal(v).round(MathContext(12)).stripTrailingZeros().toPlainString()

    fun showError() {
        clearAll(); current = "Xato"; resetNext = true
    }

    fun onDigit(d: String) {
        if (current == "Xato") clearAll()
        if (resetNext || current == "0") current = d else if (current.length < 15) current += d
        resetNext = false
    }

    fun onDot() {
        if (current == "Xato") clearAll()
        if (resetNext) {
            current = "0."; resetNext = false
        } else if (!current.contains(".")) current += "."
    }

    fun onOperator(o: String) {
        if (current == "Xato") return
        val p = previous?.toDoubleOrNull()
        val c = current.toDoubleOrNull() ?: return
        if (p != null && op != null && !resetNext) {
            val r = compute(p, c, op!!)
            if (r == null) { showError(); return }
            current = format(r)
            previous = current
        } else {
            previous = current
        }
        op = o
        resetNext = true
    }

    fun onEquals() {
        val p = previous?.toDoubleOrNull() ?: return
        val c = current.toDoubleOrNull() ?: return
        val o = op ?: return
        val r = compute(p, c, o)
        if (r == null) { showError(); return }
        current = format(r)
        previous = null
        op = null
        resetNext = true
    }

    fun onBackspace() {
        if (current == "Xato" || resetNext) return
        current = if (current.length <= 1 || (current.length == 2 && current.startsWith("-"))) "0"
        else current.dropLast(1)
    }

    fun onPlusMinus() {
        val v = current.toDoubleOrNull() ?: return
        if (v == 0.0) return
        current = if (current.startsWith("-")) current.drop(1) else "-$current"
    }

    fun onPercent() {
        val v = current.toDoubleOrNull() ?: return
        current = format(v / 100)
        resetNext = true
    }

    val displayFontSize = when {
        current.length <= 8 -> 72.sp
        current.length <= 11 -> 54.sp
        else -> 40.sp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = if (previous != null && op != null) "${previous} ${op}" else "",
                color = Color.Gray,
                fontSize = 24.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = current,
                color = Color.White,
                fontSize = displayFontSize,
                fontWeight = FontWeight.Light,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ButtonRow(
            CalcButton("C", FunctionColor) { clearAll() },
            CalcButton("⌫", FunctionColor) { onBackspace() },
            CalcButton("%", FunctionColor) { onPercent() },
            CalcButton("÷", OperatorColor) { onOperator("÷") }
        )
        ButtonRow(
            CalcButton("7", NumberColor) { onDigit("7") },
            CalcButton("8", NumberColor) { onDigit("8") },
            CalcButton("9", NumberColor) { onDigit("9") },
            CalcButton("×", OperatorColor) { onOperator("×") }
        )
        ButtonRow(
            CalcButton("4", NumberColor) { onDigit("4") },
            CalcButton("5", NumberColor) { onDigit("5") },
            CalcButton("6", NumberColor) { onDigit("6") },
            CalcButton("−", OperatorColor) { onOperator("−") }
        )
        ButtonRow(
            CalcButton("1", NumberColor) { onDigit("1") },
            CalcButton("2", NumberColor) { onDigit("2") },
            CalcButton("3", NumberColor) { onDigit("3") },
            CalcButton("+", OperatorColor) { onOperator("+") }
        )
        ButtonRow(
            CalcButton("±", NumberColor) { onPlusMinus() },
            CalcButton("0", NumberColor) { onDigit("0") },
            CalcButton(".", NumberColor) { onDot() },
            CalcButton("=", OperatorColor) { onEquals() }
        )
    }
}

class CalcButton(val label: String, val color: Color, val onClick: () -> Unit)

@Composable
fun ButtonRow(vararg buttons: CalcButton) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        buttons.forEach { b ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(76.dp)
                    .background(b.color, RoundedCornerShape(24.dp))
                    .clickable { b.onClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = b.label, color = Color.White, fontSize = 30.sp)
            }
        }
    }
}
