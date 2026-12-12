package it.dnd.scheda.data.pdf

import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.CompanionRules
import it.dnd.scheda.domain.rules.DnDConstants

data class PdfFormValues(
    val textFields: Map<String, String>,
    val checkBoxes: Map<String, Boolean>
)

object PdfSheetFieldMapper {

    private data class SkillPdfMapping(
        val index: Int,
        val abilityKey: String,
        val textField: String,
        val checkBoxField: String
    )

    private val SKILLS_MAPPING = listOf(
        SkillPdfMapping(0,  "des", "Acrobatics",    "Check Box 23"),
        SkillPdfMapping(1,  "sag", "Animal",        "Check Box 24"),
        SkillPdfMapping(2,  "int", "Arcana",        "Check Box 25"),
        SkillPdfMapping(3,  "for", "Athletics",     "Check Box 26"),
        SkillPdfMapping(4,  "car", "Deception ",    "Check Box 27"),
        SkillPdfMapping(5,  "int", "History ",      "Check Box 28"),
        SkillPdfMapping(6,  "sag", "Insight",       "Check Box 29"),
        SkillPdfMapping(7,  "car", "Intimidation",  "Check Box 30"),
        SkillPdfMapping(8,  "int", "Investigation ","Check Box 31"),
        SkillPdfMapping(9,  "sag", "Medicine",      "Check Box 32"),
        SkillPdfMapping(10, "int", "Nature",        "Check Box 33"),
        SkillPdfMapping(11, "sag", "Perception ",   "Check Box 34"),
        SkillPdfMapping(12, "car", "Performance",   "Check Box 35"),
        SkillPdfMapping(13, "car", "Persuasion",    "Check Box 36"),
        SkillPdfMapping(14, "int", "Religion",      "Check Box 37"),
        SkillPdfMapping(15, "des", "SleightofHand", "Check Box 38"),
        SkillPdfMapping(16, "des", "Stealth ",      "Check Box 39"),
        SkillPdfMapping(17, "sag", "Survival",      "Check Box 40")
    )

    private data class SpellLevelBlock(
        val totalField: String?,
        val remainingField: String?,
        val spellFields: List<String>,
        val prepCheckBoxes: List<String>
    )

