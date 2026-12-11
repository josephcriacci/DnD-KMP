package it.dnd.scheda

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.text.Collator
import java.util.Locale
import java.util.UUID
import kotlin.math.floor
import kotlin.math.roundToInt

@Serializable
enum class DistanceUnit(
    val label: String,
    val shortLabel: String,
    val perCell: Double
) {
    CELLS("Celle", "celle", 1.0),
    METERS("Metri", "m", 1.5),
    FEET("Piedi", "ft", 5.0);

    fun format(cells: Int, includeUnit: Boolean = true): String {
        val safeCells = maxOf(0, cells)
        val value = safeCells * perCell
        val formattedNumber = formatNumber(value)
        return if (includeUnit) {
            val unitText = if (this == CELLS && safeCells == 1) "cella" else shortLabel
            "$formattedNumber $unitText"
        } else {
            formattedNumber
        }
    }

    fun parseToCells(input: String): Int? {
        val normalized = input.trim().replace(",", ".").toDoubleOrNull() ?: return null
        if (normalized <= 0.0) return 0
        return (normalized / perCell).roundToInt()
    }

    /**
     * Converte una stringa memorizzata come numero di celle (es. "1" o "16/64")
     * nella rappresentazione nell'unità di misura selezionata.
     */
    fun formatCellRangeString(rawCells: String, includeUnit: Boolean = true): String {
        val trimmed = rawCells.trim()
        if (trimmed.isEmpty()) return ""
        val parts = trimmed.split("/").map { it.trim() }
        val cellValues = parts.map { it.toIntOrNull() }
        if (cellValues.any { it == null }) {
            return trimmed
        }
        val formattedParts = cellValues.map { format(it!!, includeUnit = false) }
        val joined = formattedParts.joinToString("/")
        if (!includeUnit) return joined
        val singleOneCell = this == CELLS && cellValues.size == 1 && cellValues[0] == 1
        val unitText = if (singleOneCell) "cella" else shortLabel
        return "$joined $unitText"
    }

    /**
     * Converte l'input dell'utente nell'unità attiva (es. "1,5", "30", "24/96")
     * in una stringa di celle da memorizzare internamente (es. "1", "6", "16/64").
     */
    fun parseRangeStringToCells(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        val cleaned = trimmed
            .replace(Regex("(?i)\\b(celle|cella|metri|metro|piedi|piede|ft\\.?|m)\\b"), "")
            .trim()
        val parts = cleaned.split("/").map { it.trim() }
        val parsedCells = parts.map { parseToCells(it) }
        if (parsedCells.any { it == null }) {
            return trimmed
        }
        return parsedCells.joinToString("/") { it.toString() }
    }

    private fun formatNumber(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.ITALIAN, "%.1f", rounded)
        }
    }
}

@Serializable
data class AppSettings(
    val distanceUnit: DistanceUnit = DistanceUnit.FEET
)

object DnDConstants {
    val HIT_DIE_SIZES = listOf(6, 8, 10, 12, 20)
    val HIT_DIE_LABELS = listOf("d6", "d8", "d10", "d12", "d20")
    val CASTING_ABILITY_LABELS = listOf("Intelligenza", "Saggezza", "Carisma")
    val CASTING_ABILITY_KEYS = listOf("int", "sag", "car")

    val SPELL_LEVEL_LABELS = listOf(
        "Trucchetto", "1° livello", "2° livello", "3° livello", "4° livello",
        "5° livello", "6° livello", "7° livello", "8° livello", "9° livello"
    )

    val SPELL_SCHOOLS = listOf(
        "Abiurazione", "Ammaliamento", "Divinazione", "Evocazione",
        "Illusione", "Invocazione", "Necromanzia", "Trasmutazione"
    )

    val ABILITY_KEYS = listOf("for", "des", "cos", "int", "sag", "car")
    val ABILITY_NAMES = listOf(
        "Forza", "Destrezza", "Costituzione", "Intelligenza", "Saggezza", "Carisma"
    )

    val SKILL_NAMES = listOf(
        "Acrobazia", "Addestrare Animali", "Arcano", "Atletica", "Furtività",
        "Indagare", "Inganno", "Intimidire", "Intrattenere", "Intuizione",
        "Medicina", "Natura", "Percezione", "Persuasione", "Rapidità di mano",
        "Religione", "Sopravvivenza", "Storia"
    )

    val SKILL_ABILITIES = listOf(
        "des", "sag", "int", "for", "des", "int", "car", "car", "car", "sag",
        "sag", "int", "sag", "car", "des", "int", "sag", "int"
    )

    val DAMAGE_TYPES = listOf(
        "Contundente", "Tagliente", "Perforante", "Acido", "Freddo", "Fuoco",
        "Forza", "Fulmine", "Necrotico", "Veleno", "Psichico", "Radiante", "Tuono"
    )

    val WEAPON_CATEGORIES = listOf("Semplice", "Da guerra")
    val ARMOR_CATEGORIES = listOf("Leggera", "Media", "Pesante")
    val WEAPON_TYPES = listOf("Mischia", "Distanza")
    val DEX_CAP_LABELS = listOf("Nessun limite", "+0", "+1", "+2", "+3", "+4", "+5", "+6")
    val ARMOR_PROFICIENCY_CATEGORIES = listOf("Leggera", "Media", "Pesante", "Scudi")

    val ABILITY_RECHARGES = listOf("Riposo breve", "Riposo lungo", "Mai")
    val FEATURE_CATEGORIES = listOf("Capacità di Classe", "Tratto Razziale", "Misc")

    val FEATURE_USE_SCALING_LABELS = listOf(
        "Nessuno (solo valore fisso)",
        "+ Modificatore Forza",
        "+ Modificatore Destrezza",
        "+ Modificatore Costituzione",
        "+ Modificatore Intelligenza",
        "+ Modificatore Saggezza",
        "+ Modificatore Carisma",
        "+ Livello personaggio",
        "+ Metà livello personaggio (arrotondato per difetto)"
    )
    val FEATURE_USE_SCALING_KEYS = listOf(
        "none", "for", "des", "cos", "int", "sag", "car", "level", "half_level"
    )

