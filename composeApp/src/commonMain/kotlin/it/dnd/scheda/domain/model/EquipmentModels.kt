package it.dnd.scheda.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ExtraDamage(
    val dice: String = "",
    val damageType: String = "Nessuno"
)

@Serializable
data class EquipmentItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Oggetto",
    val type: String = "Altro", // "Arma", "Armatura", "Scudo", "Consumabile", "Altro"
    // Campi Arma (reach e range salvati internamente come numero di celle, es. "1" o "16/64")
    val category: String = "Semplice",
    val attackType: String = "Mischia",
    val twoHanded: Boolean = false,
    val properties: String = "",
    val reach: String = "",
    val range: String = "",
    val dice: String = "",
    val damageAbility: String = "Forza",
    val attackAbility: String = "Forza",
    val damageType: String = "Nessuno",
    val attackBonus: Int = 0,
    val damageBonus: Int = 0,
    val extraDamage: List<ExtraDamage> = emptyList(),
    // Campi Armatura / Scudo
    val maxDexBonus: Int = -1,
    val armorBase: Int = 11,
    val armorAbility: String = "Costituzione",
    val armorClass: Int = 0,
    val equipped: Boolean = false,
    val manualProficient: Boolean = false,
    // Campi Comuni / Consumabili / Misc
    val weight: Int = 0,
    val quantity: Int = 1,
    val usesPerUnit: Int = 1,
    val currentUnitUsed: Int = 0,
    val description: String = ""
)
