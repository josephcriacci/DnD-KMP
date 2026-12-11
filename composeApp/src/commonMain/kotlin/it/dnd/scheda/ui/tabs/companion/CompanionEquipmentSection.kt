package it.dnd.scheda.ui.tabs.companion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.CompanionSheet
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.EquipmentItem
import it.dnd.scheda.domain.model.WeightUnit
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.CompanionRules
import it.dnd.scheda.domain.rules.sortedEquipmentIndicesWhere
import it.dnd.scheda.ui.components.DetailsOverlayDialog
import it.dnd.scheda.ui.components.ItemOptionsMenu
import it.dnd.scheda.ui.components.SectionCard
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.tabs.equipment.EquipmentFormDialog
import it.dnd.scheda.ui.theme.AppColors
import java.util.Locale
import java.util.UUID

@Composable
internal fun CompanionEquipmentSection(
    companion: CompanionSheet,
    distanceUnit: DistanceUnit,
    weightUnit: WeightUnit,
    onUpdateCompanion: (CompanionSheet) -> Unit
) {
    val currentCompanion by rememberUpdatedState(companion)
    val currentOnUpdateCompanion by rememberUpdatedState(onUpdateCompanion)

    var selectedTabIdx by remember(companion.id) { mutableIntStateOf(0) }
    var editingEquipment by remember(companion.id) { mutableStateOf<Pair<Int, EquipmentItem>?>(null) }
    var inspectEquipment by remember(companion.id) { mutableStateOf<EquipmentItem?>(null) }

    val tabLabels = listOf("Armi", "Difesa", "Consum.", "Misc")
    val tabAccents = listOf(AppColors.Teal, AppColors.Gold, AppColors.Teal, AppColors.Muted)
    val activeAccent = tabAccents[selectedTabIdx]

    val filteredIndices = remember(companion.equipment, selectedTabIdx) {
        companion.equipment.sortedEquipmentIndicesWhere { item ->
            when (selectedTabIdx) {
                0 -> item.type == "Arma"
                1 -> CharacterRules.isDefensiveType(item.type)
                2 -> item.type == "Consumabile"
                else -> item.type != "Arma" &&
                    !CharacterRules.isDefensiveType(item.type) &&
                    item.type != "Consumabile"
            }
        }
    }

    fun updateItem(index: Int, item: EquipmentItem, transform: (EquipmentItem) -> EquipmentItem) {
        val list = currentCompanion.equipment.toMutableList()
        val targetIdx = if (item.id.isNotBlank()) {
            list.indexOfFirst { it.id == item.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list[targetIdx] = transform(list[targetIdx])
            currentOnUpdateCompanion(currentCompanion.copy(equipment = list))
        }
    }

    fun deleteItem(index: Int, item: EquipmentItem) {
        val list = currentCompanion.equipment.toMutableList()
        val targetIdx = if (item.id.isNotBlank()) {
            list.indexOfFirst { it.id == item.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list.removeAt(targetIdx)
            currentOnUpdateCompanion(currentCompanion.copy(equipment = list))
        }
    }

    fun saveEquipment(index: Int, savedItem: EquipmentItem) {
        val normalized = savedItem.copy(id = savedItem.id.ifBlank { UUID.randomUUID().toString() })
        val list = currentCompanion.equipment.toMutableList()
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
        currentOnUpdateCompanion(currentCompanion.copy(equipment = list))
    }

    SectionCard(
        title = "EQUIPAGGIAMENTO",
        icon = "⚔",
        accent = activeAccent
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            tabLabels.forEachIndexed { idx, label ->
                val isSelected = idx == selectedTabIdx
                val btnAccent = tabAccents[idx]

                Surface(
                    onClick = { selectedTabIdx = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) btnAccent else Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = label.uppercase(Locale.ITALIAN),
                            color = if (isSelected) btnAccent else AppColors.Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Text(
            text = "Peso totale equipaggiamento: ${weightUnit.format(CompanionRules.totalEquipmentWeight(companion))}",
            color = AppColors.Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (filteredIndices.isEmpty()) {
            val emptyLabel = when (selectedTabIdx) {
                0 -> "Nessuna arma"
                1 -> "Nessuna armatura o scudo"
                2 -> "Nessun consumabile"
                else -> "Nessun oggetto misc"
            }
            Text(
                text = emptyLabel,
                color = AppColors.Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                val columns = if (maxWidth >= 560.dp) 2 else 1
                val rows = filteredIndices.chunked(columns)

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rows.forEach { rowIndices ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max)
                        ) {
                            rowIndices.forEach { idx ->
                                val item = companion.equipment[idx]
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    key(item.id.ifBlank { "comp_equip_$idx" }) {
                                        CompanionEquipmentCardRow(
                                            companion = companion,
                                            item = item,
                                            distanceUnit = distanceUnit,
                                            weightUnit = weightUnit,
                                            modifier = Modifier.fillMaxHeight(),
                                            onToggleEquip = {
                                                updateItem(idx, item) { it.copy(equipped = !it.equipped) }
                                            },
                                            onUseConsumable = {
                                                updateItem(idx, item) { CharacterRules.useConsumable(it) }
                                            },
                                            onEdit = { editingEquipment = idx to item },
                                            onDelete = { deleteItem(idx, item) },
                                            onInspect = { inspectEquipment = item }
                                        )
                                    }
                                }
                            }
                            repeat(columns - rowIndices.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        val addLabel = when (selectedTabIdx) {
            0 -> "+ AGGIUNGI ARMA"
            1 -> "+ AGGIUNGI ARMATURA O SCUDO"
            2 -> "+ AGGIUNGI CONSUMABILE"
            else -> "+ AGGIUNGI MISC"
        }

        SmallActionButton(
            label = addLabel,
            color = activeAccent,
            onClick = {
                editingEquipment = -1 to when (selectedTabIdx) {
                    0 -> EquipmentItem(type = "Arma", category = "Semplice")
                    1 -> EquipmentItem(
                        type = "Armatura",
                        category = "Leggera",
                        armorBase = 11,
                        maxDexBonus = -1
                    )
                    2 -> EquipmentItem(type = "Consumabile", quantity = 1, usesPerUnit = 1)
                    else -> EquipmentItem(type = "Altro", quantity = 1)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            height = 42.dp
        )
    }

    editingEquipment?.let { (index, item) ->
        EquipmentFormDialog(
            initialItem = item,
            distanceUnit = distanceUnit,
            weightUnit = weightUnit,
            isNew = index < 0,
            onDismiss = { editingEquipment = null },
            onSave = { savedItem ->
                saveEquipment(index, savedItem)
                selectedTabIdx = when {
                    savedItem.type == "Arma" -> 0
                    CharacterRules.isDefensiveType(savedItem.type) -> 1
                    savedItem.type == "Consumabile" -> 2
                    else -> 3
                }
                editingEquipment = null
            }
        )
    }

    inspectEquipment?.let { item ->
        val meta = buildList {
            add("Tipo" to item.type)
            if (item.weight > 0) add("Peso" to weightUnit.format(item.weight))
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
private fun CompanionEquipmentCardRow(
    companion: CompanionSheet,
    item: EquipmentItem,
    distanceUnit: DistanceUnit,
    weightUnit: WeightUnit,
    modifier: Modifier = Modifier,
    onToggleEquip: () -> Unit,
    onUseConsumable: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit
) {
    val isWeapon = item.type == "Arma"
    val isArmorOrShield = CharacterRules.isDefensiveType(item.type)
    val isEquippable = isWeapon || isArmorOrShield
    val isConsumable = item.type == "Consumabile"
    val cardBg = if (isEquippable && item.equipped) AppColors.CardEquipped else AppColors.CardLight

    Column(
        modifier = modifier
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
            if (isEquippable) {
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

        CompanionEquipmentCardMetadata(companion, item, distanceUnit, weightUnit, isArmorOrShield, isConsumable)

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
private fun CompanionEquipmentCardMetadata(
    companion: CompanionSheet,
    item: EquipmentItem,
    distanceUnit: DistanceUnit,
    weightUnit: WeightUnit,
    isArmorOrShield: Boolean,
    isConsumable: Boolean
) {
    val formattedWeight = weightUnit.format(maxOf(0, item.weight))
    when {
        item.type == "Arma" || isArmorOrShield -> {
            Text(
                text = CompanionRules.equipmentSummary(companion, item, distanceUnit),
                color = AppColors.Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            val prof = if (item.type == "Arma") {
                CompanionRules.isWeaponProficient(companion, item)
            } else {
                CompanionRules.isArmorProficient(companion, item)
            }
            Text(
                text = "Competenza: ${if (prof) "★ Sì" else "No"}",
                color = if (prof) AppColors.Gold else AppColors.Muted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                text = "PESO: $formattedWeight",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        isConsumable -> {
            Text(
                text = "Istanze: ${maxOf(0, item.quantity)}  ·  Usi/istanza: ${maxOf(1, item.usesPerUnit)}  ·  Peso: $formattedWeight",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        else -> {
            Text(
                text = "Peso: $formattedWeight  ·  Quantità: ${maxOf(0, item.quantity)}",
                color = AppColors.Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
