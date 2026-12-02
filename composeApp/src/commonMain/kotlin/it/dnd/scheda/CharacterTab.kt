package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.Collator
import java.util.Locale

@Composable
fun CharacterTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    var showHpModal by remember { mutableStateOf(false) }
    var showEditStatsDialog by remember { mutableStateOf(false) }
    var editingAbilityKey by remember { mutableStateOf<String?>(null) }
    var movementMode by remember { mutableIntStateOf(0) } // 0 = Terra, 1 = Acqua, 2 = Volo
    var showEditSpeedsDialog by remember { mutableStateOf(false) }
    var showEditInitDialog by remember { mutableStateOf(false) }
    var showEditProfDialog by remember { mutableStateOf(false) }

    var isEditingSavingThrows by remember { mutableStateOf(false) }
    var tempSavingThrows by remember { mutableStateOf(sheet.saves) }

    var isEditingSkills by remember { mutableStateOf(false) }
    var tempSkills by remember {
        mutableStateOf(
            DnDConstants.SKILL_NAMES.indices.associateWith { idx ->
                CharacterRules.skillProficiencyLevel(sheet, idx)
            }
        )
    }

    var pendingShortRestWithHealing by remember { mutableStateOf<Boolean?>(null) }
    var showChooseHitDiceDialog by remember { mutableStateOf(false) }
    var showLongRestConfirmDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isPhone = maxWidth < 720.dp

        if (isPhone) {
            // LAYOUT TELEFONO (verticale, 1 colonna)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CombatStatsSection(
                    sheet = sheet,
                    isCompact = true,
                    movementMode = movementMode,
                    onHpClick = { showHpModal = true },
                    onInitClick = { showEditInitDialog = true },
                    onSpeedClick = { movementMode = (movementMode + 1) % 3 },
                    onProfClick = { showEditProfDialog = true }
                )

                AbilitiesSection(
                    sheet = sheet,
                    onEditAll = { showEditStatsDialog = true },
                    onEditSingle = { editingAbilityKey = it }
                )

                SavingThrowsSection(
                    sheet = sheet,
                    isEditing = isEditingSavingThrows,
                    tempSavingThrows = tempSavingThrows,
                    onToggleEdit = {
                        if (!isEditingSavingThrows) {
                            tempSavingThrows = sheet.saves
                            isEditingSavingThrows = true
                        } else {
                            onUpdateSheet(sheet.copy(saves = tempSavingThrows))
                            isEditingSavingThrows = false
                        }
                    },
                    onUpdateTemp = { key, checked ->
                        tempSavingThrows = tempSavingThrows.toMutableMap().apply { put(key, checked) }
                    }
                )

                SkillsSection(
                    sheet = sheet,
                    twoColumns = false,
                    isEditing = isEditingSkills,
                    tempSkills = tempSkills,
                    onToggleEdit = {
                        if (!isEditingSkills) {
                            tempSkills = DnDConstants.SKILL_NAMES.indices.associateWith { idx ->
                                CharacterRules.skillProficiencyLevel(sheet, idx)
                            }
                            isEditingSkills = true
                        } else {
                            val savedMap = tempSkills.mapKeys { it.key.toString() }
                            onUpdateSheet(sheet.copy(skills = savedMap))
                            isEditingSkills = false
                        }
                    },
                    onCycleSkill = { skillIdx, nextLevel ->
                        tempSkills = tempSkills.toMutableMap().apply { put(skillIdx, nextLevel) }
                    }
                )

                RestsSection(
                    sheet = sheet,
                    horizontalButtons = false,
                    onShortRestSimple = { pendingShortRestWithHealing = false },
                    onShortRestHeal = { pendingShortRestWithHealing = true },
                    onLongRest = { showLongRestConfirmDialog = true }
                )
            }
        } else {
            // LAYOUT TABLET / PC
            val density = LocalDensity.current
            var rightColumnHeightDp by remember { mutableStateOf(624.dp) }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // RIGA 1: Combattimento a sinistra | Caratteristiche + Tiri Salvezza a destra
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.weight(0.44f)
                    ) {
                        CombatStatsSection(
                            sheet = sheet,
                            isCompact = false,
                            targetHeight = rightColumnHeightDp,
                            movementMode = movementMode,
                            onHpClick = { showHpModal = true },
                            onInitClick = { showEditInitDialog = true },
                            onSpeedClick = { movementMode = (movementMode + 1) % 3 },
                            onProfClick = { showEditProfDialog = true }
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weight(0.56f)
                            .onSizeChanged { size ->
                                if (size.height > 0) {
                                    rightColumnHeightDp = with(density) { size.height.toDp() }
                                }
                            }
                    ) {
                        AbilitiesSection(
                            sheet = sheet,
                            onEditAll = { showEditStatsDialog = true },
                            onEditSingle = { editingAbilityKey = it }
                        )

                        SavingThrowsSection(
                            sheet = sheet,
                            isEditing = isEditingSavingThrows,
                            tempSavingThrows = tempSavingThrows,
                            onToggleEdit = {
                                if (!isEditingSavingThrows) {
                                    tempSavingThrows = sheet.saves
                                    isEditingSavingThrows = true
                                } else {
                                    onUpdateSheet(sheet.copy(saves = tempSavingThrows))
                                    isEditingSavingThrows = false
                                }
                            },
                            onUpdateTemp = { key, checked ->
                                tempSavingThrows = tempSavingThrows.toMutableMap().apply { put(key, checked) }
                            }
                        )
                    }
                }

                // RIGA 2: Abilità a tutta larghezza (2 colonne)
                SkillsSection(
                    sheet = sheet,
                    twoColumns = true,
                    isEditing = isEditingSkills,
                    tempSkills = tempSkills,
                    onToggleEdit = {
                        if (!isEditingSkills) {
                            tempSkills = DnDConstants.SKILL_NAMES.indices.associateWith { idx ->
                                CharacterRules.skillProficiencyLevel(sheet, idx)
                            }
                            isEditingSkills = true
                        } else {
                            val savedMap = tempSkills.mapKeys { it.key.toString() }
                            onUpdateSheet(sheet.copy(skills = savedMap))
                            isEditingSkills = false
                        }
                    },
                    onCycleSkill = { skillIdx, nextLevel ->
                        tempSkills = tempSkills.toMutableMap().apply { put(skillIdx, nextLevel) }
                    }
                )

                // RIGA 3: Riposi a tutta larghezza (pulsanti affiancati)
                RestsSection(
                    sheet = sheet,
                    horizontalButtons = true,
                    onShortRestSimple = { pendingShortRestWithHealing = false },
                    onShortRestHeal = { pendingShortRestWithHealing = true },
                    onLongRest = { showLongRestConfirmDialog = true }
                )
            }
        }
    }

    // ==================== DIALOGHI ====================

    if (showHpModal) {
        HpDamageOrHealDialog(
            hpCurrent = sheet.hpCurrent,
            hpMax = sheet.hpMax,
            onDismiss = { showHpModal = false },
            onApplyDelta = { delta ->
                val nextHp = (sheet.hpCurrent + delta).coerceIn(0, sheet.hpMax)
                onUpdateSheet(sheet.copy(hpCurrent = nextHp))
                showHpModal = false
            }
        )
    }

    if (showEditStatsDialog) {
        var tempStats by remember { mutableStateOf(sheet.stats) }
        FormDialog(
            title = "Caratteristiche",
            onDismiss = { showEditStatsDialog = false },
            onSave = {
                onUpdateSheet(sheet.copy(stats = tempStats))
                showEditStatsDialog = false
            }
        ) {
            DnDConstants.ABILITY_KEYS.forEachIndexed { idx, key ->
                AppIntField(
                    label = DnDConstants.ABILITY_NAMES[idx],
                    value = tempStats[key] ?: 10,
                    onValueChange = { v ->
                        tempStats = tempStats.toMutableMap().apply { put(key, v.coerceIn(1, 30)) }
                    }
                )
            }
        }
    }

    editingAbilityKey?.let { key ->
        NumberInputDialog(
            title = "Punteggio: ${CharacterRules.abilityName(key)}",
            initialValue = sheet.stats[key] ?: 10,
            min = 1,
            max = 30,
            onDismiss = { editingAbilityKey = null },
            onConfirm = { newVal ->
                val updatedStats = sheet.stats.toMutableMap()
                updatedStats[key] = newVal
                onUpdateSheet(sheet.copy(stats = updatedStats))
                editingAbilityKey = null
            }
        )
    }

    if (showEditInitDialog) {
        NumberInputDialog(
            title = "Bonus extra Iniziativa (oltre a DES)",
            initialValue = sheet.initiativeBonus,
            min = -20,
            max = 20,
            onDismiss = { showEditInitDialog = false },
            onConfirm = { newVal ->
                onUpdateSheet(sheet.copy(initiativeBonus = newVal))
                showEditInitDialog = false
            }
        )
    }

    if (showEditProfDialog) {
        NumberInputDialog(
            title = "Bonus competenza",
            initialValue = sheet.proficiency,
            min = 0,
            max = 20,
            onDismiss = { showEditProfDialog = false },
            onConfirm = { newVal ->
                onUpdateSheet(sheet.copy(proficiency = newVal))
                showEditProfDialog = false
            }
        )
    }

    if (showEditSpeedsDialog) {
        var walk by remember { mutableIntStateOf(sheet.speed) }
        var swim by remember { mutableIntStateOf(sheet.swimSpeed) }
        var fly by remember { mutableIntStateOf(sheet.flySpeed) }
        FormDialog(
            title = "Velocità di movimento",
            onDismiss = { showEditSpeedsDialog = false },
            onSave = {
                onUpdateSheet(
                    sheet.copy(
                        speed = walk.coerceIn(0, 1000),
                        swimSpeed = swim.coerceIn(0, 1000),
                        flySpeed = fly.coerceIn(0, 1000)
                    )
                )
                showEditSpeedsDialog = false
            }
        ) {
            AppIntField("Velocità a terra (piedi)", walk, { walk = it })
            AppIntField("Velocità in acqua / nuoto (piedi)", swim, { swim = it })
            AppIntField("Velocità di volo (piedi)", fly, { fly = it })
        }
    }

    pendingShortRestWithHealing?.let { withHealing ->
        AlertDialog(
            onDismissRequest = { pendingShortRestWithHealing = null },
            containerColor = AppColors.Card,
            title = {
                Text(
                    text = if (withHealing) "Conferma riposo breve con cura" else "Conferma riposo breve semplice",
                    color = AppColors.Text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (withHealing) {
                        "Vuoi fare un riposo breve e scegliere quanti dadi vita spendere? L'app non tirerà i dadi e non modificherà i punti ferita."
                    } else {
                        "Vuoi fare un riposo breve? Verranno ricaricate le capacità configurate per il riposo breve."
                    },
                    color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingShortRestWithHealing = null
                    if (withHealing) {
                        val avail = CharacterRules.hitDiceAvailable(sheet)
                        if (avail > 0) {
                            showChooseHitDiceDialog = true
                        } else {
                            onUpdateSheet(CharacterRules.completeShortRest(sheet, 0))
                        }
                    } else {
                        onUpdateSheet(CharacterRules.completeShortRest(sheet, 0))
                    }
                }) {
                    Text("RIPOSA", color = AppColors.Teal, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingShortRestWithHealing = null }) {
                    Text("ANNULLA", color = AppColors.Muted)
                }
            }
        )
    }

    if (showChooseHitDiceDialog) {
        val available = CharacterRules.hitDiceAvailable(sheet)
        NumberInputDialog(
            title = "Dadi vita da spendere (disponibili: ${available}d${sheet.hitDie})",
            initialValue = 1,
            min = 1,
            max = maxOf(1, available),
            onDismiss = { showChooseHitDiceDialog = false },
            onConfirm = { spent ->
                onUpdateSheet(CharacterRules.completeShortRest(sheet, spent))
                showChooseHitDiceDialog = false
            }
        )
    }

    if (showLongRestConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLongRestConfirmDialog = false },
            containerColor = AppColors.Card,
            title = { Text("Conferma riposo lungo", color = AppColors.Text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Vuoi fare un riposo lungo? Verranno ripristinati PF, slot, capacità e tutti i dadi vita.",
                    color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateSheet(CharacterRules.completeLongRest(sheet))
                    showLongRestConfirmDialog = false
                }) {
                    Text("RIPOSA", color = AppColors.Gold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLongRestConfirmDialog = false }) {
                    Text("ANNULLA", color = AppColors.Muted)
                }
            }
        )
    }
}

