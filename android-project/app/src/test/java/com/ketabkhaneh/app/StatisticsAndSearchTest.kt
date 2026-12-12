package com.ketabkhaneh.app

import com.ketabkhaneh.app.aurelius.AureliusOfflineEngine
import com.ketabkhaneh.app.core.JalaliCalendar
import com.ketabkhaneh.app.core.PersianDigits
import com.ketabkhaneh.app.core.StatisticsCalculator
import com.ketabkhaneh.app.database.*
import com.ketabkhaneh.app.search.OfflineSearchEngine
import org.junit.Assert.*
import org.junit.Test

class StatisticsAndSearchTest {

    @Test
    fun emptyDatabaseProducesStrictZeros() {
        val summary = StatisticsCalculator.compute(emptyList(), emptyList())
        assertEquals(0, summary.totalBooks)
        assertEquals(0, summary.completedBooks)
        assertEquals(0, summary.totalPagesRead)
        assertEquals(0, summary.totalReadingMinutes)
        assertEquals(0, summary.currentStreakDays)
        assertNull(summary.favoriteGenre)
    }

    @Test
    fun jalaliCalendarConvertsKnownDateAccurately() {
        val (jy, jm, jd) = JalaliCalendar.gregorianToJalali(2025, 3, 21)
        assertEquals(1404, jy)
        assertEquals(1, jm)
        assertEquals(1, jd)
    }

    @Test
    fun naturalLanguageSearchMatchesUnreadFantasyBooks() {
        val books = listOf(
            BookEntity(id = 1, profileId = 1, libraryId = 1, title = "هابیت", genre = "فانتزی", status = ReadingStatus.NOT_STARTED),
            BookEntity(id = 2, profileId = 1, libraryId = 1, title = "۱۹۸۴", genre = "رمان", status = ReadingStatus.COMPLETED)
        )
        val result = OfflineSearchEngine.search(
            query = "کتاب‌های فانتزی که هنوز نخوانده‌ام",
            books = books,
            notes = emptyList(),
            goals = emptyList(),
            challenges = emptyList()
        )
        assertEquals(1, result.books.size)
        assertEquals("هابیت", result.books.first().title)
    }

    @Test
    fun aureliusRespectsEmptyLibraryWithoutFabricatingStats() {
        val reply = AureliusOfflineEngine.respond(
            prompt = "آمار من چقدر است؟",
            personality = AureliusPersonality.WISE,
            books = emptyList(),
            stats = StatisticsCalculator.compute(emptyList(), emptyList()),
            notes = emptyList()
        )
        assertTrue(reply.contains("نخستین کتاب"))
    }

    @Test
    fun persianDigitsFormatsClockCorrectly() {
        assertEquals("۰۰:۰۰", PersianDigits.formatTimerClock(0L, true))
        assertEquals("05:09", PersianDigits.formatTimerClock(309L, false))
    }
}
