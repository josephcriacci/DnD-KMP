package it.dnd.scheda.ui.tabs.companion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.CompanionSheet
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.WeightUnit
import it.dnd.scheda.domain.rules.CompanionRules
import it.dnd.scheda.domain.rules.DnDConstants
import it.dnd.scheda.ui.components.AbilitiesSection
import it.dnd.scheda.ui.components.AppCheckRow
import it.dnd.scheda.ui.components.AppIntField
import it.dnd.scheda.ui.components.AppTextField
import it.dnd.scheda.ui.components.ConditionsSelectionDialog
import it.dnd.scheda.ui.components.FormDialog
import it.dnd.scheda.ui.components.HpDamageOrHealDialog
import it.dnd.scheda.ui.components.NumberInputDialog
import it.dnd.scheda.ui.components.SavingThrowsSection
import it.dnd.scheda.ui.components.SectionCard
import it.dnd.scheda.ui.components.SkillsSection
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.components.TempAcDialog
import it.dnd.scheda.ui.theme.AppColors
import java.util.UUID

@Composable
fun CompanionTabContent(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    weightUnit: WeightUnit,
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
                weightUnit = weightUnit,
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
    weightUnit: WeightUnit,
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

    val abilitiesBlock: @Composable () -> Unit = {
        AbilitiesSection(
            sheet = companionAsSheet,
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
    }

    val savesBlock: @Composable () -> Unit = {
        SavingThrowsSection(
            sheet = companionAsSheet,
            isEditing = isEditingSaves,
            tempSavingThrows = tempSaves,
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

    fun toggleSkillsEdit() {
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

                abilitiesBlock()
                savesBlock()

                SkillsSection(
                    sheet = companionAsSheet,
                    twoColumns = false,
                    isEditing = isEditingSkills,
                    tempSkills = tempSkills,
                    onToggleEdit = ::toggleSkillsEdit,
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
                    weightUnit = weightUnit,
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
                        abilitiesBlock()
                        savesBlock()
                    }
                }

                SkillsSection(
                    sheet = companionAsSheet,
                    twoColumns = true,
                    isEditing = isEditingSkills,
                    tempSkills = tempSkills,
                    onToggleEdit = ::toggleSkillsEdit,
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
                        CompanionFeaturesSection(
                            companion = companion,
                            onUpdateCompanion = onUpdateCompanion
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        CompanionEquipmentSection(
                            companion = companion,
                            distanceUnit = distanceUnit,
                            weightUnit = weightUnit,
                            onUpdateCompanion = onUpdateCompanion
                        )
                    }
                }
            }
        }
    }

    if (showHpModal) {
        HpDamageOrHealDialog(
            hpCurrent = companion.hpCurrent,
            hpMax = companion.hpMax,
            tempHp = companion.tempHp,
            title = "Punti Ferita Companion",
            setTempHpLabel = "IMPOSTA PF TEMPORANEI",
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
        TempAcDialog(
            baseAc = baseAc,
            currentBonus = companion.tempAcBonus,
            currentNote = companion.tempAcNote,
            showFullQuickEffects = false,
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
        ConditionsSelectionDialog(
            activeConditions = companion.conditions,
            title = "Condizioni Companion",
            headerText = { count -> "Condizioni attive ($count):" },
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
        AppTextField("Tipo / Ruolo (es. Famiglio, Animale Compagno, Cavalcatura)", roleOrType, { roleOrType = it })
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
