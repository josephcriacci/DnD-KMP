package it.dnd.scheda.ui.tabs.character

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.DnDConstants
import it.dnd.scheda.ui.components.AbilitiesSection
import it.dnd.scheda.ui.components.AppTextField
import it.dnd.scheda.ui.components.ConditionsSelectionDialog
import it.dnd.scheda.ui.components.FormDialog
import it.dnd.scheda.ui.components.HpDamageOrHealDialog
import it.dnd.scheda.ui.components.NumberInputDialog
import it.dnd.scheda.ui.components.SavingThrowsSection
import it.dnd.scheda.ui.components.SkillsSection
import it.dnd.scheda.ui.components.TempAcDialog
import it.dnd.scheda.ui.theme.AppColors
import java.util.Locale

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

                ProficienciesAndLanguagesSection(
                    sheet = sheet,
                    twoColumns = false,
                    onUpdateSheet = onUpdateSheet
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
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        ProficienciesAndLanguagesSection(
                            sheet = sheet,
                            twoColumns = false,
                            onUpdateSheet = onUpdateSheet
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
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
        }
    }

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
        val totalsBySize = CharacterRules.hitDiceTotalsBySize(sheet)
        val usedBySize = CharacterRules.hitDiceUsedMap(sheet, totalsBySize)
        ShortRestDialog(
            totalsBySize = totalsBySize,
            usedBySize = usedBySize,
            onDismiss = { showShortRestDialog = false },
            onConfirm = { spentBySize ->
                onUpdateSheet(CharacterRules.applyShortRest(sheet, spentBySize))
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