    val COIN_KEYS = listOf("bronze", "silver", "electrum", "gold", "platinum")
    val COIN_NAMES = listOf("Bronzo", "Argento", "Electrum", "Oro", "Platino")
    val SPEED_KEYS = listOf("speed", "swimSpeed", "flySpeed")
    val SPEED_LABELS = listOf("VELOCITÀ · TERRA", "VELOCITÀ · ACQUA", "VELOCITÀ · VOLO")
    
    val DEFAULT_NOTE_CATEGORIES = listOf(
        "Generale",
        "Missioni",
        "PNG",
        "Luoghi",
        "Storia & Lore",
        "Indizi & Oggetti"
    )
    val EQUIPMENT_TYPES = listOf("Arma", "Armatura", "Scudo", "Consumabile", "Altro")
}

@Serializable
data class SpellSlot(
    val max: Int = 0,
    val used: Int = 0
)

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
data class SpellItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Incantesimo",
    val level: Int = 0,
    val school: String = "Abiurazione",
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val description: String = "",
    val prepared: Boolean = false,
    val cantripKnown: Boolean = false,
    val casterClassId: String = ""
)

// Nuova data class (accanto a SpellItem / FeatureItem):
@Serializable
data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Nota",
    val category: String = "Generale",
    val description: String = ""
)

@Serializable
data class HitDieEntry(
    val id: String = UUID.randomUUID().toString(),
    val className: String = "",
    val dieSize: Int = 8,
    val count: Int = 1,
    val isSpellcaster: Boolean = false,
    val castingAbility: String = "int",
    val preparedSpellLimit: Int = 0,
    val cantripLimit: Int = 0
)

@Serializable
data class CompanionSheet(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Companion",
    val roleOrType: String = "",
    val level: Int = 1,
    val proficiency: Int = 2,
    val speed: Int = 6,
    val swimSpeed: Int = 0,
    val flySpeed: Int = 0,
    val initiativeBonus: Int = 0,
    val baseAc: Int = 10,
    val hpMax: Int = 10,
    val hpCurrent: Int = 10,
    val tempHp: Int = 0,
    val tempAcBonus: Int = 0,
    val tempAcNote: String = "",
    val conditions: List<String> = emptyList(),
    val notes: String = "",
    val stats: Map<String, Int> = DnDConstants.ABILITY_KEYS.associateWith { 10 },
    val saves: Map<String, Boolean> = DnDConstants.ABILITY_KEYS.associateWith { false },
    val skills: Map<String, Int> = (0 until DnDConstants.SKILL_NAMES.size).associate { it.toString() to 0 },
    val weaponProficiencies: Map<String, Boolean> = DnDConstants.WEAPON_CATEGORIES.associateWith { false },
    val armorProficiencies: Map<String, Boolean> = DnDConstants.ARMOR_PROFICIENCY_CATEGORIES.associateWith { false },
    val equipment: List<EquipmentItem> = emptyList(),
    val features: List<FeatureItem> = emptyList()
) {
    fun toCharacterSheet(): CharacterSheet = CharacterSheet(
        id = id,
        name = name,
        className = roleOrType,
        level = level.coerceAtLeast(1),
        proficiency = proficiency,
        speed = speed,
        swimSpeed = swimSpeed,
        flySpeed = flySpeed,
        initiativeBonus = initiativeBonus,
        hpMax = hpMax,
        hpCurrent = hpCurrent,
        stats = stats,
        saves = saves,
        skills = skills,
        weaponProficiencies = weaponProficiencies,
        armorProficiencies = armorProficiencies,
        equipment = equipment,
        features = features,
        conditions = conditions,
        tempHp = tempHp,
        tempAcBonus = tempAcBonus,
        tempAcNote = tempAcNote
    )
}
@Serializable
data class CharacterSheet(
    val id: String = UUID.randomUUID().toString(),
    val schemaVersion: Int = 12,
    val name: String = "Nuovo personaggio",
    val className: String = "",
    val level: Int = 1,
    val hitDice: List<HitDieEntry> = emptyList(),
    val hitDiceUsedBySize: Map<Int, Int> = emptyMap(),
    val shortRestsUsed: Int = 0,
    val proficiency: Int = 2,
    // Velocità memorizzate internamente in celle (1 cella = 5 ft = 1,5 m; 6 celle = 30 ft = 9 m)
    val speed: Int = 6,
    val swimSpeed: Int = 0,
    val flySpeed: Int = 0,
    val initiativeBonus: Int = 0,
    val portraitUri: String = "",
    val portraitBase64: String = "",
    val isSpellcaster: Boolean = false,
    val castingAbility: String = "int",
    val preparedSpellLimit: Int = 0,
    val cantripLimit: Int = 0,
    val hpMax: Int = 10,
    val hpCurrent: Int = 10,
    val hitDie: Int = 8,
    val hitDiceUsed: Int = 0,
    val bronze: Int = 0,
    val silver: Int = 0,
    val electrum: Int = 0,
    val gold: Int = 0,
    val platinum: Int = 0,
    val stats: Map<String, Int> = DnDConstants.ABILITY_KEYS.associateWith { 10 },
    val saves: Map<String, Boolean> = DnDConstants.ABILITY_KEYS.associateWith { false },
    val skills: Map<String, Int> = (0 until DnDConstants.SKILL_NAMES.size).associate { it.toString() to 0 },
    val weaponProficiencies: Map<String, Boolean> = DnDConstants.WEAPON_CATEGORIES.associateWith { false },
    val armorProficiencies: Map<String, Boolean> = DnDConstants.ARMOR_PROFICIENCY_CATEGORIES.associateWith { false },
    val slots: Map<String, SpellSlot> = (1..9).associate { it.toString() to SpellSlot() },
    val spells: List<SpellItem> = emptyList(),
    val equipment: List<EquipmentItem> = emptyList(),
    val features: List<FeatureItem> = emptyList(),
    val companions: List<CompanionSheet> = emptyList(),
    val inspiration: Boolean = false,
    val conditions: List<String> = emptyList(),
    val tempHp: Int = 0,
    val tempAcBonus: Int = 0,
    val tempAcNote: String = "",
    val notes: List<NoteItem> = emptyList()
) {
    val effectiveHitDice: List<HitDieEntry>
        get() {
            if (hitDice.isEmpty()) {
                return listOf(
                    HitDieEntry(
                        id = "legacy",
                        className = className,
                        dieSize = hitDie,
                        count = level.coerceAtLeast(1),
                        isSpellcaster = isSpellcaster,
                        castingAbility = castingAbility,
                        preparedSpellLimit = preparedSpellLimit,
                        cantripLimit = cantripLimit
                    )
                )
            }
            if (isSpellcaster && hitDice.none { it.isSpellcaster }) {
                return hitDice.mapIndexed { idx, entry ->
                    if (idx == 0) {
                        entry.copy(
                            isSpellcaster = true,
                            castingAbility = castingAbility,
                            preparedSpellLimit = preparedSpellLimit,
                            cantripLimit = cantripLimit
                        )
                    } else {
                        entry
                    }
                }
            }
            return hitDice
        }

    val spellcastingClasses: List<HitDieEntry>
        get() = effectiveHitDice.filter { it.isSpellcaster }

    val hasAnySpellcasting: Boolean
        get() = spellcastingClasses.isNotEmpty()

    val totalLevel: Int
        get() = effectiveHitDice.sumOf { it.count.coerceAtLeast(1) }.coerceAtLeast(1)
}

