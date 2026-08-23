package com.example.calcvault

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val SECRET_CODE = "927302738392"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var input by remember { mutableStateOf("") }
    var display by remember { mutableStateOf("0") }
    val context = LocalContext.current

    fun press(symbol: String) {
        input += symbol
        display = input
    }

    fun clear() {
        input = ""
        display = "0"
    }

    fun onEquals() {
        if (input == SECRET_CODE) {
            context.startActivity(Intent(context, VaultActivity::class.java))
            input = ""
            display = "0"
            return
        }
        display = try {
            evaluateExpression(input).toString()
        } catch (e: Exception) {
            "Ошибка"
        }
        input = display
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            fontSize = 48.sp,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )

        val rows = listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "−"),
            listOf("C", "0", "=", "+")
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    Button(
                        onClick = {
                            when (symbol) {
                                "C" -> clear()
                                "=" -> onEquals()
                                else -> press(symbol)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        Text(symbol, fontSize = 22.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

fun evaluateExpression(expr: String): Double {
    if (expr.isBlank()) return 0.0
    val normalized = expr.replace("×", "*").replace("÷", "/").replace("−", "-")
    val tokens = Regex("(\\d+\\.?\\d*|[+\\-*/])").findAll(normalized).map { it.value }.toList()
    if (tokens.isEmpty()) return 0.0

    var result = tokens[0].toDouble()
    var i = 1
    while (i < tokens.size - 1) {
        val op = tokens[i]
        val next = tokens[i + 1].toDouble()
        result = when (op) {
            "+" -> result + next
            "-" -> result - next
            "*" -> result * next
            "/" -> result / next
            else -> result
        }
        i += 2
    }
    return result
}
