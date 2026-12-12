package it.dnd.scheda.ui.tabs.equipment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.EquipmentItem
import it.dnd.scheda.domain.model.ExtraDamage
import it.dnd.scheda.domain.model.WeightUnit
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.DnDConstants
import it.dnd.scheda.ui.components.AppCheckRow
import it.dnd.scheda.ui.components.AppIntField
import it.dnd.scheda.ui.components.AppTextField
import it.dnd.scheda.ui.components.DropdownSelector
import it.dnd.scheda.ui.components.FormDialog
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.theme.AppColors
import java.util.UUID

private val EQUIPMENT_TYPES = listOf("Arma", "Armatura", "Scudo", "Consumabile", "Altro")
private val DAMAGE_TYPE_OPTIONS = listOf("Nessuno") + DnDConstants.DAMAGE_TYPES

@Stable
private class EquipmentFormState(
    private val initial: EquipmentItem,
    private val distanceUnit: DistanceUnit,
    private val weightUnit: WeightUnit
) {
    var name by mutableStateOf(initial.name)
    var typeIndex by mutableIntStateOf(EQUIPMENT_TYPES.indexOf(initial.type).coerceAtLeast(0))
    var weightText by mutableStateOf(weightUnit.format(initial.weight, includeUnit = false))
    var description by mutableStateOf(initial.description)

    // Arma
    var weaponCatIdx by mutableIntStateOf(DnDConstants.WEAPON_CATEGORIES.indexOf(initial.category).coerceAtLeast(0))
    var weaponTypeIdx by mutableIntStateOf(DnDConstants.WEAPON_TYPES.indexOf(initial.attackType).coerceAtLeast(0))
    var twoHanded by mutableStateOf(initial.twoHanded)
    var properties by mutableStateOf(initial.properties)
    var reach by mutableStateOf(distanceUnit.formatCellRangeString(initial.reach, includeUnit = false))
    var range by mutableStateOf(distanceUnit.formatCellRangeString(initial.range, includeUnit = false))
    var dice by mutableStateOf(initial.dice)
    var atkAbilityIdx by mutableIntStateOf(DnDConstants.ABILITY_NAMES.indexOf(initial.attackAbility).coerceAtLeast(0))
    var dmgAbilityIdx by mutableIntStateOf(DnDConstants.ABILITY_NAMES.indexOf(initial.damageAbility).coerceAtLeast(0))
    var dmgTypeIdx by mutableIntStateOf(DAMAGE_TYPE_OPTIONS.indexOf(initial.damageType).coerceAtLeast(0))
    var attackBonus by mutableIntStateOf(initial.attackBonus)
    var damageBonus by mutableIntStateOf(initial.damageBonus)
    var extraDamages by mutableStateOf(initial.extraDamage)

    // Armatura / Scudo
    var armorCatIdx by mutableIntStateOf(DnDConstants.ARMOR_CATEGORIES.indexOf(initial.category).coerceAtLeast(0))
    var armorBase by mutableIntStateOf(initial.armorBase)
    var armorAbilityIdx by mutableIntStateOf(
        DnDConstants.ABILITY_NAMES.indexOf(initial.armorAbility).let { if (it >= 0) it else 2 }
    )
    var maxDexIdx by mutableIntStateOf(if (initial.maxDexBonus < 0) 0 else (initial.maxDexBonus + 1).coerceIn(0, 7))
    var armorClassBonus by mutableIntStateOf(initial.armorClass)
    var equipped by mutableStateOf(initial.equipped)
    var manualProficient by mutableStateOf(initial.manualProficient)

    // Consumabile / Altro
    var quantity by mutableIntStateOf(maxOf(1, initial.quantity))
    var usesPerUnit by mutableIntStateOf(maxOf(1, initial.usesPerUnit))

    val selectedType: String get() = EQUIPMENT_TYPES[typeIndex]

    fun buildItem(): EquipmentItem {
        val baseId = initial.id.ifBlank { UUID.randomUUID().toString() }
        val cleanWeight = maxOf(0, weightUnit.parseToPounds(weightText) ?: initial.weight)
        val cleanDesc = description.trim()

        return when (selectedType) {
            "Arma" -> initial.copy(
                id = baseId,
                name = name.trim().ifBlank { "Arma" },
                type = "Arma",
                category = DnDConstants.WEAPON_CATEGORIES[weaponCatIdx],
                attackType = DnDConstants.WEAPON_TYPES[weaponTypeIdx],
                twoHanded = twoHanded,
                properties = properties.trim(),
                reach = if (weaponTypeIdx == 0) distanceUnit.parseRangeStringToCells(reach) else "",
                range = if (weaponTypeIdx == 1) distanceUnit.parseRangeStringToCells(range) else "",
                dice = dice.trim(),
                attackAbility = DnDConstants.ABILITY_NAMES[atkAbilityIdx],
                damageAbility = DnDConstants.ABILITY_NAMES[dmgAbilityIdx],
                damageType = DAMAGE_TYPE_OPTIONS[dmgTypeIdx],
                attackBonus = attackBonus,
                damageBonus = damageBonus,
                extraDamage = extraDamages.filter { it.dice.isNotBlank() },
                manualProficient = manualProficient,
                weight = cleanWeight,
                description = cleanDesc
            )
            "Armatura" -> {
                val armorCategory = DnDConstants.ARMOR_CATEGORIES[armorCatIdx]
                val isSpecial = armorCategory == "Speciale"
                initial.copy(
                    id = baseId,
                    name = name.trim().ifBlank { "Armatura" },
                    type = "Armatura",
                    category = armorCategory,
                    armorBase = if (isSpecial) 10 else maxOf(0, armorBase),
                    armorAbility = DnDConstants.ABILITY_NAMES[armorAbilityIdx],
                    maxDexBonus = if (isSpecial || maxDexIdx == 0) -1 else (maxDexIdx - 1),
                    armorClass = armorClassBonus,
                    equipped = equipped,
                    manualProficient = if (isSpecial) true else manualProficient,
                    weight = cleanWeight,
                    description = cleanDesc
                )
            }
            "Scudo" -> initial.copy(
                id = baseId,
                name = name.trim().ifBlank { "Scudo" },
                type = "Scudo",
                category = "Scudo",
                armorClass = armorClassBonus,
                equipped = equipped,
                manualProficient = manualProficient,
                weight = cleanWeight,
                description = cleanDesc
            )
            "Consumabile" -> initial.copy(
                id = baseId,
                name = name.trim().ifBlank { "Consumabile" },
                type = "Consumabile",
                quantity = maxOf(1, quantity),
                usesPerUnit = maxOf(1, usesPerUnit),
                currentUnitUsed = initial.currentUnitUsed.coerceIn(0, maxOf(1, usesPerUnit) - 1),
                weight = cleanWeight,
                description = cleanDesc
            )
            else -> initial.copy(
                id = baseId,
                name = name.trim().ifBlank { "Oggetto" },
                type = "Altro",
                quantity = maxOf(1, quantity),
                weight = cleanWeight,
                description = cleanDesc
            )
        }
    }
}

