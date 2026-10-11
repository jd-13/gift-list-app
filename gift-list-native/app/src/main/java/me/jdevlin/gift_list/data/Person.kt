package me.jdevlin.gift_list.data

import java.time.LocalDate
import java.util.UUID

data class Person(
    val uuid: String = UUID.randomUUID().toString(),
    val name: String = "",
    val date: LocalDate? = null,
    val useYear: Boolean = false,
    val giftIdeas: String = "",
)
