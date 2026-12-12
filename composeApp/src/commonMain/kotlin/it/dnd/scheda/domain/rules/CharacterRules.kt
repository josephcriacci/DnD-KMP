package it.dnd.scheda.domain.rules

import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.EquipmentItem
import it.dnd.scheda.domain.model.FeatureItem
import it.dnd.scheda.domain.model.HitDieEntry
import it.dnd.scheda.domain.model.SpellItem
import java.text.Collator
import java.util.Locale
import kotlin.math.floor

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

    fun skillsForAbilitySorted(abilityKey: String): List<Int> {
        val collator = Collator.getInstance(Locale.ITALIAN)
        return DnDConstants.SKILL_ABILITIES.indices
            .filter { DnDConstants.SKILL_ABILITIES[it] == abilityKey }
            .sortedWith { a, b -> collator.compare(DnDConstants.SKILL_NAMES[a], DnDConstants.SKILL_NAMES[b]) }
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
        "Speciale" -> 10
        else -> 0
    }

    fun isDefensiveType(type: String): Boolean = type == "Armatura" || type == "Scudo"

    fun isWeaponProficient(sheet: CharacterSheet, item: EquipmentItem): Boolean {
        val matchesSpecific = sheet.otherWeaponProficiencies.any {
            it.trim().equals(item.name.trim(), ignoreCase = true)
        }
        return (sheet.weaponProficiencies[item.category] == true) || item.manualProficient || matchesSpecific
    }

    fun isArmorProficient(sheet: CharacterSheet, item: EquipmentItem): Boolean {
        if (item.type == "Armatura" && item.category == "Speciale") return true
        val cat = if (item.type == "Scudo" || item.category == "Scudo") "Scudi" else item.category
        val matchesSpecific = sheet.otherArmorProficiencies.any {
            it.trim().equals(item.name.trim(), ignoreCase = true)
        }
        return (sheet.armorProficiencies[cat] == true) || item.manualProficient || matchesSpecific
    }

    fun armorEffectiveBase(sheet: CharacterSheet, item: EquipmentItem): Int {
        return if (item.category == "Speciale") {
            10 + abilityModifierByName(sheet, item.armorAbility)
        } else {
            if (item.armorBase > 0) item.armorBase else defaultArmorBase(item.category)
        }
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
                val base = armorEffectiveBase(sheet, item)
                val itemDexCap = if (item.category == "Speciale") -1 else item.maxDexBonus
                val itemAcWithDex = base + (if (itemDexCap < 0) dexMod else minOf(dexMod, itemDexCap))
                val currentAcWithDex = armorBase + (if (dexCap < 0) dexMod else minOf(dexMod, dexCap))
                if (!hasArmor || itemAcWithDex > currentAcWithDex) {
                    armorBase = base
                    dexCap = itemDexCap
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

    fun sizeCarryMultiplier(size: String): Double = when (size.trim()) {
        "Minuscola" -> 0.5
        "Piccola", "Media", "" -> 1.0
        "Grande" -> 2.0
        "Enorme" -> 4.0
        "Mastodontica" -> 8.0
        else -> 1.0
    }

    fun carryingCapacityPounds(sheet: CharacterSheet): Double {
        val strScore = (sheet.stats["for"] ?: 10).coerceAtLeast(0)
        return strScore * 15.0 * sizeCarryMultiplier(sheet.size)
    }

    fun pushDragLiftPounds(sheet: CharacterSheet): Double {
        return carryingCapacityPounds(sheet) * 2.0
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

    fun hitDiceTotalsBySize(sheet: CharacterSheet): Map<Int, Int> {
        return sheet.effectiveHitDice
            .groupBy { it.dieSize }
            .mapValues { (_, entries) -> entries.sumOf { it.count.coerceAtLeast(1) } }
            .toSortedMap()
    }

    fun hitDiceUsedMap(sheet: CharacterSheet, totalsBySize: Map<Int, Int> = hitDiceTotalsBySize(sheet)): Map<Int, Int> {
        val rawUsed = if (sheet.hitDiceUsedBySize.isEmpty() && sheet.hitDiceUsed > 0 && totalsBySize.size == 1) {
            mapOf(totalsBySize.keys.first() to sheet.hitDiceUsed)
        } else {
            sheet.hitDiceUsedBySize
        }
        return totalsBySize.mapValues { (dieSize, maxCount) ->
            (rawUsed[dieSize] ?: 0).coerceIn(0, maxCount)
        }
    }

    fun hitDiceAvailable(sheet: CharacterSheet): Int {
        val totalsBySize = hitDiceTotalsBySize(sheet)
        val usedBySize = hitDiceUsedMap(sheet, totalsBySize)
        return totalsBySize.entries.sumOf { (dieSize, total) ->
            (total - (usedBySize[dieSize] ?: 0)).coerceAtLeast(0)
        }
    }

    fun completeShortRest(sheet: CharacterSheet, diceToSpend: Int): CharacterSheet {
        val totalsBySize = hitDiceTotalsBySize(sheet)
        val currentUsedBySize = hitDiceUsedMap(sheet, totalsBySize)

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

    fun applyShortRest(
        sheet: CharacterSheet,
        spentBySize: Map<Int, Int>
    ): CharacterSheet {
        val totalsBySize = hitDiceTotalsBySize(sheet)
        val currentUsedBySize = hitDiceUsedMap(sheet, totalsBySize)
        val nextUsedBySize = totalsBySize.mapValues { (dieSize, maxForDie) ->
            val alreadyUsed = currentUsedBySize[dieSize] ?: 0
            val newlySpent = (spentBySize[dieSize] ?: 0).coerceAtLeast(0)
            (alreadyUsed + newlySpent).coerceIn(0, maxForDie)
        }
        val maxShortRests = sheet.totalLevel.coerceAtLeast(1)
        val nextShortRestsUsed = (sheet.shortRestsUsed + 1).coerceIn(0, maxShortRests)

        val baseRested = completeShortRest(sheet, 0)
        return baseRested.copy(
            hitDiceUsedBySize = nextUsedBySize,
            hitDiceUsed = nextUsedBySize.values.sum(),
            shortRestsUsed = nextShortRestsUsed
        )
    }

    fun completeLongRest(sheet: CharacterSheet): CharacterSheet {
        val resetSlots = sheet.slots.mapValues { (_, slot) -> slot.copy(used = 0) }
        val resetFeatures = sheet.features.map { f ->
            if ((f.recharge == "Riposo lungo" || f.recharge == "Riposo breve") && featureMaxUses(sheet, f) > 0) {
                f.copy(used = 0)
            } else f
        }
        val resetUsedBySize = hitDiceTotalsBySize(sheet).mapValues { 0 }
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
                    if (item.category == "Speciale") {
                        val abilMod = abilityModifierByName(sheet, item.armorAbility)
                        val dexMod = modifier(sheet.stats["des"] ?: 10)
                        val totalSpecialAc = 10 + abilMod + dexMod + item.armorClass
                        append(" · 10 + ").append(item.armorAbility).append(" + DES")
                        append(" (CA ").append(totalSpecialAc).append(")")
                    } else {
                        append(" · CA base ").append(item.armorBase)
                        append(" · DES max ").append(
                            if (item.maxDexBonus < 0) "illimitata" else formatModifier(item.maxDexBonus)
                        )
                    }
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

    fun sortItalianStrings(items: List<String>): List<String> {
        if (items.size <= 1) return items
        return sortByItalianName(items).map { items[it] }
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

    fun preparedSpellBaseLimit(sheet: CharacterSheet, caster: HitDieEntry): Int {
        val abilityKey = caster.castingAbility.ifBlank { "int" }
        val abilityMod = modifier(sheet.stats[abilityKey] ?: 10)
        val classLevel = caster.count.coerceAtLeast(1)
        val levelContribution = if (caster.isHalfCaster) classLevel / 2 else classLevel
        return maxOf(1, levelContribution + abilityMod)
    }

    fun effectivePreparedSpellLimit(sheet: CharacterSheet, caster: HitDieEntry): Int {
        return if (caster.isPreparedCaster) {
            maxOf(0, preparedSpellBaseLimit(sheet, caster) + caster.preparedSpellBonus)
        } else {
            caster.preparedSpellLimit.coerceIn(0, 99)
        }
    }

    fun updateCasterSpellLimits(
        sheet: CharacterSheet,
        casterClassId: String,
        cantripLimit: Int,
        preparedSpellLimit: Int? = null,
        preparedSpellBonus: Int? = null
    ): CharacterSheet {
        val updatedEntries = sheet.effectiveHitDice.map { entry ->
            if (entry.id == casterClassId) {
                entry.copy(
                    cantripLimit = cantripLimit.coerceIn(0, 99),
                    preparedSpellLimit = preparedSpellLimit?.coerceIn(0, 99) ?: entry.preparedSpellLimit,
                    preparedSpellBonus = preparedSpellBonus?.coerceIn(-99, 99) ?: entry.preparedSpellBonus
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

fun <T> List<T>.sortedIndicesWhere(
    nameSelector: (T) -> String,
    predicate: (T) -> Boolean
): List<Int> {
    val matching = indices.filter { predicate(this[it]) }
    return CharacterRules.sortByItalianName(matching.map { nameSelector(this[it]) })
        .map { matching[it] }
}

fun List<EquipmentItem>.sortedEquipmentIndicesWhere(
    predicate: (EquipmentItem) -> Boolean
): List<Int> {
    val baseSorted = sortedIndicesWhere({ it.name }, predicate)
    val (equipped, unequipped) = baseSorted.partition { idx ->
        val item = this[idx]
        (item.type == "Arma" || CharacterRules.isDefensiveType(item.type)) && item.equipped
    }
    return equipped + unequipped
}
