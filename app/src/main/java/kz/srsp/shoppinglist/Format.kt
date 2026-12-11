package kz.srsp.shoppinglist

import java.text.NumberFormat
import java.util.Locale

/** Бағаны теңгемен көрсету: 12 500 ₸ */
fun Double.asTenge(): String {
    val value = this
    val nf = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
        maximumFractionDigits = if (value % 1.0 == 0.0) 0 else 2
    }
    return nf.format(value) + " ₸"
}
