package it.dnd.scheda.ui.tabs.spells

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.HitDieEntry
import it.dnd.scheda.domain.model.SpellItem
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.DnDConstants
import it.dnd.scheda.ui.components.ItemOptionsMenu
import it.dnd.scheda.ui.components.SectionCard
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.components.StepIconButton
import it.dnd.scheda.ui.theme.AppColors
import java.util.Locale

@Composable
internal fun SpellbookCard(
    sheet: CharacterSheet,
    activeCaster: HitDieEntry,
    casterDisplayName: String,
    hasMultipleCasters: Boolean,
    sortedIndicesByLevel: Map<Int, List<Int>>,
    onUpdateSheet: (CharacterSheet) -> Unit,
    onAddSpell: () -> Unit,
    onEditSpell: (Int, SpellItem) -> Unit,
    onDeleteSpell: (Int, SpellItem) -> Unit,
    onInspectSpell: (SpellItem) -> Unit
) {
    val activeClassSpellIndices = remember(sheet.spells, sheet.spellcastingClasses, activeCaster.id) {
        sheet.spells.indices.filter { idx ->
            CharacterRules.effectiveSpellCasterClassId(sheet, sheet.spells[idx]) == activeCaster.id
        }
    }

    val availableLevels = remember(sortedIndicesByLevel) {
        sortedIndicesByLevel.keys.sorted()
    }

    var selectedLevels by remember(sheet.id, activeCaster.id) { mutableStateOf(availableLevels.toSet()) }
    var knownLevelsSnapshot by remember(sheet.id, activeCaster.id) { mutableStateOf(availableLevels.toSet()) }

    LaunchedEffect(activeCaster.id, availableLevels) {
        val currentSet = availableLevels.toSet()
        val newlyAdded = currentSet - knownLevelsSnapshot
        selectedLevels = (selectedLevels intersect currentSet) + newlyAdded
        knownLevelsSnapshot = currentSet
    }

    var isEditingPrepared by remember(sheet.id, activeCaster.id) { mutableStateOf(false) }
    var tempCantripLimit by remember(sheet.id, activeCaster.id) {
        mutableIntStateOf(activeCaster.cantripLimit.coerceIn(0, 99))
    }
    var tempPreparedLimit by remember(sheet.id, activeCaster.id) {
        mutableIntStateOf(activeCaster.preparedSpellLimit.coerceIn(0, 99))
    }
    var tempSelectedIndices by remember(sheet.id, activeCaster.id) { mutableStateOf(setOf<Int>()) }

    val currentCantripsCount = if (isEditingPrepared) {
        tempSelectedIndices.count { idx -> sheet.spells.getOrNull(idx)?.level == 0 }
    } else {
        activeClassSpellIndices.count { idx ->
            val sp = sheet.spells[idx]
            sp.level == 0 && sp.cantripKnown
        }
    }
    val currentPreparedCount = if (isEditingPrepared) {
        tempSelectedIndices.count { idx -> (sheet.spells.getOrNull(idx)?.level ?: 0) > 0 }
    } else {
        activeClassSpellIndices.count { idx ->
            val sp = sheet.spells[idx]
            sp.level > 0 && sp.prepared
        }
    }

    val displayCantripLimit = if (isEditingPrepared) tempCantripLimit else activeCaster.cantripLimit
    val displayPreparedLimit = if (isEditingPrepared) tempPreparedLimit else activeCaster.preparedSpellLimit

    val visibleLevels = remember(availableLevels, selectedLevels) {
        availableLevels.filter { it in selectedLevels }
    }

    val cardTitle = if (hasMultipleCasters) {
        "INCANTESIMI · ${casterDisplayName.uppercase(Locale.ITALIAN)}"
    } else {
        "INCANTESIMI CONOSCIUTI"
    }

    SectionCard(
        title = cardTitle,
        icon = "✧",
        accent = AppColors.Teal,
        actionLabel = if (isEditingPrepared) "SALVA" else "MODIFICA",
        actionColor = if (isEditingPrepared) AppColors.Gold else AppColors.Teal,
        onAction = {
            if (!isEditingPrepared) {
                tempCantripLimit = activeCaster.cantripLimit.coerceIn(0, 99)
                tempPreparedLimit = activeCaster.preparedSpellLimit.coerceIn(0, 99)
                tempSelectedIndices = activeClassSpellIndices.filter { idx ->
                    val sp = sheet.spells[idx]
                    if (sp.level == 0) sp.cantripKnown else sp.prepared
                }.toSet()
                isEditingPrepared = true
            } else if (currentCantripsCount <= tempCantripLimit && currentPreparedCount <= tempPreparedLimit) {
                val updatedSpells = sheet.spells.mapIndexed { idx, sp ->
                    if (CharacterRules.effectiveSpellCasterClassId(sheet, sp) != activeCaster.id) {
                        sp
                    } else {
                        val sel = idx in tempSelectedIndices
                        if (sp.level == 0) sp.copy(cantripKnown = sel, prepared = false)
                        else sp.copy(prepared = sel, cantripKnown = false)
                    }
                }
                val sheetWithUpdatedLimits = CharacterRules.updateCasterSpellLimits(
                    sheet = sheet,
                    casterClassId = activeCaster.id,
                    cantripLimit = tempCantripLimit,
                    preparedSpellLimit = tempPreparedLimit
                )
                onUpdateSheet(sheetWithUpdatedLimits.copy(spells = updatedSpells))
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

        if (activeClassSpellIndices.isEmpty()) {
            Text(
                text = if (hasMultipleCasters) {
                    "Nessun incantesimo aggiunto per $casterDisplayName."
                } else {
                    "Nessun incantesimo aggiunto."
                },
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
                label = if (hasMultipleCasters) {
                    "+ AGGIUNGI INCANTESIMO (${casterDisplayName.uppercase(Locale.ITALIAN)})"
                } else {
                    "+ AGGIUNGI INCANTESIMO"
                },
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
