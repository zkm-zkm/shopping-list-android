package kz.srsp.shoppinglist

import android.os.Bundle
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.google.android.material.appbar.MaterialToolbar

/** 4-экран: баптаулар — қосымша тілін таңдау (KZ / RU / EN). */
class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        applySystemBarInsets(findViewById(R.id.root), findViewById(R.id.appBar))
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<TextView>(R.id.textVersion).text =
            getString(R.string.version, packageManager.getPackageInfo(packageName, 0).versionName)

        val group = findViewById<RadioGroup>(R.id.groupLanguage)
        val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        group.check(
            when {
                current.startsWith("kk") -> R.id.langKk
                current.startsWith("ru") -> R.id.langRu
                current.startsWith("en") -> R.id.langEn
                else -> R.id.langSystem
            }
        )
        group.setOnCheckedChangeListener { _, checkedId ->
            val tag = when (checkedId) {
                R.id.langKk -> "kk"
                R.id.langRu -> "ru"
                R.id.langEn -> "en"
                else -> ""
            }
            // AppCompat тілді сақтайды және барлық экрандарды қайта құрады
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }
    }
}
