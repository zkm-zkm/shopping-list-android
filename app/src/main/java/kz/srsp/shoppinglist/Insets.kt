package kz.srsp.shoppinglist

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Android 15+ жүйесінде қосымша бүкіл экранға (edge-to-edge) созылады.
 * Бұл функция жоғарғы панельге статус-бар биіктігін, ал түбірлік элементке
 * навигация панелі мен пернетақта биіктігін шегініс ретінде қосады.
 */
fun applySystemBarInsets(root: View, appBar: View) {
    ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        appBar.setPadding(0, bars.top, 0, 0)
        v.setPadding(bars.left, 0, bars.right, bars.bottom)
        insets
    }
}
