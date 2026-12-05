package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.Collator
import java.util.Locale

private data class ConditionInfo(
    val name: String,
    val effect: String
)

private val DND_CONDITIONS = listOf(
    ConditionInfo(
        name = "Accecato",
        effect = "• Una creatura accecata non può vedere e fallisce automaticamente qualsiasi prova di caratteristica che richieda la vista.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio, mentre i tiri per colpire della creatura hanno svantaggio."
    ),
    ConditionInfo(
        name = "Affascinato",
        effect = "• Una creatura affascinata non può attaccare chi l'ha affascinata né bersagliarlo con capacità o effetti magici nocivi.\n" +
            "• Chi l'ha affascinata ha vantaggio a qualsiasi prova di caratteristica per interagire socialmente con la creatura."
    ),
    ConditionInfo(
        name = "Afferrato",
        effect = "• La velocità di una creatura afferrata diventa 0 e non può beneficiare di alcun bonus alla sua velocità.\n" +
            "• La condizione termina se chi afferra è incapacitato.\n" +
            "• La condizione termina inoltre se un effetto rimuove la creatura afferrata dalla portata di chi l'afferra o dall'effetto che la trattiene."
    ),
    ConditionInfo(
        name = "Assordato",
        effect = "• Una creatura assordata non può sentire e fallisce automaticamente qualsiasi prova di caratteristica che richieda l'udito."
    ),
    ConditionInfo(
        name = "Avvelenato",
        effect = "• Una creatura avvelenata ha svantaggio ai tiri per colpire e alle prove di caratteristica."
    ),
    ConditionInfo(
        name = "Incapacitato",
        effect = "• Una creatura incapacitata non può effettuare azioni né reazioni."
    ),
    ConditionInfo(
        name = "Indebolimento",
        effect = "L'indebolimento si misura in 6 livelli cumulativi (ogni livello applica anche gli effetti dei livelli precedenti):\n" +
            "• Livello 1: Svantaggio alle prove di caratteristica.\n" +
            "• Livello 2: Velocità dimezzata.\n" +
            "• Livello 3: Svantaggio ai tiri per colpire e ai tiri salvezza.\n" +
            "• Livello 4: Punti ferita massimi dimezzati.\n" +
            "• Livello 5: Velocità ridotta a 0.\n" +
            "• Livello 6: Morte.\n\n" +
            "Un riposo lungo riduce di 1 il livello di indebolimento, purché la creatura abbia mangiato e bevuto."
    ),
    ConditionInfo(
        name = "Invisibile",
        effect = "• Una creatura invisibile è impossibile da vedere senza l'ausilio della magia o di un senso speciale. Ai fini di nascondersi, la creatura è considerata pesantemente oscurata. La sua posizione può essere individuata da qualsiasi rumore che produce o dalle tracce che lascia.\n" +
            "• I tiri per colpire contro la creatura hanno svantaggio, mentre i tiri per colpire della creatura hanno vantaggio."
    ),
    ConditionInfo(
        name = "Paralizzato",
        effect = "• Una creatura paralizzata è incapacitata (non può effettuare azioni né reazioni) e non può muoversi né parlare.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• Qualsiasi attacco che colpisce la creatura è un colpo critico se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura."
    ),
    ConditionInfo(
        name = "Pietrificato",
        effect = "• Una creatura pietrificata viene trasformata, insieme a qualsiasi oggetto non magico che indossa o trasporta, in una sostanza solida inanimata (solitamente pietra). Il suo peso aumenta di dieci volte e cessa di invecchiare.\n" +
            "• La creatura è incapacitata, non può muoversi né parlare ed è inconsapevole di ciò che la circonda.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• La creatura ha resistenza a tutti i danni.\n" +
            "• La creatura è immune al veleno e alle malattie (veleni o malattie già presenti nel suo organismo vengono sospesi, non neutralizzati)."
    ),
    ConditionInfo(
        name = "Privo di sensi",
        effect = "• Una creatura priva di sensi è incapacitata, non può muoversi né parlare ed è inconsapevole di ciò che la circonda.\n" +
            "• La creatura lascia cadere tutto ciò che sta tenendo in mano e cade prona.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio.\n" +
            "• Qualsiasi attacco che colpisce la creatura è un colpo critico se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura."
    ),
    ConditionInfo(
        name = "Prono",
        effect = "• L'unica opzione di movimento di una creatura prona è strisciare, a meno che non si alzi in piedi ponendo così fine alla condizione.\n" +
            "• La creatura ha svantaggio ai tiri per colpire.\n" +
            "• Un tiro per colpire contro la creatura ha vantaggio se l'attaccante si trova entro 1,5 metri (5 piedi) dalla creatura. Altrimenti, il tiro per colpire ha svantaggio."
    ),
    ConditionInfo(
        name = "Spaventato",
        effect = "• Una creatura spaventata ha svantaggio alle prove di caratteristica e ai tiri per colpire mentre la fonte della sua paura è nella sua linea di vista.\n" +
            "• La creatura non può avvicinarsi volontariamente alla fonte della sua paura."
    ),
    ConditionInfo(
        name = "Stordito",
        effect = "• Una creatura stordita è incapacitata (non può effettuare azioni né reazioni), non può muoversi e può parlare solo a fatica.\n" +
            "• La creatura fallisce automaticamente i tiri salvezza su Forza e Destrezza.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio."
    ),
    ConditionInfo(
        name = "Trattenuto",
        effect = "• La velocità di una creatura trattenuta diventa 0 e non può beneficiare di alcun bonus alla sua velocità.\n" +
            "• I tiri per colpire contro la creatura hanno vantaggio, mentre i tiri per colpire della creatura hanno svantaggio.\n" +
            "• La creatura ha svantaggio ai tiri salvezza su Destrezza."
    )
)

@Composable
fun CharacterTabContent(
    sheet: CharacterSheet,
    distanceUnit: DistanceUnit,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    var showHpModal by remember { mutableStateOf(false) }
    var showTempAcDialog by remember { mutableStateOf(false) }
    var showEditStatsDialog by remember { mutableStateOf(false) }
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
                    onEditAll = { showEditStatsDialog = true }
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
                            onEditAll = { showEditStatsDialog = true }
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
                        tempStats = tempStats.toMutableMap().apply { put(key, v.coerceIn(1, 50)) }
                    }
                )
            }
        }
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
    val totalAc = CharacterRules.armorClassTotal(sheet) //baseAc + tempAcBonus
    val hasTempMod = tempAcBonus != 0

    val acColor = when {
        tempAcBonus > 0 -> AppColors.Green //Color(0xFF4CAF50) // Verde per buff (es. Scudo)
        tempAcBonus < 0 -> AppColors.RedAccent //Color(0xFFEF5350) // Rosso per eventuali malus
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
    onEditAll: () -> Unit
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
