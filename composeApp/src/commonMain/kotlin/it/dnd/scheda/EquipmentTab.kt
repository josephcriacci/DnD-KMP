package it.dnd.scheda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

// ==================== HELPER DI DOMINIO ====================

private fun CharacterSheet.coinAmount(key: String): Int = when (key) {
    "bronze" -> bronze
    "silver" -> silver
    "electrum" -> electrum
    "gold" -> gold
    else -> platinum
}

private fun CharacterSheet.withCoin(key: String, amount: Int): CharacterSheet {
    val clamped = maxOf(0, amount)
    return when (key) {
        "bronze" -> copy(bronze = clamped)
        "silver" -> copy(silver = clamped)
        "electrum" -> copy(electrum = clamped)
        "gold" -> copy(gold = clamped)
        else -> copy(platinum = clamped)
    }
}

internal fun <T> List<T>.sortedIndicesWhere(
    nameSelector: (T) -> String,
    predicate: (T) -> Boolean
): List<Int> {
    val matching = indices.filter { predicate(this[it]) }
    return CharacterRules.sortByItalianName(matching.map { nameSelector(this[it]) })
        .map { matching[it] }
}

// ==================== TAB EQUIPAGGIAMENTO ====================

@Composable
fun EquipmentTabContent(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    val currentSheet by rememberUpdatedState(sheet)
    val currentOnUpdateSheet by rememberUpdatedState(onUpdateSheet)

    var editingEquipment by remember { mutableStateOf<Pair<Int, EquipmentItem>?>(null) }
    var inspectEquipment by remember { mutableStateOf<EquipmentItem?>(null) }
    var editingCoinKey by remember { mutableStateOf<String?>(null) }

    val sortedWeapons = remember(sheet.equipment) {
        sheet.equipment.sortedIndicesWhere({ it.name }) { it.type == "Arma" }
    }
    val sortedDefense = remember(sheet.equipment) {
        sheet.equipment.sortedIndicesWhere({ it.name }) { CharacterRules.isDefensiveType(it.type) }
    }
    val sortedConsumables = remember(sheet.equipment) {
        sheet.equipment.sortedIndicesWhere({ it.name }) { it.type == "Consumabile" }
    }
    val sortedMisc = remember(sheet.equipment) {
        sheet.equipment.sortedIndicesWhere({ it.name }) {
            it.type != "Arma" && !CharacterRules.isDefensiveType(it.type) && it.type != "Consumabile"
        }
    }

    fun updateItem(index: Int, item: EquipmentItem, transform: (EquipmentItem) -> EquipmentItem) {
        val list = currentSheet.equipment.toMutableList()
        val targetIdx = if (item.id.isNotBlank()) {
            list.indexOfFirst { it.id == item.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list[targetIdx] = transform(list[targetIdx])
            currentOnUpdateSheet(currentSheet.copy(equipment = list))
        }
    }

    fun deleteItem(index: Int, item: EquipmentItem) {
        val list = currentSheet.equipment.toMutableList()
        val targetIdx = if (item.id.isNotBlank()) {
            list.indexOfFirst { it.id == item.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list.removeAt(targetIdx)
            currentOnUpdateSheet(currentSheet.copy(equipment = list))
        }
    }

    fun saveEquipment(index: Int, savedItem: EquipmentItem) {
        val normalized = savedItem.copy(id = savedItem.id.ifBlank { UUID.randomUUID().toString() })
        val list = currentSheet.equipment.toMutableList()
        if (index < 0) {
            list.add(normalized)
        } else {
            val targetIdx = if (normalized.id.isNotBlank()) {
                list.indexOfFirst { it.id == normalized.id }.takeIf { it >= 0 } ?: index
            } else {
                index
            }
            if (targetIdx in list.indices) {
                list[targetIdx] = normalized
            }
        }
        currentOnUpdateSheet(currentSheet.copy(equipment = list))
    }

    AdaptiveMasonryColumns(
        maxDesktopColumns = 3,
        blocks = listOf(
            // COLONNA 1: Monete + Consumabili
            {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CoinsSectionCard(
                        sheet = sheet,
                        onUpdateCoin = { key, value ->
                            currentOnUpdateSheet(currentSheet.withCoin(key, value))
                        },
                        onEditCoin = { editingCoinKey = it }
                    )
                    EquipmentCategorySection(
                        title = "CONSUMABILI",
                        icon = "⚗",
                        accent = AppColors.Teal,
                        addLabel = "+ AGGIUNGI CONSUMABILE",
                        indices = sortedConsumables,
                        sheet = sheet,
                        distanceUnit = distanceUnit,
                        onUseConsumable = { idx, item ->
                            updateItem(idx, item) { CharacterRules.useConsumable(it) }
                        },
                        onEdit = { idx, item -> editingEquipment = idx to item },
                        onDelete = ::deleteItem,
                        onInspect = { inspectEquipment = it },
                        onAdd = { editingEquipment = -1 to EquipmentItem(type = "Consumabile", quantity = 1, usesPerUnit = 1) }
                    )
                }
            },
            // COLONNA 2: Armi + Armature e Scudi
            {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EquipmentCategorySection(
                        title = "ARMI",
                        icon = "⚔",
                        accent = AppColors.Teal,
                        addLabel = "+ AGGIUNGI ARMA",
                        indices = sortedWeapons,
                        sheet = sheet,
                        distanceUnit = distanceUnit,
                        onEdit = { idx, item -> editingEquipment = idx to item },
                        onDelete = ::deleteItem,
                        onInspect = { inspectEquipment = it },
                        onAdd = { editingEquipment = -1 to EquipmentItem(type = "Arma", category = "Semplice") }
                    )
                    EquipmentCategorySection(
                        title = "ARMATURE E SCUDI",
                        icon = "⛨",
                        accent = AppColors.Gold,
                        addLabel = "+ AGGIUNGI ARMATURA O SCUDO",
                        indices = sortedDefense,
                        sheet = sheet,
                        distanceUnit = distanceUnit,
                        onToggleEquip = { idx, item ->
                            updateItem(idx, item) { it.copy(equipped = !it.equipped) }
                        },
                        onEdit = { idx, item -> editingEquipment = idx to item },
                        onDelete = ::deleteItem,
                        onInspect = { inspectEquipment = it },
                        onAdd = {
                            editingEquipment = -1 to EquipmentItem(
                                type = "Armatura",
                                category = "Leggera",
                                armorBase = 11,
                                maxDexBonus = -1
                            )
                        }
                    )
                }
            },
            // COLONNA 3: Misc
            {
                EquipmentCategorySection(
                    title = "MISC",
                    icon = "◇",
                    accent = AppColors.Muted,
                    addLabel = "+ AGGIUNGI MISC",
                    indices = sortedMisc,
                    sheet = sheet,
                    distanceUnit = distanceUnit,
                    headerContent = {
                        Text(
                            text = "Peso totale equipaggiamento: ${CharacterRules.totalEquipmentWeight(sheet)} lb",
                            color = AppColors.Muted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    },
                    onEdit = { idx, item -> editingEquipment = idx to item },
                    onDelete = ::deleteItem,
                    onInspect = { inspectEquipment = it },
                    onAdd = { editingEquipment = -1 to EquipmentItem(type = "Altro", quantity = 1) }
                )
            }
        )
    )

    EquipmentTabDialogs(
        sheet = sheet,
        distanceUnit = distanceUnit,
        editingCoinKey = editingCoinKey,
        editingEquipment = editingEquipment,
        inspectEquipment = inspectEquipment,
        onDismissCoin = { editingCoinKey = null },
        onConfirmCoin = { key, value ->
            currentOnUpdateSheet(currentSheet.withCoin(key, value))
            editingCoinKey = null
        },
        onDismissEquipment = { editingEquipment = null },
        onSaveEquipment = { index, savedItem ->
            saveEquipment(index, savedItem)
            editingEquipment = null
        },
        onDismissInspect = { inspectEquipment = null }
    )
}

@Composable
private fun CoinsSectionCard(
    sheet: CharacterSheet,
    onUpdateCoin: (String, Int) -> Unit,
    onEditCoin: (String) -> Unit
) {
    SectionCard(title = "MONETE", icon = "◉", accent = AppColors.Gold) {
        DnDConstants.COIN_KEYS.forEachIndexed { idx, key ->
            val currentAmount = sheet.coinAmount(key)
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
                StepIconButton("−", AppColors.Muted, onClick = { onUpdateCoin(key, currentAmount - 1) })
                Text(
                    text = currentAmount.toString(),
                    color = AppColors.Teal,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(min = 56.dp)
                        .clickable { onEditCoin(key) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                StepIconButton("+", AppColors.Teal, onClick = { onUpdateCoin(key, currentAmount + 1) })
            }
            if (idx < DnDConstants.COIN_KEYS.lastIndex) {
                HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

@Composable
private fun EquipmentCategorySection(
    title: String,
    icon: String,
    accent: Color,
    addLabel: String,
    indices: List<Int>,
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    headerContent: (@Composable () -> Unit)? = null,
    onToggleEquip: (Int, EquipmentItem) -> Unit = { _, _ -> },
    onUseConsumable: (Int, EquipmentItem) -> Unit = { _, _ -> },
    onEdit: (Int, EquipmentItem) -> Unit,
    onDelete: (Int, EquipmentItem) -> Unit,
    onInspect: (EquipmentItem) -> Unit,
    onAdd: () -> Unit
) {
    SectionCard(title = title, icon = icon, accent = accent) {
        headerContent?.invoke()
        if (indices.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                indices.forEach { idx ->
                    val item = sheet.equipment[idx]
                    key(item.id.ifBlank { "equip_$idx" }) {
                        EquipmentCardRow(
                            sheet = sheet,
                            item = item,
                            distanceUnit = distanceUnit,
                            onToggleEquip = { onToggleEquip(idx, item) },
                            onUseConsumable = { onUseConsumable(idx, item) },
                            onEdit = { onEdit(idx, item) },
                            onDelete = { onDelete(idx, item) },
                            onInspect = { onInspect(item) }
                        )
                    }
                }
            }
        }
        SmallActionButton(
            label = addLabel,
            color = accent,
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            height = 44.dp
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
                    Box(contentAlignment = Alignment.Center) { Text("✓", fontSize = 15.sp) }
                }
                Spacer(Modifier.width(4.dp))
            }
            ItemOptionsMenu(onEdit = onEdit, onDelete = onDelete)
        }

        EquipmentCardMetadata(sheet, item, distanceUnit, isArmorOrShield, isConsumable)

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
private fun EquipmentCardMetadata(
    sheet: CharacterSheet,
    item: EquipmentItem,
    distanceUnit: DistanceUnit,
    isArmorOrShield: Boolean,
    isConsumable: Boolean
) {
    when {
        item.type == "Arma" || isArmorOrShield -> {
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
        }
        isConsumable -> {
            Text(
                text = "Istanze: ${maxOf(0, item.quantity)}  ·  Usi/istanza: ${maxOf(1, item.usesPerUnit)}  ·  Peso: ${maxOf(0, item.weight)} lb",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        else -> {
            Text(
                text = "Peso: ${maxOf(0, item.weight)} lb  ·  Quantità: ${maxOf(0, item.quantity)}",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun EquipmentTabDialogs(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    editingCoinKey: String?,
    editingEquipment: Pair<Int, EquipmentItem>?,
    inspectEquipment: EquipmentItem?,
    onDismissCoin: () -> Unit,
    onConfirmCoin: (String, Int) -> Unit,
    onDismissEquipment: () -> Unit,
    onSaveEquipment: (Int, EquipmentItem) -> Unit,
    onDismissInspect: () -> Unit
) {
    editingCoinKey?.let { key ->
        val idx = DnDConstants.COIN_KEYS.indexOf(key).coerceAtLeast(0)
        CoinTransactionDialog(
            title = DnDConstants.COIN_NAMES[idx],
            currentAmount = sheet.coinAmount(key),
            max = 1_000_000,
            onDismiss = onDismissCoin,
            onConfirm = { newValue -> onConfirmCoin(key, newValue) }
        )
    }

    editingEquipment?.let { (index, item) ->
        EquipmentFormDialog(
            initialItem = item,
            distanceUnit = distanceUnit,
            isNew = index < 0,
            onDismiss = onDismissEquipment,
            onSave = { onSaveEquipment(index, it) }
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
            onDismiss = onDismissInspect
        )
    }
}

@Composable
private fun CoinTransactionDialog(
    title: String,
    currentAmount: Int,
    max: Int = 1_000_000,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var quantityText by remember(title, currentAmount) { mutableStateOf("1") }
    val parsedAmount = quantityText.toIntOrNull()?.coerceIn(0, max)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = title,
                color = AppColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Attuali: $currentAmount",
                    color = AppColors.Muted,
                    fontSize = 14.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quantità",
                        color = AppColors.Muted,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { raw ->
                            quantityText = raw.filter { it.isDigit() }.take(7)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AppColors.CardLight,
                            unfocusedContainerColor = AppColors.CardLight,
                            focusedBorderColor = AppColors.Teal,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = AppColors.Text,
                            unfocusedTextColor = AppColors.Text,
                            cursorColor = AppColors.Teal
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SmallActionButton(
                        label = "SPENDI (−)",
                        color = AppColors.RedAccent,
                        enabled = (parsedAmount ?: 0) > 0,
                        onClick = {
                            val delta = parsedAmount ?: return@SmallActionButton
                            onConfirm((currentAmount - delta).coerceIn(0, max))
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp
                    )
                    SmallActionButton(
                        label = "GUADAGNA (+)",
                        color = AppColors.Teal,
                        enabled = (parsedAmount ?: 0) > 0,
                        onClick = {
                            val delta = parsedAmount ?: return@SmallActionButton
                            onConfirm((currentAmount + delta).coerceIn(0, max))
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp
                    )
                }

                SmallActionButton(
                    label = "IMPOSTA",
                    color = AppColors.Gold,
                    enabled = parsedAmount != null,
                    onClick = {
                        val target = parsedAmount ?: return@SmallActionButton
                        onConfirm(target.coerceIn(0, max))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "CHIUDI",
                    color = AppColors.Muted,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}