package com.example.gymtracker.ui.text

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

/**
 * Formato y lectura de números para la UI.
 *
 * En español el separador decimal es la coma, así que se acepta tanto coma como
 * punto al escribir y se muestra siempre con coma. No hay dependencias de Android
 * para poder probar estas funciones con tests de JVM.
 */
fun formatDecimal(value: Double, maxDecimals: Int = 2): String {
    if (!value.isFinite()) return ""
    return BigDecimal.valueOf(value)
        .setScale(maxDecimals, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()
        .replace('.', ',')
}

/** Acepta coma o punto decimal y espacios alrededor. */
fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** Igual que [formatDecimal] pero con signo explícito cuando el valor no es cero. */
fun formatSignedDecimal(value: Double, maxDecimals: Int = 2): String {
    val formatted = formatDecimal(kotlin.math.abs(value), maxDecimals)
    if (formatted == "0") return "0"
    return if (value > 0) "+$formatted" else "-$formatted"
}

fun formatSignedInt(value: Int): String = when {
    value > 0 -> "+$value"
    value < 0 -> value.toString()
    else -> "0"
}

/** Duración mm:ss, o h:mm:ss si pasa de una hora. */
fun formatDuration(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remaining = seconds % 60
    return if (hours > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, remaining)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", minutes, remaining)
    }
}
