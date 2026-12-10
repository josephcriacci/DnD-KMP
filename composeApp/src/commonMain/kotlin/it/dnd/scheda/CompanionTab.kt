package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import java.util.UUID

private sealed interface CompanionFeatureGridRow {
    data class FullWidth(val index: Int) : CompanionFeatureGridRow
    data class MultiColumn(val indices: List<Int>) : CompanionFeatureGridRow
}

@Composable
fun CompanionTabContent(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    val companions = sheet.companions
    var selectedCompanionId by remember(sheet.id) {
        mutableStateOf(companions.firstOrNull()?.id.orEmpty())
    }

    LaunchedEffect(companions) {
        if (companions.isEmpty()) {
            selectedCompanionId = ""
        } else if (companions.none { it.id == selectedCompanionId }) {
            selectedCompanionId = companions.first().id
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingCompanion by remember { mutableStateOf<CompanionSheet?>(null) }
    var deletingCompanion by remember { mutableStateOf<CompanionSheet?>(null) }

    val selectedCompanion = companions.firstOrNull { it.id == selectedCompanionId } ?: companions.firstOrNull()

    fun updateCompanion(updated: CompanionSheet) {
        val nextList = companions.map { if (it.id == updated.id) updated else it }
        onUpdateSheet(sheet.copy(companions = nextList))
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompanionSelectorBar(
            companions = companions,
            selectedId = selectedCompanion?.id.orEmpty(),
            onSelect = { selectedCompanionId = it },
            onAddNew = { showCreateDialog = true }
        )

        if (selectedCompanion == null) {
            SectionCard(
                title = "NESSUN COMPANION",
                icon = "🐾",
                accent = AppColors.Teal
            ) {
                Text(
                    text = "Aggiungi un famiglio, compagno animale, cavalcatura o seguace per gestirne in un'unica schermata punti ferita, caratteristiche, tiri salvezza, abilità, capacità ed equipaggiamento.",
                    color = AppColors.Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SmallActionButton(
                    label = "+ AGGIUNGI COMPANION",
                    color = AppColors.Teal,
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    height = 46.dp
                )
            }
        } else {
            CompanionDetailBody(
                companion = selectedCompanion,
                distanceUnit = distanceUnit,
                onUpdateCompanion = ::updateCompanion,
                onEditProfile = { editingCompanion = selectedCompanion },
                onDeleteCompanion = { deletingCompanion = selectedCompanion }
            )
        }
    }

    if (showCreateDialog) {
        EditCompanionProfileDialog(
            initial = CompanionSheet(),
            distanceUnit = distanceUnit,
            title = "Nuovo Companion",
            onDismiss = { showCreateDialog = false },
            onSave = { created ->
                val nextList = companions + created
                onUpdateSheet(sheet.copy(companions = nextList))
                selectedCompanionId = created.id
                showCreateDialog = false
            }
        )
    }

    editingCompanion?.let { target ->
        EditCompanionProfileDialog(
            initial = target,
            distanceUnit = distanceUnit,
            title = "Modifica Companion",
            onDismiss = { editingCompanion = null },
            onSave = { updated ->
                updateCompanion(updated)
                editingCompanion = null
            }
        )
    }

    deletingCompanion?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingCompanion = null },
            containerColor = AppColors.Card,
            title = {
                Text(
                    text = "Elimina companion",
                    color = AppColors.Text,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Vuoi eliminare \"${target.name}\"? L'operazione non può essere annullata.",
                    color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val nextList = companions.filterNot { it.id == target.id }
                    onUpdateSheet(sheet.copy(companions = nextList))
                    deletingCompanion = null
                }) {
                    Text("ELIMINA", color = AppColors.RedAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCompanion = null }) {
                    Text("ANNULLA", color = AppColors.Muted)
                }
            }
        )
    }
}