    private val SPELL_LEVEL_BLOCKS: Map<Int, SpellLevelBlock> = mapOf(
        0 to SpellLevelBlock(
            totalField = null,
            remainingField = null,
            spellFields = listOf(
                "Spells 1014", "Spells 1016", "Spells 1017", "Spells 1018",
                "Spells 1019", "Spells 1020", "Spells 1021", "Spells 1022"
            ),
            prepCheckBoxes = emptyList()
        ),
        1 to SpellLevelBlock(
            totalField = "SlotsTotal 19",
            remainingField = "SlotsRemaining 19",
            spellFields = listOf(
                "Spells 1015", "Spells 1023", "Spells 1024", "Spells 1025", "Spells 1026",
                "Spells 1027", "Spells 1028", "Spells 1029", "Spells 1030", "Spells 1031",
                "Spells 1032", "Spells 1033"
            ),
            prepCheckBoxes = listOf(
                "Check Box 251", "Check Box 309", "Check Box 3010", "Check Box 3011",
                "Check Box 3012", "Check Box 3013", "Check Box 3014", "Check Box 3015",
                "Check Box 3016", "Check Box 3017", "Check Box 3018", "Check Box 3019"
            )
        ),
        2 to SpellLevelBlock(
            totalField = "SlotsTotal 20",
            remainingField = "SlotsRemaining 20",
            spellFields = listOf(
                "Spells 1046", "Spells 1034", "Spells 1035", "Spells 1036", "Spells 1037",
                "Spells 1038", "Spells 1039", "Spells 1040", "Spells 1041", "Spells 1042",
                "Spells 1043", "Spells 1044", "Spells 1045"
            ),
            prepCheckBoxes = listOf(
                "Check Box 313", "Check Box 310", "Check Box 3020", "Check Box 3021",
                "Check Box 3022", "Check Box 3023", "Check Box 3024", "Check Box 3025",
                "Check Box 3026", "Check Box 3027", "Check Box 3028", "Check Box 3029",
                "Check Box 3030"
            )
        ),
        3 to SpellLevelBlock(
            totalField = "SlotsTotal 21",
            remainingField = "SlotsRemaining 21",
            spellFields = listOf(
                "Spells 1059", "Spells 1047", "Spells 1048", "Spells 1049", "Spells 1050",
                "Spells 1051", "Spells 1052", "Spells 1053", "Spells 1054", "Spells 1055",
                "Spells 1056", "Spells 1057", "Spells 1058"
            ),
            prepCheckBoxes = listOf(
                "Check Box 315", "Check Box 314", "Check Box 3031", "Check Box 3032",
                "Check Box 3033", "Check Box 3034", "Check Box 3035", "Check Box 3036",
                "Check Box 3037", "Check Box 3038", "Check Box 3039", "Check Box 3040",
                "Check Box 3041"
            )
        ),
        4 to SpellLevelBlock(
            totalField = "SlotsTotal 22",
            remainingField = "SlotsRemaining 22",
            spellFields = listOf(
                "Spells 1072", "Spells 1060", "Spells 1061", "Spells 1062", "Spells 1063",
                "Spells 1064", "Spells 1065", "Spells 1066", "Spells 1067", "Spells 1068",
                "Spells 1069", "Spells 1070", "Spells 1071"
            ),
            prepCheckBoxes = listOf(
                "Check Box 317", "Check Box 316", "Check Box 3042", "Check Box 3043",
                "Check Box 3044", "Check Box 3045", "Check Box 3046", "Check Box 3047",
                "Check Box 3048", "Check Box 3049", "Check Box 3050", "Check Box 3051",
                "Check Box 3052"
            )
        ),
        5 to SpellLevelBlock(
            totalField = "SlotsTotal 23",
            remainingField = "SlotsRemaining 23",
            spellFields = listOf(
                "Spells 1081", "Spells 1073", "Spells 1074", "Spells 1075", "Spells 1076",
                "Spells 1077", "Spells 1078", "Spells 1079", "Spells 1080"
            ),
            prepCheckBoxes = listOf(
                "Check Box 319", "Check Box 318", "Check Box 3053", "Check Box 3054",
                "Check Box 3055", "Check Box 3056", "Check Box 3057", "Check Box 3058",
                "Check Box 3059"
            )
        ),
        6 to SpellLevelBlock(
            totalField = "SlotsTotal 24",
            remainingField = "SlotsRemaining 24",
            spellFields = listOf(
                "Spells 1090", "Spells 1082", "Spells 1083", "Spells 1084", "Spells 1085",
                "Spells 1086", "Spells 1087", "Spells 1088", "Spells 1089"
            ),
            prepCheckBoxes = listOf(
                "Check Box 321", "Check Box 320", "Check Box 3060", "Check Box 3061",
                "Check Box 3062", "Check Box 3063", "Check Box 3064", "Check Box 3065",
                "Check Box 3066"
            )
        ),
        7 to SpellLevelBlock(
            totalField = "SlotsTotal 25",
            remainingField = "SlotsRemaining 25",
            spellFields = listOf(
                "Spells 1099", "Spells 1091", "Spells 1092", "Spells 1093", "Spells 1094",
                "Spells 1095", "Spells 1096", "Spells 1097", "Spells 1098"
            ),
            prepCheckBoxes = listOf(
                "Check Box 323", "Check Box 322", "Check Box 3067", "Check Box 3068",
                "Check Box 3069", "Check Box 3070", "Check Box 3071", "Check Box 3072",
                "Check Box 3073"
            )
        ),
        8 to SpellLevelBlock(
            totalField = "SlotsTotal 26",
            remainingField = "SlotsRemaining 26",
            spellFields = listOf(
                "Spells 10106", "Spells 10100", "Spells 10101", "Spells 10102",
                "Spells 10103", "Spells 10104", "Spells 10105"
            ),
            prepCheckBoxes = listOf(
                "Check Box 325", "Check Box 324", "Check Box 3074", "Check Box 3075",
                "Check Box 3076", "Check Box 3077", "Check Box 3078"
            )
        ),
        9 to SpellLevelBlock(
            totalField = "SlotsTotal 27",
            remainingField = "SlotsRemaining 27",
            spellFields = listOf(
                "Spells 101013", "Spells 10107", "Spells 10108", "Spells 10109",
                "Spells 101010", "Spells 101011", "Spells 101012"
            ),
            prepCheckBoxes = listOf(
                "Check Box 327", "Check Box 326", "Check Box 3079", "Check Box 3080",
                "Check Box 3081", "Check Box 3082", "Check Box 3083"
            )
        )
    )