@Composable
fun EquipmentFormDialog(
    initialItem: EquipmentItem,
    distanceUnit: DistanceUnit,
    weightUnit: WeightUnit,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (EquipmentItem) -> Unit
) {
    val state = remember(initialItem, distanceUnit, weightUnit) {
        EquipmentFormState(initialItem, distanceUnit, weightUnit)
    }

    FormDialog(
        title = if (isNew) "Nuovo oggetto" else "Modifica oggetto",
        onDismiss = onDismiss,
        onSave = { onSave(state.buildItem()) }
    ) {
        AppTextField("Nome", state.name, { state.name = it })
        DropdownSelector("Tipo", EQUIPMENT_TYPES, state.typeIndex, { state.typeIndex = it })

        when (state.selectedType) {
            "Arma" -> WeaponFormFields(state, distanceUnit)
            "Armatura" -> ArmorFormFields(state)
            "Scudo" -> ShieldFormFields(state)
            "Consumabile" -> {
                AppIntField("Istanze (quantità)", state.quantity, { state.quantity = it })
                AppIntField("Usi per istanza", state.usesPerUnit, { state.usesPerUnit = it })
            }
            else -> AppIntField("Quantità", state.quantity, { state.quantity = it })
        }

        AppTextField(
            label = "Peso unitario (${weightUnit.shortLabel})",
            value = state.weightText,
            onValueChange = { state.weightText = it },
            isNumber = weightUnit == WeightUnit.POUNDS
        )
        AppTextField("Descrizione", state.description, { state.description = it }, singleLine = false, minLines = 3)
    }
}

