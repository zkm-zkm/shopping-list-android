package kz.srsp.shoppinglist

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/** 2-экран: тауар қосу және өңдеу. */
class AddEditItemActivity : AppCompatActivity() {

    private lateinit var repo: ShoppingRepository
    private var editing: ShoppingItem? = null

    private lateinit var nameLayout: TextInputLayout
    private lateinit var qtyLayout: TextInputLayout
    private lateinit var nameInput: TextInputEditText
    private lateinit var qtyInput: TextInputEditText
    private lateinit var priceInput: TextInputEditText
    private lateinit var categoryGroup: ChipGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)
        applySystemBarInsets(findViewById(R.id.root), findViewById(R.id.appBar))
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        repo = ShoppingRepository(this)
        nameLayout = findViewById(R.id.layoutName)
        qtyLayout = findViewById(R.id.layoutQty)
        nameInput = findViewById(R.id.inputName)
        qtyInput = findViewById(R.id.inputQty)
        priceInput = findViewById(R.id.inputPrice)
        categoryGroup = findViewById(R.id.chipsCategory)

        // Пайдаланушы мәтін енгізе бастағанда қате хабарламасы жойылады
        nameInput.addTextChangedListener(clearErrorWatcher(nameLayout))
        qtyInput.addTextChangedListener(clearErrorWatcher(qtyLayout))

        // Санат чиптерін Category enum бойынша құру
        Category.entries.forEach { cat ->
            val chip = layoutInflater.inflate(R.layout.chip_choice, categoryGroup, false) as Chip
            chip.id = View.generateViewId()
            chip.tag = cat
            chip.text = "${cat.emoji} ${getString(cat.titleRes)}"
            categoryGroup.addView(chip)
        }

        val id = intent.getLongExtra(EXTRA_ID, -1L)
        editing = if (id > 0) repo.getById(id) else null
        val deleteButton = findViewById<MaterialButton>(R.id.buttonDelete)

        val item = editing
        if (item != null) {
            toolbar.title = getString(R.string.title_edit)
            nameInput.setText(item.name)
            qtyInput.setText(item.quantity.toString())
            priceInput.setText(
                if (item.price % 1.0 == 0.0) item.price.toLong().toString() else item.price.toString()
            )
            selectCategory(item.category)
            deleteButton.visibility = View.VISIBLE
        } else {
            toolbar.title = getString(R.string.title_add)
            qtyInput.setText("1")
            selectCategory(Category.FOOD)
            deleteButton.visibility = View.GONE
        }

        findViewById<MaterialButton>(R.id.buttonSave).setOnClickListener { save() }
        deleteButton.setOnClickListener { confirmDelete() }
    }

    private fun selectCategory(cat: Category) {
        for (i in 0 until categoryGroup.childCount) {
            val chip = categoryGroup.getChildAt(i) as Chip
            if (chip.tag == cat) chip.isChecked = true
        }
    }

    private fun selectedCategory(): Category =
        categoryGroup.findViewById<Chip>(categoryGroup.checkedChipId)?.tag as? Category ?: Category.OTHER

    /** Енгізілген деректерді тексеріп, сақтау. */
    private fun save() {
        val name = nameInput.text?.toString()?.trim().orEmpty()
        val qty = qtyInput.text?.toString()?.toIntOrNull()
        val price = priceInput.text?.toString()?.replace(',', '.')?.toDoubleOrNull() ?: 0.0

        nameLayout.error = if (name.isEmpty()) getString(R.string.error_name) else null
        qtyLayout.error = if (qty == null || qty < 1) getString(R.string.error_qty) else null
        if (qty == null || nameLayout.error != null || qtyLayout.error != null) return

        val base = editing
        val item = base?.copy(name = name, quantity = qty, price = price, category = selectedCategory())
            ?: ShoppingItem(repo.nextId(), name, qty, price, selectedCategory())
        repo.save(item)
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun confirmDelete() {
        val item = editing ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, item.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> repo.delete(item.id); finish() }
            .show()
    }

    private fun clearErrorWatcher(layout: TextInputLayout) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) {
            if (!s.isNullOrBlank()) layout.error = null
        }
    }

    companion object {
        const val EXTRA_ID = "item_id"
    }
}
