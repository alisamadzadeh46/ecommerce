package com.example.ecommerce

import android.app.Application
import com.example.ecommerce.ui.common.grouped
import com.example.ecommerce.ui.common.toDisplayDate
import com.example.ecommerce.ui.common.toMonthName
import com.example.ecommerce.ui.common.toScore
import com.example.ecommerce.ui.common.toShortDate
import com.example.ecommerce.ui.common.withLatinDigits
import com.example.ecommerce.ui.common.withLocalDigits
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class FormatTest {

    private val locale = Locale.getDefault()

    @After
    fun tearDown() = Locale.setDefault(locale)

    @Test
    fun `writes numbers and dates in English`() {
        Locale.setDefault(Locale.US)
        assertEquals("1,250", 1250.grouped())
        assertEquals("4.5", 4.5f.toScore())
        assertEquals("0912", "0912".withLocalDigits())
        assertEquals("Dec 1, 2026", "2026-12-01".toDisplayDate())
        assertEquals("Dec 1", "2026-12-01".toShortDate())
        assertEquals("December", "2026-12-01".toMonthName())
    }

    @Test
    fun `writes numbers and dates in Persian`() {
        Locale.setDefault(Locale.forLanguageTag("fa"))
        assertEquals("۱٬۲۵۰", 1250.grouped())
        assertEquals("۰۹۱۲", "0912".withLocalDigits())
        assertEquals("۱۰ آذر ۱۴۰۵", "2026-12-01".toDisplayDate())
        assertEquals("آذر", "2026-12-01".toMonthName())
    }

    @Test
    fun `sends English digits to the server`() {
        assertEquals("0912 abc", "۰۹۱2 abc".withLatinDigits())
    }
}
