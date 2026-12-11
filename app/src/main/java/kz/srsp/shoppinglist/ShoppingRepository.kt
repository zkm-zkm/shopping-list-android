package kz.srsp.shoppinglist

import android.content.Context
import org.json.JSONArray

/**
 * Деректерді SharedPreferences ішінде JSON түрінде сақтайтын репозиторий.
 * Қосымша жабылып, қайта ашылғанда тізім сақталып қалады.
 */
class ShoppingRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAll(): List<ShoppingItem> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        val array = JSONArray(raw)
        return (0 until array.length()).map { ShoppingItem.fromJson(array.getJSONObject(it)) }
    }

    fun getById(id: Long): ShoppingItem? = getAll().firstOrNull { it.id == id }

    /** Жаңа тауар қосу немесе барын жаңарту. */
    fun save(item: ShoppingItem) {
        val items = getAll().toMutableList()
        val index = items.indexOfFirst { it.id == item.id }
        if (index >= 0) items[index] = item else items.add(0, item)
        write(items)
    }

    fun delete(id: Long) = write(getAll().filterNot { it.id == id })

    fun setBought(id: Long, bought: Boolean) =
        write(getAll().map { if (it.id == id) it.copy(bought = bought) else it })

    /** Сатып алынған тауарларды тізімнен өшіру. Өшірілген санын қайтарады. */
    fun clearBought(): Int {
        val all = getAll()
        val left = all.filterNot { it.bought }
        write(left)
        return all.size - left.size
    }

    fun nextId(): Long = (getAll().maxOfOrNull { it.id } ?: 0L) + 1

    private fun write(items: List<ShoppingItem>) {
        val array = JSONArray()
        items.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "shopping_list"
        private const val KEY_ITEMS = "items"
    }
}
