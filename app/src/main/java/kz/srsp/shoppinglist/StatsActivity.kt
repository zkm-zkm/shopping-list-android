package kz.srsp.shoppinglist

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator

/** 3-экран: тізім статистикасы. */
class StatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)
        applySystemBarInsets(findViewById(R.id.root), findViewById(R.id.appBar))
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val stats = ShoppingStats.from(ShoppingRepository(this).getAll())

        findViewById<CircularProgressIndicator>(R.id.circle).setProgressCompat(stats.progressPercent, true)
        findViewById<TextView>(R.id.textPercent).text = getString(R.string.percent, stats.progressPercent)
        findViewById<TextView>(R.id.valueTotal).text = stats.totalCount.toString()
        findViewById<TextView>(R.id.valueBought).text = stats.boughtCount.toString()
        findViewById<TextView>(R.id.valueLeft).text = stats.remainingCount.toString()
        findViewById<TextView>(R.id.valueTotalCost).text = stats.totalCost.asTenge()
        findViewById<TextView>(R.id.valueSpent).text = stats.spentCost.asTenge()
        findViewById<TextView>(R.id.valueLeftCost).text = stats.remainingCost.asTenge()

        // Санаттар бойынша жолақтар
        val container = findViewById<LinearLayout>(R.id.categoryContainer)
        val max = stats.byCategory.values.maxOrNull() ?: 0
        Category.entries.filter { (stats.byCategory[it] ?: 0) > 0 }.forEach { cat ->
            val row = layoutInflater.inflate(R.layout.row_category, container, false)
            val count = stats.byCategory[cat] ?: 0
            row.findViewById<TextView>(R.id.textCat).text = "${cat.emoji}  ${getString(cat.titleRes)}"
            row.findViewById<TextView>(R.id.textCount).text = count.toString()
            row.findViewById<LinearProgressIndicator>(R.id.bar).setProgressCompat(count * 100 / max, true)
            container.addView(row)
        }
        findViewById<View>(R.id.textNoCategories).visibility =
            if (stats.byCategory.isEmpty()) View.VISIBLE else View.GONE
    }
}
