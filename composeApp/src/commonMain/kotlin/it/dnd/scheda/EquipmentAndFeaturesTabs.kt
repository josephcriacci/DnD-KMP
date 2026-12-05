package it.dnd.scheda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

// ==================== TAB EQUIPAGGIAMENTO ====================

@Composable
fun EquipmentTabContent(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    var editingEquipment by remember { mutableStateOf<Pair<Int, EquipmentItem>?>(null) }
    var inspectEquipment by remember { mutableStateOf<EquipmentItem?>(null) }
    var editingCoinKey by remember { mutableStateOf<String?>(null) }

    val weaponIndices = sheet.equipment.indices.filter { sheet.equipment[it].type == "Arma" }
    val sortedWeapons = CharacterRules.sortByItalianName(weaponIndices.map { sheet.equipment[it].name })
        .map { weaponIndices[it] }

    val defenseIndices = sheet.equipment.indices.filter { CharacterRules.isDefensiveType(sheet.equipment[it].type) }
    val sortedDefense = CharacterRules.sortByItalianName(defenseIndices.map { sheet.equipment[it].name })
        .map { defenseIndices[it] }

    val consumableIndices = sheet.equipment.indices.filter { sheet.equipment[it].type == "Consumabile" }
    val sortedConsumables = CharacterRules.sortByItalianName(consumableIndices.map { sheet.equipment[it].name })
        .map { consumableIndices[it] }

    val miscIndices = sheet.equipment.indices.filter {
        val t = sheet.equipment[it].type
        t != "Arma" && !CharacterRules.isDefensiveType(t) && t != "Consumabile"
    }
    val sortedMisc = CharacterRules.sortByItalianName(miscIndices.map { sheet.equipment[it].name })
        .map { miscIndices[it] }

    AdaptiveMasonryColumns(
        maxDesktopColumns = 3,
        blocks = listOf(
            // COLONNA 1: Monete + Consumabili
            {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionCard(title = "MONETE", icon = "◉", accent = AppColors.Gold) {
                        DnDConstants.COIN_KEYS.forEachIndexed { idx, key ->
                            val currentAmount = when (key) {
                                "bronze" -> sheet.bronze
                                "silver" -> sheet.silver
                                "electrum" -> sheet.electrum
                                "gold" -> sheet.gold
                                else -> sheet.platinum
                            }
                            fun setCoin(newVal: Int) {
                                val clamped = maxOf(0, newVal)
                                val updated = when (key) {
                                    "bronze" -> sheet.copy(bronze = clamped)
                                    "silver" -> sheet.copy(silver = clamped)
                                    "electrum" -> sheet.copy(electrum = clamped)
                                    "gold" -> sheet.copy(gold = clamped)
                                    else -> sheet.copy(platinum = clamped)
                                }
                                onUpdateSheet(updated)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = DnDConstants.COIN_NAMES[idx],
                                    color = AppColors.Text,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                StepIconButton("−", AppColors.Muted, onClick = { setCoin(currentAmount - 1) })
                                Text(
                                    text = currentAmount.toString(),
                                    color = AppColors.Teal,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .widthIn(min = 56.dp)
                                        .clickable { editingCoinKey = key }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                                StepIconButton("+", AppColors.Teal, onClick = { setCoin(currentAmount + 1) })
                            }
                            if (idx < DnDConstants.COIN_KEYS.lastIndex) {
                                HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }

                    SectionCard(title = "CONSUMABILI", icon = "⚗", accent = AppColors.Teal) {
                        if (sortedConsumables.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                                sortedConsumables.forEach { idx ->
                                    val item = sheet.equipment[idx]
                                    EquipmentCardRow(
                                        sheet = sheet,
                                        item = item,
                                        distanceUnit = distanceUnit,
                                        onToggleEquip = {},
                                        onUseConsumable = {
                                            val list = sheet.equipment.toMutableList()
                                            list[idx] = CharacterRules.useConsumable(item)
                                            onUpdateSheet(sheet.copy(equipment = list))
                                        },
                                        onEdit = { editingEquipment = idx to item },
                                        onDelete = {
                                            val list = sheet.equipment.toMutableList()
                                            list.removeAt(idx)
                                            onUpdateSheet(sheet.copy(equipment = list))
                                        },
                                        onInspect = { inspectEquipment = item }
                                    )
                                }
                            }
                        }
                        SmallActionButton(
                            label = "+ AGGIUNGI CONSUMABILE",
                            color = AppColors.Teal,
                            onClick = { editingEquipment = -1 to EquipmentItem(type = "Consumabile", quantity = 1, usesPerUnit = 1) },
                            modifier = Modifier.fillMaxWidth(),
                            height = 44.dp
                        )
                    }
                }
            },

            // COLONNA 2: Armi + Armature e Scudi
            {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionCard(title = "ARMI", icon = "⚔", accent = AppColors.Teal) {
                        if (sortedWeapons.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                                sortedWeapons.forEach { idx ->
                                    EquipmentCardRow(
                                        sheet = sheet,
                                        item = sheet.equipment[idx],
                                        distanceUnit = distanceUnit,
                                        onToggleEquip = {},
                                        onUseConsumable = {},
                                        onEdit = { editingEquipment = idx to sheet.equipment[idx] },
                                        onDelete = {
                                            val list = sheet.equipment.toMutableList()
                                            list.removeAt(idx)
                                            onUpdateSheet(sheet.copy(equipment = list))
                                        },
                                        onInspect = { inspectEquipment = sheet.equipment[idx] }
                                    )
                                }
                            }
                        }
                        SmallActionButton(
                            label = "+ AGGIUNGI ARMA",
                            color = AppColors.Teal,
                            onClick = { editingEquipment = -1 to EquipmentItem(type = "Arma", category = "Semplice") },
                            modifier = Modifier.fillMaxWidth(),
                            height = 44.dp
                        )
                    }

                    SectionCard(title = "ARMATURE E SCUDI", icon = "⛨", accent = AppColors.Gold) {
                        if (sortedDefense.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                                sortedDefense.forEach { idx ->
                                    val item = sheet.equipment[idx]
                                    EquipmentCardRow(
                                        sheet = sheet,
                                        item = item,
                                        distanceUnit = distanceUnit,
                                        onToggleEquip = {
                                            val list = sheet.equipment.toMutableList()
                                            list[idx] = item.copy(equipped = !item.equipped)
                                            onUpdateSheet(sheet.copy(equipment = list))
                                        },
                                        onUseConsumable = {},
                                        onEdit = { editingEquipment = idx to item },
                                        onDelete = {
                                            val list = sheet.equipment.toMutableList()
                                            list.removeAt(idx)
                                            onUpdateSheet(sheet.copy(equipment = list))
                                        },
                                        onInspect = { inspectEquipment = item }
                                    )
                                }
                            }
                        }
                        SmallActionButton(
                            label = "+ AGGIUNGI ARMATURA O SCUDO",
                            color = AppColors.Gold,
                            onClick = {
                                editingEquipment = -1 to EquipmentItem(
                                    type = "Armatura",
                                    category = "Leggera",
                                    armorBase = 11,
                                    maxDexBonus = -1
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            height = 44.dp
                        )
                    }
                }
            },

            // COLONNA 3: Misc (Zaino / Oggetti vari)
            {
                SectionCard(title = "MISC", icon = "◇", accent = AppColors.Muted) {
                    Text(
                        text = "Peso totale equipaggiamento: ${CharacterRules.totalEquipmentWeight(sheet)} lb",
                        color = AppColors.Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    if (sortedMisc.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                            sortedMisc.forEach { idx ->
                                val item = sheet.equipment[idx]
                                EquipmentCardRow(
                                    sheet = sheet,
                                    item = item,
                                    distanceUnit = distanceUnit,
                                    onToggleEquip = {},
                                    onUseConsumable = {},
                                    onEdit = { editingEquipment = idx to item },
                                    onDelete = {
                                        val list = sheet.equipment.toMutableList()
                                        list.removeAt(idx)
                                        onUpdateSheet(sheet.copy(equipment = list))
                                    },
                                    onInspect = { inspectEquipment = item }
                                )
                            }
                        }
                    }
                    SmallActionButton(
                        label = "+ AGGIUNGI MISC",
                        color = AppColors.Muted,
                        onClick = { editingEquipment = -1 to EquipmentItem(type = "Altro", quantity = 1) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 44.dp
                    )
                }
            }
        )
    )

    editingCoinKey?.let { key ->
        val idx = DnDConstants.COIN_KEYS.indexOf(key).coerceAtLeast(0)
        val current = when (key) {
            "bronze" -> sheet.bronze
            "silver" -> sheet.silver
            "electrum" -> sheet.electrum
            "gold" -> sheet.gold
            else -> sheet.platinum
        }
        NumberInputDialog(
            title = DnDConstants.COIN_NAMES[idx],
            initialValue = current,
            min = 0,
            max = 1_000_000,
            onDismiss = { editingCoinKey = null },
            onConfirm = { newVal ->
                val updated = when (key) {
                    "bronze" -> sheet.copy(bronze = newVal)
                    "silver" -> sheet.copy(silver = newVal)
                    "electrum" -> sheet.copy(electrum = newVal)
                    "gold" -> sheet.copy(gold = newVal)
                    else -> sheet.copy(platinum = newVal)
                }
                onUpdateSheet(updated)
                editingCoinKey = null
            }
        )
    }

    editingEquipment?.let { (index, item) ->
        EquipmentFormDialog(
            initialItem = item,
            distanceUnit = distanceUnit,
            isNew = index < 0,
            onDismiss = { editingEquipment = null },
            onSave = { savedItem ->
                val list = sheet.equipment.toMutableList()
                if (index < 0) list.add(savedItem) else list[index] = savedItem
                onUpdateSheet(sheet.copy(equipment = list))
                editingEquipment = null
            }
        )
    }

    inspectEquipment?.let { item ->
        val meta = buildList {
            add("Tipo" to item.type)
            if (item.weight > 0) add("Peso" to "${item.weight} lb")
            if (item.type == "Consumabile") {
                add("Istanze" to maxOf(0, item.quantity).toString())
                add("Usi/istanza" to maxOf(1, item.usesPerUnit).toString())
                add("Usi rimanenti" to CharacterRules.consumableTotalUses(item).toString())
            } else if (item.type == "Altro") {
                add("Quantità" to maxOf(0, item.quantity).toString())
            }
        }
        DetailsOverlayDialog(
            title = item.name,
            subtitle = item.type,
            metadata = meta,
            description = item.description,
            onDismiss = { inspectEquipment = null }
        )
    }
}

@Composable
private fun EquipmentCardRow(
    sheet: CharacterSheet,
    item: EquipmentItem,
    distanceUnit: DistanceUnit,
    onToggleEquip: () -> Unit,
    onUseConsumable: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit
) {
    val isArmorOrShield = CharacterRules.isDefensiveType(item.type)
    val isConsumable = item.type == "Consumabile"
    val cardBg = if (isArmorOrShield && item.equipped) AppColors.CardEquipped else AppColors.CardLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardBg, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.name,
                color = AppColors.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (isConsumable) {
                val totalUses = CharacterRules.consumableTotalUses(item)
                Text(
                    text = "Usi: $totalUses",
                    color = AppColors.Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 8.dp)
                )
                SmallActionButton(
                    label = "USA",
                    color = AppColors.Teal,
                    enabled = totalUses > 0,
                    onClick = onUseConsumable,
                    height = 32.dp
                )
                Spacer(Modifier.width(4.dp))
            }
            if (isArmorOrShield) {
                Surface(
                    onClick = onToggleEquip,
                    shape = RoundedCornerShape(10.dp),
                    color = if (item.equipped) AppColors.Teal else AppColors.Card,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✓", fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.width(4.dp))
            }
            ItemOptionsMenu(onEdit = onEdit, onDelete = onDelete)
        }

        if (item.type == "Arma" || isArmorOrShield) {
            Text(
                text = CharacterRules.equipmentSummary(sheet, item, distanceUnit),
                color = AppColors.Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            val prof = if (item.type == "Arma") {
                CharacterRules.isWeaponProficient(sheet, item)
            } else {
                CharacterRules.isArmorProficient(sheet, item)
            }
            Text(
                text = "Competenza: ${if (prof) "★ Sì" else "No"}",
                color = if (prof) AppColors.Gold else AppColors.Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "PESO: ${maxOf(0, item.weight)} lb",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        } else if (isConsumable) {
            Text(
                text = "Istanze: ${maxOf(0, item.quantity)}  ·  Usi/istanza: ${maxOf(1, item.usesPerUnit)}  ·  Peso: ${maxOf(0, item.weight)} lb",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        } else {
            Text(
                text = "Peso: ${maxOf(0, item.weight)} lb  ·  Quantità: ${maxOf(0, item.quantity)}",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (item.description.isNotBlank()) {
            Text(
                text = "Mostra tutto",
                color = AppColors.Teal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onInspect)
                    .padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun EquipmentFormDialog(
    initialItem: EquipmentItem,
    distanceUnit: DistanceUnit,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (EquipmentItem) -> Unit
) {
    val types = listOf("Arma", "Armatura", "Scudo", "Consumabile", "Altro")
    val dmgTypeOptions = listOf("Nessuno") + DnDConstants.DAMAGE_TYPES

    var name by remember { mutableStateOf(initialItem.name) }
    var typeIndex by remember { mutableIntStateOf(types.indexOf(initialItem.type).coerceAtLeast(0)) }
    var weight by remember { mutableIntStateOf(initialItem.weight) }
    var description by remember { mutableStateOf(initialItem.description) }

    var weaponCatIdx by remember {
        mutableIntStateOf(DnDConstants.WEAPON_CATEGORIES.indexOf(initialItem.category).coerceAtLeast(0))
    }
    var weaponTypeIdx by remember {
        mutableIntStateOf(DnDConstants.WEAPON_TYPES.indexOf(initialItem.attackType).coerceAtLeast(0))
    }
    var twoHanded by remember { mutableStateOf(initialItem.twoHanded) }
    var properties by remember { mutableStateOf(initialItem.properties) }
    var reach by remember {
        mutableStateOf(distanceUnit.formatCellRangeString(initialItem.reach, includeUnit = false))
    }
    var range by remember {
        mutableStateOf(distanceUnit.formatCellRangeString(initialItem.range, includeUnit = false))
    }
    var dice by remember { mutableStateOf(initialItem.dice) }
    var atkAbilityIdx by remember {
        mutableIntStateOf(DnDConstants.ABILITY_NAMES.indexOf(initialItem.attackAbility).coerceAtLeast(0))
    }
    var dmgAbilityIdx by remember {
        mutableIntStateOf(DnDConstants.ABILITY_NAMES.indexOf(initialItem.damageAbility).coerceAtLeast(0))
    }
    var dmgTypeIdx by remember {
        mutableIntStateOf(dmgTypeOptions.indexOf(initialItem.damageType).coerceAtLeast(0))
    }
    var attackBonus by remember { mutableIntStateOf(initialItem.attackBonus) }
    var damageBonus by remember { mutableIntStateOf(initialItem.damageBonus) }
    var extraDamages by remember { mutableStateOf(initialItem.extraDamage) }

    var armorCatIdx by remember {
        mutableIntStateOf(DnDConstants.ARMOR_CATEGORIES.indexOf(initialItem.category).coerceAtLeast(0))
    }
    var armorBase by remember { mutableIntStateOf(initialItem.armorBase) }
    var maxDexIdx by remember {
        mutableIntStateOf(if (initialItem.maxDexBonus < 0) 0 else (initialItem.maxDexBonus + 1).coerceIn(0, 7))
    }
    var armorClassBonus by remember { mutableIntStateOf(initialItem.armorClass) }
    var equipped by remember { mutableStateOf(initialItem.equipped) }
    var manualProficient by remember { mutableStateOf(initialItem.manualProficient) }

    var quantity by remember { mutableIntStateOf(maxOf(1, initialItem.quantity)) }
    var usesPerUnit by remember { mutableIntStateOf(maxOf(1, initialItem.usesPerUnit)) }

    val selectedType = types[typeIndex]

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

    FormDialog(
        title = if (isNew) "Nuovo oggetto" else "Modifica oggetto",
        onDismiss = onDismiss,
        onSave = {
            val saved = when (selectedType) {
                "Arma" -> initialItem.copy(
                    id = initialItem.id.ifBlank { UUID.randomUUID().toString() },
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
                    damageType = dmgTypeOptions[dmgTypeIdx],
                    attackBonus = attackBonus,
                    damageBonus = damageBonus,
                    extraDamage = extraDamages.filter { it.dice.isNotBlank() },
                    manualProficient = manualProficient,
                    weight = maxOf(0, weight),
                    description = description.trim()
                )
                "Armatura" -> {
                    val cat = DnDConstants.ARMOR_CATEGORIES[armorCatIdx]
                    initialItem.copy(
                        id = initialItem.id.ifBlank { UUID.randomUUID().toString() },
                        name = name.trim().ifBlank { "Armatura" },
                        type = "Armatura",
                        category = cat,
                        armorBase = maxOf(0, armorBase),
                        maxDexBonus = if (maxDexIdx == 0) -1 else (maxDexIdx - 1),
                        armorClass = armorClassBonus,
                        equipped = equipped,
                        manualProficient = manualProficient,
                        weight = maxOf(0, weight),
                        description = description.trim()
                    )
                }
                "Scudo" -> initialItem.copy(
                    id = initialItem.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Scudo" },
                    type = "Scudo",
                    category = "Scudo",
                    armorClass = armorClassBonus,
                    equipped = equipped,
                    manualProficient = manualProficient,
                    weight = maxOf(0, weight),
                    description = description.trim()
                )
                "Consumabile" -> initialItem.copy(
                    id = initialItem.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Consumabile" },
                    type = "Consumabile",
                    quantity = maxOf(1, quantity),
                    usesPerUnit = maxOf(1, usesPerUnit),
                    currentUnitUsed = initialItem.currentUnitUsed.coerceIn(0, maxOf(1, usesPerUnit) - 1),
                    weight = maxOf(0, weight),
                    description = description.trim()
                )
                else -> initialItem.copy(
                    id = initialItem.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Oggetto" },
                    type = "Altro",
                    quantity = maxOf(1, quantity),
                    weight = maxOf(0, weight),
                    description = description.trim()
                )
            }
            onSave(saved)
        }
    ) {
        AppTextField("Nome", name, { name = it })
        DropdownSelector("Tipo", types, typeIndex, { typeIndex = it })

        when (selectedType) {
            "Arma" -> {
                DropdownSelector("Categoria", DnDConstants.WEAPON_CATEGORIES, weaponCatIdx, { weaponCatIdx = it })
                DropdownSelector("Tipo attacco", DnDConstants.WEAPON_TYPES, weaponTypeIdx, { weaponTypeIdx = it })
                AppCheckRow("Arma a due mani", twoHanded, { twoHanded = it })
                AppCheckRow("Competenza manuale su questa arma", manualProficient, { manualProficient = it })
                AppTextField("Proprietà (es. Leggera, Accurata)", properties, { properties = it })
                if (weaponTypeIdx == 0) {
                    AppTextField("Portata in ${distanceUnit.shortLabel} ($reachExample)", reach, { reach = it })
                } else {
                    AppTextField("Gittata in ${distanceUnit.shortLabel} ($rangeExample)", range, { range = it })
                }
                AppTextField("Dado danno (es. 1d8)", dice, { dice = it })
                DropdownSelector("Caratteristica tiro per colpire", DnDConstants.ABILITY_NAMES, atkAbilityIdx, { atkAbilityIdx = it })
                DropdownSelector("Caratteristica danno", DnDConstants.ABILITY_NAMES, dmgAbilityIdx, { dmgAbilityIdx = it })
                DropdownSelector("Tipo danno", dmgTypeOptions, dmgTypeIdx, { dmgTypeIdx = it })
                AppIntField("Bonus tiro per colpire", attackBonus, { attackBonus = it })
                AppIntField("Bonus danno", damageBonus, { damageBonus = it })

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
                            val copy = extraDamages.toMutableList()
                            copy[idx] = extra.copy(dice = newDice)
                            extraDamages = copy
                        })
                        val exTypeIdx = dmgTypeOptions.indexOf(extra.damageType).coerceAtLeast(0)
                        DropdownSelector("Tipo danno extra", dmgTypeOptions, exTypeIdx, { sel ->
                            val copy = extraDamages.toMutableList()
                            copy[idx] = extra.copy(damageType = dmgTypeOptions[sel])
                            extraDamages = copy
                        })
                        SmallActionButton(
                            label = "Rimuovi danno extra",
                            color = AppColors.RedAccent,
                            onClick = {
                                val copy = extraDamages.toMutableList()
                                copy.removeAt(idx)
                                extraDamages = copy
                            },
                            height = 34.dp
                        )
                    }
                }
                SmallActionButton(
                    label = "+ Aggiungi danno extra",
                    color = AppColors.Teal,
                    onClick = { extraDamages = extraDamages + ExtraDamage() },
                    modifier = Modifier.padding(vertical = 4.dp),
                    height = 36.dp
                )
            }
            "Armatura" -> {
                DropdownSelector("Categoria armatura", DnDConstants.ARMOR_CATEGORIES, armorCatIdx, { sel ->
                    armorCatIdx = sel
                    val cat = DnDConstants.ARMOR_CATEGORIES[sel]
                    armorBase = CharacterRules.defaultArmorBase(cat)
                    val cap = CharacterRules.defaultDexterityCap(cat)
                    maxDexIdx = if (cap < 0) 0 else (cap + 1)
                })
                AppIntField("CA base armatura", armorBase, { armorBase = it })
                DropdownSelector("Bonus DES massimo", DnDConstants.DEX_CAP_LABELS, maxDexIdx, { maxDexIdx = it })
                AppIntField("Bonus CA aggiuntivo", armorClassBonus, { armorClassBonus = it })
                AppCheckRow("Equipaggiata", equipped, { equipped = it })
                AppCheckRow("Competenza manuale", manualProficient, { manualProficient = it })
            }
            "Scudo" -> {
                AppIntField("Bonus CA scudo (es. 2)", armorClassBonus, { armorClassBonus = it })
                AppCheckRow("Equipaggiato", equipped, { equipped = it })
                AppCheckRow("Competenza manuale", manualProficient, { manualProficient = it })
            }
            "Consumabile" -> {
                AppIntField("Istanze (quantità)", quantity, { quantity = it })
                AppIntField("Usi per istanza", usesPerUnit, { usesPerUnit = it })
            }
            else -> {
                AppIntField("Quantità", quantity, { quantity = it })
            }
        }

        AppIntField("Peso unitario (lb)", weight, { weight = it })
        AppTextField("Descrizione", description, { description = it }, singleLine = false, minLines = 3)
    }
}

// ==================== TAB CAPACITÀ ====================

@Composable
fun FeaturesTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    var editingFeature by remember { mutableStateOf<Pair<Int, FeatureItem>?>(null) }
    var inspectFeature by remember { mutableStateOf<FeatureItem?>(null) }

    val sectionIcons = listOf("⚔", "✦", "◈")

    val categoryBlocks = DnDConstants.FEATURE_CATEGORIES.mapIndexed { catIdx, categoryName ->
        val block: @Composable () -> Unit = {
            val matchingIndices = sheet.features.indices.filter { idx ->
                val cat = sheet.features[idx].category
                if (cat in DnDConstants.FEATURE_CATEGORIES) cat == categoryName else categoryName == "Misc"
            }
            val sortedIndices = CharacterRules.sortByItalianName(
                matchingIndices.map { sheet.features[it].name }
            ).map { matchingIndices[it] }

            SectionCard(
                title = categoryName.uppercase(),
                icon = sectionIcons[catIdx],
                accent = if (catIdx == 0) AppColors.Gold else AppColors.Teal
            ) {
                if (sortedIndices.isEmpty()) {
                    Text(
                        text = "Nessuna voce in ${categoryName.lowercase()}",
                        color = AppColors.Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                        sortedIndices.forEach { idx ->
                            val feature = sheet.features[idx]
                            val maxUses = CharacterRules.featureMaxUses(sheet, feature)
                            val used = feature.used.coerceIn(0, maxUses)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AppColors.CardLight, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = feature.name,
                                        color = AppColors.Text,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ItemOptionsMenu(
                                        onEdit = { editingFeature = idx to feature },
                                        onDelete = {
                                            val copy = sheet.features.toMutableList()
                                            copy.removeAt(idx)
                                            onUpdateSheet(sheet.copy(features = copy))
                                        }
                                    )
                                }

                                val metaText = when {
                                    feature.isPassive -> "Passiva"
                                    maxUses <= 0 -> "Utilizzi illimitati · ${feature.recharge}"
                                    else -> "Utilizzi: ${maxUses - used} / $maxUses · ${feature.recharge}"
                                }
                                Text(
                                    text = metaText,
                                    color = if (feature.isPassive) AppColors.Muted else AppColors.Teal,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (feature.description.isNotBlank()) {
                                    val singleLine = feature.description.replace(Regex("\\s+"), " ").trim()
                                    val preview = if (singleLine.length > 60) {
                                        singleLine.take(60).trimEnd() + "..."
                                    } else {
                                        singleLine
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        Text(
                                            text = preview,
                                            color = AppColors.Muted,
                                            fontSize = 12.sp,
                                            fontStyle = FontStyle.Italic,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Mostra tutto",
                                            color = AppColors.Teal,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable { inspectFeature = feature }
                                                .padding(start = 8.dp)
                                        )
                                    }
                                }

                                if (!feature.isPassive && maxUses > 0) {
                                    Spacer(Modifier.height(8.dp))
                                    val dots = buildString {
                                        repeat(maxUses) { u ->
                                            append(if (u < used) "● " else "○ ")
                                        }
                                    }.trim()
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = dots,
                                            color = AppColors.Gold,
                                            fontSize = 16.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StepIconButton("−", AppColors.Muted, size = 32.dp, onClick = {
                                            val copy = sheet.features.toMutableList()
                                            copy[idx] = feature.copy(used = maxOf(0, used - 1))
                                            onUpdateSheet(sheet.copy(features = copy))
                                        })
                                        Spacer(Modifier.width(6.dp))
                                        StepIconButton("+", AppColors.Teal, size = 32.dp, onClick = {
                                            val copy = sheet.features.toMutableList()
                                            copy[idx] = feature.copy(used = minOf(maxUses, used + 1))
                                            onUpdateSheet(sheet.copy(features = copy))
                                        })
                                    }
                                }
                            }
                        }
                    }
                }
                SmallActionButton(
                    label = "+ AGGIUNGI",
                    color = if (catIdx == 0) AppColors.Gold else AppColors.Teal,
                    onClick = { editingFeature = -1 to FeatureItem(category = categoryName) },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )
            }
        }
        block
    }

    AdaptiveMasonryColumns(
        maxDesktopColumns = 3,
        blocks = categoryBlocks
    )

    editingFeature?.let { (index, feature) ->
        FeatureFormDialog(
            initialFeature = feature,
            isNew = index < 0,
            onDismiss = { editingFeature = null },
            onSave = { saved ->
                val list = sheet.features.toMutableList()
                if (index < 0) list.add(saved) else list[index] = saved
                onUpdateSheet(sheet.copy(features = list))
                editingFeature = null
            }
        )
    }

    inspectFeature?.let { feature ->
        val maxUses = CharacterRules.featureMaxUses(sheet, feature)
        val meta = buildList {
            add("Categoria" to feature.category)
            if (feature.isPassive) {
                add("Tipo" to "Capacità passiva")
            } else {
                add("Ricarica" to feature.recharge)
                add(
                    "Utilizzi" to if (maxUses <= 0) "Illimitati"
                    else "${maxUses - feature.used.coerceIn(0, maxUses)} / $maxUses"
                )
            }
        }
        DetailsOverlayDialog(
            title = feature.name,
            subtitle = feature.category,
            metadata = meta,
            description = feature.description,
            onDismiss = { inspectFeature = null }
        )
    }
}