@Composable
private fun CompanionSelectorBar(
    companions: List<CompanionSheet>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onAddNew: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        companions.forEach { comp ->
            val isSelected = comp.id == selectedId
            Surface(
                onClick = { onSelect(comp.id) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) AppColors.CardEquipped else AppColors.Card,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) AppColors.Teal else AppColors.CardLight
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Column {
                        Text(
                            text = comp.name.ifBlank { "Companion" },
                            color = if (isSelected) AppColors.Teal else AppColors.Text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = buildString {
                            if (comp.roleOrType.isNotBlank()) {
                                append(comp.roleOrType)
                                append(" · ")
                            }
                            append("PF ${comp.hpCurrent}/${comp.hpMax}")
                        }
                        Text(
                            text = sub,
                            color = AppColors.Muted,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        SmallActionButton(
            label = "+ COMPANION",
            color = AppColors.Gold,
            onClick = onAddNew,
            height = 44.dp
        )
    }
}

@Composable
private fun CompanionDetailBody(
    companion: CompanionSheet,
    distanceUnit: DistanceUnit,
    onUpdateCompanion: (CompanionSheet) -> Unit,
    onEditProfile: () -> Unit,
    onDeleteCompanion: () -> Unit
) {
    var showHpModal by remember(companion.id) { mutableStateOf(false) }
    var showTempAcDialog by remember(companion.id) { mutableStateOf(false) }
    var showConditionsDialog by remember(companion.id) { mutableStateOf(false) }
    var showEditInitDialog by remember(companion.id) { mutableStateOf(false) }
    var showEditProfDialog by remember(companion.id) { mutableStateOf(false) }
    var movementMode by remember(companion.id) { mutableIntStateOf(0) }

    var isEditingStats by remember(companion.id) { mutableStateOf(false) }
    var tempStats by remember(companion.id) { mutableStateOf(companion.stats) }

    var isEditingSaves by remember(companion.id) { mutableStateOf(false) }
    var tempSaves by remember(companion.id) { mutableStateOf(companion.saves) }

    var isEditingSkills by remember(companion.id) { mutableStateOf(false) }
    var tempSkills by remember(companion.id) {
        mutableStateOf(
            DnDConstants.SKILL_NAMES.indices.associateWith { idx ->
                (companion.skills[idx.toString()] ?: 0).coerceIn(0, 3)
            }
        )
    }

    val companionAsSheet = remember(companion) { companion.toCharacterSheet() }

    // Intestazione companion selezionato
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AppColors.Card,
        border = BorderStroke(1.dp, AppColors.CardLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = companion.name.ifBlank { "Companion" },
                    color = AppColors.Text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                if (companion.roleOrType.isNotBlank()) {
                    Text(
                        text = companion.roleOrType,
                        color = AppColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallActionButton(
                    label = "MODIFICA",
                    color = AppColors.Teal,
                    onClick = onEditProfile,
                    height = 36.dp
                )
                SmallActionButton(
                    label = "ELIMINA",
                    color = AppColors.RedAccent,
                    onClick = onDeleteCompanion,
                    height = 36.dp
                )
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isPhone = maxWidth < 720.dp

        if (isPhone) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompanionCombatSection(
                    companion = companion,
                    companionAsSheet = companionAsSheet,
                    distanceUnit = distanceUnit,
                    isCompact = true,
                    movementMode = movementMode,
                    onHpClick = { showHpModal = true },
                    onAcClick = { showTempAcDialog = true },
                    onInitClick = { showEditInitDialog = true },
                    onSpeedClick = { movementMode = (movementMode + 1) % 3 },
                    onConditionsClick = { showConditionsDialog = true },
                    onProfClick = { showEditProfDialog = true }
                )

                CompanionAbilitiesSection(
                    companion = companion,
                    isEditing = isEditingStats,
                    tempStats = tempStats,
                    onToggleEdit = {
                        if (!isEditingStats) {
                            tempStats = companion.stats
                            isEditingStats = true
                        } else {
                            val sanitized = tempStats.mapValues { (_, v) -> v.coerceIn(1, 50) }
                            onUpdateCompanion(companion.copy(stats = sanitized))
                            isEditingStats = false
                        }
                    },
                    onUpdateStat = { key, value ->
                        tempStats = tempStats.toMutableMap().apply { put(key, value.coerceIn(1, 50)) }
                    }
                )

                CompanionSavingThrowsSection(
                    companion = companion,
                    isEditing = isEditingSaves,
                    tempSaves = tempSaves,
                    onToggleEdit = {
                        if (!isEditingSaves) {
                            tempSaves = companion.saves
                            isEditingSaves = true
                        } else {
                            onUpdateCompanion(companion.copy(saves = tempSaves))
                            isEditingSaves = false
                        }
                    },
                    onUpdateTemp = { key, checked ->
                        tempSaves = tempSaves.toMutableMap().apply { put(key, checked) }
                    }
                )

                CompanionSkillsSection(
                    companion = companion,
                    twoColumns = false,
                    isEditing = isEditingSkills,
                    tempSkills = tempSkills,
                    onToggleEdit = {
                        if (!isEditingSkills) {
                            tempSkills = DnDConstants.SKILL_NAMES.indices.associateWith { idx ->
                                (companion.skills[idx.toString()] ?: 0).coerceIn(0, 3)
                            }
                            isEditingSkills = true
                        } else {
                            val savedMap = tempSkills.mapKeys { it.key.toString() }
                            onUpdateCompanion(companion.copy(skills = savedMap))
                            isEditingSkills = false
                        }
                    },
                    onCycleSkill = { skillIdx, nextLevel ->
                        tempSkills = tempSkills.toMutableMap().apply { put(skillIdx, nextLevel) }
                    }
                )

                CompanionFeaturesSection(
                    companion = companion,
                    onUpdateCompanion = onUpdateCompanion
                )

                CompanionEquipmentSection(
                    companion = companion,
                    distanceUnit = distanceUnit,
                    onUpdateCompanion = onUpdateCompanion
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
                        CompanionCombatSection(
                            companion = companion,
                            companionAsSheet = companionAsSheet,
                            distanceUnit = distanceUnit,
                            isCompact = false,
                            movementMode = movementMode,
                            onHpClick = { showHpModal = true },
                            onAcClick = { showTempAcDialog = true },
                            onInitClick = { showEditInitDialog = true },
                            onSpeedClick = { movementMode = (movementMode + 1) % 3 },
                            onConditionsClick = { showConditionsDialog = true },
                            onProfClick = { showEditProfDialog = true }
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(0.66f)
                    ) {
                        CompanionAbilitiesSection(
                            companion = companion,
                            isEditing = isEditingStats,
                            tempStats = tempStats,
                            onToggleEdit = {
                                if (!isEditingStats) {
                                    tempStats = companion.stats
                                    isEditingStats = true
                                } else {
                                    val sanitized = tempStats.mapValues { (_, v) -> v.coerceIn(1, 50) }
                                    onUpdateCompanion(companion.copy(stats = sanitized))
                                    isEditingStats = false
                                }
                            },
                            onUpdateStat = { key, value ->
                                tempStats = tempStats.toMutableMap().apply { put(key, value.coerceIn(1, 50)) }
                            }
                        )

                        CompanionSavingThrowsSection(
                            companion = companion,
                            isEditing = isEditingSaves,
                            tempSaves = tempSaves,
                            onToggleEdit = {
                                if (!isEditingSaves) {
                                    tempSaves = companion.saves
                                    isEditingSaves = true
                                } else {
                                    onUpdateCompanion(companion.copy(saves = tempSaves))
                                    isEditingSaves = false
                                }
                            },
                            onUpdateTemp = { key, checked ->
                                tempSaves = tempSaves.toMutableMap().apply { put(key, checked) }
                            }
                        )
                    }
                }

                CompanionSkillsSection(
                    companion = companion,
                    twoColumns = true,
                    isEditing = isEditingSkills,
                    tempSkills = tempSkills,
                    onToggleEdit = {
                        if (!isEditingSkills) {
                            tempSkills = DnDConstants.SKILL_NAMES.indices.associateWith { idx ->
                                (companion.skills[idx.toString()] ?: 0).coerceIn(0, 3)
                            }
                            isEditingSkills = true
                        } else {
                            val savedMap = tempSkills.mapKeys { it.key.toString() }
                            onUpdateCompanion(companion.copy(skills = savedMap))
                            isEditingSkills = false
                        }
                    },
                    onCycleSkill = { skillIdx, nextLevel ->
                        tempSkills = tempSkills.toMutableMap().apply { put(skillIdx, nextLevel) }
                    }
                )

                // Capacità ed Equipaggiamento affiancati su schermi larghi
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        CompanionFeaturesSection(
                            companion = companion,
                            onUpdateCompanion = onUpdateCompanion
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        CompanionEquipmentSection(
                            companion = companion,
                            distanceUnit = distanceUnit,
                            onUpdateCompanion = onUpdateCompanion
                        )
                    }
                }
            }
        }
    }

    // ==================== DIALOGHI RAPIDI COMPANION ====================

    if (showHpModal) {
        CompanionHpDialog(
            hpCurrent = companion.hpCurrent,
            hpMax = companion.hpMax,
            tempHp = companion.tempHp,
            onDismiss = { showHpModal = false },
            onApplyDamage = { damage ->
                val absorbed = minOf(companion.tempHp, damage)
                val leftover = damage - absorbed
                val nextTemp = companion.tempHp - absorbed
                val nextHp = (companion.hpCurrent - leftover).coerceIn(0, companion.hpMax)
                onUpdateCompanion(companion.copy(hpCurrent = nextHp, tempHp = nextTemp))
                showHpModal = false
            },
            onApplyHeal = { heal ->
                val nextHp = (companion.hpCurrent + heal).coerceIn(0, companion.hpMax)
                onUpdateCompanion(companion.copy(hpCurrent = nextHp))
                showHpModal = false
            },
            onSetTempHp = { newTemp ->
                onUpdateCompanion(companion.copy(tempHp = maxOf(0, newTemp)))
                showHpModal = false
            }
        )
    }

    if (showTempAcDialog) {
        val baseAc = CompanionRules.armorClassBase(companion)
        CompanionTempAcDialog(
            baseAc = baseAc,
            currentBonus = companion.tempAcBonus,
            currentNote = companion.tempAcNote,
            onDismiss = { showTempAcDialog = false },
            onSave = { bonus, note ->
                onUpdateCompanion(
                    companion.copy(
                        tempAcBonus = bonus,
                        tempAcNote = if (bonus == 0) "" else note
                    )
                )
                showTempAcDialog = false
            }
        )
    }

    if (showConditionsDialog) {
        CompanionConditionsDialog(
            activeConditions = companion.conditions,
            onDismiss = { showConditionsDialog = false },
            onSave = { selected ->
                onUpdateCompanion(companion.copy(conditions = selected))
                showConditionsDialog = false
            }
        )
    }

    if (showEditInitDialog) {
        NumberInputDialog(
            title = "Bonus extra Iniziativa (oltre a DES)",
            initialValue = companion.initiativeBonus,
            min = -20,
            max = 20,
            onDismiss = { showEditInitDialog = false },
            onConfirm = { newVal ->
                onUpdateCompanion(companion.copy(initiativeBonus = newVal))
                showEditInitDialog = false
            }
        )
    }

    if (showEditProfDialog) {
        NumberInputDialog(
            title = "Bonus competenza Companion",
            initialValue = companion.proficiency,
            min = 0,
            max = 20,
            onDismiss = { showEditProfDialog = false },
            onConfirm = { newVal ->
                onUpdateCompanion(companion.copy(proficiency = newVal))
                showEditProfDialog = false
            }
        )
    }
}

// ==================== SEZIONE VITA & COMBATTIMENTO ====================

@Composable
private fun CompanionCombatSection(
    companion: CompanionSheet,
    companionAsSheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    isCompact: Boolean,
    movementMode: Int,
    onHpClick: () -> Unit,
    onAcClick: () -> Unit,
    onInitClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onConditionsClick: () -> Unit,
    onProfClick: () -> Unit
) {
    val containerModifier = if (isCompact) {
        Modifier.widthIn(max = 360.dp).fillMaxWidth()
    } else {
        Modifier.widthIn(max = 490.dp).fillMaxWidth()
    }
    val labelFontSize = if (isCompact) 9.5.sp else 10.5.sp
    val labelLineHeight = if (isCompact) 12.sp else 13.sp
    val middleBarHeight = if (isCompact) 76.dp else 84.dp

    val baseAc = CompanionRules.armorClassBase(companion)
    val tempAcBonus = companion.tempAcBonus
    val totalAc = CompanionRules.armorClassTotal(companion)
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
        // RIGA 1: Punti Ferita + Classe Armatura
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
                    text = "${companion.hpCurrent} / ${companion.hpMax}",
                    color = AppColors.Text,
                    fontSize = if (companion.tempHp > 0) {
                        if (isCompact) 18.sp else 21.sp
                    } else {
                        if (isCompact) 20.sp else 23.sp
                    },
                    fontWeight = FontWeight.Bold
                )
                if (companion.tempHp > 0) {
                    Text(
                        text = "+${companion.tempHp} TEMP",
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
                    text = CharacterRules.formatModifier(CharacterRules.initiativeTotal(companionAsSheet)),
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
                0 -> companion.speed
                1 -> companion.swimSpeed
                else -> companion.flySpeed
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

        // RIGA 3: Percezione Passiva + Condizioni + Bonus Competenza
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = containerModifier
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(middleBarHeight)
                    .drawBehind { drawChamferedBoxTile(AppColors.Card, AppColors.Teal) }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Text(
                    text = CharacterRules.passivePerception(companionAsSheet).toString(),
                    color = AppColors.Text,
                    fontSize = if (isCompact) 20.sp else 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "PERC.\nPASSIVA",
                    color = AppColors.Teal,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 11.sp
                )
            }

            val activeCount = companion.conditions.size
            val condAccent = if (activeCount > 0) AppColors.RedAccent else AppColors.Gold
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(middleBarHeight)
                    .clickable(onClick = onConditionsClick)
                    .drawBehind { drawChamferedBoxTile(AppColors.Card, condAccent) }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Text(
                    text = activeCount.toString(),
                    color = if (activeCount > 0) AppColors.RedAccent else AppColors.Text,
                    fontSize = if (isCompact) 20.sp else 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "CONDIZIONI",
                    color = condAccent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(middleBarHeight)
                    .clip(CircleShape)
                    .clickable(onClick = onProfClick)
                    .drawBehind {
                        val radius = size.minDimension / 2f
                        drawCircle(color = AppColors.Card, radius = radius)
                        drawCircle(
                            color = AppColors.Gold,
                            radius = radius - 1.dp.toPx(),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    .padding(6.dp)
            ) {
                Text(
                    text = CharacterRules.formatModifier(companion.proficiency),
                    color = AppColors.Text,
                    fontSize = if (isCompact) 20.sp else 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "COMP.",
                    color = AppColors.Gold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==================== SEZIONE STATISTICHE ====================

@Composable
private fun CompanionAbilitiesSection(
    companion: CompanionSheet,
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
                        tempStats[key] ?: (companion.stats[key] ?: 10)
                    } else {
                        companion.stats[key] ?: 10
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

// ==================== SEZIONE TIRI SALVEZZA ====================

@Composable
private fun CompanionSavingThrowsSection(
    companion: CompanionSheet,
    isEditing: Boolean,
    tempSaves: Map<String, Boolean>,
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
                tempSaves[key] == true
            } else {
                companion.saves[key] == true
            }
            val baseMod = CharacterRules.modifier(companion.stats[key] ?: 10)
            val bonus = baseMod + if (proficient) companion.proficiency else 0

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

// ==================== SEZIONE ABILITÀ ====================

@Composable
private fun CompanionSkillsSection(
    companion: CompanionSheet,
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
                        CompanionSkillAbilityGroup(
                            companion = companion,
                            abilityIdx = abilityIdx,
                            isEditing = isEditing,
                            tempSkills = tempSkills,
                            onCycleSkill = onCycleSkill
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    listOf(4, 5).forEach { abilityIdx ->
                        CompanionSkillAbilityGroup(
                            companion = companion,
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
                CompanionSkillAbilityGroup(
                    companion = companion,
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
private fun CompanionSkillAbilityGroup(
    companion: CompanionSheet,
    abilityIdx: Int,
    isEditing: Boolean,
    tempSkills: Map<Int, Int>,
    onCycleSkill: (Int, Int) -> Unit
) {
    val abilityKey = DnDConstants.ABILITY_KEYS[abilityIdx]
    val collator = remember { Collator.getInstance(Locale.ITALIAN) }
    val groupIndices = remember(abilityKey) {
        DnDConstants.SKILL_ABILITIES.indices
            .filter { DnDConstants.SKILL_ABILITIES[it] == abilityKey }
            .sortedWith { a, b -> collator.compare(DnDConstants.SKILL_NAMES[a], DnDConstants.SKILL_NAMES[b]) }
    }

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
            (companion.skills[skillIdx.toString()] ?: 0).coerceIn(0, 3)
        }
        val baseMod = CharacterRules.modifier(companion.stats[abilityKey] ?: 10)
        val profBonus = CharacterRules.skillProficiencyBonus(level, companion.proficiency)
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

// ==================== SEZIONE CAPACITÀ UNIFICATA ====================
@Composable
private fun CompanionFeaturesSection(
    companion: CompanionSheet,
    onUpdateCompanion: (CompanionSheet) -> Unit
) {
    val currentCompanion by rememberUpdatedState(companion)
    val currentOnUpdateCompanion by rememberUpdatedState(onUpdateCompanion)

    var selectedCategoryIdx by remember(companion.id) { mutableIntStateOf(0) }
    var editingFeature by remember(companion.id) { mutableStateOf<Pair<Int, FeatureItem>?>(null) }
    var inspectFeature by remember(companion.id) { mutableStateOf<FeatureItem?>(null) }

    val categories = DnDConstants.FEATURE_CATEGORIES
    val safeCatIdx = selectedCategoryIdx.coerceIn(0, (categories.size - 1).coerceAtLeast(0))
    val activeCategory = categories.getOrElse(safeCatIdx) { "Misc" }
    val activeAccent = if (safeCatIdx == 0) AppColors.Gold else AppColors.Teal

    fun updateFeatureUsed(index: Int, feature: FeatureItem, newUsed: Int) {
        val list = currentCompanion.features.toMutableList()
        val targetIdx = if (feature.id.isNotBlank()) {
            list.indexOfFirst { it.id == feature.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list[targetIdx] = list[targetIdx].copy(used = newUsed)
            currentOnUpdateCompanion(currentCompanion.copy(features = list))
        }
    }

    fun deleteFeature(index: Int, feature: FeatureItem) {
        val list = currentCompanion.features.toMutableList()
        val targetIdx = if (feature.id.isNotBlank()) {
            list.indexOfFirst { it.id == feature.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list.removeAt(targetIdx)
            currentOnUpdateCompanion(currentCompanion.copy(features = list))
        }
    }

    fun saveFeature(index: Int, saved: FeatureItem) {
        val normalized = saved.copy(id = saved.id.ifBlank { UUID.randomUUID().toString() })
        val list = currentCompanion.features.toMutableList()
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
        currentOnUpdateCompanion(currentCompanion.copy(features = list))
    }

    val sortedIndices = remember(companion.features, activeCategory) {
        companion.features.sortedIndicesWhere({ it.name }) { feature ->
            if (feature.category in categories) {
                feature.category == activeCategory
            } else {
                activeCategory == "Misc"
            }
        }
    }

    SectionCard(
        title = "CAPACITÀ",
        icon = "✦",
        accent = activeAccent
    ) {
        // 3 Bottoni selettori categoria
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            categories.forEachIndexed { idx, categoryName ->
                val isSelected = idx == safeCatIdx
                val btnAccent = if (idx == 0) AppColors.Gold else AppColors.Teal
                val shortLabel = when {
                    categoryName.contains("Classe", ignoreCase = true) -> "Classe"
                    categoryName.contains("Razz", ignoreCase = true) -> "Razziali"
                    else -> categoryName
                }

                Surface(
                    onClick = { selectedCategoryIdx = idx },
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
                            text = shortLabel.uppercase(Locale.ITALIAN),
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

        if (sortedIndices.isEmpty()) {
            Text(
                text = "Nessuna voce in ${activeCategory.lowercase(Locale.ITALIAN)}",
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
                val rows = sortedIndices.chunked(columns)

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
                                val feature = companion.features[idx]
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    key(feature.id.ifBlank { "comp_feature_$idx" }) {
                                        CompanionFeatureCardRow(
                                            companion = companion,
                                            feature = feature,
                                            modifier = Modifier.fillMaxHeight(),
                                            onEdit = { editingFeature = idx to feature },
                                            onDelete = { deleteFeature(idx, feature) },
                                            onInspect = { inspectFeature = feature },
                                            onUpdateUsed = { newUsed -> updateFeatureUsed(idx, feature, newUsed) }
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

        SmallActionButton(
            label = "+ AGGIUNGI (${activeCategory.uppercase(Locale.ITALIAN)})",
            color = activeAccent,
            onClick = { editingFeature = -1 to FeatureItem(category = activeCategory) },
            modifier = Modifier.fillMaxWidth(),
            height = 42.dp
        )
    }

    editingFeature?.let { (index, feature) ->
        CompanionFeatureFormDialog(
            initialFeature = feature,
            isNew = index < 0,
            onDismiss = { editingFeature = null },
            onSave = { saved ->
                saveFeature(index, saved)
                val savedCatIdx = categories.indexOf(saved.category)
                if (savedCatIdx >= 0) selectedCategoryIdx = savedCatIdx
                editingFeature = null
            }
        )
    }

    inspectFeature?.let { feature ->
        val maxUses = CompanionRules.featureMaxUses(companion, feature)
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
private fun CompanionFeatureCardRow(
    companion: CompanionSheet,
    feature: FeatureItem,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit,
    onUpdateUsed: (Int) -> Unit
) {
    val maxUses = CompanionRules.featureMaxUses(companion, feature)
    val used = feature.used.coerceIn(0, maxUses)

    Column(
        modifier = modifier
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
            ItemOptionsMenu(onEdit = onEdit, onDelete = onDelete)
        }

        val metaText = when {
            feature.isPassive -> "Passiva"
            maxUses <= 0 -> "Utilizzi illimitati · ${feature.recharge}"
            else -> "Utilizzi Rimasti: ${maxUses - used} / $maxUses · ${feature.recharge}"
        }
        Text(
            text = metaText,
            color = if (feature.isPassive) AppColors.Muted else AppColors.Teal,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        if (feature.description.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Text(
                    text = "Descrizione",
                    color = AppColors.Teal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onInspect)
                )
            }
        }

        if (!feature.isPassive && maxUses > 0) {
            Spacer(Modifier.height(8.dp))
            val dots = buildString {
                repeat(maxUses) { u -> append(if (u < maxUses - used) "●" else "○") }
            }.trim()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(text = dots, color = AppColors.Gold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                StepIconButton("-", AppColors.Muted, size = 36.dp, onClick = { onUpdateUsed(minOf(maxUses, used + 1)) })
                Spacer(Modifier.width(6.dp))
                StepIconButton("+", AppColors.Teal, size = 36.dp, onClick = { onUpdateUsed(maxOf(0, used - 1)) })
            }
        }
    }
}

@Composable
private fun CompanionFeatureFormDialog(
    initialFeature: FeatureItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (FeatureItem) -> Unit
) {
    var name by remember { mutableStateOf(initialFeature.name) }
    var catIdx by remember {
        val found = DnDConstants.FEATURE_CATEGORIES.indexOf(initialFeature.category)
        mutableIntStateOf(
            if (found >= 0) found else DnDConstants.FEATURE_CATEGORIES.indexOf("Misc").coerceAtLeast(0)
        )
    }
    var isPassive by remember { mutableStateOf(initialFeature.isPassive) }
    var unlimitedUses by remember { mutableStateOf(initialFeature.unlimitedUses) }
    var baseUses by remember { mutableIntStateOf(maxOf(0, initialFeature.baseUses)) }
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

        AppTextField("Descrizione", description, { description = it }, singleLine = false, minLines = 10)
    }
}

// ==================== SEZIONE EQUIPAGGIAMENTO UNIFICATA ====================

@Composable
private fun CompanionEquipmentSection(
    companion: CompanionSheet,
    distanceUnit: DistanceUnit,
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
        // Bottoni selettori categoria equipaggiamento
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
            text = "Peso totale equipaggiamento: ${CompanionRules.totalEquipmentWeight(companion)} lb",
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
private fun CompanionEquipmentCardRow(
    companion: CompanionSheet,
    item: EquipmentItem,
    distanceUnit: DistanceUnit,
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

        CompanionEquipmentCardMetadata(companion, item, distanceUnit, isArmorOrShield, isConsumable)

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
    isArmorOrShield: Boolean,
    isConsumable: Boolean
) {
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

// ==================== DIALOGHI DI MODIFICA PROFILO & STATO ====================

@Composable
private fun EditCompanionProfileDialog(
    initial: CompanionSheet,
    distanceUnit: DistanceUnit,
    title: String,
    onDismiss: () -> Unit,
    onSave: (CompanionSheet) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var roleOrType by remember { mutableStateOf(initial.roleOrType) }
    var hpMax by remember { mutableIntStateOf(initial.hpMax) }
    var baseAc by remember { mutableIntStateOf(initial.baseAc) }
    var proficiency by remember { mutableIntStateOf(initial.proficiency) }
    var speedText by remember { mutableStateOf(distanceUnit.format(initial.speed, includeUnit = false)) }
    var swimSpeedText by remember { mutableStateOf(distanceUnit.format(initial.swimSpeed, includeUnit = false)) }
    var flySpeedText by remember { mutableStateOf(distanceUnit.format(initial.flySpeed, includeUnit = false)) }
    var weaponProfs by remember { mutableStateOf(initial.weaponProficiencies) }
    var armorProfs by remember { mutableStateOf(initial.armorProficiencies) }

    FormDialog(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            val safeHpMax = hpMax.coerceIn(1, 9999)
            val safeHpCurrent = if (initial.hpCurrent >= initial.hpMax) {
                safeHpMax
            } else {
                initial.hpCurrent.coerceIn(0, safeHpMax)
            }
            onSave(
                initial.copy(
                    id = initial.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Companion" },
                    roleOrType = roleOrType.trim(),
                    hpMax = safeHpMax,
                    hpCurrent = safeHpCurrent,
                    baseAc = baseAc.coerceIn(1, 40),
                    proficiency = proficiency.coerceIn(0, 20),
                    speed = (distanceUnit.parseToCells(speedText) ?: initial.speed).coerceIn(0, 200),
                    swimSpeed = (distanceUnit.parseToCells(swimSpeedText) ?: initial.swimSpeed).coerceIn(0, 200),
                    flySpeed = (distanceUnit.parseToCells(flySpeedText) ?: initial.flySpeed).coerceIn(0, 200),
                    weaponProficiencies = weaponProfs,
                    armorProficiencies = armorProfs
                )
            )
        }
    ) {
        AppTextField("Nome companion", name, { name = it })
        AppTextField("Tipo / Ruolo (es. Famiglio, Lupo, Cavalcatura)", roleOrType, { roleOrType = it })
        AppIntField("Punti ferita massimi", hpMax, { hpMax = it })
        AppIntField("CA base senza armatura (10 standard, o armatura naturale)", baseAc, { baseAc = it })
        AppIntField("Bonus competenza", proficiency, { proficiency = it })
        AppTextField("Velocità a terra (${distanceUnit.shortLabel})", speedText, { speedText = it })
        AppTextField("Velocità in acqua (${distanceUnit.shortLabel})", swimSpeedText, { swimSpeedText = it })
        AppTextField("Velocità di volo (${distanceUnit.shortLabel})", flySpeedText, { flySpeedText = it })

        HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
        Text("COMPETENZE NELLE ARMI", color = AppColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        DnDConstants.WEAPON_CATEGORIES.forEach { cat ->
            AppCheckRow(
                label = cat,
                checked = weaponProfs[cat] == true,
                onCheckedChange = { checked ->
                    weaponProfs = weaponProfs.toMutableMap().apply { put(cat, checked) }
                }
            )
        }

        HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
        Text("COMPETENZE NELLE ARMATURE", color = AppColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        DnDConstants.ARMOR_PROFICIENCY_CATEGORIES.forEach { cat ->
            AppCheckRow(
                label = cat,
                checked = armorProfs[cat] == true,
                onCheckedChange = { checked ->
                    armorProfs = armorProfs.toMutableMap().apply { put(cat, checked) }
                }
            )
        }
    }
}

@Composable
private fun CompanionHpDialog(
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
                text = "Punti Ferita Companion",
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
                    label = "IMPOSTA PF TEMPORANEI",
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
private fun CompanionTempAcDialog(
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

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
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
            label = "Nota (facoltativa)",
            value = note,
            onValueChange = { note = it }
        )
    }
}

@Composable
private fun CompanionConditionsDialog(
    activeConditions: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var selectedConditions by remember { mutableStateOf(activeConditions.toSet()) }
    var inspectCondition by remember { mutableStateOf<ConditionInfo?>(null) }

    FormDialog(
        title = "Condizioni Companion",
        onDismiss = onDismiss,
        onSave = {
            val ordered = DND_CONDITIONS
                .map { it.name }
                .filter { it in selectedConditions }
            onSave(ordered)
        }
    ) {
        Text(
            text = "Condizioni attive (${selectedConditions.size}):",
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