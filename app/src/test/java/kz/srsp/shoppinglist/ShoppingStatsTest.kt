package kz.srsp.shoppinglist

import org.junit.Assert.assertEquals
import org.junit.Test

/** ShoppingStats есептеулерін тексеретін unit-тесттер. */
class ShoppingStatsTest {

    private val items = listOf(
        ShoppingItem(1, "Нан", 2, 250.0, Category.FOOD, bought = true),
        ShoppingItem(2, "Сүт", 1, 600.0, Category.DRINKS),
        ShoppingItem(3, "Алма", 3, 400.0, Category.FRUITS, bought = true),
        ShoppingItem(4, "Сабын", 1, 350.0, Category.HYGIENE)
    )

    @Test
    fun emptyList_givesZeros() {
        val s = ShoppingStats.from(emptyList())
        assertEquals(0, s.totalCount)
        assertEquals(0, s.progressPercent)
        assertEquals(0.0, s.totalCost, 0.001)
    }

    @Test
    fun counts_areCorrect() {
        val s = ShoppingStats.from(items)
        assertEquals(4, s.totalCount)
        assertEquals(2, s.boughtCount)
        assertEquals(2, s.remainingCount)
        assertEquals(50, s.progressPercent)
    }

    @Test
    fun costs_useQuantityTimesPrice() {
        val s = ShoppingStats.from(items)
        assertEquals(2650.0, s.totalCost, 0.001)    // 500 + 600 + 1200 + 350
        assertEquals(1700.0, s.spentCost, 0.001)    // 500 + 1200
        assertEquals(950.0, s.remainingCost, 0.001)
    }

    @Test
    fun byCategory_groupsItems() {
        val s = ShoppingStats.from(items)
        assertEquals(1, s.byCategory[Category.FOOD])
        assertEquals(null, s.byCategory[Category.HOUSEHOLD])
    }

    @Test
    fun json_roundTrip_keepsAllFields() {
        val original = items[2]
        assertEquals(original, ShoppingItem.fromJson(original.toJson()))
    }
}