@Composable
private fun FeatureFormDialog(
    initialFeature: FeatureItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (FeatureItem) -> Unit
) {
    var name by remember { mutableStateOf(initialFeature.name) }
    var catIdx by remember {
        mutableIntStateOf(DnDConstants.FEATURE_CATEGORIES.indexOf(initialFeature.category).coerceAtLeast(0))
    }
    var isPassive by remember { mutableStateOf(initialFeature.isPassive) }
    var unlimitedUses by remember { mutableStateOf(initialFeature.unlimitedUses) }
    var baseUses by remember { mutableIntStateOf(maxOf(1, initialFeature.baseUses)) }
    var scalingIdx by remember {
        mutableIntStateOf(DnDConstants.FEATURE_USE_SCALING_KEYS.indexOf(initialFeature.useScaling).coerceAtLeast(0))
    }
    var rechargeIdx by remember {
        mutableIntStateOf(DnDConstants.ABILITY_RECHARGES.indexOf(initialFeature.recharge).coerceAtLeast(0))
    }
    var description by remember { mutableStateOf(initialFeature.description) }

    FormDialog(
        title = if (isNew) "Nuova capacità" else "Modifica capacità",
        onDismiss = onDismiss,
        onSave = {
            onSave(
                initialFeature.copy(
                    id = initialFeature.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Capacità" },
                    category = DnDConstants.FEATURE_CATEGORIES[catIdx],
                    isPassive = isPassive,
                    unlimitedUses = isPassive || unlimitedUses,
                    baseUses = maxOf(0, baseUses),
                    useScaling = DnDConstants.FEATURE_USE_SCALING_KEYS[scalingIdx],
                    recharge = DnDConstants.ABILITY_RECHARGES[rechargeIdx],
                    description = description.trim()
                )
            )
        }
    ) {
        AppTextField("Nome capacità", name, { name = it })
        DropdownSelector("Categoria", DnDConstants.FEATURE_CATEGORIES, catIdx, { catIdx = it })
        AppCheckRow("Capacità passiva (nessun utilizzo o ricarica)", isPassive, { isPassive = it })

        if (!isPassive) {
            AppCheckRow("Utilizzi illimitati", unlimitedUses, { unlimitedUses = it })
            if (!unlimitedUses) {
                AppIntField("Numero base utilizzi", baseUses, { baseUses = it })
                DropdownSelector(
                    label = "Bonus aggiuntivo agli utilizzi",
                    options = DnDConstants.FEATURE_USE_SCALING_LABELS,
                    selectedIndex = scalingIdx,
                    onSelect = { scalingIdx = it }
                )
            }
            DropdownSelector(
                label = "Ricarica",
                options = DnDConstants.ABILITY_RECHARGES,
                selectedIndex = rechargeIdx,
                onSelect = { rechargeIdx = it }
            )
        }

        AppTextField("Descrizione", description, { description = it }, singleLine = false, minLines = 3)
    }
}