// ==================== LOGICA DI GIOCO E CALCOLI ====================

// Dentro object CompanionRules:
object CompanionRules {
    fun armorClassBase(companion: CompanionSheet): Int {
        var armorBase = companion.baseAc
        val dexMod = CharacterRules.modifier(companion.stats["des"] ?: 10)
        var dexCap = -1
        var shieldBonus = 0
        var armorExtraBonus = 0
        var hasArmor = false

        for (item in companion.equipment) {
            if (!CharacterRules.isDefensiveType(item.type) || !item.equipped) continue
            if (item.type == "Armatura") {
                val base = if (item.armorBase > 0) item.armorBase else CharacterRules.defaultArmorBase(item.category)
                if (!hasArmor || base > armorBase) {
                    armorBase = base
                    dexCap = item.maxDexBonus
                    hasArmor = true
                }
                armorExtraBonus += item.armorClass
            } else if (item.type == "Scudo") {
                shieldBonus += item.armorClass
            }
        }
        val effectiveDex = if (dexCap < 0) dexMod else minOf(dexMod, dexCap)
        return armorBase + effectiveDex + shieldBonus + armorExtraBonus
    }

    fun armorClassTotal(companion: CompanionSheet): Int {
        return armorClassBase(companion) + companion.tempAcBonus
    }

    fun featureMaxUses(companion: CompanionSheet, feature: FeatureItem): Int {
        return CharacterRules.featureMaxUses(companion.toCharacterSheet(), feature)
    }

    fun totalEquipmentWeight(companion: CompanionSheet): Long {
        return CharacterRules.totalEquipmentWeight(companion.toCharacterSheet())
    }

    fun isWeaponProficient(companion: CompanionSheet, item: EquipmentItem): Boolean {
        return CharacterRules.isWeaponProficient(companion.toCharacterSheet(), item)
    }

    fun isArmorProficient(companion: CompanionSheet, item: EquipmentItem): Boolean {
        return CharacterRules.isArmorProficient(companion.toCharacterSheet(), item)
    }

    fun equipmentSummary(
        companion: CompanionSheet,
        item: EquipmentItem,
        distanceUnit: DistanceUnit = DistanceUnit.FEET
    ): String {
        return CharacterRules.equipmentSummary(companion.toCharacterSheet(), item, distanceUnit)
    }
}
object CharacterRules {
    fun modifier(score: Int): Int = floor((score - 10) / 2.0).toInt()

    fun formatModifier(value: Int): String = if (value >= 0) "+$value" else value.toString()

    fun abilityName(key: String): String {
        val idx = DnDConstants.ABILITY_KEYS.indexOf(key)
        return if (idx >= 0) DnDConstants.ABILITY_NAMES[idx] else key
    }

    fun abilityModifierByName(sheet: CharacterSheet, name: String): Int {
        val idx = DnDConstants.ABILITY_NAMES.indexOf(name)
        if (idx < 0) return 0
        val key = DnDConstants.ABILITY_KEYS[idx]
        return modifier(sheet.stats[key] ?: 10)
    }

    fun skillProficiencyLevel(sheet: CharacterSheet, index: Int): Int {
        return (sheet.skills[index.toString()] ?: 0).coerceIn(0, 3)
    }

    fun skillProficiencyBonus(level: Int, proficiencyBonus: Int): Int = when (level) {
        1 -> proficiencyBonus / 2
        2 -> proficiencyBonus
        3 -> proficiencyBonus * 2
        else -> 0
    }

    fun skillBonus(sheet: CharacterSheet, index: Int): Int {
        val abilityKey = DnDConstants.SKILL_ABILITIES[index]
        val baseMod = modifier(sheet.stats[abilityKey] ?: 10)
        val level = skillProficiencyLevel(sheet, index)
        return baseMod + skillProficiencyBonus(level, sheet.proficiency)
    }

    fun savingThrowBonus(sheet: CharacterSheet, abilityKey: String): Int {
        val baseMod = modifier(sheet.stats[abilityKey] ?: 10)
        val prof = if (sheet.saves[abilityKey] == true) sheet.proficiency else 0
        return baseMod + prof
    }