@Composable
private fun WeaponFormFields(state: EquipmentFormState, distanceUnit: DistanceUnit) {
    val reachExample = when (distanceUnit) {
        DistanceUnit.CELLS -> "es. 1 o 2"
        DistanceUnit.METERS -> "es. 1,5 o 3"
        DistanceUnit.FEET -> "es. 5 o 10"
    }
    val rangeExample = when (distanceUnit) {
        DistanceUnit.CELLS -> "es. 16/64"
        DistanceUnit.METERS -> "es. 24/96"
        DistanceUnit.FEET -> "es. 80/320"
    }

    DropdownSelector("Categoria", DnDConstants.WEAPON_CATEGORIES, state.weaponCatIdx, { state.weaponCatIdx = it })
    DropdownSelector("Tipo attacco", DnDConstants.WEAPON_TYPES, state.weaponTypeIdx, { state.weaponTypeIdx = it })
    AppCheckRow("Arma a due mani", state.twoHanded, { state.twoHanded = it })
    AppCheckRow("Competenza manuale su questa arma", state.manualProficient, { state.manualProficient = it })
    AppTextField("Proprietà (es. Leggera, Accurata)", state.properties, { state.properties = it })

    if (state.weaponTypeIdx == 0) {
        AppTextField("Portata in ${distanceUnit.shortLabel} ($reachExample)", state.reach, { state.reach = it })
    } else {
        AppTextField("Gittata in ${distanceUnit.shortLabel} ($rangeExample)", state.range, { state.range = it })
    }

    AppTextField("Dado danno (es. 1d8)", state.dice, { state.dice = it })
    DropdownSelector("Caratteristica tiro per colpire", DnDConstants.ABILITY_NAMES, state.atkAbilityIdx, { state.atkAbilityIdx = it })
    DropdownSelector("Caratteristica danno", DnDConstants.ABILITY_NAMES, state.dmgAbilityIdx, { state.dmgAbilityIdx = it })
    DropdownSelector("Tipo danno", DAMAGE_TYPE_OPTIONS, state.dmgTypeIdx, { state.dmgTypeIdx = it })
    AppIntField("Bonus tiro per colpire", state.attackBonus, { state.attackBonus = it })
    AppIntField("Bonus danno", state.damageBonus, { state.damageBonus = it })

    ExtraDamagesEditor(
        extraDamages = state.extraDamages,
        onChange = { state.extraDamages = it }
    )
}

@Composable
private fun ExtraDamagesEditor(
    extraDamages: List<ExtraDamage>,
    onChange: (List<ExtraDamage>) -> Unit
) {
    Spacer(Modifier.height(6.dp))
    Text("Danni aggiuntivi", color = AppColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    extraDamages.forEachIndexed { idx, extra ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .background(AppColors.CardLight, RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            AppTextField("Dado extra (es. 1d6)", extra.dice, { newDice ->
                onChange(extraDamages.toMutableList().apply { this[idx] = extra.copy(dice = newDice) })
            })
            val exTypeIdx = DAMAGE_TYPE_OPTIONS.indexOf(extra.damageType).coerceAtLeast(0)
            DropdownSelector("Tipo danno extra", DAMAGE_TYPE_OPTIONS, exTypeIdx, { sel ->
                onChange(extraDamages.toMutableList().apply { this[idx] = extra.copy(damageType = DAMAGE_TYPE_OPTIONS[sel]) })
            })
            SmallActionButton(
                label = "Rimuovi danno extra",
                color = AppColors.RedAccent,
                onClick = { onChange(extraDamages.toMutableList().apply { removeAt(idx) }) },
                height = 34.dp
            )
        }
    }
    SmallActionButton(
        label = "+ Aggiungi danno extra",
        color = AppColors.Teal,
        onClick = { onChange(extraDamages + ExtraDamage()) },
        modifier = Modifier.padding(vertical = 4.dp),
        height = 36.dp
    )
}

@Composable
private fun ArmorFormFields(state: EquipmentFormState) {
    val selectedCategory = DnDConstants.ARMOR_CATEGORIES.getOrElse(state.armorCatIdx) { "Leggera" }
    val isSpecialArmor = selectedCategory == "Speciale"

    DropdownSelector("Categoria armatura", DnDConstants.ARMOR_CATEGORIES, state.armorCatIdx, { sel ->
        state.armorCatIdx = sel
        val cat = DnDConstants.ARMOR_CATEGORIES[sel]
        if (cat == "Speciale") {
            state.armorBase = 10
            state.maxDexIdx = 0
        } else {
            state.armorBase = CharacterRules.defaultArmorBase(cat)
            val cap = CharacterRules.defaultDexterityCap(cat)
            state.maxDexIdx = if (cap < 0) 0 else (cap + 1)
        }
    })
    if (isSpecialArmor) {
        DropdownSelector(
            label = "Caratteristica CA (10 + Car. + DES)",
            options = DnDConstants.ABILITY_NAMES,
            selectedIndex = state.armorAbilityIdx,
            onSelect = { state.armorAbilityIdx = it }
        )
    } else {
        AppIntField("CA base armatura", state.armorBase, { state.armorBase = it })
        DropdownSelector("Bonus DES massimo", DnDConstants.DEX_CAP_LABELS, state.maxDexIdx, { state.maxDexIdx = it })
    }
    AppIntField("Bonus CA aggiuntivo", state.armorClassBonus, { state.armorClassBonus = it })
    AppCheckRow("Equipaggiata", state.equipped, { state.equipped = it })
    if (!isSpecialArmor) {
        AppCheckRow("Competenza manuale", state.manualProficient, { state.manualProficient = it })
    }
}

@Composable
private fun ShieldFormFields(state: EquipmentFormState) {
    AppIntField("Bonus CA scudo (es. 2)", state.armorClassBonus, { state.armorClassBonus = it })
    AppCheckRow("Equipaggiato", state.equipped, { state.equipped = it })
    AppCheckRow("Competenza manuale", state.manualProficient, { state.manualProficient = it })
}
