package it.dnd.scheda.ui.tabs.spells

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.SpellSlot
import it.dnd.scheda.ui.components.SectionCard
import it.dnd.scheda.ui.i18n.LocalStrings
import it.dnd.scheda.ui.theme.AppColors

@Composable
internal fun SpellSlotsCard(
    slots: Map<String, SpellSlot>,
    onSaveAllSlots: (Map<String, SpellSlot>) -> Unit,
    onUpdateSlot: (level: Int, updated: SpellSlot) -> Unit
) {
    val strings = LocalStrings.current
    var isEditing by remember { mutableStateOf(false) }
    var tempMaxSlots by remember {
        mutableStateOf((1..9).associateWith { maxOf(0, slots[it.toString()]?.max ?: 0) })
    }

    SectionCard(
        title = strings.spellSlotsTitle,
        icon = "✧",
        accent = AppColors.Gold,
        actionLabel = if (isEditing) strings.saveUpper else strings.editUpper,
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
            text = if (isEditing) strings.spellSlotsEditHint else strings.spellSlotsViewHint,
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
    val strings = LocalStrings.current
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
            text = if (isEditing) strings.spellSlotMaxShort(level) else strings.spellSlotLevel(level),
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