    fun passivePerception(sheet: CharacterSheet): Int {
        val perceptionIndex = 12 // "Percezione"
        return 10 + skillBonus(sheet, perceptionIndex)
    }

    fun initiativeTotal(sheet: CharacterSheet): Int {
        return modifier(sheet.stats["des"] ?: 10) + sheet.initiativeBonus
    }

    fun defaultDexterityCap(category: String): Int = when (category) {
        "Media" -> 2
        "Pesante" -> 0
        else -> -1
    }

    fun defaultArmorBase(category: String): Int = when (category) {
        "Media" -> 13
        "Pesante" -> 16
        "Leggera" -> 11
        else -> 0
    }

    fun isDefensiveType(type: String): Boolean = type == "Armatura" || type == "Scudo"

    fun isWeaponProficient(sheet: CharacterSheet, item: EquipmentItem): Boolean {
        return (sheet.weaponProficiencies[item.category] == true) || item.manualProficient
    }

    fun isArmorProficient(sheet: CharacterSheet, item: EquipmentItem): Boolean {
        val cat = if (item.type == "Scudo" || item.category == "Scudo") "Scudi" else item.category
        return (sheet.armorProficiencies[cat] == true) || item.manualProficient
    }

    fun armorClassBase(sheet: CharacterSheet): Int {
        var armorBase = 10
        val dexMod = modifier(sheet.stats["des"] ?: 10)
        var dexCap = -1
        var shieldBonus = 0
        var armorExtraBonus = 0
        var hasArmor = false

        for (item in sheet.equipment) {
            if (!isDefensiveType(item.type) || !item.equipped) continue
            if (item.type == "Armatura") {
                val base = if (item.armorBase > 0) item.armorBase else defaultArmorBase(item.category)
                if (!hasArmor || base > armorBase) {
                    armorBase = base
                    dexCap = item.maxDexBonus
                    hasArmor = true
                }
                armorExtraBonus += item.armorClass
            } else if (item.type == "Scudo") {
                shieldBonus += item.armorClass
            }
        }
        val effectiveDex = if (dexCap < 0) dexMod else minOf(dexMod, dexCap)
        return armorBase + effectiveDex + shieldBonus + armorExtraBonus
    }

    fun armorClassTotal(sheet: CharacterSheet): Int {
        return armorClassBase(sheet) + sheet.tempAcBonus
    }

    fun totalEquipmentWeight(sheet: CharacterSheet): Long {
        var total = 0L
        for (item in sheet.equipment) {
            val qty = if (item.type == "Altro" || item.type == "Consumabile") {
                maxOf(0, item.quantity).toLong()
            } else {
                1L
            }
            total += maxOf(0, item.weight).toLong() * qty
        }
        return total
    }

    fun consumableTotalUses(item: EquipmentItem): Int {
        val qty = maxOf(0, item.quantity)
        if (qty <= 0) return 0
        val usesPerUnit = maxOf(1, item.usesPerUnit)
        val currentUsed = item.currentUnitUsed.coerceIn(0, usesPerUnit - 1)
        return (qty * usesPerUnit) - currentUsed
    }

    fun useConsumable(item: EquipmentItem): EquipmentItem {
        val qty = maxOf(0, item.quantity)
        if (qty <= 0) return item
        val usesPerUnit = maxOf(1, item.usesPerUnit)
        var nextUsed = item.currentUnitUsed.coerceIn(0, usesPerUnit - 1) + 1
        var nextQty = qty
        if (nextUsed >= usesPerUnit) {
            nextQty = maxOf(0, qty - 1)
            nextUsed = 0
        }
        return item.copy(quantity = nextQty, currentUnitUsed = nextUsed)
    }

    fun featureMaxUses(sheet: CharacterSheet, feature: FeatureItem): Int {
        if (feature.isPassive || feature.unlimitedUses) return 0
        val base = maxOf(0, feature.baseUses)
        val totalLvl = sheet.totalLevel.coerceIn(1, 20)
        val bonus = when (feature.useScaling) {
            "none" -> 0
            "level" -> totalLvl
            "half_level" -> totalLvl / 2
            else -> modifier(sheet.stats[feature.useScaling] ?: 10)
        }
        return maxOf(1, base + bonus)
    }

    fun hitDiceAvailable(sheet: CharacterSheet): Int {
        val totalsBySize = sheet.effectiveHitDice
            .groupBy { it.dieSize }
            .mapValues { (_, entries) -> entries.sumOf { it.count.coerceAtLeast(1) } }
        val usedBySize =
            if (sheet.hitDiceUsedBySize.isEmpty() && sheet.hitDiceUsed > 0 && totalsBySize.size == 1) {
                mapOf(totalsBySize.keys.first() to sheet.hitDiceUsed)
            } else {
                sheet.hitDiceUsedBySize
            }
        return totalsBySize.entries.sumOf { (dieSize, total) ->
            (total - (usedBySize[dieSize] ?: 0)).coerceAtLeast(0)
        }
    }

    fun completeShortRest(sheet: CharacterSheet, diceToSpend: Int): CharacterSheet {
        val totalsBySize = sheet.effectiveHitDice
            .groupBy { it.dieSize }
            .mapValues { (_, entries) -> entries.sumOf { it.count.coerceAtLeast(1) } }
            .toSortedMap()
        val currentUsedBySize =
            if (sheet.hitDiceUsedBySize.isEmpty() && sheet.hitDiceUsed > 0 && totalsBySize.size == 1) {
                mapOf(totalsBySize.keys.first() to sheet.hitDiceUsed)
            } else {
                sheet.hitDiceUsedBySize
            }

        var remainingToSpend = diceToSpend.coerceIn(0, hitDiceAvailable(sheet))
        val nextUsedBySize = totalsBySize.mapValues { (dieSize, maxForDie) ->
            val alreadyUsed = (currentUsedBySize[dieSize] ?: 0).coerceIn(0, maxForDie)
            val availForDie = (maxForDie - alreadyUsed).coerceAtLeast(0)
            val spendHere = minOf(remainingToSpend, availForDie)
            remainingToSpend -= spendHere
            alreadyUsed + spendHere
        }

        val updatedFeatures = sheet.features.map { f ->
            if (f.recharge == "Riposo breve" && featureMaxUses(sheet, f) > 0) {
                f.copy(used = 0)
            } else f
        }
        return sheet.copy(
            hitDiceUsedBySize = nextUsedBySize,
            hitDiceUsed = nextUsedBySize.values.sum(),
            features = updatedFeatures
        )
    }

