package com.example.ecommerce

import com.example.ecommerce.data.model.PricePoint
import com.example.ecommerce.ui.product.PriceHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PriceHistoryTest {

    private fun history(vararg prices: Int) = PriceHistory(
        prices.mapIndexed { index, price -> PricePoint(index, price, "2026-%02d-01".format(index + 1)) }.shuffled(),
    )

    @Test
    fun `finds the lowest, highest and average price`() {
        val history = history(300, 200, 250)
        assertEquals(200, history.lowest)
        assertEquals(300, history.highest)
        assertEquals(250, history.average)
    }

    @Test
    fun `compares every price with the price before it`() {
        val changes = history(300, 200, 250).changes
        assertEquals(listOf(250, 200, 300), changes.map { it.point.price })
        assertEquals(listOf(50, -100, 0), changes.map { it.difference })
    }

    @Test
    fun `shows the newest prices in the chart`() {
        assertEquals(listOf(3, 4, 5, 6, 7, 8), history(1, 2, 3, 4, 5, 6, 7, 8).recent.map { it.price })
        assertFalse(history(100).hasChart)
    }
}
