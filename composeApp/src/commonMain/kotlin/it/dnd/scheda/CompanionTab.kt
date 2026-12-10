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

private val COMPANION_FEATURE_CATEGORIES = listOf("Tratto", "Azione", "Reazione", "Altro")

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
                    companionAsSheet = companionAsSheet,
                    onUpdateCompanion = onUpdateCompanion
                )

                CompanionEquipmentSection(
                    companion = companion,
                    companionAsSheet = companionAsSheet,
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

                CompanionFeaturesSection(
                    companion = companion,
                    companionAsSheet = companionAsSheet,
                    onUpdateCompanion = onUpdateCompanion
                )

                CompanionEquipmentSection(
                    companion = companion,
                    companionAsSheet = companionAsSheet,
                    distanceUnit = distanceUnit,
                    onUpdateCompanion = onUpdateCompanion
                )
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

// ==================== SEZIONE CAPACITÀ / TRATTI ====================

@Composable
private fun CompanionFeaturesSection(
    companion: CompanionSheet,
    companionAsSheet: CharacterSheet,
    onUpdateCompanion: (CompanionSheet) -> Unit
) {
    var filterIdx by remember(companion.id) { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingFeature by remember { mutableStateOf<FeatureItem?>(null) }
    var inspectingFeature by remember { mutableStateOf<FeatureItem?>(null) }

    val filterOptions = listOf("Tutti", "Tratti", "Azioni", "Reazioni", "Altro")
    val filteredFeatures = remember(companion.features, filterIdx) {
        val sortedIndices = CharacterRules.sortByItalianName(companion.features.map { it.name })
        sortedIndices.map { companion.features[it] }.filter { item ->
            when (filterIdx) {
                1 -> item.category == "Tratto"
                2 -> item.category == "Azione"
                3 -> item.category == "Reazione"
                4 -> item.category !in listOf("Tratto", "Azione", "Reazione")
                else -> true
            }
        }
    }

    SectionCard(
        title = "CAPACITÀ",
        icon = "✦",
        accent = AppColors.Teal,
        actionLabel = "+ AGGIUNGI",
        actionColor = AppColors.Gold,
        onAction = { showAddDialog = true }
    ) {
        Text(
            text = "Capacità e tratti speciali: ${companion.features.size}",
            color = AppColors.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 10.dp)
        ) {
            filterOptions.forEachIndexed { idx, label ->
                val active = filterIdx == idx
                Surface(
                    onClick = { filterIdx = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) AppColors.Teal else AppColors.CardLight
                ) {
                    Text(
                        text = label,
                        color = if (active) AppColors.Bg else AppColors.Text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (filteredFeatures.isEmpty()) {
            Text(
                text = "Nessuna capacità in questa categoria.",
                color = AppColors.Muted,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredFeatures.forEach { feature ->
                    CompanionFeatureCard(
                        feature = feature,
                        companionAsSheet = companionAsSheet,
                        onUseOnce = {
                            val maxUses = CharacterRules.featureMaxUses(companionAsSheet, feature)
                            if (maxUses > 0 && feature.used < maxUses) {
                                val nextFeatures = companion.features.map {
                                    if (it.id == feature.id) it.copy(used = it.used + 1) else it
                                }
                                onUpdateCompanion(companion.copy(features = nextFeatures))
                            }
                        },
                        onRestoreOne = {
                            if (feature.used > 0) {
                                val nextFeatures = companion.features.map {
                                    if (it.id == feature.id) it.copy(used = (it.used - 1).coerceAtLeast(0)) else it
                                }
                                onUpdateCompanion(companion.copy(features = nextFeatures))
                            }
                        },
                        onRechargeAll = {
                            val nextFeatures = companion.features.map {
                                if (it.id == feature.id) it.copy(used = 0) else it
                            }
                            onUpdateCompanion(companion.copy(features = nextFeatures))
                        },
                        onInspect = { inspectingFeature = feature },
                        onEdit = { editingFeature = feature },
                        onDelete = {
                            val nextFeatures = companion.features.filterNot { it.id == feature.id }
                            onUpdateCompanion(companion.copy(features = nextFeatures))
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        EditCompanionFeatureDialog(
            initial = FeatureItem(category = COMPANION_FEATURE_CATEGORIES[0]),
            title = "Nuova capacità Companion",
            onDismiss = { showAddDialog = false },
            onSave = { created ->
                onUpdateCompanion(companion.copy(features = companion.features + created))
                showAddDialog = false
            }
        )
    }

    editingFeature?.let { target ->
        EditCompanionFeatureDialog(
            initial = target,
            title = "Modifica capacità Companion",
            onDismiss = { editingFeature = null },
            onSave = { updated ->
                val nextFeatures = companion.features.map { if (it.id == updated.id) updated else it }
                onUpdateCompanion(companion.copy(features = nextFeatures))
                editingFeature = null
            }
        )
    }

    inspectingFeature?.let { target ->
        val maxUses = CharacterRules.featureMaxUses(companionAsSheet, target)
        val usageText = when {
            target.isPassive -> "Passiva"
            target.unlimitedUses -> "Usi illimitati"
            else -> {
                val remaining = (maxUses - target.used).coerceIn(0, maxUses)
                "$remaining / $maxUses (${target.recharge})"
            }
        }
        DetailsOverlayDialog(
            title = target.name,
            subtitle = target.category,
            metadata = listOf("Utilizzo" to usageText),
            description = target.description.ifBlank { "Nessuna descrizione inserita." },
            onDismiss = { inspectingFeature = null }
        )
    }
}

@Composable
private fun CompanionFeatureCard(
    feature: FeatureItem,
    companionAsSheet: CharacterSheet,
    onUseOnce: () -> Unit,
    onRestoreOne: () -> Unit,
    onRechargeAll: () -> Unit,
    onInspect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val maxUses = CharacterRules.featureMaxUses(companionAsSheet, feature)
    val hasLimitedUses = !feature.isPassive && !feature.unlimitedUses && maxUses > 0
    val remaining = if (hasLimitedUses) (maxUses - feature.used).coerceIn(0, maxUses) else 0

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppColors.CardLight,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = feature.name,
                        color = AppColors.Text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = buildString {
                            append(feature.category)
                            when {
                                feature.isPassive -> append(" · Passiva")
                                feature.unlimitedUses -> append(" · Usi illimitati")
                                else -> append(" · Ricarica: ${feature.recharge}")
                            }
                        },
                        color = AppColors.Muted,
                        fontSize = 12.sp
                    )
                }
            }

            if (hasLimitedUses) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Usi: $remaining / $maxUses",
                        color = if (remaining > 0) AppColors.Gold else AppColors.RedAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    StepIconButton("−", AppColors.Muted, size = 30.dp, onClick = onUseOnce)
                    StepIconButton("+", AppColors.Teal, size = 30.dp, onClick = onRestoreOne)

                    Spacer(Modifier.weight(1f))

                    if (remaining > 0) {
                        SmallActionButton(
                            label = "USA",
                            color = AppColors.Gold,
                            onClick = onUseOnce,
                            height = 32.dp
                        )
                    } else {
                        SmallActionButton(
                            label = "RICARICA",
                            color = AppColors.Teal,
                            onClick = onRechargeAll,
                            height = 32.dp
                        )
                    }
                }
            }

            if (feature.description.isNotBlank()) {
                Text(
                    text = feature.description,
                    color = AppColors.Muted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallActionButton(
                    label = "DETTAGLI",
                    color = AppColors.Muted,
                    onClick = onInspect,
                    modifier = Modifier.weight(1f),
                    height = 34.dp
                )
                SmallActionButton(
                    label = "MODIFICA",
                    color = AppColors.Teal,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    height = 34.dp
                )
                SmallActionButton(
                    label = "ELIMINA",
                    color = AppColors.RedAccent,
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    height = 34.dp
                )
            }
        }
    }
}

@Composable
private fun EditCompanionFeatureDialog(
    initial: FeatureItem,
    title: String,
    onDismiss: () -> Unit,
    onSave: (FeatureItem) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var categoryIdx by remember {
        mutableIntStateOf(
            COMPANION_FEATURE_CATEGORIES.indexOf(initial.category).coerceAtLeast(0)
        )
    }
    var isPassive by remember { mutableStateOf(initial.isPassive) }
    var unlimitedUses by remember { mutableStateOf(initial.unlimitedUses) }
    var baseUses by remember { mutableIntStateOf(maxOf(1, initial.baseUses)) }
    var scalingIdx by remember {
        mutableIntStateOf(
            DnDConstants.FEATURE_USE_SCALING_KEYS.indexOf(initial.useScaling).coerceAtLeast(0)
        )
    }
    var rechargeIdx by remember {
        mutableIntStateOf(
            DnDConstants.ABILITY_RECHARGES.indexOf(initial.recharge).coerceAtLeast(0)
        )
    }
    var description by remember { mutableStateOf(initial.description) }

    FormDialog(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            val safeBaseUses = maxOf(0, baseUses)
            onSave(
                initial.copy(
                    id = initial.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Capacità" },
                    category = COMPANION_FEATURE_CATEGORIES[categoryIdx],
                    description = description.trim(),
                    isPassive = isPassive,
                    unlimitedUses = if (isPassive) true else unlimitedUses,
                    baseUses = safeBaseUses,
                    useScaling = DnDConstants.FEATURE_USE_SCALING_KEYS[scalingIdx],
                    recharge = DnDConstants.ABILITY_RECHARGES[rechargeIdx]
                )
            )
        }
    ) {
        AppTextField("Nome capacità / tratto", name, { name = it })
        DropdownSelector(
            label = "Categoria",
            options = COMPANION_FEATURE_CATEGORIES,
            selectedIndex = categoryIdx,
            onSelect = { categoryIdx = it }
        )
        AppCheckRow("Capacità passiva", isPassive, { isPassive = it })
        if (!isPassive) {
            AppCheckRow("Usi illimitati", unlimitedUses, { unlimitedUses = it })
            if (!unlimitedUses) {
                AppIntField("Usi base", baseUses, { baseUses = maxOf(0, it) })
                DropdownSelector(
                    label = "Scala usi con",
                    options = DnDConstants.FEATURE_USE_SCALING_LABELS,
                    selectedIndex = scalingIdx,
                    onSelect = { scalingIdx = it }
                )
                DropdownSelector(
                    label = "Ricarica",
                    options = DnDConstants.ABILITY_RECHARGES,
                    selectedIndex = rechargeIdx,
                    onSelect = { rechargeIdx = it }
                )
            }
        }
        AppTextField("Descrizione", description, { description = it })
    }
}

// ==================== SEZIONE EQUIPAGGIAMENTO ====================

@Composable
private fun CompanionEquipmentSection(
    companion: CompanionSheet,
    companionAsSheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onUpdateCompanion: (CompanionSheet) -> Unit
) {
    var filterIdx by remember(companion.id) { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<EquipmentItem?>(null) }
    var inspectingItem by remember { mutableStateOf<EquipmentItem?>(null) }

    val filterOptions = listOf("Tutti", "Armi", "Difesa", "Consumabili", "Altro")
    val filteredItems = remember(companion.equipment, filterIdx) {
        val sortedIndices = CharacterRules.sortByItalianName(companion.equipment.map { it.name })
        sortedIndices.map { companion.equipment[it] }.filter { item ->
            when (filterIdx) {
                1 -> item.type == "Arma"
                2 -> CharacterRules.isDefensiveType(item.type)
                3 -> item.type == "Consumabile"
                4 -> item.type == "Altro"
                else -> true
            }
        }
    }

    val totalWeight = CharacterRules.totalEquipmentWeight(companionAsSheet)

    SectionCard(
        title = "EQUIPAGGIAMENTO",
        icon = "⚔",
        accent = AppColors.Gold,
        actionLabel = "+ AGGIUNGI",
        actionColor = AppColors.Teal,
        onAction = { showAddDialog = true }
    ) {
        Text(
            text = "Oggetti: ${companion.equipment.size}  ·  Peso trasportato: $totalWeight lb",
            color = AppColors.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 10.dp)
        ) {
            filterOptions.forEachIndexed { idx, label ->
                val active = filterIdx == idx
                Surface(
                    onClick = { filterIdx = idx },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) AppColors.Teal else AppColors.CardLight
                ) {
                    Text(
                        text = label,
                        color = if (active) AppColors.Bg else AppColors.Text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            Text(
                text = "Nessun oggetto in questa categoria.",
                color = AppColors.Muted,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredItems.forEach { item ->
                    CompanionEquipmentCard(
                        item = item,
                        companionAsSheet = companionAsSheet,
                        distanceUnit = distanceUnit,
                        onToggleEquipped = {
                            val nextEquip = companion.equipment.map {
                                if (it.id == item.id) it.copy(equipped = !it.equipped) else it
                            }
                            onUpdateCompanion(companion.copy(equipment = nextEquip))
                        },
                        onChangeQuantity = { delta ->
                            val nextEquip = companion.equipment.mapNotNull {
                                if (it.id != item.id) it
                                else {
                                    val nextQty = (it.quantity + delta).coerceAtLeast(0)
                                    if (nextQty == 0) null else it.copy(quantity = nextQty)
                                }
                            }
                            onUpdateCompanion(companion.copy(equipment = nextEquip))
                        },
                        onUseConsumable = {
                            val nextEquip = companion.equipment.map {
                                if (it.id == item.id) CharacterRules.useConsumable(it) else it
                            }
                            onUpdateCompanion(companion.copy(equipment = nextEquip))
                        },
                        onInspect = { inspectingItem = item },
                        onEdit = { editingItem = item },
                        onDelete = {
                            val nextEquip = companion.equipment.filterNot { it.id == item.id }
                            onUpdateCompanion(companion.copy(equipment = nextEquip))
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        EditCompanionEquipmentDialog(
            initial = EquipmentItem(),
            distanceUnit = distanceUnit,
            title = "Nuovo oggetto Companion",
            onDismiss = { showAddDialog = false },
            onSave = { newItem ->
                onUpdateCompanion(companion.copy(equipment = companion.equipment + newItem))
                showAddDialog = false
            }
        )
    }

    editingItem?.let { target ->
        EditCompanionEquipmentDialog(
            initial = target,
            distanceUnit = distanceUnit,
            title = "Modifica oggetto Companion",
            onDismiss = { editingItem = null },
            onSave = { updated ->
                val nextEquip = companion.equipment.map { if (it.id == updated.id) updated else it }
                onUpdateCompanion(companion.copy(equipment = nextEquip))
                editingItem = null
            }
        )
    }

    inspectingItem?.let { target ->
        val summary = CharacterRules.equipmentSummary(companionAsSheet, target, distanceUnit)
        val fullDesc = buildString {
            append(summary)
            if (target.description.isNotBlank()) {
                append("\n\n").append(target.description.trim())
            }
        }
        DetailsOverlayDialog(
            title = target.name,
            subtitle = target.type,
            metadata = listOf(
                "Peso" to "${target.weight} lb",
                "Quantità" to target.quantity.toString()
            ),
            description = fullDesc,
            onDismiss = { inspectingItem = null }
        )
    }
}

@Composable
private fun CompanionEquipmentCard(
    item: EquipmentItem,
    companionAsSheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onToggleEquipped: () -> Unit,
    onChangeQuantity: (Int) -> Unit,
    onUseConsumable: () -> Unit,
    onInspect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isWeapon = item.type == "Arma"
    val isDefensive = CharacterRules.isDefensiveType(item.type)
    val isStackable = item.type == "Consumabile" || item.type == "Altro"

    val cardBg = if ((isWeapon || isDefensive) && item.equipped) {
        AppColors.CardEquipped
    } else {
        AppColors.CardLight
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = if ((isWeapon || isDefensive) && item.equipped) {
            BorderStroke(1.dp, AppColors.Teal.copy(alpha = 0.6f))
        } else {
            null
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        color = AppColors.Text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = buildString {
                            append(item.type)
                            if (isWeapon) append(" · ${item.category} · ${item.attackType}")
                            if (isDefensive) append(" · ${item.category}")
                            if (item.weight > 0) append(" · ${item.weight} lb")
                        },
                        color = AppColors.Muted,
                        fontSize = 12.sp
                    )
                }

                if (isWeapon || isDefensive) {
                    SmallActionButton(
                        label = if (item.equipped) "EQUIPAGGIATO" else "EQUIPAGGIA",
                        color = if (item.equipped) AppColors.Teal else AppColors.Muted,
                        onClick = onToggleEquipped,
                        height = 34.dp
                    )
                }
            }

            if (isWeapon) {
                val atkBonus = (if (CharacterRules.isWeaponProficient(companionAsSheet, item)) companionAsSheet.proficiency else 0) +
                    CharacterRules.abilityModifierByName(companionAsSheet, item.attackAbility) + item.attackBonus
                val dmgBonus = CharacterRules.abilityModifierByName(companionAsSheet, item.damageAbility) + item.damageBonus
                val damageStr = if (item.dice.isBlank()) "—"
                else item.dice.trim() + (if (dmgBonus == 0) "" else CharacterRules.formatModifier(dmgBonus))
                val rawRangeCells = if (item.attackType == "Distanza") item.range else item.reach
                val rangeFormatted = distanceUnit.formatCellRangeString(rawRangeCells).ifEmpty { "—" }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Colpire: ${CharacterRules.formatModifier(atkBonus)}",
                        color = AppColors.Teal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Danno: $damageStr (${item.damageType})",
                        color = AppColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = rangeFormatted,
                        color = AppColors.Muted,
                        fontSize = 13.sp
                    )
                }
            } else if (isDefensive) {
                val info = buildString {
                    if (item.type == "Armatura") {
                        append("CA base ${item.armorBase}")
                        append(" · DES max ${if (item.maxDexBonus < 0) "illimitata" else CharacterRules.formatModifier(item.maxDexBonus)}")
                    }
                    if (item.armorClass != 0) {
                        if (isNotEmpty()) append(" · ")
                        append("Bonus CA ${CharacterRules.formatModifier(item.armorClass)}")
                    }
                }
                if (info.isNotBlank()) {
                    Text(
                        text = info,
                        color = AppColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else if (isStackable) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Qtà: ${item.quantity}",
                        color = AppColors.Text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    StepIconButton("−", AppColors.Muted, size = 30.dp, onClick = { onChangeQuantity(-1) })
                    StepIconButton("+", AppColors.Teal, size = 30.dp, onClick = { onChangeQuantity(1) })

                    if (item.type == "Consumabile") {
                        val remUses = CharacterRules.consumableTotalUses(item)
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "Usi: $remUses",
                            color = AppColors.Gold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (remUses > 0) {
                            SmallActionButton(
                                label = "USA",
                                color = AppColors.Gold,
                                onClick = onUseConsumable,
                                height = 32.dp
                            )
                        }
                    }
                }
            }

            if (item.description.isNotBlank()) {
                Text(
                    text = item.description,
                    color = AppColors.Muted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SmallActionButton(
                    label = "DETTAGLI",
                    color = AppColors.Muted,
                    onClick = onInspect,
                    modifier = Modifier.weight(1f),
                    height = 34.dp
                )
                SmallActionButton(
                    label = "MODIFICA",
                    color = AppColors.Teal,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    height = 34.dp
                )
                SmallActionButton(
                    label = "ELIMINA",
                    color = AppColors.RedAccent,
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    height = 34.dp
                )
            }
        }
    }
}

// ==================== DIALOGHI DI MODIFICA PROFILO & OGGETTI ====================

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
private fun EditCompanionEquipmentDialog(
    initial: EquipmentItem,
    distanceUnit: DistanceUnit,
    title: String,
    onDismiss: () -> Unit,
    onSave: (EquipmentItem) -> Unit
) {
    val itemTypes = listOf("Arma", "Armatura", "Scudo", "Consumabile", "Altro")
    val damageTypesWithNone = listOf("Nessuno") + DnDConstants.DAMAGE_TYPES

    var name by remember { mutableStateOf(initial.name) }
    var typeIdx by remember { mutableIntStateOf(itemTypes.indexOf(initial.type).coerceAtLeast(0)) }

    // Campi Arma
    var weaponCatIdx by remember { mutableIntStateOf(DnDConstants.WEAPON_CATEGORIES.indexOf(initial.category).coerceAtLeast(0)) }
    var attackTypeIdx by remember { mutableIntStateOf(DnDConstants.WEAPON_TYPES.indexOf(initial.attackType).coerceAtLeast(0)) }
    var twoHanded by remember { mutableStateOf(initial.twoHanded) }
    var properties by remember { mutableStateOf(initial.properties) }
    var reachText by remember { mutableStateOf(distanceUnit.formatCellRangeString(initial.reach, includeUnit = false)) }
    var rangeText by remember { mutableStateOf(distanceUnit.formatCellRangeString(initial.range, includeUnit = false)) }
    var dice by remember { mutableStateOf(initial.dice) }
    var atkAbilityIdx by remember { mutableIntStateOf(DnDConstants.ABILITY_NAMES.indexOf(initial.attackAbility).coerceAtLeast(0)) }
    var dmgAbilityIdx by remember { mutableIntStateOf(DnDConstants.ABILITY_NAMES.indexOf(initial.damageAbility).coerceAtLeast(0)) }
    var dmgTypeIdx by remember { mutableIntStateOf(damageTypesWithNone.indexOf(initial.damageType).coerceAtLeast(0)) }
    var attackBonus by remember { mutableIntStateOf(initial.attackBonus) }
    var damageBonus by remember { mutableIntStateOf(initial.damageBonus) }

    // Campi Armatura / Scudo
    var armorCatIdx by remember { mutableIntStateOf(DnDConstants.ARMOR_CATEGORIES.indexOf(initial.category).coerceAtLeast(0)) }
    var armorBase by remember { mutableIntStateOf(if (initial.armorBase > 0) initial.armorBase else 11) }
    var maxDexIdx by remember {
        mutableIntStateOf(
            if (initial.maxDexBonus < 0) 0 else (initial.maxDexBonus + 1).coerceIn(0, DnDConstants.DEX_CAP_LABELS.lastIndex)
        )
    }
    var armorClassBonus by remember { mutableIntStateOf(if (initial.type == "Scudo" && initial.armorClass == 0) 2 else initial.armorClass) }
    var equipped by remember { mutableStateOf(initial.equipped) }
    var manualProficient by remember { mutableStateOf(initial.manualProficient) }

    // Campi Comuni / Consumabili
    var weight by remember { mutableIntStateOf(initial.weight) }
    var quantity by remember { mutableIntStateOf(maxOf(1, initial.quantity)) }
    var usesPerUnit by remember { mutableIntStateOf(maxOf(1, initial.usesPerUnit)) }
    var description by remember { mutableStateOf(initial.description) }

    val selectedType = itemTypes[typeIdx]

    FormDialog(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            val savedCategory = when (selectedType) {
                "Arma" -> DnDConstants.WEAPON_CATEGORIES[weaponCatIdx]
                "Armatura" -> DnDConstants.ARMOR_CATEGORIES[armorCatIdx]
                "Scudo" -> "Scudo"
                else -> initial.category
            }
            val savedAttackType = DnDConstants.WEAPON_TYPES[attackTypeIdx]
            onSave(
                initial.copy(
                    id = initial.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Oggetto" },
                    type = selectedType,
                    category = savedCategory,
                    attackType = savedAttackType,
                    twoHanded = twoHanded,
                    properties = properties.trim(),
                    reach = if (selectedType == "Arma") distanceUnit.parseRangeStringToCells(reachText) else "",
                    range = if (selectedType == "Arma") distanceUnit.parseRangeStringToCells(rangeText) else "",
                    dice = dice.trim(),
                    attackAbility = DnDConstants.ABILITY_NAMES[atkAbilityIdx],
                    damageAbility = DnDConstants.ABILITY_NAMES[dmgAbilityIdx],
                    damageType = damageTypesWithNone[dmgTypeIdx],
                    attackBonus = attackBonus,
                    damageBonus = damageBonus,
                    maxDexBonus = if (selectedType == "Armatura") (if (maxDexIdx == 0) -1 else maxDexIdx - 1) else -1,
                    armorBase = if (selectedType == "Armatura") maxOf(1, armorBase) else 10,
                    armorClass = if (selectedType == "Armatura" || selectedType == "Scudo") armorClassBonus else 0,
                    equipped = if (selectedType == "Arma" || selectedType == "Armatura" || selectedType == "Scudo") equipped else false,
                    manualProficient = manualProficient,
                    weight = maxOf(0, weight),
                    quantity = maxOf(1, quantity),
                    usesPerUnit = if (selectedType == "Consumabile") maxOf(1, usesPerUnit) else 1,
                    currentUnitUsed = initial.currentUnitUsed.coerceIn(0, maxOf(1, usesPerUnit) - 1),
                    description = description.trim()
                )
            )
        }
    ) {
        AppTextField("Nome oggetto / attacco", name, { name = it })
        DropdownSelector("Tipo", itemTypes, typeIdx, { typeIdx = it })

        when (selectedType) {
            "Arma" -> {
                DropdownSelector("Categoria", DnDConstants.WEAPON_CATEGORIES, weaponCatIdx, { weaponCatIdx = it })
                DropdownSelector("Tipo attacco", DnDConstants.WEAPON_TYPES, attackTypeIdx, { attackTypeIdx = it })
                AppCheckRow("Equipaggiata", equipped, { equipped = it })
                AppCheckRow("Competente (override manuale)", manualProficient, { manualProficient = it })
                AppCheckRow("A due mani", twoHanded, { twoHanded = it })
                AppTextField("Dadi danno (es. 1d6, 2d4)", dice, { dice = it })
                DropdownSelector("Tipo di danno", damageTypesWithNone, dmgTypeIdx, { dmgTypeIdx = it })
                DropdownSelector("Caratteristica tiro per colpire", DnDConstants.ABILITY_NAMES, atkAbilityIdx, { atkAbilityIdx = it })
                DropdownSelector("Caratteristica danno", DnDConstants.ABILITY_NAMES, dmgAbilityIdx, { dmgAbilityIdx = it })
                AppIntField("Bonus extra al tiro per colpire", attackBonus, { attackBonus = it })
                AppIntField("Bonus extra ai danni", damageBonus, { damageBonus = it })
                if (DnDConstants.WEAPON_TYPES[attackTypeIdx] == "Distanza") {
                    AppTextField("Gittata (${distanceUnit.shortLabel}, es. 16/64)", rangeText, { rangeText = it })
                } else {
                    AppTextField("Portata (${distanceUnit.shortLabel}, es. 1)", reachText, { reachText = it })
                }
                AppTextField("Proprietà (es. Accurata, Leggera)", properties, { properties = it })
            }

            "Armatura" -> {
                DropdownSelector("Categoria armatura", DnDConstants.ARMOR_CATEGORIES, armorCatIdx, {
                    armorCatIdx = it
                    val cat = DnDConstants.ARMOR_CATEGORIES[it]
                    armorBase = CharacterRules.defaultArmorBase(cat)
                    val cap = CharacterRules.defaultDexterityCap(cat)
                    maxDexIdx = if (cap < 0) 0 else cap + 1
                })
                AppCheckRow("Indossata", equipped, { equipped = it })
                AppCheckRow("Competente (override manuale)", manualProficient, { manualProficient = it })
                AppIntField("CA base armatura", armorBase, { armorBase = it })
                DropdownSelector("Bonus DES massimo", DnDConstants.DEX_CAP_LABELS, maxDexIdx, { maxDexIdx = it })
                AppIntField("Bonus magico / extra CA", armorClassBonus, { armorClassBonus = it })
            }

            "Scudo" -> {
                AppCheckRow("Equipaggiato", equipped, { equipped = it })
                AppCheckRow("Competente (override manuale)", manualProficient, { manualProficient = it })
                AppIntField("Bonus CA scudo (es. 2)", armorClassBonus, { armorClassBonus = it })
            }

            "Consumabile" -> {
                AppIntField("Quantità", quantity, { quantity = maxOf(1, it) })
                AppIntField("Usi per unità", usesPerUnit, { usesPerUnit = maxOf(1, it) })
            }

            else -> {
                AppIntField("Quantità", quantity, { quantity = maxOf(1, it) })
            }
        }

        AppIntField("Peso unitario (lb)", weight, { weight = maxOf(0, it) })
        AppTextField("Descrizione / note", description, { description = it })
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