    fun completeLongRest(sheet: CharacterSheet): CharacterSheet {
        val resetSlots = sheet.slots.mapValues { (_, slot) -> slot.copy(used = 0) }
        val resetFeatures = sheet.features.map { f ->
            if ((f.recharge == "Riposo lungo" || f.recharge == "Riposo breve") && featureMaxUses(sheet, f) > 0) {
                f.copy(used = 0)
            } else f
        }
        val resetUsedBySize = sheet.effectiveHitDice.associate { it.dieSize to 0 }
        return sheet.copy(
            hpCurrent = sheet.hpMax,
            tempHp = 0,
            hitDiceUsedBySize = resetUsedBySize,
            hitDiceUsed = 0,
            shortRestsUsed = 0,
            slots = resetSlots,
            features = resetFeatures
        )
    }

    fun equipmentSummary(
        sheet: CharacterSheet,
        item: EquipmentItem,
        distanceUnit: DistanceUnit = DistanceUnit.FEET
    ): String {
        if (item.type == "Arma") {
            val atkBonus = (if (isWeaponProficient(sheet, item)) sheet.proficiency else 0) +
                abilityModifierByName(sheet, item.attackAbility) + item.attackBonus
            val dmgBonus = abilityModifierByName(sheet, item.damageAbility) + item.damageBonus
            val damageStr = if (item.dice.isBlank()) "—"
            else item.dice.trim() + (if (dmgBonus == 0) "" else formatModifier(dmgBonus))

            val props = buildList {
                if (item.properties.isNotBlank()) add(item.properties.trim())
                if (item.twoHanded) add("A due mani")
                add(item.category)
                add(item.attackType)
            }.joinToString(", ")

            val rawRangeCells = if (item.attackType == "Distanza") item.range else item.reach
            val formattedRange = distanceUnit.formatCellRangeString(rawRangeCells)
            val rangeStr = formattedRange.ifEmpty { "—" }
            val rangeLabel = if (item.attackType == "Distanza") "Gittata" else "Portata"

            return buildString {
                append("Attacco: ").append(formatModifier(atkBonus))
                append("\nDanno: ").append(damageStr)
                append("\nTipo: ").append(item.damageType)
                append("\nProprietà: ").append(props)
                append("\n").append(rangeLabel).append(": ").append(rangeStr)
                for (extra in item.extraDamage) {
                    if (extra.dice.isNotBlank()) {
                        append("\nDanno aggiuntivo: ").append(extra.dice.trim())
                        if (extra.damageType != "Nessuno") {
                            append(" · ").append(extra.damageType)
                        }
                    }
                }
            }
        }
        if (isDefensiveType(item.type)) {
            return buildString {
                append(item.category)
                if (item.type == "Armatura") {
                    append(" · CA base ").append(item.armorBase)
                    append(" · DES max ").append(
                        if (item.maxDexBonus < 0) "illimitata" else formatModifier(item.maxDexBonus)
                    )
                }
                if (item.armorClass != 0) {
                    append(" · Bonus CA ").append(formatModifier(item.armorClass))
                }
            }
        }
        return item.type
    }

    fun sortByItalianName(names: List<String>): List<Int> {
        val collator = Collator.getInstance(Locale.ITALIAN).apply {
            strength = Collator.PRIMARY
        }
        return names.indices.sortedWith { a, b -> collator.compare(names[a], names[b]) }
    }

    fun casterClassDisplayName(entry: HitDieEntry, fallbackIndex: Int): String {
        return entry.className.trim().ifBlank { "Classe ${fallbackIndex + 1}" }
    }

    fun effectiveSpellCasterClassId(sheet: CharacterSheet, spell: SpellItem): String {
        val casters = sheet.spellcastingClasses
        if (casters.isEmpty()) return spell.casterClassId
        if (spell.casterClassId.isNotBlank() && casters.any { it.id == spell.casterClassId }) {
            return spell.casterClassId
        }
        return casters.first().id
    }

    fun updateCasterSpellLimits(
        sheet: CharacterSheet,
        casterClassId: String,
        cantripLimit: Int,
        preparedSpellLimit: Int
    ): CharacterSheet {
        val updatedEntries = sheet.effectiveHitDice.map { entry ->
            if (entry.id == casterClassId) {
                entry.copy(
                    cantripLimit = cantripLimit.coerceIn(0, 99),
                    preparedSpellLimit = preparedSpellLimit.coerceIn(0, 99)
                )
            } else {
                entry
            }
        }
        val firstCaster = updatedEntries.firstOrNull { it.isSpellcaster }
        return sheet.copy(
            hitDice = updatedEntries,
            isSpellcaster = firstCaster != null,
            castingAbility = firstCaster?.castingAbility ?: sheet.castingAbility,
            cantripLimit = firstCaster?.cantripLimit ?: sheet.cantripLimit,
            preparedSpellLimit = firstCaster?.preparedSpellLimit ?: sheet.preparedSpellLimit
        )
    }
}

// ==================== SERIALIZZAZIONE E COMPATIBILITÀ VECCHI JSON ====================

object SettingsSerializer {
    fun encode(settings: AppSettings): String = SheetSerializer.json.encodeToString(settings)

    fun decode(raw: String): AppSettings {
        if (raw.isBlank()) return AppSettings()
        return runCatching {
            SheetSerializer.json.decodeFromString(AppSettings.serializer(), raw)
        }.getOrDefault(AppSettings())
    }
}