    fun map(sheet: CharacterSheet): PdfFormValues {
        val textFields = linkedMapOf<String, String>()
        val checkBoxes = linkedMapOf<String, Boolean>()

        fun setText(fieldName: String, value: String) {
            textFields[fieldName] = value
        }

        fun setCheck(fieldName: String, checked: Boolean) {
            checkBoxes[fieldName] = checked
        }

        val abilityMod: (Int) -> Int = CharacterRules::modifier
        val formatMod: (Int) -> String = CharacterRules::formatModifier

        // 1. Intestazione
        val classLevelStr = if (sheet.effectiveHitDice.isNotEmpty()) {
            sheet.effectiveHitDice.joinToString(" / ") {
                "${it.className.ifBlank { "Classe" }} ${it.count}"
            }
        } else {
            "${sheet.className} ${sheet.level}".trim()
        }
        setText("CharacterName", sheet.name)
        setText("CharacterName 2", sheet.name)
        if (sheet.race.isNotBlank()) {
            setText("Race ", sheet.race)
        }
        setText("ClassLevel", classLevelStr)
        setText("ProfBonus", formatMod(sheet.proficiency))
        setText("Inspiration", if (sheet.inspiration) "1" else "")

        // 2. Caratteristiche
        val statFields = listOf(
            Triple("for", "STR", "STRmod"),
            Triple("des", "DEX", "DEXmod "),
            Triple("cos", "CON", "CONmod"),
            Triple("int", "INT", "INTmod"),
            Triple("sag", "WIS", "WISmod"),
            Triple("car", "CHA", "CHamod")
        )
        statFields.forEach { (key, scoreField, modField) ->
            val score = sheet.stats[key] ?: 10
            setText(scoreField, score.toString())
            setText(modField, formatMod(abilityMod(score)))
        }

        // 3. Tiri Salvezza
        val saveFields = listOf(
            Triple("for", "ST Strength",     "Check Box 11"),
            Triple("des", "ST Dexterity",    "Check Box 18"),
            Triple("cos", "ST Constitution", "Check Box 19"),
            Triple("int", "ST Intelligence", "Check Box 20"),
            Triple("sag", "ST Wisdom",       "Check Box 21"),
            Triple("car", "ST Charisma",     "Check Box 22")
        )
        saveFields.forEach { (key, textField, checkField) ->
            val baseMod = abilityMod(sheet.stats[key] ?: 10)
            val isProf = sheet.saves[key] == true
            val total = baseMod + if (isProf) sheet.proficiency else 0
            setCheck(checkField, isProf)
            setText(textField, formatMod(total))
        }

        // 4. Abilità e Percezione Passiva
        SKILLS_MAPPING.forEach { skill ->
            val baseMod = abilityMod(sheet.stats[skill.abilityKey] ?: 10)
            val bonus = sheet.skills[skill.index.toString()] ?: 0
            val total = baseMod + bonus
            setCheck(skill.checkBoxField, bonus > 0)
            setText(skill.textField, formatMod(total))
        }
        val perceptionBonus = sheet.skills["11"] ?: 0
        val passivePerception = 10 + abilityMod(sheet.stats["sag"] ?: 10) + perceptionBonus
        setText("Passive", passivePerception.toString())

        // 5. CA, Iniziativa, Velocità, PF, Dadi Vita
        val dexMod = abilityMod(sheet.stats["des"] ?: 10)
        val equippedArmor = sheet.equipment.firstOrNull { it.equipped && it.armorClass > 0 }
        val baseAc = equippedArmor?.armorClass ?: (10 + dexMod)
        setText("AC", (baseAc + sheet.tempAcBonus).toString())
        setText("Initiative", formatMod(dexMod + sheet.initiativeBonus))
        setText("Speed", "${sheet.speed * 5} ft.")

        setText("HPMax", sheet.hpMax.toString())
        setText("HPCurrent", sheet.hpCurrent.toString())
        setText("HPTemp", sheet.tempHp.takeIf { it > 0 }?.toString().orEmpty())
        setText("HDTotal", "${sheet.totalLevel}d${sheet.hitDie}")
        setText("HD", (sheet.totalLevel - sheet.hitDiceUsed).coerceAtLeast(0).toString())

        // 6. Armi (prime 3)
        val weapons = sheet.equipment.filter { it.type == "Arma" }
        val wpnSlots = listOf(
            Triple("Wpn Name",   "Wpn1 AtkBonus",  "Wpn1 Damage"),
            Triple("Wpn Name 2", "Wpn2 AtkBonus ", "Wpn2 Damage "),
            Triple("Wpn Name 3", "Wpn3 AtkBonus  ","Wpn3 Damage ")
        )
        weapons.take(3).forEachIndexed { idx, wpn ->
            val (nameF, atkF, dmgF) = wpnSlots[idx]
            val atkKey = when (wpn.attackAbility.lowercase()) {
                "destrezza" -> "des"
                "intelligenza" -> "int"
                "saggezza" -> "sag"
                "carisma" -> "car"
                else -> "for"
            }
            val dmgKey = when (wpn.damageAbility.lowercase()) {
                "destrezza" -> "des"
                "intelligenza" -> "int"
                "saggezza" -> "sag"
                "carisma" -> "car"
                else -> "for"
            }
            val isProf = wpn.manualProficient || (sheet.weaponProficiencies[wpn.category] == true)
            val atkTotal = abilityMod(sheet.stats[atkKey] ?: 10) + wpn.attackBonus + (if (isProf) sheet.proficiency else 0)
            val dmgTotal = abilityMod(sheet.stats[dmgKey] ?: 10) + wpn.damageBonus

            setText(nameF, wpn.name)
            setText(atkF, formatMod(atkTotal))
            val dmgModStr = when {
                dmgTotal > 0 -> "+$dmgTotal"
                dmgTotal < 0 -> "$dmgTotal"
                else -> ""
            }
            setText(dmgF, "${wpn.dice}$dmgModStr ${wpn.damageType}".trim())
        }

        // 7. Monete ed Equipaggiamento
        setText("CP", sheet.bronze.toString())
        setText("SP", sheet.silver.toString())
        setText("EP", sheet.electrum.toString())
        setText("GP", sheet.gold.toString())
        setText("PP", sheet.platinum.toString())

        val equipLines = sheet.equipment.joinToString("\n") { item ->
            val qty = if (item.quantity > 1) " (x${item.quantity})" else ""
            val desc = if (item.description.isNotBlank()) " - ${item.description.replace("\n", " ")}" else ""
            "• ${item.name}$qty$desc"
        }
        setText("Equipment", equipLines)

        // 8. Lingue e Competenze
        val profLines = buildList {
            val langs = CharacterRules.sortItalianStrings(
                sheet.languages.map { it.trim() }.filter { it.isNotBlank() }
            )
            if (langs.isNotEmpty()) add("Lingue: ${langs.joinToString(", ")}")

            val wProfs = DnDConstants.WEAPON_CATEGORIES.filter { sheet.weaponProficiencies[it] == true } +
                CharacterRules.sortItalianStrings(
                    sheet.otherWeaponProficiencies.map { it.trim() }.filter { it.isNotBlank() }
                )
            if (wProfs.isNotEmpty()) add("Armi: ${wProfs.joinToString(", ")}")

            val armorAndShields = DnDConstants.ARMOR_PROFICIENCY_CATEGORIES.filter {
                sheet.armorProficiencies[it] == true
            } + CharacterRules.sortItalianStrings(
                sheet.otherArmorProficiencies.map { it.trim() }.filter { it.isNotBlank() }
            )
            if (armorAndShields.isNotEmpty()) add("Armature e Scudi: ${armorAndShields.joinToString(", ")}")

            val tools = CharacterRules.sortItalianStrings(
                sheet.toolProficiencies.map { it.trim() }.filter { it.isNotBlank() }
            )
            if (tools.isNotEmpty()) add("Strumenti: ${tools.joinToString(", ")}")
        }.joinToString("\n")
        setText("ProficienciesLang", profLines)

        // 9. Capacità e Tratti (solo nomi)
        val featuresList = sheet.features.map { "• ${it.name}" }
        val midpoint = (featuresList.size + 1) / 2
        setText("Features and Traits", featuresList.take(midpoint).joinToString("\n"))
        setText("Feat+Traits", featuresList.drop(midpoint).joinToString("\n"))

        // 10. Companion / Famigli
        if (sheet.effectiveHasCompanions && sheet.companions.isNotEmpty()) {
            val alliesText = sheet.companions.joinToString("\n\n") { comp ->
                val compSheet = comp.toCharacterSheet()
                val header = if (comp.roleOrType.isNotBlank()) {
                    "COMPANION: ${comp.name} (${comp.roleOrType})"
                } else {
                    "COMPANION: ${comp.name}"
                }

                val speedParts = buildList {
                    add("${comp.speed * 5} ft.")
                    if (comp.swimSpeed > 0) add("Nuoto ${comp.swimSpeed * 5} ft.")
                    if (comp.flySpeed > 0) add("Volo ${comp.flySpeed * 5} ft.")
                }.joinToString(", ")

                val hpText = if (comp.tempHp > 0) {
                    "${comp.hpCurrent}/${comp.hpMax} (+${comp.tempHp} temp)"
                } else {
                    "${comp.hpCurrent}/${comp.hpMax}"
                }

                val statEntries = DnDConstants.ABILITY_KEYS.map { key ->
                    val score = comp.stats[key] ?: 10
                    "${key.uppercase()} $score (${formatMod(abilityMod(score))})"
                }
                val statsLine1 = statEntries.take(3).joinToString(" | ")
                val statsLine2 = statEntries.drop(3).joinToString(" | ")

                val proficientSaves = DnDConstants.ABILITY_KEYS
                    .filter { comp.saves[it] == true }
                    .map { key ->
                        val total = CharacterRules.savingThrowBonus(compSheet, key)
                        "${key.uppercase()} ${formatMod(total)}"
                    }

                val proficientSkills = DnDConstants.SKILL_NAMES.indices
                    .filter { idx -> CharacterRules.skillProficiencyLevel(compSheet, idx) > 0 }
                    .map { idx ->
                        val total = CharacterRules.skillBonus(compSheet, idx)
                        "${DnDConstants.SKILL_NAMES[idx]} ${formatMod(total)}"
                    }

                buildList {
                    add(header)
                    add("CA ${CompanionRules.armorClassTotal(comp)} | PF $hpText | Vel. $speedParts | Comp. ${formatMod(comp.proficiency)}")
                    add(statsLine1)
                    add(statsLine2)
                    if (proficientSaves.isNotEmpty()) {
                        add("Tiri Salvezza: ${proficientSaves.joinToString(", ")}")
                    }
                    if (proficientSkills.isNotEmpty()) {
                        add("Abilità: ${proficientSkills.joinToString(", ")}")
                    }
                    if (comp.features.isNotEmpty()) {
                        add("Capacità:")
                        comp.features.forEach { feature ->
                            add("- ${feature.name}")
                        }
                    }
                }.joinToString("\n")
            }
            setText("Allies", alliesText)
        }

        // 11. Incantesimi
        val casters = sheet.spellcastingClasses
        if (casters.isNotEmpty()) {
            val casterNames = casters.mapIndexed { idx, entry ->
                CharacterRules.casterClassDisplayName(entry, idx)
            }
            val distinctAbilities = casters
                .map { it.castingAbility.ifBlank { "int" } }
                .distinct()
            val casterNameById = casters.mapIndexed { idx, entry ->
                entry.id to CharacterRules.casterClassDisplayName(entry, idx)
            }.toMap()

            setText(
                "Spellcasting Class 2",
                casterNames.joinToString(" / ").ifBlank { sheet.className }
            )
            setText(
                "SpellcastingAbility 2",
                distinctAbilities.joinToString(" / ") { it.uppercase() }
            )
            setText(
                "SpellSaveDC  2",
                distinctAbilities.joinToString(" / ") { abil ->
                    val mod = abilityMod(sheet.stats[abil] ?: 10)
                    (8 + sheet.proficiency + mod).toString()
                }
            )
            setText(
                "SpellAtkBonus 2",
                distinctAbilities.joinToString(" / ") { abil ->
                    val mod = abilityMod(sheet.stats[abil] ?: 10)
                    formatMod(sheet.proficiency + mod)
                }
            )

            val spellsByLevel = sheet.spells.groupBy { it.level }
            SPELL_LEVEL_BLOCKS.forEach { (lvl, block) ->
                if (lvl > 0 && block.totalField != null && block.remainingField != null) {
                    val slotInfo = sheet.slots[lvl.toString()]
                    if (slotInfo != null && slotInfo.max > 0) {
                        setText(block.totalField, slotInfo.max.toString())
                        setText(block.remainingField, (slotInfo.max - slotInfo.used).coerceAtLeast(0).toString())
                    }
                }

                        val levelSpells = spellsByLevel[lvl].orEmpty()
                        val casterById = casters.associateBy { it.id }
                        levelSpells.take(block.spellFields.size).forEachIndexed { idx, spell ->
                            val cId = CharacterRules.effectiveSpellCasterClassId(sheet, spell)
                            val spellCaster = casterById[cId]
                            val label = if (casters.size > 1) {
                                val cName = casterNameById[cId].orEmpty()
                                if (cName.isNotBlank()) "${spell.name} ($cName)" else spell.name
                            } else {
                                spell.name
                            }
                            setText(block.spellFields[idx], label)
                            if (lvl > 0 && idx < block.prepCheckBoxes.size) {
                                setCheck(
                                    block.prepCheckBoxes[idx],
                                    (spellCaster?.isPreparedCaster ?: true) && (spell.alwaysPrepared || spell.prepared)
                                )
                            }
                        }
            }
        }

        return PdfFormValues(textFields = textFields, checkBoxes = checkBoxes)
    }
}
