package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import java.util.UUID

private val CenteredTagTextStyle = TextStyle(
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

// ==================== TAB INCANTESIMI ====================

@Composable
fun SpellsTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    if (!sheet.isSpellcaster) {
        NotASpellcasterCard()
        return
    }

    val currentSheet by rememberUpdatedState(sheet)
    val currentOnUpdateSheet by rememberUpdatedState(onUpdateSheet)

    var editingSpell by remember { mutableStateOf<Pair<Int, SpellItem>?>(null) }
    var inspectSpell by remember { mutableStateOf<SpellItem?>(null) }

    val sortedIndicesByLevel = remember(sheet.spells) {
        (0..9).associateWith { lvl ->
            val baseSorted = sheet.spells.sortedIndicesWhere({ it.name }) { it.level == lvl }
            val (preparedOrKnown, unprepared) = baseSorted.partition { idx ->
                val spell = sheet.spells[idx]
                if (spell.level == 0) spell.cantripKnown else spell.prepared
            }
            preparedOrKnown + unprepared
        }.filterValues { it.isNotEmpty() }
    }

    fun deleteSpell(index: Int, spell: SpellItem) {
        val list = currentSheet.spells.toMutableList()
        val targetIdx = if (spell.id.isNotBlank()) {
            list.indexOfFirst { it.id == spell.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list.removeAt(targetIdx)
            currentOnUpdateSheet(currentSheet.copy(spells = list))
        }
    }

    fun saveSpell(index: Int, saved: SpellItem) {
        val normalized = saved.copy(id = saved.id.ifBlank { UUID.randomUUID().toString() })
        val list = currentSheet.spells.toMutableList()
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
        currentOnUpdateSheet(currentSheet.copy(spells = list))
    }

    val statsBlock: @Composable () -> Unit = {
        SpellStatsCard(sheet = sheet)
    }

    val slotsBlock: @Composable () -> Unit = {
        SpellSlotsCard(
            slots = sheet.slots,
            onSaveAllSlots = { nextSlots ->
                currentOnUpdateSheet(currentSheet.copy(slots = nextSlots))
            },
            onUpdateSlot = { level, updatedSlot ->
                val next = currentSheet.slots.toMutableMap().apply {
                    put(level.toString(), updatedSlot)
                }
                currentOnUpdateSheet(currentSheet.copy(slots = next))
            }
        )
    }

    val spellbookBlock: @Composable () -> Unit = {
        SpellbookCard(
            sheet = sheet,
            sortedIndicesByLevel = sortedIndicesByLevel,
            onUpdateSheet = { currentOnUpdateSheet(it) },
            onAddSpell = { editingSpell = -1 to SpellItem() },
            onEditSpell = { idx, spell -> editingSpell = idx to spell },
            onDeleteSpell = ::deleteSpell,
            onInspectSpell = { inspectSpell = it }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isPhone = maxWidth < 720.dp

        if (isPhone) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                statsBlock()
                slotsBlock()
                spellbookBlock()
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(0.38f)
                ) {
                    statsBlock()
                    slotsBlock()
                }
                Box(modifier = Modifier.weight(0.62f)) {
                    spellbookBlock()
                }
            }
        }
    }

    editingSpell?.let { (index, spell) ->
        SpellFormDialog(
            initialSpell = spell,
            isNew = index < 0,
            onDismiss = { editingSpell = null },
            onSave = { saved ->
                saveSpell(index, saved)
                editingSpell = null
            }
        )
    }

    inspectSpell?.let { spell ->
        SpellDetailsDialog(spell = spell, onDismiss = { inspectSpell = null })
    }
}

// ==================== SEZIONI PRINCIPALI ====================