object SheetSerializer {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encodeRoster(characters: List<CharacterSheet>): String = json.encodeToString(characters)

    fun decodeRoster(raw: String): List<CharacterSheet> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = json.parseToJsonElement(raw).jsonArray
            array.mapNotNull { element ->
                runCatching { parseCharacterElement(element.jsonObject) }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }

    fun encodeSingle(sheet: CharacterSheet): String = json.encodeToString(sheet)

    fun decodeSingle(raw: String): CharacterSheet? {
        return runCatching {
            val obj = json.parseToJsonElement(raw).jsonObject
            parseCharacterElement(obj)
        }.getOrNull()
    }

    /**
     * Converte portate/gittate salvate in testo libero nei vecchi schemi (<= 11) in celle.
     */
    private fun migrateLegacyDistanceTextToCells(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val lower = trimmed.lowercase(Locale.ITALIAN)
        val unit = when {
            lower.contains("cell") -> DistanceUnit.CELLS
            Regex("\\bm\\b|metr").containsMatchIn(lower) && !lower.contains("ft") -> DistanceUnit.METERS
            else -> DistanceUnit.FEET
        }
        return unit.parseRangeStringToCells(trimmed)
    }

    private fun feetToCells(feet: Int): Int {
        if (feet <= 0) return 0
        return (feet / 5.0).roundToInt()
    }

