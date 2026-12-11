package it.dnd.scheda.data.serialization

import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.EquipmentItem
import it.dnd.scheda.domain.model.ExtraDamage
import it.dnd.scheda.domain.model.FeatureItem
import it.dnd.scheda.domain.model.SpellItem
import it.dnd.scheda.domain.model.SpellSlot
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.DnDConstants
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
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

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
