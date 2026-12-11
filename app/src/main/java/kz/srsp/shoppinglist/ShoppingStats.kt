package kz.srsp.shoppinglist

/** Тізім бойынша статистика (Android-ға тәуелсіз, unit-тестпен тексеріледі). */
data class ShoppingStats(
    val totalCount: Int,
    val boughtCount: Int,
    val totalCost: Double,
    val spentCost: Double,
    val byCategory: Map<Category, Int>
) {
    val remainingCount: Int get() = totalCount - boughtCount
    val remainingCost: Double get() = totalCost - spentCost
    val progressPercent: Int
        get() = if (totalCount == 0) 0 else boughtCount * 100 / totalCount

    companion object {
        fun from(items: List<ShoppingItem>) = ShoppingStats(
            totalCount = items.size,
            boughtCount = items.count { it.bought },
            totalCost = items.sumOf { it.total },
            spentCost = items.filter { it.bought }.sumOf { it.total },
            byCategory = items.groupingBy { it.category }.eachCount()
        )
    }
}