    /**
     * Legge sia i nuovi JSON Kotlin (schema 12+) sia quelli dello schema 11 e i vecchi JSON Java (schema 1..10).
     */
    private fun parseCharacterElement(obj: JsonObject): CharacterSheet {
        val version = obj.intOrDefault("schemaVersion", 1)

        // Formato moderno con distanze già salvate in celle
        if (version >= 12) {
            val decoded = json.decodeFromJsonElement(CharacterSheet.serializer(), obj)
            return if (decoded.id.isBlank()) decoded.copy(id = UUID.randomUUID().toString()) else decoded
        }

        // Migrazione dallo schema 11 (velocità in piedi, portate/gittate testuali) allo schema 12 (celle)
        if (version == 11) {
            val decoded = json.decodeFromJsonElement(CharacterSheet.serializer(), obj)
            return decoded.copy(
                id = decoded.id.ifBlank { UUID.randomUUID().toString() },
                schemaVersion = 12,
                speed = feetToCells(decoded.speed),
                swimSpeed = feetToCells(decoded.swimSpeed),
                flySpeed = feetToCells(decoded.flySpeed),
                equipment = decoded.equipment.map { item ->
                    if (item.type == "Arma") {
                        item.copy(
                            reach = migrateLegacyDistanceTextToCells(item.reach),
                            range = migrateLegacyDistanceTextToCells(item.range)
                        )
                    } else item
                }
            )
        }

        // Migrazione dai vecchi JSON Java (schema 1..10)
        val statsObj = obj["stats"] as? JsonObject
        val statsMap = DnDConstants.ABILITY_KEYS.associateWith { key ->
            statsObj.intOrDefault(key, 10)
        }

        val savesObj = obj["saves"] as? JsonObject
        val savesMap = DnDConstants.ABILITY_KEYS.associateWith { key ->
            savesObj.boolOrDefault(key, false)
        }

        val skillsObj = obj["skills"] as? JsonObject
        val skillsMap = (0 until DnDConstants.SKILL_NAMES.size).associate { idx ->
            val rawVal = skillsObj?.get(idx.toString()) as? JsonPrimitive
            val level = when {
                rawVal == null -> 0
                rawVal.booleanOrNull != null -> if (rawVal.booleanOrNull == true) 2 else 0
                rawVal.intOrNull != null -> rawVal.intOrNull!!.coerceIn(0, 3)
                else -> 0
            }
            idx.toString() to level
        }

        val wProfObj = obj["weaponProficiencies"] as? JsonObject
        val weaponProfMap = DnDConstants.WEAPON_CATEGORIES.associateWith { cat ->
            wProfObj.boolOrDefault(cat, false)
        }

        val aProfObj = obj["armorProficiencies"] as? JsonObject
        val armorProfMap = DnDConstants.ARMOR_PROFICIENCY_CATEGORIES.associateWith { cat ->
            aProfObj.boolOrDefault(cat, false)
        }

        val slotsObj = obj["slots"] as? JsonObject
        val slotsMap = (1..9).associate { lvl ->
            val sObj = slotsObj?.get(lvl.toString()) as? JsonObject
            lvl.toString() to SpellSlot(
                max = sObj.intOrDefault("max", 0),
                used = sObj.intOrDefault("used", 0)
            )
        }

        val spellsList = (obj["spells"] as? JsonArray)?.mapNotNull { el ->
            val s = el as? JsonObject ?: return@mapNotNull null
            val lvl = s.intOrDefault("level", 0).coerceIn(0, 9)
            val prep = s.boolOrDefault("prepared", false)
            SpellItem(
                id = s.stringOrDefault("id", UUID.randomUUID().toString()),
                name = s.stringOrDefault("name", "Incantesimo"),
                level = lvl,
                school = s.stringOrDefault("school", DnDConstants.SPELL_SCHOOLS[0]),
                concentration = s.boolOrDefault("concentration", false),
                ritual = s.boolOrDefault("ritual", false),
                description = s.stringOrDefault("description", ""),
                prepared = lvl > 0 && prep,
                cantripKnown = lvl == 0 && s.boolOrDefault("cantripKnown", prep)
            )
        } ?: emptyList()

        val equipmentList = (obj["equipment"] as? JsonArray)?.mapNotNull { el ->
            val e = el as? JsonObject ?: return@mapNotNull null
            val type = e.stringOrDefault("type", "Altro")
            val category = e.stringOrDefault(
                "category",
                if (type == "Scudo") "Scudo"
                else if (type == "Armatura") DnDConstants.ARMOR_CATEGORIES[0]
                else DnDConstants.WEAPON_CATEGORIES[0]
            )
            val extraDmg = (e["extraDamage"] as? JsonArray)?.mapNotNull { ex ->
                val exObj = ex as? JsonObject ?: return@mapNotNull null
                ExtraDamage(
                    dice = exObj.stringOrDefault("dice", ""),
                    damageType = exObj.stringOrDefault("damageType", "Nessuno")
                )
            } ?: emptyList()

            val rawReach = e.stringOrDefault("reach", "")
            val rawRange = e.stringOrDefault("range", rawReach)

            EquipmentItem(
                id = e.stringOrDefault("id", UUID.randomUUID().toString()),
                name = e.stringOrDefault("name", "Oggetto"),
                type = type,
                category = category,
                attackType = e.stringOrDefault("attackType", "Mischia"),
                twoHanded = e.boolOrDefault("twoHanded", false),
                properties = e.stringOrDefault("properties", ""),
                reach = if (type == "Arma") migrateLegacyDistanceTextToCells(rawReach) else rawReach,
                range = if (type == "Arma") migrateLegacyDistanceTextToCells(rawRange) else rawRange,
                dice = e.stringOrDefault("dice", ""),
                damageAbility = e.stringOrDefault("damageAbility", e.stringOrDefault("ability", "Forza")),
                attackAbility = e.stringOrDefault("attackAbility", e.stringOrDefault("ability", "Forza")),
                damageType = e.stringOrDefault("damageType", "Nessuno"),
                attackBonus = e.intOrDefault("attackBonus", e.intOrDefault("bonus", 0)),
                damageBonus = e.intOrDefault("damageBonus", e.intOrDefault("bonus", 0)),
                extraDamage = extraDmg,
                maxDexBonus = e.intOrDefault("maxDexBonus", CharacterRules.defaultDexterityCap(category)),
                armorBase = e.intOrDefault("armorBase", CharacterRules.defaultArmorBase(category)),
                armorClass = e.intOrDefault("armorClass", 0) + e.intOrDefault("bonus", 0),
                equipped = e.boolOrDefault("equipped", false),
                manualProficient = e.boolOrDefault("manualProficient", e.boolOrDefault("proficient", false)),
                weight = e.intOrDefault("weight", 0),
                quantity = e.intOrDefault("quantity", 1),
                usesPerUnit = maxOf(1, e.intOrDefault("usesPerUnit", 1)),
                currentUnitUsed = maxOf(0, e.intOrDefault("currentUnitUsed", 0)),
                description = e.stringOrDefault("description", "")
            )
        } ?: emptyList()

        val featuresList = (obj["features"] as? JsonArray)?.mapNotNull { el ->
            val f = el as? JsonObject ?: return@mapNotNull null
            val legacyMax = f.intOrDefault("maxUses", 0)
            val savedCat = f.stringOrDefault("category", "")
            val validCat = if (savedCat in DnDConstants.FEATURE_CATEGORIES) savedCat else "Misc"
            FeatureItem(
                id = f.stringOrDefault("id", UUID.randomUUID().toString()),
                name = f.stringOrDefault("name", "Capacità"),
                category = validCat,
                description = f.stringOrDefault("description", ""),
                isPassive = f.boolOrDefault("isPassive", false),
                unlimitedUses = if (f.containsKey("unlimitedUses")) {
                    f.boolOrDefault("unlimitedUses", true)
                } else {
                    legacyMax <= 0
                },
                baseUses = if (f.containsKey("baseUses")) {
                    f.intOrDefault("baseUses", 1)
                } else {
                    maxOf(1, legacyMax)
                },
                useScaling = f.stringOrDefault("useScaling", "none"),
                maxUses = legacyMax,
                used = f.intOrDefault("used", 0),
                recharge = f.stringOrDefault("recharge", "Riposo lungo")
            )
        } ?: emptyList()

        return CharacterSheet(
            id = obj.stringOrDefault("id", "").ifBlank { UUID.randomUUID().toString() },
            schemaVersion = 12,
            name = obj.stringOrDefault("name", "Personaggio"),
            className = obj.stringOrDefault("className", ""),
            level = obj.intOrDefault("level", 1).coerceIn(1, 20),
            proficiency = obj.intOrDefault("proficiency", 2),
            speed = feetToCells(obj.intOrDefault("speed", 30)),
            swimSpeed = feetToCells(obj.intOrDefault("swimSpeed", 0)),
            flySpeed = feetToCells(obj.intOrDefault("flySpeed", 0)),
            initiativeBonus = obj.intOrDefault("initiativeBonus", 0),
            portraitUri = obj.stringOrDefault("portraitUri", ""),
            portraitBase64 = obj.stringOrDefault("portraitBase64", ""),
            isSpellcaster = obj.boolOrDefault("isSpellcaster", false),
            castingAbility = obj.stringOrDefault("castingAbility", "int"),
            preparedSpellLimit = obj.intOrDefault("preparedSpellLimit", 0),
            cantripLimit = obj.intOrDefault("cantripLimit", 0),
            hpMax = obj.intOrDefault("hpMax", 10),
            hpCurrent = obj.intOrDefault("hpCurrent", 10),
            hitDie = obj.intOrDefault("hitDie", 8),
            hitDiceUsed = obj.intOrDefault("hitDiceUsed", 0),
            bronze = obj.intOrDefault("bronze", 0),
            silver = obj.intOrDefault("silver", 0),
            electrum = obj.intOrDefault("electrum", 0),
            gold = obj.intOrDefault("gold", 0),
            platinum = obj.intOrDefault("platinum", 0),
            stats = statsMap,
            saves = savesMap,
            skills = skillsMap,
            weaponProficiencies = weaponProfMap,
            armorProficiencies = armorProfMap,
            slots = slotsMap,
            spells = spellsList,
            equipment = equipmentList,
            features = featuresList
        )
    }

    private fun JsonObject?.intOrDefault(key: String, default: Int): Int {
        val p = this?.get(key) as? JsonPrimitive ?: return default
        return p.intOrNull ?: default
    }

