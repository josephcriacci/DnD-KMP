package it.dnd.scheda.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class FeatureItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Capacità",
    val category: String = "Capacità di Classe",
    val description: String = "",
    val isPassive: Boolean = false,
    val unlimitedUses: Boolean = true,
    val baseUses: Int = 1,
    val useScaling: String = "none",
    val maxUses: Int = 0,
    val used: Int = 0,
    val recharge: String = "Riposo lungo"
)

@Serializable
data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Nota",
    val category: String = "Generale",
    val description: String = ""
)
