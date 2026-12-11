package kz.srsp.shoppinglist

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.snackbar.Snackbar

/** 1-экран: сатып алу тізімі. */
class MainActivity : AppCompatActivity() {

    private lateinit var repo: ShoppingRepository
    private lateinit var adapter: ShoppingAdapter
    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: View
    private lateinit var progressText: TextView
    private lateinit var costText: TextView
    private lateinit var progress: LinearProgressIndicator
    private lateinit var chips: ChipGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applySystemBarInsets(findViewById(R.id.root), findViewById(R.id.appBar))
        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))

        repo = ShoppingRepository(this)
        recycler = findViewById(R.id.recycler)
        emptyView = findViewById(R.id.emptyView)
        progressText = findViewById(R.id.textProgress)
        costText = findViewById(R.id.textCost)
        progress = findViewById(R.id.progress)
        chips = findViewById(R.id.chipsFilter)

        adapter = ShoppingAdapter(
            onClick = { openEditor(it.id) },
            onToggle = { item, checked -> repo.setBought(item.id, checked); refresh() }
        )
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
        // Жаңа тауар тізімнің басына қосылғанда, оны көрсету үшін жоғары айналдыру
        adapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                if (positionStart == 0) recycler.scrollToPosition(0)
            }
        })
        attachSwipeToDelete()

        chips.setOnCheckedStateChangeListener { _, _ -> refresh() }
        findViewById<ExtendedFloatingActionButton>(R.id.fabAdd).setOnClickListener { openEditor(null) }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    /** Экрандағы тізім мен жоғарғы панельді жаңарту. */
    private fun refresh() {
        val all = repo.getAll()
        val stats = ShoppingStats.from(all)
        progressText.text = getString(R.string.progress_bought, stats.boughtCount, stats.totalCount)
        costText.text = getString(R.string.cost_left, stats.remainingCost.asTenge())
        progress.setProgressCompat(stats.progressPercent, true)

        val shown = when (chips.checkedChipId) {
            R.id.chipToBuy -> all.filter { !it.bought }
            R.id.chipBought -> all.filter { it.bought }
            else -> all.sortedBy { it.bought } // алдымен сатып алынбағандар
        }
        adapter.submitList(shown)
        emptyView.visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
        recycler.visibility = if (shown.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun openEditor(id: Long?) {
        val intent = Intent(this, AddEditItemActivity::class.java)
        if (id != null) intent.putExtra(AddEditItemActivity.EXTRA_ID, id)
        startActivity(intent)
    }

    /** Тауарды солға/оңға сырғытып өшіру, «Болдырмау» мүмкіндігімен. */
    private fun attachSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.currentList[vh.bindingAdapterPosition]
                repo.delete(item.id)
                refresh()
                Snackbar.make(recycler, getString(R.string.deleted, item.name), UNDO_DURATION_MS)
                    .setAnchorView(R.id.fabAdd)
                    .setActionTextColor(getColor(R.color.green_100))
                    .setAction(R.string.undo) { repo.save(item); refresh() }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(recycler)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_stats -> { startActivity(Intent(this, StatsActivity::class.java)); true }
        R.id.action_settings -> { startActivity(Intent(this, SettingsActivity::class.java)); true }
        R.id.action_clear -> {
            val n = repo.clearBought()
            refresh()
            Snackbar.make(recycler, getString(R.string.cleared, n), Snackbar.LENGTH_SHORT)
                .setAnchorView(R.id.fabAdd).show()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    companion object {
        /** «Болдырмау» батырмасы көрсетілетін уақыт (мс). */
        private const val UNDO_DURATION_MS = 5000
    }
}