    private fun JsonObject?.boolOrDefault(key: String, default: Boolean): Boolean {
        val p = this?.get(key) as? JsonPrimitive ?: return default
        return p.booleanOrNull ?: default
    }

    private fun JsonObject?.stringOrDefault(key: String, default: String): String {
        val p = this?.get(key) as? JsonPrimitive ?: return default
        return p.contentOrNull ?: default
    }
}

data class ConditionInfo(
    val name: String,
    val effect: String
)

val DND_CONDITIONS = listOf(
    ConditionInfo(
        name = "Accecato",
        effect = "• Una creatura accecata non può vedere e fallisce automaticamente qualsiasi prova di caratteristica che richieda la vista.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio, mentre i tiri per colpire della creatura hanno svantaggio."
    ),
    ConditionInfo(
        name = "Affascinato",
        effect = "• Una creatura affascinata non può attaccare chi l'ha affascinata né bersagliarlo con capacità o effetti magici nocivi.\n" +
            "• Chi l'ha affascinata ha vantaggio a qualsiasi prova di caratteristica per interagire socialmente con la creatura."
    ),
    ConditionInfo(
        name = "Afferrato",
        effect = "• La velocità di una creatura afferrata diventa 0 e non può beneficiare di alcun bonus alla sua velocità.\n" +
            "• La condizione termina se chi afferra è incapacitato.\n" +
            "• La condizione termina inoltre se un effetto rimuove la creatura afferrata dalla portata di chi l'afferra o dall'effetto che la trattiene."
    ),
    ConditionInfo(
        name = "Assordato",
        effect = "• Una creatura assordata non può sentire e fallisce automaticamente qualsiasi prova di caratteristica che richieda l'udito."
    ),
    ConditionInfo(
        name = "Avvelenato",
        effect = "• Una creatura avvelenata ha svantaggio ai tiri per colpire e alle prove di caratteristica."
    ),
    ConditionInfo(
        name = "Incapacitato",
        effect = "• Una creatura incapacitata non può effettuare azioni né reazioni."
    ),
    ConditionInfo(
        name = "Indebolimento",
        effect = "L'indebolimento si misura in 6 livelli cumulativi (ogni livello applica anche gli effetti dei livelli precedenti):\n" +
            "• Livello 1: Svantaggio alle prove di caratteristica.\n" +
            "• Livello 2: Velocità dimezzata.\n" +
            "• Livello 3: Svantaggio ai tiri per colpire e ai tiri salvezza.\n" +
            "• Livello 4: Punti ferita massimi dimezzati.\n" +
            "• Livello 5: Velocità ridotta a 0.\n" +
            "• Livello 6: Morte.\n\n" +
            "Un riposo lungo riduce di 1 il livello di indebolimento, purché la creatura abbia mangiato e bevuto."
    ),
    ConditionInfo(
        name = "Invisibile",
        effect = "• Una creatura invisibile è impossibile da vedere senza l'ausilio della magia o di un senso speciale. Ai fini di nascondersi, la creatura è considerata pesantemente oscurata. La sua posizione può essere individuata da qualsiasi rumore che produce o dalle tracce che lascia.\n" +
            "• I tiri per colpire contro la creatura hanno svantaggio, mentre i tiri per colpire della creatura hanno vantaggio."
    ),
    ConditionInfo(
        name = "Paralizzato",
        effect = "• Una creatura paralizzata è incapacitata (non può effettuare azioni né reazioni) e non può muoversi né parlare.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• Qualsiasi attacco che colpisce la creatura è un colpo critico se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura."
    ),
    ConditionInfo(
        name = "Pietrificato",
        effect = "• Una creatura pietrificata viene trasformata, insieme a qualsiasi oggetto non magico che indossa o trasporta, in una sostanza solida inanimata (solitamente pietra). Il suo peso aumenta di dieci volte e cessa di invecchiare.\n" +
            "• La creatura è incapacitata, non può muoversi né parlare ed è inconsapevole di ciò che la circonda.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• La creatura ha resistenza a tutti i danni.\n" +
            "• La creatura è immune al veleno e alle malattie (veleni o malattie già presenti nel suo organismo vengono sospesi, non neutralizzati)."
    ),
    ConditionInfo(
        name = "Privo di sensi",
        effect = "• Una creatura priva di sensi è incapacitata, non può muoversi né parlare ed è inconsapevole di ciò che la circonda.\n" +
            "• La creatura lascia cadere tutto ciò che sta tenendo in mano e cade prona.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• Qualsiasi attacco che colpisce la creatura è un colpo critico se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura."
    ),
    ConditionInfo(
        name = "Prono",
        effect = "• L'unica opzione di movimento di una creatura prona è strisciare, a meno che non si alzi in piedi ponendo così fine alla condizione.\n" +
            "• La creatura ha svantaggio ai tiri per colpire.\n" +
            "• Un tiro per colpire contro la creatura ha vantaggio se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura. Altrimenti, il tiro per colpire ha svantaggio."
    ),
    ConditionInfo(
        name = "Spaventato",
        effect = "• Una creatura spaventata ha svantaggio alle prove di caratteristica e ai tiri per colpire mentre la fonte della sua paura è nella sua linea di vista.\n" +
            "• La creatura non può avvicinarsi volontariamente alla fonte della sua paura."
    ),
    ConditionInfo(
        name = "Stordito",
        effect = "• Una creatura stordita è incapacitata (non può effettuare azioni né reazioni), non può muoversi e può parlare solo a fatica.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio."
    ),
    ConditionInfo(
        name = "Trattenuto",
        effect = "• La velocità di una creatura trattenuta diventa 0 e non può beneficiare di alcun bonus alla sua velocità.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio, mentre i tiri per colpire della creatura hanno svantaggio.\n" +
            "• La creatura ha svantaggio ai tiri salvezza su Destrezza."
    )
)