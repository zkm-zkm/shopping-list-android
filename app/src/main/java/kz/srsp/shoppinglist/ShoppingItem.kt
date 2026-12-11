package kz.srsp.shoppinglist

import androidx.annotation.StringRes
import org.json.JSONObject

/** Тауар санаттары (категории товаров). */
enum class Category(@param:StringRes val titleRes: Int, val emoji: String) {
    FOOD(R.string.cat_food, "🍞"),
    DRINKS(R.string.cat_drinks, "🥤"),
    FRUITS(R.string.cat_fruits, "🍎"),
    HOUSEHOLD(R.string.cat_household, "🧽"),
    HYGIENE(R.string.cat_hygiene, "🧴"),
    OTHER(R.string.cat_other, "📦");

    companion object {
        fun fromName(name: String?): Category =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}

/** Сатып алу тізіміндегі бір тауар. */
data class ShoppingItem(
    val id: Long,
    val name: String,
    val quantity: Int,
    val price: Double,
    val category: Category,
    val bought: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    /** Тауардың жалпы құны = саны × бағасы. */
    val total: Double get() = quantity * price

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("quantity", quantity)
        .put("price", price)
        .put("category", category.name)
        .put("bought", bought)
        .put("createdAt", createdAt)

    companion object {
        fun fromJson(o: JSONObject) = ShoppingItem(
            id = o.getLong("id"),
            name = o.getString("name"),
            quantity = o.optInt("quantity", 1),
            price = o.optDouble("price", 0.0),
            category = Category.fromName(o.optString("category")),
            bought = o.optBoolean("bought", false),
            createdAt = o.optLong("createdAt", 0L)
        )
    }
}