@Composable
private fun NotASpellcasterCard() {
    SectionCard(title = "INCANTESIMI", icon = "✧", accent = AppColors.Teal) {
        Text(
            text = "Questo personaggio non è impostato come incantatore.\nAttiva \"Incantatore di incantesimi\" da Modifica personaggio per gestire slot, trucchetti e grimorio.",
            color = AppColors.Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun SpellStatsCard(sheet: CharacterSheet) {
    val abilityKey = sheet.castingAbility.ifBlank { "int" }
    val abilityMod = CharacterRules.modifier(sheet.stats[abilityKey] ?: 10)
    val spellDc = 8 + sheet.proficiency + abilityMod
    val spellAtk = sheet.proficiency + abilityMod

    SectionCard(title = "STATISTICHE INCANTESIMI", icon = "✧", accent = AppColors.Teal) {
        Text(
            text = "Caratteristica: ${CharacterRules.abilityName(abilityKey)}\n" +
                "Tiro per colpire: ${CharacterRules.formatModifier(spellAtk)}\n" +
                "CD: $spellDc",
            color = AppColors.Text,
            fontSize = 14.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun SpellSlotsCard(
    slots: Map<String, SpellSlot>,
    onSaveAllSlots: (Map<String, SpellSlot>) -> Unit,
    onUpdateSlot: (level: Int, updated: SpellSlot) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var tempMaxSlots by remember {
        mutableStateOf((1..9).associateWith { maxOf(0, slots[it.toString()]?.max ?: 0) })
    }

    SectionCard(
        title = "SLOT INCANTESIMO",
        icon = "✧",
        accent = AppColors.Gold,
        actionLabel = if (isEditing) "SALVA" else "MODIFICA",
        actionColor = if (isEditing) AppColors.Teal else AppColors.Gold,
        onAction = {
            if (!isEditing) {
                tempMaxSlots = (1..9).associateWith { maxOf(0, slots[it.toString()]?.max ?: 0) }
                isEditing = true
            } else {
                val nextSlots = (1..9).associate { lvl ->
                    val newMax = (tempMaxSlots[lvl] ?: 0).coerceIn(0, 99)
                    val oldUsed = slots[lvl.toString()]?.used ?: 0
                    lvl.toString() to SpellSlot(max = newMax, used = oldUsed.coerceIn(0, newMax))
                }
                onSaveAllSlots(nextSlots)
                isEditing = false
            }
        }
    ) {
        Text(
            text = if (isEditing) {
                "Imposta il numero massimo di slot per ciascun livello."
            } else {
                "Tocca − per usare uno slot e + per ripristinarlo."
            },
            color = AppColors.Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        for (row in 0 until 3) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (row < 2) 8.dp else 0.dp)
            ) {
                for (col in 0 until 3) {
                    val lvl = row * 3 + col + 1
                    val slot = slots[lvl.toString()] ?: SpellSlot()
                    val tempMax = tempMaxSlots[lvl] ?: maxOf(0, slot.max)

                    SpellSlotCell(
                        level = lvl,
                        slot = slot,
                        isEditing = isEditing,
                        tempMax = tempMax,
                        onChangeTempMax = { newMax ->
                            tempMaxSlots = tempMaxSlots.toMutableMap().apply {
                                put(lvl, newMax.coerceIn(0, 99))
                            }
                        },
                        onUpdate = { onUpdateSlot(lvl, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpellSlotCell(
    level: Int,
    slot: SpellSlot,
    isEditing: Boolean,
    tempMax: Int,
    onChangeTempMax: (Int) -> Unit,
    onUpdate: (SpellSlot) -> Unit,
    modifier: Modifier = Modifier
) {
    val max = maxOf(0, slot.max)
    val used = slot.used.coerceIn(0, max)
    val remaining = max - used

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .background(
                color = if (isEditing) AppColors.CardEquipped else AppColors.CardLight,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Text(
            text = if (isEditing) tempMax.toString() else remaining.toString(),
            color = if (isEditing) AppColors.Gold else AppColors.Teal,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isEditing) "Max ${level}° liv." else "${level}° livello",
            color = AppColors.Muted,
            fontSize = 10.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isEditing) {
                SlotStepButton(
                    symbol = "−",
                    color = AppColors.Muted,
                    onClick = { if (tempMax > 0) onChangeTempMax(tempMax - 1) },
                    modifier = Modifier.weight(1f)
                )
                SlotStepButton(
                    symbol = "+",
                    color = AppColors.Gold,
                    onClick = { if (tempMax < 99) onChangeTempMax(tempMax + 1) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                SlotStepButton(
                    symbol = "−",
                    color = AppColors.Muted,
                    onClick = { if (max > 0 && used < max) onUpdate(SpellSlot(max = max, used = used + 1)) },
                    modifier = Modifier.weight(1f)
                )
                SlotStepButton(
                    symbol = "+",
                    color = AppColors.Teal,
                    onClick = { if (max > 0 && used > 0) onUpdate(SpellSlot(max = max, used = used - 1)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SlotStepButton(
    symbol: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = AppColors.Card,
        modifier = modifier.height(28.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = symbol,
                color = color,
                fontSize = 14.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = CenteredTagTextStyle
            )
        }
    }
}

@Composable
private fun SpellbookCard(
    sheet: CharacterSheet,
    sortedIndicesByLevel: Map<Int, List<Int>>,
    onUpdateSheet: (CharacterSheet) -> Unit,
    onAddSpell: () -> Unit,
    onEditSpell: (Int, SpellItem) -> Unit,
    onDeleteSpell: (Int, SpellItem) -> Unit,
    onInspectSpell: (SpellItem) -> Unit
) {
    val availableLevels = remember(sortedIndicesByLevel) {
        sortedIndicesByLevel.keys.sorted()
    }

    var selectedLevels by remember(sheet.id) { mutableStateOf(availableLevels.toSet()) }
    var knownLevelsSnapshot by remember(sheet.id) { mutableStateOf(availableLevels.toSet()) }

    LaunchedEffect(availableLevels) {
        val currentSet = availableLevels.toSet()
        val newlyAdded = currentSet - knownLevelsSnapshot
        selectedLevels = (selectedLevels intersect currentSet) + newlyAdded
        knownLevelsSnapshot = currentSet
    }

    var isEditingPrepared by remember { mutableStateOf(false) }
    var tempCantripLimit by remember { mutableIntStateOf(sheet.cantripLimit.coerceIn(0, 99)) }
    var tempPreparedLimit by remember { mutableIntStateOf(sheet.preparedSpellLimit.coerceIn(0, 99)) }
    var tempSelectedIndices by remember { mutableStateOf(setOf<Int>()) }

    val currentCantripsCount = if (isEditingPrepared) {
        tempSelectedIndices.count { idx -> sheet.spells.getOrNull(idx)?.level == 0 }
    } else {
        sheet.spells.count { it.level == 0 && it.cantripKnown }
    }
    val currentPreparedCount = if (isEditingPrepared) {
        tempSelectedIndices.count { idx -> (sheet.spells.getOrNull(idx)?.level ?: 0) > 0 }
    } else {
        sheet.spells.count { it.level > 0 && it.prepared }
    }

    val displayCantripLimit = if (isEditingPrepared) tempCantripLimit else sheet.cantripLimit
    val displayPreparedLimit = if (isEditingPrepared) tempPreparedLimit else sheet.preparedSpellLimit

    val visibleLevels = remember(availableLevels, selectedLevels) {
        availableLevels.filter { it in selectedLevels }
    }

    SectionCard(
        title = "INCANTESIMI CONOSCIUTI",
        icon = "✧",
        accent = AppColors.Teal,
        actionLabel = if (isEditingPrepared) "SALVA" else "MODIFICA",
        actionColor = if (isEditingPrepared) AppColors.Gold else AppColors.Teal,
        onAction = {
            if (!isEditingPrepared) {
                tempCantripLimit = sheet.cantripLimit.coerceIn(0, 99)
                tempPreparedLimit = sheet.preparedSpellLimit.coerceIn(0, 99)
                tempSelectedIndices = sheet.spells.indices.filter { idx ->
                    val sp = sheet.spells[idx]
                    if (sp.level == 0) sp.cantripKnown else sp.prepared
                }.toSet()
                isEditingPrepared = true
            } else if (currentCantripsCount <= tempCantripLimit && currentPreparedCount <= tempPreparedLimit) {
                val updatedSpells = sheet.spells.mapIndexed { idx, sp ->
                    val sel = idx in tempSelectedIndices
                    if (sp.level == 0) sp.copy(cantripKnown = sel, prepared = false)
                    else sp.copy(prepared = sel, cantripKnown = false)
                }
                onUpdateSheet(
                    sheet.copy(
                        cantripLimit = tempCantripLimit,
                        preparedSpellLimit = tempPreparedLimit,
                        spells = updatedSpells
                    )
                )
                isEditingPrepared = false
            }
        }
    ) {
        Text(
            text = "Trucchetti: $currentCantripsCount / $displayCantripLimit  ·  Incantesimi preparati: $currentPreparedCount / $displayPreparedLimit",
            color = AppColors.Text,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (isEditingPrepared) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .background(AppColors.CardLight, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                LimitStepperRow(
                    label = "Max Trucchetti",
                    value = tempCantripLimit,
                    accent = AppColors.Teal,
                    onValueChange = { tempCantripLimit = it }
                )
                LimitStepperRow(
                    label = "Max Incantesimi preparati",
                    value = tempPreparedLimit,
                    accent = AppColors.Gold,
                    onValueChange = { tempPreparedLimit = it }
                )
            }
        }

        if (sheet.spells.isEmpty()) {
            Text(
                text = "Nessun incantesimo aggiunto.",
                color = AppColors.Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 12.dp)
            ) {
                availableLevels.forEach { lvl ->
                    val isSelected = lvl in selectedLevels
                    val count = sortedIndicesByLevel[lvl]?.size ?: 0
                    val btnAccent = if (lvl == 0) AppColors.Gold else AppColors.Teal
                    val shortLabel = DnDConstants.SPELL_LEVEL_LABELS[lvl].uppercase(Locale.ITALIAN)

                    Surface(
                        onClick = {
                            selectedLevels = if (isSelected) {
                                selectedLevels - lvl
                            } else {
                                selectedLevels + lvl
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) btnAccent else Color.Transparent
                        ),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "$shortLabel ($count)",
                                color = if (isSelected) btnAccent else AppColors.Muted,
                                fontSize = 11.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = CenteredTagTextStyle
                            )
                        }
                    }
                }
            }

            if (visibleLevels.isEmpty()) {
                Text(
                    text = "Nessun livello selezionato. Tocca uno o più pulsanti qui sopra per visualizzare gli incantesimi.",
                    color = AppColors.Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            } else {
                val showLevelHeaders = visibleLevels.size > 1

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    val columns = when {
                        maxWidth >= 980.dp -> 3
                        maxWidth >= 560.dp -> 2
                        else -> 1
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        visibleLevels.forEach { lvl ->
                            val indices = sortedIndicesByLevel[lvl].orEmpty()
                            val rows = indices.chunked(columns)

                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (showLevelHeaders) {
                                    Text(
                                        text = "${DnDConstants.SPELL_LEVEL_LABELS[lvl].uppercase(Locale.ITALIAN)} (${indices.size})",
                                        color = if (lvl == 0) AppColors.Gold else AppColors.Teal,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 2.dp)
                                    )
                                }

                                rows.forEach { rowIndices ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max)
                                    ) {
                                        rowIndices.forEach { idx ->
                                            val spell = sheet.spells[idx]
                                            val isCantrip = spell.level == 0
                                            val isSelected = if (isEditingPrepared) {
                                                idx in tempSelectedIndices
                                            } else {
                                                if (isCantrip) spell.cantripKnown else spell.prepared
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            ) {
                                                key(spell.id.ifBlank { "spell_$idx" }) {
                                                    SpellCardItem(
                                                        spell = spell,
                                                        isSelected = isSelected,
                                                        isEditingPrepared = isEditingPrepared,
                                                        modifier = Modifier.fillMaxHeight(),
                                                        onToggleChecked = { checked ->
                                                            val currentCount = if (isCantrip) currentCantripsCount else currentPreparedCount
                                                            val maxAllowed = if (isCantrip) tempCantripLimit else tempPreparedLimit
                                                            if (!checked) {
                                                                tempSelectedIndices = tempSelectedIndices - idx
                                                            } else if (currentCount < maxAllowed) {
                                                                tempSelectedIndices = tempSelectedIndices + idx
                                                            }
                                                        },
                                                        onEdit = { onEditSpell(idx, spell) },
                                                        onDelete = { onDeleteSpell(idx, spell) },
                                                        onInspect = { onInspectSpell(spell) }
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
                }
            }
        }

        if (!isEditingPrepared) {
            Spacer(Modifier.height(4.dp))
            SmallActionButton(
                label = "+ AGGIUNGI INCANTESIMO",
                color = AppColors.Teal,
                onClick = onAddSpell,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
        }
    }
}

@Composable
private fun LimitStepperRow(
    label: String,
    value: Int,
    accent: Color,
    onValueChange: (Int) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = AppColors.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
        StepIconButton("−", AppColors.Muted, size = 34.dp, onClick = {
            if (value > 0) onValueChange(value - 1)
        })
        Text(
            text = value.toString(),
            color = accent,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(44.dp)
        )
        StepIconButton("+", accent, size = 34.dp, onClick = {
            if (value < 99) onValueChange(value + 1)
        })
    }
}

@Composable
private fun SpellCardItem(
    spell: SpellItem,
    isSelected: Boolean,
    isEditingPrepared: Boolean,
    modifier: Modifier = Modifier,
    onToggleChecked: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit
) {
    val isCantrip = spell.level == 0
    val highlighted = !isEditingPrepared && isSelected

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) AppColors.CardEquipped else AppColors.CardLight,
        border = if (highlighted) BorderStroke(1.dp, AppColors.Teal) else null,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isEditingPrepared) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = onToggleChecked,
                        colors = CheckboxDefaults.colors(
                            checkedColor = AppColors.Teal,
                            uncheckedColor = AppColors.Muted,
                            checkmarkColor = AppColors.Bg
                        )
                    )
                }

                Text(
                    text = spell.name,
                    color = if (highlighted) AppColors.Teal else AppColors.Text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (spell.concentration) {
                    SpellTagBadge("C", AppColors.Gold)
                    Spacer(Modifier.width(6.dp))
                }
                if (spell.ritual) {
                    SpellTagBadge("R", AppColors.Teal)
                    Spacer(Modifier.width(6.dp))
                }

                if (!isEditingPrepared) {
                    ItemOptionsMenu(onEdit = onEdit, onDelete = onDelete)
                }
            }

            if (spell.school.isNotBlank()) {
                Text(
                    text = spell.school,
                    color = AppColors.Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            if (highlighted) {
                Text(
                    text = if (isCantrip) "★ CONOSCIUTO" else "★ PREPARATO",
                    color = AppColors.Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (spell.description.isNotBlank()) {
                Text(
                    text = "Descrizione",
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
}

@Composable
private fun SpellTagBadge(letter: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent),
        modifier = Modifier.size(24.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = letter,
                color = accent,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = CenteredTagTextStyle
            )
        }
    }
}

// ==================== DIALOGHI INCANTESIMI ====================

@Composable
private fun SpellFormDialog(
    initialSpell: SpellItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (SpellItem) -> Unit
) {
    var name by remember { mutableStateOf(initialSpell.name) }
    var levelIdx by remember { mutableIntStateOf(initialSpell.level.coerceIn(0, 9)) }
    var schoolIdx by remember {
        mutableIntStateOf(DnDConstants.SPELL_SCHOOLS.indexOf(initialSpell.school).coerceAtLeast(0))
    }
    var concentration by remember { mutableStateOf(initialSpell.concentration) }
    var ritual by remember { mutableStateOf(initialSpell.ritual) }
    var description by remember { mutableStateOf(initialSpell.description) }

    val wasSelected = if (initialSpell.level == 0) initialSpell.cantripKnown else initialSpell.prepared

    FormDialog(
        title = if (isNew) "Nuovo incantesimo" else "Modifica incantesimo",
        onDismiss = onDismiss,
        onSave = {
            onSave(
                initialSpell.copy(
                    id = initialSpell.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Incantesimo" },
                    level = levelIdx,
                    school = DnDConstants.SPELL_SCHOOLS[schoolIdx],
                    concentration = concentration,
                    ritual = ritual,
                    cantripKnown = levelIdx == 0 && wasSelected,
                    prepared = levelIdx > 0 && wasSelected,
                    description = description.trim()
                )
            )
        }
    ) {
        AppTextField("Nome", name, { name = it })
        DropdownSelector("Livello", DnDConstants.SPELL_LEVEL_LABELS, levelIdx, { levelIdx = it })
        DropdownSelector("Scuola di magia", DnDConstants.SPELL_SCHOOLS, schoolIdx, { schoolIdx = it })
        AppCheckRow("Richiede concentrazione", concentration, { concentration = it })
        AppCheckRow("Lanciabile come rituale", ritual, { ritual = it })
        AppTextField("Descrizione", description, { description = it }, singleLine = false, minLines = 3)
    }
}

@Composable
private fun SpellDetailsDialog(
    spell: SpellItem,
    onDismiss: () -> Unit
) {
    val lvlLabel = DnDConstants.SPELL_LEVEL_LABELS.getOrElse(spell.level) { "Trucchetto" }
    val meta = buildList {
        if (spell.concentration) add("Concentrazione" to "Sì")
        if (spell.level == 0 && spell.cantripKnown) add("Stato" to "Conosciuto")
        if (spell.level > 0 && spell.prepared) add("Stato" to "Preparato")
    }
    val subtitle = buildString {
        append(lvlLabel)
        if (spell.school.isNotBlank()) append(" · ").append(spell.school)
        if (spell.ritual) append(" (Rituale)")
    }

    DetailsOverlayDialog(
        title = spell.name,
        subtitle = subtitle,
        metadata = meta,
        description = spell.description,
        onDismiss = onDismiss
    )
}