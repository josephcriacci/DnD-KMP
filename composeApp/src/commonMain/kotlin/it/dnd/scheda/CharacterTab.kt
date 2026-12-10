package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.Collator
import java.util.Locale

import it.dnd.scheda.DND_CONDITIONS

@Composable
fun CharacterTabContent(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    var showHpModal by remember { mutableStateOf(false) }
    var showTempAcDialog by remember { mutableStateOf(false) }
    var isEditingStats by remember { mutableStateOf(false) }
    var tempStats by remember(sheet.id) { mutableStateOf(sheet.stats) }
    var movementMode by remember { mutableIntStateOf(0) } // 0 = Terra, 1 = Acqua, 2 = Volo
    var showEditSpeedsDialog by remember { mutableStateOf(false) }
    var showEditInitDialog by remember { mutableStateOf(false) }
    var showEditProfDialog by remember { mutableStateOf(false) }
    var showConditionsDialog by remember { mutableStateOf(false) }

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

    var showShortRestDialog by remember { mutableStateOf(false) }
    var showNoShortRestsDialog by remember { mutableStateOf(false) }
    var showLongRestConfirmDialog by remember { mutableStateOf(false) }

    val maxShortRests = sheet.totalLevel.coerceAtLeast(1)
    val shortRestsRemaining = (maxShortRests - sheet.shortRestsUsed.coerceIn(0, maxShortRests)).coerceAtLeast(0)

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
                    distanceUnit = distanceUnit,
                    isCompact = true,
                    movementMode = movementMode,
                    onHpClick = { showHpModal = true },
                    onAcClick = { showTempAcDialog = true },
                    onInitClick = { showEditInitDialog = true },
                    onSpeedClick = { movementMode = (movementMode + 1) % 3 },
                    onConditionsClick = { showConditionsDialog = true },
                    onProfClick = { showEditProfDialog = true },
                    onInspirationClick = {
                        onUpdateSheet(sheet.copy(inspiration = !sheet.inspiration))
                    }
                )

                AbilitiesSection(
                    sheet = sheet,
                    isEditing = isEditingStats,
                    tempStats = tempStats,
                    onToggleEdit = {
                        if (!isEditingStats) {
                            tempStats = sheet.stats
                            isEditingStats = true
                        } else {
                            val sanitized = tempStats.mapValues { (_, v) -> v.coerceIn(1, 50) }
                            onUpdateSheet(sheet.copy(stats = sanitized))
                            isEditingStats = false
                        }
                    },
                    onUpdateStat = { key, newValue ->
                        tempStats = tempStats.toMutableMap().apply {
                            put(key, newValue.coerceIn(1, 50))
                        }
                    }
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
                    onShortRest = {
                        if (shortRestsRemaining > 0) {
                            showShortRestDialog = true
                        } else {
                            showNoShortRestsDialog = true
                        }
                    },
                    onLongRest = { showLongRestConfirmDialog = true }
                )
            }
        } else {
            // LAYOUT TABLET / PC
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // RIGA 1: Combattimento a sinistra (34%) | Caratteristiche + Tiri Salvezza a destra (66%)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.weight(0.34f)) {
                        CombatStatsSection(
                            sheet = sheet,
                            distanceUnit = distanceUnit,
                            isCompact = false,
                            movementMode = movementMode,
                            onHpClick = { showHpModal = true },
                            onAcClick = { showTempAcDialog = true },
                            onInitClick = { showEditInitDialog = true },
                            onSpeedClick = { movementMode = (movementMode + 1) % 3 },
                            onConditionsClick = { showConditionsDialog = true },
                            onProfClick = { showEditProfDialog = true },
                            onInspirationClick = {
                                onUpdateSheet(sheet.copy(inspiration = !sheet.inspiration))
                            }
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(0.66f)
                    ) {
                        AbilitiesSection(
                            sheet = sheet,
                            isEditing = isEditingStats,
                            tempStats = tempStats,
                            onToggleEdit = {
                                if (!isEditingStats) {
                                    tempStats = sheet.stats
                                    isEditingStats = true
                                } else {
                                    val sanitized = tempStats.mapValues { (_, v) -> v.coerceIn(1, 50) }
                                    onUpdateSheet(sheet.copy(stats = sanitized))
                                    isEditingStats = false
                                }
                            },
                            onUpdateStat = { key, newValue ->
                                tempStats = tempStats.toMutableMap().apply {
                                    put(key, newValue.coerceIn(1, 50))
                                }
                            }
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
                    onShortRest = {
                        if (shortRestsRemaining > 0) {
                            showShortRestDialog = true
                        } else {
                            showNoShortRestsDialog = true
                        }
                    },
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
            tempHp = sheet.tempHp,
            onDismiss = { showHpModal = false },
            onApplyDamage = { damage ->
                val absorbed = minOf(sheet.tempHp, damage)
                val leftoverDamage = damage - absorbed
                val nextTempHp = sheet.tempHp - absorbed
                val nextHp = (sheet.hpCurrent - leftoverDamage).coerceIn(0, sheet.hpMax)
                onUpdateSheet(sheet.copy(hpCurrent = nextHp, tempHp = nextTempHp))
                showHpModal = false
            },
            onApplyHeal = { heal ->
                val nextHp = (sheet.hpCurrent + heal).coerceIn(0, sheet.hpMax)
                onUpdateSheet(sheet.copy(hpCurrent = nextHp))
                showHpModal = false
            },
            onSetTempHp = { newTemp ->
                onUpdateSheet(sheet.copy(tempHp = maxOf(0, newTemp)))
                showHpModal = false
            }
        )
    }

    if (showTempAcDialog) {
        val baseAc = CharacterRules.armorClassBase(sheet)
        TempAcDialog(
            baseAc = baseAc,
            currentBonus = sheet.tempAcBonus,
            currentNote = sheet.tempAcNote,
            onDismiss = { showTempAcDialog = false },
            onSave = { bonus, note ->
                onUpdateSheet(
                    sheet.copy(
                        tempAcBonus = bonus,
                        tempAcNote = if (bonus == 0) "" else note
                    )
                )
                showTempAcDialog = false
            }
        )
    }

    if (showConditionsDialog) {
        ConditionsSelectionDialog(
            activeConditions = sheet.conditions,
            onDismiss = { showConditionsDialog = false },
            onSave = { selected ->
                onUpdateSheet(sheet.copy(conditions = selected))
                showConditionsDialog = false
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
        var walkText by remember { mutableStateOf(distanceUnit.format(sheet.speed, includeUnit = false)) }
        var swimText by remember { mutableStateOf(distanceUnit.format(sheet.swimSpeed, includeUnit = false)) }
        var flyText by remember { mutableStateOf(distanceUnit.format(sheet.flySpeed, includeUnit = false)) }
        FormDialog(
            title = "Velocità di movimento (${distanceUnit.label.lowercase(Locale.ITALIAN)})",
            onDismiss = { showEditSpeedsDialog = false },
            onSave = {
                val walkCells = (distanceUnit.parseToCells(walkText) ?: sheet.speed).coerceIn(0, 200)
                val swimCells = (distanceUnit.parseToCells(swimText) ?: sheet.swimSpeed).coerceIn(0, 200)
                val flyCells = (distanceUnit.parseToCells(flyText) ?: sheet.flySpeed).coerceIn(0, 200)
                onUpdateSheet(
                    sheet.copy(
                        speed = walkCells,
                        swimSpeed = swimCells,
                        flySpeed = flyCells
                    )
                )
                showEditSpeedsDialog = false
            }
        ) {
            AppTextField("Velocità a terra (${distanceUnit.shortLabel})", walkText, { walkText = it })
            AppTextField("Velocità in acqua / nuoto (${distanceUnit.shortLabel})", swimText, { swimText = it })
            AppTextField("Velocità di volo (${distanceUnit.shortLabel})", flyText, { flyText = it })
        }
    }

    if (showNoShortRestsDialog) {
        AlertDialog(
            onDismissRequest = { showNoShortRestsDialog = false },
            containerColor = AppColors.Card,
            title = {
                Text(
                    text = "Riposi brevi esauriti",
                    color = AppColors.Text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Hai già effettuato tutti i $maxShortRests riposi brevi disponibili per il livello totale del personaggio. Effettua un riposo lungo per ricaricarli.",
                    color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = { showNoShortRestsDialog = false }) {
                    Text("OK", color = AppColors.Teal, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showShortRestDialog) {
        val totalsBySize = hitDiceTotalsBySize(sheet)
        val usedBySize = hitDiceUsedMap(sheet, totalsBySize)
        ShortRestDialog(
            totalsBySize = totalsBySize,
            usedBySize = usedBySize,
            onDismiss = { showShortRestDialog = false },
            onConfirm = { spentBySize ->
                onUpdateSheet(applyShortRest(sheet, spentBySize))
                showShortRestDialog = false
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
                    text = "Vuoi fare un riposo lungo? Verranno ripristinati PF, slot, capacità, riposi brevi e tutti i dadi vita.",
                    color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateSheet(applyLongRest(sheet))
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
    distanceUnit: DistanceUnit,
    isCompact: Boolean,
    movementMode: Int,
    onHpClick: () -> Unit,
    onAcClick: () -> Unit,
    onInitClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onConditionsClick: () -> Unit,
    onProfClick: () -> Unit,
    onInspirationClick: () -> Unit
) {
    val containerModifier = if (isCompact) {
        Modifier.widthIn(max = 360.dp).fillMaxWidth()
    } else {
        Modifier.widthIn(max = 490.dp).fillMaxWidth()
    }
    val labelFontSize = if (isCompact) 9.5.sp else 10.5.sp
    val labelLineHeight = if (isCompact) 12.sp else 13.sp
    val middleBarHeight = if (isCompact) 76.dp else 84.dp

    val baseAc = CharacterRules.armorClassBase(sheet)
    val tempAcBonus = sheet.tempAcBonus
    val totalAc = CharacterRules.armorClassTotal(sheet)
    val hasTempMod = tempAcBonus != 0

    val acColor = when {
        tempAcBonus > 0 -> AppColors.Green
        tempAcBonus < 0 -> AppColors.RedAccent
        else -> AppColors.Text
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // RIGA 1: Punti Ferita (Cuore) + Classe Armatura (Scudo)
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = containerModifier
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clickable(onClick = onHpClick)
                    .drawBehind { drawHeartTile(AppColors.Card, AppColors.RedAccent) }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "${sheet.hpCurrent} / ${sheet.hpMax}",
                    color = AppColors.Text,
                    fontSize = if (sheet.tempHp > 0) {
                        if (isCompact) 18.sp else 21.sp
                    } else {
                        if (isCompact) 20.sp else 23.sp
                    },
                    fontWeight = FontWeight.Bold
                )
                if (sheet.tempHp > 0) {
                    Text(
                        text = "+${sheet.tempHp} TEMP",
                        color = AppColors.Teal,
                        fontSize = if (isCompact) 10.sp else 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "PUNTI FERITA",
                    color = AppColors.RedAccent,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clickable(onClick = onAcClick)
                    .drawBehind { drawShieldTile(AppColors.Card, AppColors.Gold) }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Text(
                    text = totalAc.toString(),
                    color = acColor,
                    fontSize = if (hasTempMod) {
                        if (isCompact) 23.sp else 27.sp
                    } else {
                        if (isCompact) 26.sp else 30.sp
                    },
                    fontWeight = FontWeight.Bold
                )
                if (hasTempMod) {
                    Text(
                        text = "Base $baseAc",
                        color = AppColors.Muted,
                        fontSize = if (isCompact) 9.5.sp else 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "CLASSE\nARMATURA",
                    color = AppColors.Gold,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = labelLineHeight,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // RIGA 2: Iniziativa + Velocità
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = containerModifier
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
                    fontSize = if (isCompact) 25.sp else 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "INIZIATIVA",
                    color = AppColors.Teal,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            val speedCells = when (movementMode) {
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
                    text = distanceUnit.format(speedCells),
                    color = AppColors.Text,
                    fontSize = if (isCompact) 20.sp else 23.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = DnDConstants.SPEED_LABELS[movementMode],
                    color = speedAccent,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // RIGA 3: Percezione Passiva + Condizioni (cliccabile)
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = containerModifier
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(middleBarHeight)
                    .drawBehind { drawChamferedBoxTile(AppColors.Card, AppColors.Teal) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = CharacterRules.passivePerception(sheet).toString(),
                    color = AppColors.Text,
                    fontSize = if (isCompact) 21.sp else 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "PERCEZIONE\nPASSIVA",
                    color = AppColors.Teal,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = labelLineHeight,
                    letterSpacing = 0.5.sp
                )
            }

            val activeCount = sheet.conditions.size
            val condAccent = if (activeCount > 0) AppColors.RedAccent else AppColors.Gold
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(middleBarHeight)
                    .clickable(onClick = onConditionsClick)
                    .drawBehind { drawChamferedBoxTile(AppColors.Card, condAccent) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = activeCount.toString(),
                    color = if (activeCount > 0) AppColors.RedAccent else AppColors.Text,
                    fontSize = if (isCompact) 21.sp else 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "CONDIZIONI",
                    color = condAccent,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // RIGA 4: Bonus Competenza (Cerchio) + Ispirazione (Cerchio)
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = containerModifier
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .clickable(onClick = onProfClick)
                    .drawBehind { drawCircleTile(AppColors.Card, AppColors.Gold) }
                    .padding(10.dp)
            ) {
                Text(
                    text = CharacterRules.formatModifier(sheet.proficiency),
                    color = AppColors.Text,
                    fontSize = if (isCompact) 24.sp else 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "BONUS\nCOMPETENZA",
                    color = AppColors.Gold,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = labelLineHeight,
                    letterSpacing = 0.5.sp
                )
            }

            val hasInspiration = sheet.inspiration
            val inspAccent = if (hasInspiration) AppColors.Teal else AppColors.Muted
            val inspFill = if (hasInspiration) AppColors.CardEquipped else AppColors.Card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .clickable(onClick = onInspirationClick)
                    .drawBehind { drawCircleTile(inspFill, inspAccent) }
                    .padding(10.dp)
            ) {
                Text(
                    text = if (hasInspiration) "✦" else "✧",
                    color = if (hasInspiration) AppColors.Teal else AppColors.Muted,
                    fontSize = if (isCompact) 26.sp else 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "ISPIRAZIONE",
                    color = inspAccent,
                    fontSize = labelFontSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun AbilitiesSection(
    sheet: CharacterSheet,
    isEditing: Boolean,
    tempStats: Map<String, Int>,
    onToggleEdit: () -> Unit,
    onUpdateStat: (String, Int) -> Unit
) {
    val focusManager = LocalFocusManager.current

    SectionCard(
        title = "CARATTERISTICHE",
        icon = "✦",
        accent = AppColors.Gold,
        actionLabel = if (isEditing) "SALVA" else "MODIFICA",
        actionColor = if (isEditing) AppColors.Teal else AppColors.Gold,
        onAction = {
            if (isEditing) focusManager.clearFocus()
            onToggleEdit()
        }
    ) {
        for (row in 0 until 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (row == 0) 8.dp else 0.dp)
            ) {
                for (col in 0 until 3) {
                    val idx = row * 3 + col
                    val key = DnDConstants.ABILITY_KEYS[idx]
                    val score = if (isEditing) {
                        tempStats[key] ?: (sheet.stats[key] ?: 10)
                    } else {
                        sheet.stats[key] ?: 10
                    }
                    val mod = CharacterRules.modifier(score)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 104.dp)
                            .background(AppColors.CardLight, RoundedCornerShape(14.dp))
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                    ) {
                        if (isEditing) {
                            var textValue by remember(key, isEditing) {
                                mutableStateOf(score.toString())
                            }

                            LaunchedEffect(score) {
                                if (textValue != score.toString() && textValue.isNotEmpty()) {
                                    textValue = score.toString()
                                }
                            }

                            BasicTextField(
                                value = textValue,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(2)
                                    textValue = digits
                                    digits.toIntOrNull()?.let { parsed ->
                                        onUpdateStat(key, parsed.coerceIn(1, 50))
                                    }
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = AppColors.Text,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                ),
                                cursorBrush = SolidColor(AppColors.Teal),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { focusManager.clearFocus() }
                                ),
                                decorationBox = { innerTextField ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .widthIn(min = 52.dp)
                                            .background(AppColors.Card, RoundedCornerShape(8.dp))
                                            .border(
                                                width = 1.dp,
                                                color = AppColors.Gold.copy(alpha = 0.5f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        innerTextField()
                                    }
                                },
                                modifier = Modifier.onFocusChanged { focusState ->
                                    if (!focusState.isFocused && textValue.isEmpty()) {
                                        textValue = score.toString()
                                    }
                                }
                            )
                        } else {
                            Text(
                                text = score.toString(),
                                color = AppColors.Text,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = DnDConstants.ABILITY_NAMES[idx].uppercase(Locale.ITALIAN),
                            color = AppColors.Muted,
                            fontSize = 9.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        if (isEditing) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StepIconButton(
                                    label = "−",
                                    color = AppColors.Muted,
                                    size = 28.dp,
                                    onClick = {
                                        focusManager.clearFocus()
                                        if (score > 1) onUpdateStat(key, score - 1)
                                    }
                                )
                                StepIconButton(
                                    label = "+",
                                    color = AppColors.Teal,
                                    size = 28.dp,
                                    onClick = {
                                        focusManager.clearFocus()
                                        if (score < 50) onUpdateStat(key, score + 1)
                                    }
                                )
                            }
                        } else {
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
        }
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
    onShortRest: () -> Unit,
    onLongRest: () -> Unit
) {
    SectionCard(title = "RIPOSI", icon = "☾", accent = AppColors.Gold) {
        val maxShortRests = sheet.totalLevel.coerceAtLeast(1)
        val shortRestsUsed = sheet.shortRestsUsed.coerceIn(0, maxShortRests)
        val shortRestsRemaining = (maxShortRests - shortRestsUsed).coerceAtLeast(0)
        val hasShortRestsLeft = shortRestsRemaining > 0

        val totalsBySize = hitDiceTotalsBySize(sheet)
        val usedBySize = hitDiceUsedMap(sheet, totalsBySize)
        val pooledDiceSummary = totalsBySize.entries.joinToString("  ·  ") { (dieSize, total) ->
            val avail = (total - (usedBySize[dieSize] ?: 0)).coerceIn(0, total)
            if (avail == total) {
                "${avail}d${dieSize}"
            } else {
                "${avail}/${total}d${dieSize}"
            }
        }.ifEmpty {
            "0d${sheet.hitDie}"
        }

        Text(
            text = "Riposi brevi disponibili: $shortRestsRemaining / $maxShortRests",
            color = if (hasShortRestsLeft) AppColors.Teal else AppColors.RedAccent,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
            text = "Dadi vita disponibili: $pooledDiceSummary",
            color = AppColors.Text,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        val shortRestBtnColor = if (hasShortRestsLeft) AppColors.Teal else AppColors.Muted

        if (horizontalButtons) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallActionButton(
                    label = "Riposo Breve",
                    color = shortRestBtnColor,
                    onClick = onShortRest,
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
                label = "Riposo Breve",
                color = shortRestBtnColor,
                onClick = onShortRest,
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
            text = "Puoi effettuare un numero di riposi brevi pari al livello totale ($maxShortRests). Durante il riposo breve puoi scegliere se e quanti dadi vita spendere per ciascun tipo; tiri e punti ferita vanno aggiornati manualmente. Riposi brevi e dadi vita si ricaricano con il riposo lungo.",
            color = AppColors.Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun ShortRestDialog(
    totalsBySize: Map<Int, Int>,
    usedBySize: Map<Int, Int>,
    onDismiss: () -> Unit,
    onConfirm: (Map<Int, Int>) -> Unit
) {
    var spentBySize by remember(totalsBySize, usedBySize) {
        mutableStateOf(totalsBySize.keys.associateWith { 0 })
    }
    val totalSelected = spentBySize.values.sum()
    val totalAvailable = totalsBySize.entries.sumOf { (dieSize, total) ->
        (total - (usedBySize[dieSize] ?: 0)).coerceAtLeast(0)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = "Riposo breve",
                color = AppColors.Text,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Verranno ricaricate le capacità configurate per il riposo breve. Puoi scegliere quanti dadi vita spendere (lascia a 0 per non spenderne); l'app non tirerà i dadi e non modificherà i punti ferita.",
                    color = AppColors.Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                if (totalAvailable > 0) {
                    Text(
                        text = "Dadi vita da spendere (selezionati: $totalSelected):",
                        color = AppColors.Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    totalsBySize.forEach { (dieSize, total) ->
                        val used = (usedBySize[dieSize] ?: 0).coerceIn(0, total)
                        val available = (total - used).coerceAtLeast(0)
                        val selected = (spentBySize[dieSize] ?: 0).coerceIn(0, available)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(AppColors.CardLight, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "d$dieSize",
                                    color = AppColors.Gold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Disponibili: ${available}d${dieSize} (su $total)",
                                    color = AppColors.Muted,
                                    fontSize = 12.sp
                                )
                            }

                            StepIconButton(
                                label = "−",
                                color = AppColors.Muted,
                                size = 34.dp,
                                onClick = {
                                    if (selected > 0) {
                                        spentBySize = spentBySize.toMutableMap().apply {
                                            put(dieSize, selected - 1)
                                        }
                                    }
                                }
                            )

                            Text(
                                text = "${selected}d${dieSize}",
                                color = if (selected > 0) AppColors.Teal else AppColors.Text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(64.dp)
                            )

                            StepIconButton(
                                label = "+",
                                color = AppColors.Gold,
                                size = 34.dp,
                                onClick = {
                                    if (selected < available) {
                                        spentBySize = spentBySize.toMutableMap().apply {
                                            put(dieSize, selected + 1)
                                        }
                                    }
                                }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Nessun dado vita disponibile da spendere.",
                        color = AppColors.Muted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(spentBySize) }) {
                Text("RIPOSA", color = AppColors.Teal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ANNULLA", color = AppColors.Muted)
            }
        }
    )
}

// ==================== DIALOGO CONDIZIONI ====================

@Composable
private fun ConditionsSelectionDialog(
    activeConditions: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var selectedConditions by remember { mutableStateOf(activeConditions.toSet()) }
    var inspectCondition by remember { mutableStateOf<ConditionInfo?>(null) }

    FormDialog(
        title = "Condizioni",
        onDismiss = onDismiss,
        onSave = {
            val ordered = DND_CONDITIONS
                .map { it.name }
                .filter { it in selectedConditions }
            onSave(ordered)
        }
    ) {
        Text(
            text = "Seleziona le condizioni attive sul personaggio (${selectedConditions.size}):",
            color = AppColors.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DND_CONDITIONS.forEach { condition ->
                val isSelected = condition.name in selectedConditions

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
                    border = if (isSelected) BorderStroke(1.dp, AppColors.RedAccent) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedConditions = if (isSelected) {
                                selectedConditions - condition.name
                            } else {
                                selectedConditions + condition.name
                            }
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                selectedConditions = if (checked) {
                                    selectedConditions + condition.name
                                } else {
                                    selectedConditions - condition.name
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AppColors.RedAccent,
                                uncheckedColor = AppColors.Muted,
                                checkmarkColor = AppColors.Bg
                            )
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = condition.name,
                                color = if (isSelected) AppColors.RedAccent else AppColors.Text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mostra tutto",
                                color = AppColors.Teal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { inspectCondition = condition }
                                    .padding(top = 2.dp, bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    inspectCondition?.let { cond ->
        DetailsOverlayDialog(
            title = cond.name,
            subtitle = if (cond.name in selectedConditions) "Condizione attiva" else "Condizione · D&D 5e 2014",
            metadata = emptyList(),
            description = cond.effect,
            onDismiss = { inspectCondition = null }
        )
    }
}

// ==================== HELPER ====================

private fun hitDiceTotalsBySize(sheet: CharacterSheet): Map<Int, Int> {
    return sheet.effectiveHitDice
        .groupBy { it.dieSize }
        .mapValues { (_, entries) -> entries.sumOf { it.count.coerceAtLeast(1) } }
        .toSortedMap()
}

private fun hitDiceUsedMap(sheet: CharacterSheet, totalsBySize: Map<Int, Int>): Map<Int, Int> {
    val rawUsed = if (sheet.hitDiceUsedBySize.isEmpty() && sheet.hitDiceUsed > 0 && totalsBySize.size == 1) {
        mapOf(totalsBySize.keys.first() to sheet.hitDiceUsed)
    } else {
        sheet.hitDiceUsedBySize
    }
    return totalsBySize.mapValues { (dieSize, maxCount) ->
        (rawUsed[dieSize] ?: 0).coerceIn(0, maxCount)
    }
}

private fun applyShortRest(
    sheet: CharacterSheet,
    spentBySize: Map<Int, Int>
): CharacterSheet {
    val totalsBySize = hitDiceTotalsBySize(sheet)
    val currentUsedBySize = hitDiceUsedMap(sheet, totalsBySize)
    val nextUsedBySize = totalsBySize.mapValues { (dieSize, maxForDie) ->
        val alreadyUsed = currentUsedBySize[dieSize] ?: 0
        val newlySpent = (spentBySize[dieSize] ?: 0).coerceAtLeast(0)
        (alreadyUsed + newlySpent).coerceIn(0, maxForDie)
    }
    val maxShortRests = sheet.totalLevel.coerceAtLeast(1)
    val nextShortRestsUsed = (sheet.shortRestsUsed + 1).coerceIn(0, maxShortRests)

    val baseRested = CharacterRules.completeShortRest(sheet, 0)
    return baseRested.copy(
        hitDiceUsedBySize = nextUsedBySize,
        hitDiceUsed = nextUsedBySize.values.sum(),
        shortRestsUsed = nextShortRestsUsed
    )
}

private fun applyLongRest(sheet: CharacterSheet): CharacterSheet {
    val totalsBySize = hitDiceTotalsBySize(sheet)
    val resetUsedBySize = totalsBySize.mapValues { 0 }
    val baseRested = CharacterRules.completeLongRest(sheet)
    return baseRested.copy(
        hitDiceUsedBySize = resetUsedBySize,
        hitDiceUsed = 0,
        shortRestsUsed = 0
    )
}

private fun DrawScope.drawCircleTile(fillColor: Color, strokeColor: Color) {
    val radius = size.minDimension / 2f
    drawCircle(color = fillColor, radius = radius)
    drawCircle(
        color = strokeColor,
        radius = radius - 1.dp.toPx(),
        style = Stroke(width = 2.dp.toPx())
    )
    drawCircle(
        color = strokeColor.copy(alpha = 0.35f),
        radius = radius - 4.5.dp.toPx(),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun skillsForAbilitySorted(abilityKey: String): List<Int> {
    val collator = Collator.getInstance(Locale.ITALIAN)
    return DnDConstants.SKILL_ABILITIES.indices
        .filter { DnDConstants.SKILL_ABILITIES[it] == abilityKey }
        .sortedWith { a, b -> collator.compare(DnDConstants.SKILL_NAMES[a], DnDConstants.SKILL_NAMES[b]) }
}

@Composable
private fun HpDamageOrHealDialog(
    hpCurrent: Int,
    hpMax: Int,
    tempHp: Int,
    onDismiss: () -> Unit,
    onApplyDamage: (Int) -> Unit,
    onApplyHeal: (Int) -> Unit,
    onSetTempHp: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = "Punti Ferita",
                color = AppColors.Text,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Attuali: $hpCurrent / $hpMax",
                        color = AppColors.Muted,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Temporanei: $tempHp",
                        color = if (tempHp > 0) AppColors.Teal else AppColors.Muted,
                        fontSize = 13.sp,
                        fontWeight = if (tempHp > 0) FontWeight.Bold else FontWeight.Normal
                    )
                }

                AppTextField(
                    label = "Quantità",
                    value = amountText,
                    onValueChange = { amountText = it },
                    isNumber = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SmallActionButton(
                        label = "DANNI (−)",
                        color = AppColors.RedAccent,
                        onClick = {
                            val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                            onApplyDamage(amount)
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp
                    )
                    SmallActionButton(
                        label = "GUARISCI (+)",
                        color = AppColors.Teal,
                        onClick = {
                            val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                            onApplyHeal(amount)
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp
                    )
                }

                SmallActionButton(
                    label = "AGGIUNGI COME PF TEMPORANEI",
                    color = AppColors.Gold,
                    onClick = {
                        val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                        onSetTempHp(amount)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )

                if (tempHp > 0) {
                    SmallActionButton(
                        label = "AZZERA PF TEMPORANEI",
                        color = AppColors.Muted,
                        onClick = { onSetTempHp(0) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 38.dp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CHIUDI", color = AppColors.Muted)
            }
        }
    )
}

@Composable
private fun TempAcDialog(
    baseAc: Int,
    currentBonus: Int,
    currentNote: String,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    var bonus by remember { mutableIntStateOf(currentBonus) }
    var note by remember { mutableStateOf(currentNote) }

    FormDialog(
        title = "Modifica temporanea CA",
        onDismiss = onDismiss,
        onSave = { onSave(bonus.coerceIn(-20, 30), note.trim()) }
    ) {
        Text(
            text = "CA base: $baseAc  ·  CA totale: ${baseAc + bonus}",
            color = AppColors.Text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.CardLight, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Modificatore temporaneo",
                color = AppColors.Text,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            StepIconButton("−", AppColors.Muted, size = 34.dp, onClick = {
                if (bonus > -20) bonus--
            })
            Text(
                text = CharacterRules.formatModifier(bonus),
                color = when {
                    bonus > 0 -> AppColors.Teal
                    bonus < 0 -> AppColors.RedAccent
                    else -> AppColors.Text
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(52.dp)
            )
            StepIconButton("+", AppColors.Gold, size = 34.dp, onClick = {
                if (bonus < 30) bonus++
            })
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "EFFETTI RAPIDI",
            color = AppColors.Gold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
        ) {
            SmallActionButton(
                label = "+2 Scudo della fede",
                color = AppColors.Teal,
                onClick = {
                    bonus = 2
                    note = "Scudo della fede"
                },
                modifier = Modifier.weight(1f),
                height = 38.dp
            )

            SmallActionButton(
                label = "+2 Mezza copertura",
                color = AppColors.Teal,
                onClick = {
                    bonus = 2
                    note = "Mezza copertura"
                },
                modifier = Modifier.weight(1f),
                height = 38.dp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            SmallActionButton(
                label = "+5 Scudo",
                color = AppColors.Gold,
                onClick = {
                    bonus = 5
                    note = "Scudo"
                },
                modifier = Modifier.weight(1f),
                height = 38.dp
            )
            SmallActionButton(
                label = "Azzera (0)",
                color = AppColors.Muted,
                onClick = {
                    bonus = 0
                    note = ""
                },
                modifier = Modifier.weight(1f),
                height = 38.dp
            )
        }

        AppTextField(
            label = "Nota (facoltativa, es. Scudo della fede)",
            value = note,
            onValueChange = { note = it }
        )
    }
}