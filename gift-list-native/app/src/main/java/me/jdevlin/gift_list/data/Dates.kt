package me.jdevlin.gift_list.data

import java.time.LocalDate

private val MONTH_NAMES = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

private fun ordinal(n: Int): String {
    if (n in 4..20) return "th"
    return when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
}

/** e.g. "3rd Mar", or "3rd Mar (31st)" when [useYear] is set. */
fun readableDate(date: LocalDate, useYear: Boolean, today: LocalDate = LocalDate.now()): String {
    val day = date.dayOfMonth
    var readable = "$day${ordinal(day)} ${MONTH_NAMES[date.monthValue - 1]}"
    if (useYear) {
        val anniversary = calculateAnniversary(date, today)
        readable += " ($anniversary${ordinal(anniversary)})"
    }
    return readable
}

/** The number of the next anniversary of [date]. */
fun calculateAnniversary(date: LocalDate, today: LocalDate = LocalDate.now()): Int {
    var years = today.year - date.year

    val hasDatePassedThisYear = today.monthValue > date.monthValue ||
        (today.monthValue == date.monthValue && today.dayOfMonth >= date.dayOfMonth)

    if (hasDatePassedThisYear) {
        years++
    }
    return years
}

/**
 * Sort persons by date (ignoring year), soonest first, null dates last.
 * Dates that have already occurred this year are moved to the end of the list.
 */
fun sortPersonsByDate(persons: List<Person>, today: LocalDate = LocalDate.now()): List<Person> {
    val currentMonthDay = today.monthValue * 100 + today.dayOfMonth

    return persons.sortedWith { a, b ->
        val aDate = a.date
        val bDate = b.date
        when {
            aDate != null && bDate != null -> {
                val aMonthDay = aDate.monthValue * 100 + aDate.dayOfMonth
                val bMonthDay = bDate.monthValue * 100 + bDate.dayOfMonth
                val aPast = aMonthDay < currentMonthDay
                val bPast = bMonthDay < currentMonthDay

                when {
                    aPast && !bPast -> 1
                    !aPast && bPast -> -1
                    else -> aMonthDay - bMonthDay
                }
            }
            aDate != null -> -1
            bDate != null -> 1
            else -> 0
        }
    }
}

/** The next occurrence of [date] on or after [today]. */
fun nextBirthday(date: LocalDate, today: LocalDate = LocalDate.now()): LocalDate {
    val thisYear = date.withYear(today.year)
    return if (thisYear.isBefore(today)) date.withYear(today.year + 1) else thisYear
}

enum class Reminder { ONE_MONTH, ONE_WEEK }

/** The reminders that are due for [person] on [today]. */
fun dueReminders(person: Person, today: LocalDate = LocalDate.now()): List<Reminder> {
    val date = person.date ?: return emptyList()
    val next = nextBirthday(date, today)
    return buildList {
        if (next.minusMonths(1) == today) add(Reminder.ONE_MONTH)
        if (next.minusDays(7) == today) add(Reminder.ONE_WEEK)
    }
}