// ==================== SEZIONI MODULARI ====================

@Composable
private fun CombatStatsSection(
    sheet: CharacterSheet,
    isCompact: Boolean,
    targetHeight: Dp? = null,
    movementMode: Int,
    onHpClick: () -> Unit,
    onInitClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onProfClick: () -> Unit
) {
    val rowSpacing = if (isCompact) 12.dp else 14.dp
    val barSpacing = if (isCompact) 8.dp else 10.dp
    val barHeight = if (isCompact) 54.dp else 64.dp

    // Con caselle 1:1, l'altezza totale della colonna di combattimento è:
    // 2 * ((W - rowSpacing) / 2) + 2 * rowSpacing + 2 * barHeight + barSpacing
    // = W + rowSpacing + 2 * barHeight + barSpacing
    val gridMaxWidth = if (isCompact) {
        296.dp
    } else if (targetHeight != null) {
        (targetHeight - rowSpacing - (barHeight * 2) - barSpacing).coerceAtLeast(300.dp)
    } else {
        472.dp
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        val effectiveWidth = minOf(maxWidth, gridMaxWidth)
        val tileSize = ((effectiveWidth - rowSpacing) / 2).coerceAtLeast(100.dp)
        val scale = (tileSize / 140.dp).coerceIn(0.85f, 1.55f)
        val barScale = (scale * 0.85f).coerceIn(1f, 1.32f)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(rowSpacing),
            modifier = Modifier.width(effectiveWidth)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(rowSpacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickable(onClick = onHpClick)
                        .drawBehind { drawHeartTile(AppColors.Card, AppColors.RedAccent) }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "${sheet.hpCurrent} / ${sheet.hpMax}",
                        color = AppColors.Text,
                        fontSize = (18f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "PUNTI FERITA",
                        color = AppColors.RedAccent,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .drawBehind { drawShieldTile(AppColors.Card, AppColors.Gold) }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = CharacterRules.armorClassTotal(sheet).toString(),
                        color = AppColors.Text,
                        fontSize = (24f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "CLASSE\nARMATURA",
                        color = AppColors.Gold,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = (11.5f * scale).sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(rowSpacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickable(onClick = onInitClick)
                        .drawBehind { drawChamferedBoxTile(AppColors.Card, AppColors.Teal) }
                        .padding(8.dp)
                ) {
                    Text(
                        text = CharacterRules.formatModifier(CharacterRules.initiativeTotal(sheet)),
                        color = AppColors.Text,
                        fontSize = (23f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "INIZIATIVA",
                        color = AppColors.Teal,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                }

                val speedVal = when (movementMode) {
                    0 -> sheet.speed
                    1 -> sheet.swimSpeed
                    else -> sheet.flySpeed
                }
                val speedAccent = if (movementMode == 0) AppColors.Teal else AppColors.Gold
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickable(onClick = onSpeedClick)
                        .drawBehind { drawChamferedBoxTile(AppColors.Card, AppColors.Teal) }
                        .padding(8.dp)
                ) {
                    Text(
                        text = "$speedVal ft.",
                        color = AppColors.Text,
                        fontSize = (21f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = DnDConstants.SPEED_LABELS[movementMode],
                        color = speedAccent,
                        fontSize = (9f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(barSpacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                ChamferedWideBar(
                    value = CharacterRules.passivePerception(sheet).toString(),
                    label = "PERCEZIONE\nPASSIVA",
                    strokeColor = AppColors.Teal,
                    height = barHeight,
                    valueFontSize = (19f * barScale).sp,
                    labelFontSize = (9.5f * barScale).sp,
                    labelLineHeight = (12.5f * barScale).sp,
                    valueWidth = 44.dp * barScale
                )
                ChamferedWideBar(
                    value = CharacterRules.formatModifier(sheet.proficiency),
                    label = "BONUS\nCOMPETENZA",
                    strokeColor = AppColors.Gold,
                    height = barHeight,
                    valueFontSize = (19f * barScale).sp,
                    labelFontSize = (9.5f * barScale).sp,
                    labelLineHeight = (12.5f * barScale).sp,
                    valueWidth = 44.dp * barScale,
                    onClick = onProfClick
                )
            }
        }
    }
}

@Composable
private fun AbilitiesSection(
    sheet: CharacterSheet,
    onEditAll: () -> Unit,
    onEditSingle: (String) -> Unit
) {
    SectionCard(
        title = "CARATTERISTICHE",
        icon = "✦",
        accent = AppColors.Gold,
        actionLabel = "MODIFICA",
        actionColor = AppColors.Gold,
        onAction = onEditAll
    ) {
        for (row in 0 until 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = if (row == 0) 8.dp else 0.dp)
            ) {
                for (col in 0 until 3) {
                    val idx = row * 3 + col
                    val key = DnDConstants.ABILITY_KEYS[idx]
                    val score = sheet.stats[key] ?: 10
                    val mod = CharacterRules.modifier(score)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 98.dp)
                            .background(AppColors.CardLight, RoundedCornerShape(14.dp))
                            .clickable { onEditSingle(key) }
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = score.toString(),
                            color = AppColors.Text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = DnDConstants.ABILITY_NAMES[idx].uppercase(Locale.ITALIAN),
                            color = AppColors.Muted,
                            fontSize = 9.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                        Text(
                            text = CharacterRules.formatModifier(mod),
                            color = AppColors.Teal,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Text(
            text = "Tocca una caratteristica per modificarne il punteggio.",
            color = AppColors.Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun SavingThrowsSection(
    sheet: CharacterSheet,
    isEditing: Boolean,
    tempSavingThrows: Map<String, Boolean>,
    onToggleEdit: () -> Unit,
    onUpdateTemp: (String, Boolean) -> Unit
) {
    SectionCard(
        title = "TIRI SALVEZZA",
        icon = "⬡",
        accent = AppColors.Gold,
        actionLabel = if (isEditing) "SALVA" else "MODIFICA",
        actionColor = if (isEditing) AppColors.Teal else AppColors.Gold,
        onAction = onToggleEdit
    ) {
        DnDConstants.ABILITY_KEYS.forEachIndexed { idx, key ->
            val proficient = if (isEditing) {
                tempSavingThrows[key] == true
            } else {
                sheet.saves[key] == true
            }
            val baseMod = CharacterRules.modifier(sheet.stats[key] ?: 10)
            val bonus = baseMod + if (proficient) sheet.proficiency else 0

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clickable(enabled = isEditing) {
                        onUpdateTemp(key, !proficient)
                    }
            ) {
                if (isEditing) {
                    Checkbox(
                        checked = proficient,
                        onCheckedChange = { checked -> onUpdateTemp(key, checked) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AppColors.Teal,
                            uncheckedColor = AppColors.Muted,
                            checkmarkColor = AppColors.Bg
                        )
                    )
                }
                Text(
                    text = DnDConstants.ABILITY_NAMES[idx],
                    color = if (proficient) AppColors.Gold else AppColors.Text,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f)
                )
                if (!isEditing) {
                    Text(
                        text = if (proficient) "★" else "☆",
                        color = if (proficient) AppColors.Gold else AppColors.Muted,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(32.dp)
                    )
                }
                Text(
                    text = CharacterRules.formatModifier(bonus),
                    color = AppColors.Teal,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(48.dp)
                )
            }
        }
    }
}

@Composable
private fun SkillsSection(
    sheet: CharacterSheet,
    twoColumns: Boolean,
    isEditing: Boolean,
    tempSkills: Map<Int, Int>,
    onToggleEdit: () -> Unit,
    onCycleSkill: (Int, Int) -> Unit
) {
    SectionCard(
        title = "ABILITÀ",
        icon = "☷",
        accent = AppColors.Teal,
        actionLabel = if (isEditing) "SALVA" else "MODIFICA",
        actionColor = if (isEditing) AppColors.Gold else AppColors.Teal,
        onAction = onToggleEdit
    ) {
        if (isEditing) {
            Text(
                text = "Tocca l'indicatore per ciclare: ☆ Nessuna · ½ Mezza · ★ Competenza · ★★ Maestria",
                color = AppColors.Muted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (twoColumns) {
            // Colonna sinistra: FOR (1), DES (3), INT (5) = 9 abilità
            // Colonna destra: SAG (5), CAR (4) = 9 abilità
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    listOf(0, 1, 3).forEach { abilityIdx ->
                        SkillAbilityGroup(
                            sheet = sheet,
                            abilityIdx = abilityIdx,
                            isEditing = isEditing,
                            tempSkills = tempSkills,
                            onCycleSkill = onCycleSkill
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    listOf(4, 5).forEach { abilityIdx ->
                        SkillAbilityGroup(
                            sheet = sheet,
                            abilityIdx = abilityIdx,
                            isEditing = isEditing,
                            tempSkills = tempSkills,
                            onCycleSkill = onCycleSkill
                        )
                    }
                }
            }
        } else {
            listOf(0, 1, 3, 4, 5).forEach { abilityIdx ->
                SkillAbilityGroup(
                    sheet = sheet,
                    abilityIdx = abilityIdx,
                    isEditing = isEditing,
                    tempSkills = tempSkills,
                    onCycleSkill = onCycleSkill
                )
            }
        }
    }
}

@Composable
private fun SkillAbilityGroup(
    sheet: CharacterSheet,
    abilityIdx: Int,
    isEditing: Boolean,
    tempSkills: Map<Int, Int>,
    onCycleSkill: (Int, Int) -> Unit
) {
    val abilityKey = DnDConstants.ABILITY_KEYS[abilityIdx]
    val groupIndices = skillsForAbilitySorted(abilityKey)

    Text(
        text = DnDConstants.ABILITY_NAMES[abilityIdx].uppercase(Locale.ITALIAN),
        color = AppColors.Gold,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )

    groupIndices.forEach { skillIdx ->
        val level = if (isEditing) {
            tempSkills[skillIdx] ?: 0
        } else {
            CharacterRules.skillProficiencyLevel(sheet, skillIdx)
        }
        val baseMod = CharacterRules.modifier(sheet.stats[abilityKey] ?: 10)
        val profBonus = when (level) {
            1 -> sheet.proficiency / 2
            2 -> sheet.proficiency
            3 -> sheet.proficiency * 2
            else -> 0
        }
        val totalBonus = baseMod + profBonus
        val symbol = when (level) {
            1 -> "½"
            2 -> "★"
            3 -> "★★"
            else -> "☆"
        }
        val symbolColor = when (level) {
            1 -> AppColors.Teal
            2, 3 -> AppColors.Gold
            else -> AppColors.Muted
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clickable(enabled = isEditing) {
                    onCycleSkill(skillIdx, (level + 1) % 4)
                }
        ) {
            if (isEditing) {
                Surface(
                    onClick = { onCycleSkill(skillIdx, (level + 1) % 4) },
                    shape = RoundedCornerShape(8.dp),
                    color = AppColors.CardLight,
                    border = BorderStroke(1.dp, if (level > 0) symbolColor else AppColors.Muted),
                    modifier = Modifier.width(44.dp).height(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = symbol,
                            color = symbolColor,
                            fontSize = if (level == 3) 13.sp else 16.sp,
                            fontWeight = if (level > 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }

            Text(
                text = DnDConstants.SKILL_NAMES[skillIdx],
                color = if (level > 0) AppColors.Teal else AppColors.Text,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )

            if (!isEditing) {
                Text(
                    text = symbol,
                    color = symbolColor,
                    fontSize = if (level == 3) 13.sp else 16.sp,
                    fontWeight = if (level > 0) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(36.dp)
                )
            }

            Text(
                text = CharacterRules.formatModifier(totalBonus),
                color = AppColors.Teal,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(44.dp)
            )
        }
    }
}

@Composable
private fun RestsSection(
    sheet: CharacterSheet,
    horizontalButtons: Boolean,
    onShortRestSimple: () -> Unit,
    onShortRestHeal: () -> Unit,
    onLongRest: () -> Unit
) {
    SectionCard(title = "RIPOSI", icon = "☾", accent = AppColors.Gold) {
        val lvl = sheet.level.coerceIn(1, 20)
        val avail = CharacterRules.hitDiceAvailable(sheet)
        Text(
            text = "Dadi vita: $avail / $lvl  ·  d${sheet.hitDie}",
            color = AppColors.Text,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (horizontalButtons) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallActionButton(
                    label = "Riposo Breve Semplice",
                    color = AppColors.Teal,
                    onClick = onShortRestSimple,
                    modifier = Modifier.weight(1f),
                    height = 48.dp
                )
                SmallActionButton(
                    label = "Riposo Breve con cura",
                    color = AppColors.Teal,
                    onClick = onShortRestHeal,
                    modifier = Modifier.weight(1f),
                    height = 48.dp
                )
                SmallActionButton(
                    label = "Riposo lungo",
                    color = AppColors.Gold,
                    onClick = onLongRest,
                    modifier = Modifier.weight(1f),
                    height = 48.dp
                )
            }
        } else {
            SmallActionButton(
                label = "Riposo Breve Semplice",
                color = AppColors.Teal,
                onClick = onShortRestSimple,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
            Spacer(Modifier.height(8.dp))
            SmallActionButton(
                label = "Riposo Breve con cura",
                color = AppColors.Teal,
                onClick = onShortRestHeal,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
            Spacer(Modifier.height(8.dp))
            SmallActionButton(
                label = "Riposo lungo",
                color = AppColors.Gold,
                onClick = onLongRest,
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
        }

        Text(
            text = "I riposi brevi ricaricano le capacità corrispondenti. Con la cura puoi segnare i dadi vita spesi; tiri e punti ferita vanno aggiornati manualmente. I dadi si ricaricano con il riposo lungo.",
            color = AppColors.Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

// ==================== HELPER ====================

private fun skillsForAbilitySorted(abilityKey: String): List<Int> {
    val collator = Collator.getInstance(Locale.ITALIAN)
    return DnDConstants.SKILL_ABILITIES.indices
        .filter { DnDConstants.SKILL_ABILITIES[it] == abilityKey }
        .sortedWith { a, b -> collator.compare(DnDConstants.SKILL_NAMES[a], DnDConstants.SKILL_NAMES[b]) }
}

@Composable
private fun ChamferedWideBar(
    value: String,
    label: String,
    strokeColor: Color,
    height: Dp = 54.dp,
    valueFontSize: TextUnit = 19.sp,
    labelFontSize: TextUnit = 9.sp,
    labelLineHeight: TextUnit = 12.sp,
    valueWidth: Dp = 44.dp,
    onClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .drawBehind { drawChamferedBoxTile(AppColors.Card, strokeColor) }
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = value,
            color = AppColors.Text,
            fontSize = valueFontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(valueWidth)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            color = strokeColor,
            fontSize = labelFontSize,
            fontWeight = FontWeight.Bold,
            lineHeight = labelLineHeight,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun HpDamageOrHealDialog(
    hpCurrent: Int,
    hpMax: Int,
    onDismiss: () -> Unit,
    onApplyDelta: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = "Danni o Guarigione",
                color = AppColors.Text,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Attuali: $hpCurrent / $hpMax",
                    color = AppColors.Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                AppTextField(
                    label = "Quantità",
                    value = amountText,
                    onValueChange = { amountText = it },
                    isNumber = true
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDismiss) {
                    Text("ANNULLA", color = AppColors.Muted)
                }
                TextButton(onClick = {
                    val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                    onApplyDelta(-amount)
                }) {
                    Text("DANNI (−)", color = AppColors.Gold, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = {
                    val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                    onApplyDelta(amount)
                }) {
                    Text("GUARISCI (+)", color = AppColors.Teal, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}