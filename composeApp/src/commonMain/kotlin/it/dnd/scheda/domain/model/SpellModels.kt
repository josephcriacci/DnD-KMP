package it.dnd.scheda.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class SpellSlot(
    val max: Int = 0,
    val used: Int = 0
)

@Serializable
data class SpellItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Incantesimo",
    val level: Int = 0,
    val school: String = "Abiurazione",
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val description: String = "",
    val prepared: Boolean = false,
    val alwaysPrepared: Boolean = false,
    val cantripKnown: Boolean = false,
    val casterClassId: String = ""
)
