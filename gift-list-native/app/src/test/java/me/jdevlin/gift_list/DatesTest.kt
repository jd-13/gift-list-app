package me.jdevlin.gift_list

import me.jdevlin.gift_list.data.Person
import me.jdevlin.gift_list.data.Reminder
import me.jdevlin.gift_list.data.calculateAnniversary
import me.jdevlin.gift_list.data.dueReminders
import me.jdevlin.gift_list.data.nextBirthday
import me.jdevlin.gift_list.data.readableDate
import me.jdevlin.gift_list.data.sortPersonsByDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DatesTest {
    private val today = LocalDate.of(2026, 6, 15)

    @Test
    fun readableDate_withoutYear() {
        assertEquals("1st Jan", readableDate(LocalDate.of(1990, 1, 1), false, today))
        assertEquals("2nd Feb", readableDate(LocalDate.of(1990, 2, 2), false, today))
        assertEquals("3rd Mar", readableDate(LocalDate.of(1990, 3, 3), false, today))
        assertEquals("11th Apr", readableDate(LocalDate.of(1990, 4, 11), false, today))
        assertEquals("22nd Dec", readableDate(LocalDate.of(1990, 12, 22), false, today))
    }

    @Test
    fun readableDate_withYear() {
        assertEquals("20th Jul (36th)", readableDate(LocalDate.of(1990, 7, 20), true, today))
    }

    @Test
    fun calculateAnniversary_upcomingAndPassed() {
        assertEquals(36, calculateAnniversary(LocalDate.of(1990, 7, 20), today))
        assertEquals(37, calculateAnniversary(LocalDate.of(1990, 1, 20), today))
        assertEquals(37, calculateAnniversary(LocalDate.of(1990, 6, 15), today))
    }

    @Test
    fun sortPersonsByDate_upcomingFirstThenPassedThenUndated() {
        val passed = Person(name = "passed", date = LocalDate.of(1990, 1, 1))
        val todayPerson = Person(name = "today", date = LocalDate.of(1980, 6, 15))
        val soon = Person(name = "soon", date = LocalDate.of(2000, 7, 1))
        val later = Person(name = "later", date = LocalDate.of(1970, 12, 1))
        val undated = Person(name = "undated")

        val sorted = sortPersonsByDate(listOf(undated, passed, later, soon, todayPerson), today)

        assertEquals(listOf("today", "soon", "later", "passed", "undated"), sorted.map { it.name })
    }

    @Test
    fun nextBirthday_rollsToNextYearOnceDatePassed() {
        assertEquals(LocalDate.of(2026, 7, 1), nextBirthday(LocalDate.of(1990, 7, 1), today))
        assertEquals(LocalDate.of(2026, 6, 15), nextBirthday(LocalDate.of(1990, 6, 15), today))
        assertEquals(LocalDate.of(2027, 1, 1), nextBirthday(LocalDate.of(1990, 1, 1), today))
    }

    @Test
    fun dueReminders_oneMonthAndOneWeekBefore() {
        val person = Person(date = LocalDate.of(1990, 7, 15))

        assertEquals(listOf(Reminder.ONE_MONTH), dueReminders(person, today))
        assertEquals(listOf(Reminder.ONE_WEEK), dueReminders(person, LocalDate.of(2026, 7, 8)))
        assertEquals(emptyList<Reminder>(), dueReminders(person, LocalDate.of(2026, 7, 9)))
        assertEquals(emptyList<Reminder>(), dueReminders(Person(), today))
    }

    @Test
    fun dueReminders_monthReminderAcrossYearBoundary() {
        val person = Person(date = LocalDate.of(1990, 1, 10))

        assertEquals(listOf(Reminder.ONE_MONTH), dueReminders(person, LocalDate.of(2026, 12, 10)))
    }
}
