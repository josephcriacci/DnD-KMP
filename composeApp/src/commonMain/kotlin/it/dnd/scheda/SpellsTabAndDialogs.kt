package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import java.util.UUID

// ==================== TAB INCANTESIMI ====================

@Composable
fun SpellsTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    var editingSpell by remember { mutableStateOf<Pair<Int, SpellItem>?>(null) }
    var inspectSpell by remember { mutableStateOf<SpellItem?>(null) }
    var showEditSlotsDialog by remember { mutableStateOf(false) }
    var expandedLevels by remember { mutableStateOf(setOf<Int>()) }

    var isEditingPreparedSpells by remember { mutableStateOf(false) }
    var tempCantripLimit by remember { mutableIntStateOf(sheet.cantripLimit.coerceIn(0, 99)) }
    var tempPreparedLimit by remember { mutableIntStateOf(sheet.preparedSpellLimit.coerceIn(0, 99)) }
    var tempSelectedFlags by remember {
        mutableStateOf(
            sheet.spells.map { sp ->
                if (sp.level == 0) sp.cantripKnown else sp.prepared
            }
        )
    }

    if (!sheet.isSpellcaster) {
        SectionCard(title = "INCANTESIMI", icon = "✧", accent = AppColors.Teal) {
            Text(
                text = "Questo personaggio non è impostato come incantatore.\nAttiva \"Incantatore di incantesimi\" da Modifica personaggio per gestire slot, trucchetti e grimorio.",
                color = AppColors.Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
        return
    }

    val abilityKey = sheet.castingAbility.ifBlank { "int" }
    val abilityMod = CharacterRules.modifier(sheet.stats[abilityKey] ?: 10)
    val spellDc = 8 + sheet.proficiency + abilityMod
    val spellAtk = sheet.proficiency + abilityMod

    val currentCantripsCount = if (isEditingPreparedSpells) {
        sheet.spells.indices.count { i ->
            sheet.spells[i].level == 0 && tempSelectedFlags.getOrElse(i) { false }
        }
    } else {
        sheet.spells.count { it.level == 0 && it.cantripKnown }
    }

    val currentPreparedCount = if (isEditingPreparedSpells) {
        sheet.spells.indices.count { i ->
            sheet.spells[i].level > 0 && tempSelectedFlags.getOrElse(i) { false }
        }
    } else {
        sheet.spells.count { it.level > 0 && it.prepared }
    }

    val displayCantripLimit = if (isEditingPreparedSpells) tempCantripLimit else sheet.cantripLimit
    val displayPreparedLimit = if (isEditingPreparedSpells) tempPreparedLimit else sheet.preparedSpellLimit

    AdaptiveMasonryColumns(
        maxDesktopColumns = 2,
        blocks = listOf(
            // COLONNA 1: Statistiche Incantesimi + Slot Incantesimo
            {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

                    SectionCard(
                        title = "SLOT INCANTESIMO",
                        icon = "✧",
                        accent = AppColors.Gold,
                        actionLabel = "MODIFICA",
                        actionColor = AppColors.Gold,
                        onAction = { showEditSlotsDialog = true }
                    ) {
                        Text(
                            text = "Tocca − per usare uno slot e + per ripristinarlo.",
                            color = AppColors.Muted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        for (row in 0 until 3) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = if (row < 2) 8.dp else 0.dp)
                            ) {
                                for (col in 0 until 3) {
                                    val lvl = row * 3 + col + 1
                                    val slot = sheet.slots[lvl.toString()] ?: SpellSlot()
                                    val max = maxOf(0, slot.max)
                                    val used = slot.used.coerceIn(0, max)
                                    val remaining = max - used

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(AppColors.CardLight, RoundedCornerShape(12.dp))
                                            .padding(horizontal = 4.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = remaining.toString(),
                                            color = AppColors.Teal,
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${lvl}° livello",
                                            color = AppColors.Muted,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Surface(
                                                onClick = {
                                                    if (max > 0 && used < max) {
                                                        val next = sheet.slots.toMutableMap()
                                                        next[lvl.toString()] = SpellSlot(max = max, used = used + 1)
                                                        onUpdateSheet(sheet.copy(slots = next))
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = AppColors.Card,
                                                modifier = Modifier.weight(1f).height(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("−", color = AppColors.Muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    if (max > 0 && used > 0) {
                                                        val next = sheet.slots.toMutableMap()
                                                        next[lvl.toString()] = SpellSlot(max = max, used = used - 1)
                                                        onUpdateSheet(sheet.copy(slots = next))
                                                    }
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = AppColors.Card,
                                                modifier = Modifier.weight(1f).height(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("+", color = AppColors.Teal, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },

            // COLONNA 2: Incantesimi Conosciuti (Grimorio)
            {
                SectionCard(
                    title = "INCANTESIMI CONOSCIUTI",
                    icon = "✧",
                    accent = AppColors.Teal,
                    actionLabel = if (isEditingPreparedSpells) "SALVA" else "MODIFICA",
                    actionColor = if (isEditingPreparedSpells) AppColors.Gold else AppColors.Teal,
                    onAction = {
                        if (!isEditingPreparedSpells) {
                            tempCantripLimit = sheet.cantripLimit.coerceIn(0, 99)
                            tempPreparedLimit = sheet.preparedSpellLimit.coerceIn(0, 99)
                            tempSelectedFlags = sheet.spells.map { sp ->
                                if (sp.level == 0) sp.cantripKnown else sp.prepared
                            }
                            isEditingPreparedSpells = true
                        } else {
                            if (currentCantripsCount <= tempCantripLimit && currentPreparedCount <= tempPreparedLimit) {
                                val updatedSpells = sheet.spells.mapIndexed { idx, sp ->
                                    val sel = tempSelectedFlags.getOrElse(idx) { false }
                                    if (sp.level == 0) {
                                        sp.copy(cantripKnown = sel, prepared = false)
                                    } else {
                                        sp.copy(prepared = sel, cantripKnown = false)
                                    }
                                }
                                onUpdateSheet(
                                    sheet.copy(
                                        cantripLimit = tempCantripLimit,
                                        preparedSpellLimit = tempPreparedLimit,
                                        spells = updatedSpells
                                    )
                                )
                                isEditingPreparedSpells = false
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Trucchetti: $currentCantripsCount / $displayCantripLimit  ·  Incantesimi preparati: $currentPreparedCount / $displayPreparedLimit",
                        color = AppColors.Text,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    if (isEditingPreparedSpells) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .background(AppColors.CardLight, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Max Trucchetti", color = AppColors.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                StepIconButton("−", AppColors.Muted, size = 34.dp, onClick = {
                                    if (tempCantripLimit > 0) tempCantripLimit--
                                })
                                Text(
                                    text = tempCantripLimit.toString(),
                                    color = AppColors.Teal,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(44.dp)
                                )
                                StepIconButton("+", AppColors.Teal, size = 34.dp, onClick = {
                                    if (tempCantripLimit < 99) tempCantripLimit++
                                })
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Max Incantesimi preparati", color = AppColors.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                StepIconButton("−", AppColors.Muted, size = 34.dp, onClick = {
                                    if (tempPreparedLimit > 0) tempPreparedLimit--
                                })
                                Text(
                                    text = tempPreparedLimit.toString(),
                                    color = AppColors.Gold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(44.dp)
                                )
                                StepIconButton("+", AppColors.Gold, size = 34.dp, onClick = {
                                    if (tempPreparedLimit < 99) tempPreparedLimit++
                                })
                            }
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
                        for (lvl in 0..9) {
                            val levelIndices = sheet.spells.indices.filter { sheet.spells[it].level == lvl }
                            if (levelIndices.isEmpty()) continue

                            val sortedLevelIndices = CharacterRules.sortByItalianName(
                                levelIndices.map { sheet.spells[it].name }
                            ).map { levelIndices[it] }

                            val isExpanded = lvl in expandedLevels
                            val levelLabel = DnDConstants.SPELL_LEVEL_LABELS[lvl].uppercase()
                            val headerText = "${if (isExpanded) "▾  " else "▸  "}$levelLabel (${sortedLevelIndices.size})"

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .background(AppColors.CardLight, RoundedCornerShape(10.dp))
                                        .clickable {
                                            expandedLevels = if (isExpanded) expandedLevels - lvl else expandedLevels + lvl
                                        }
                                        .padding(horizontal = 10.dp)
                                ) {
                                    Text(
                                        text = headerText,
                                        color = AppColors.Gold,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (isExpanded) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        sortedLevelIndices.forEach { idx ->
                                            val spell = sheet.spells[idx]
                                            val isCantrip = spell.level == 0
                                            val isSelected = if (isEditingPreparedSpells) {
                                                tempSelectedFlags.getOrElse(idx) { false }
                                            } else {
                                                if (isCantrip) spell.cantripKnown else spell.prepared
                                            }

                                            SpellCardItem(
                                                spell = spell,
                                                isSelected = isSelected,
                                                isEditingPrepared = isEditingPreparedSpells,
                                                onToggleChecked = { checked ->
                                                    val currentCount = if (isCantrip) currentCantripsCount else currentPreparedCount
                                                    val maxAllowed = if (isCantrip) tempCantripLimit else tempPreparedLimit
                                                    if (!checked || currentCount < maxAllowed) {
                                                        tempSelectedFlags = tempSelectedFlags.toMutableList().apply {
                                                            if (idx < size) this[idx] = checked
                                                        }
                                                    }
                                                },
                                                onEdit = { editingSpell = idx to spell },
                                                onDelete = {
                                                    val copy = sheet.spells.toMutableList()
                                                    copy.removeAt(idx)
                                                    onUpdateSheet(sheet.copy(spells = copy))
                                                },
                                                onInspect = { inspectSpell = spell }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!isEditingPreparedSpells) {
                        Spacer(Modifier.height(4.dp))
                        SmallActionButton(
                            label = "+ AGGIUNGI INCANTESIMO",
                            color = AppColors.Teal,
                            onClick = { editingSpell = -1 to SpellItem() },
                            modifier = Modifier.fillMaxWidth(),
                            height = 48.dp
                        )
                    }
                }
            }
        )
    )

    if (showEditSlotsDialog) {
        var tempMaxSlots by remember {
            mutableStateOf((1..9).associateWith { sheet.slots[it.toString()]?.max ?: 0 })
        }
        FormDialog(
            title = "Slot incantesimo",
            onDismiss = { showEditSlotsDialog = false },
            onSave = {
                val nextSlots = (1..9).associate { lvl ->
                    val newMax = maxOf(0, tempMaxSlots[lvl] ?: 0)
                    val oldUsed = sheet.slots[lvl.toString()]?.used ?: 0
                    lvl.toString() to SpellSlot(max = newMax, used = oldUsed.coerceIn(0, newMax))
                }
                onUpdateSheet(sheet.copy(slots = nextSlots))
                showEditSlotsDialog = false
            }
        ) {
            for (lvl in 1..9) {
                AppIntField(
                    label = "Slot di livello $lvl",
                    value = tempMaxSlots[lvl] ?: 0,
                    onValueChange = { v ->
                        tempMaxSlots = tempMaxSlots.toMutableMap().apply { put(lvl, v.coerceIn(0, 99)) }
                    }
                )
            }
        }
    }

    editingSpell?.let { (index, spell) ->
        SpellFormDialog(
            initialSpell = spell,
            isNew = index < 0,
            onDismiss = { editingSpell = null },
            onSave = { saved ->
                val list = sheet.spells.toMutableList()
                if (index < 0) list.add(saved) else list[index] = saved
                onUpdateSheet(sheet.copy(spells = list))
                editingSpell = null
            }
        )
    }

    inspectSpell?.let { spell ->
        val lvlLabel = DnDConstants.SPELL_LEVEL_LABELS.getOrElse(spell.level) { "Trucchetto" }
        val meta = buildList {
            if (spell.concentration) add("Concentrazione" to "Sì")
            if (spell.level == 0 && spell.cantripKnown) add("Stato" to "Conosciuto")
            if (spell.level > 0 && spell.prepared) add("Stato" to "Preparato")
        }
        val sub = buildString {
            append(lvlLabel)
            if (spell.school.isNotBlank()) append(" · ").append(spell.school)
            if (spell.ritual) append(" (Rituale)")
        }
        DetailsOverlayDialog(
            title = spell.name,
            subtitle = sub,
            metadata = meta,
            description = spell.description,
            onDismiss = { inspectSpell = null }
        )
    }
}

@Composable
private fun SpellCardItem(
    spell: SpellItem,
    isSelected: Boolean,
    isEditingPrepared: Boolean,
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
        modifier = Modifier.fillMaxWidth()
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
}

@Composable
private fun SpellTagBadge(letter: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent),
        modifier = Modifier.size(24.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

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

// ==================== DIALOGO MODIFICA PERSONAGGIO ====================

@Composable
fun EditCharacterProfileDialog(
    sheet: CharacterSheet,
    bridge: PlatformBridge,
    distanceUnit: DistanceUnit,
    onDismiss: () -> Unit,
    onSave: (CharacterSheet) -> Unit
) {
    var name by remember { mutableStateOf(sheet.name) }
    var className by remember { mutableStateOf(sheet.className) }
    var level by remember { mutableIntStateOf(sheet.level) }
    var hpMax by remember { mutableIntStateOf(sheet.hpMax) }
    var speedText by remember { mutableStateOf(distanceUnit.format(sheet.speed, includeUnit = false)) }
    var swimSpeedText by remember { mutableStateOf(distanceUnit.format(sheet.swimSpeed, includeUnit = false)) }
    var flySpeedText by remember { mutableStateOf(distanceUnit.format(sheet.flySpeed, includeUnit = false)) }
    var hitDieIdx by remember {
        mutableIntStateOf(DnDConstants.HIT_DIE_SIZES.indexOf(sheet.hitDie).coerceAtLeast(0))
    }
    var portraitUri by remember { mutableStateOf(sheet.portraitUri) }

    var isSpellcaster by remember { mutableStateOf(sheet.isSpellcaster) }
    var castingAbilityIdx by remember {
        mutableIntStateOf(DnDConstants.CASTING_ABILITY_KEYS.indexOf(sheet.castingAbility).coerceAtLeast(0))
    }

    var weaponProfs by remember { mutableStateOf(sheet.weaponProficiencies) }
    var armorProfs by remember { mutableStateOf(sheet.armorProficiencies) }

    FormDialog(
        title = "Scheda personaggio",
        onDismiss = onDismiss,
        onSave = {
            val safeLevel = level.coerceIn(1, 20)
            val safeHpMax = hpMax.coerceIn(1, 9999)
            val safeHpCurrent = if (sheet.hpCurrent >= sheet.hpMax) {
                safeHpMax
            } else {
                sheet.hpCurrent.coerceIn(0, safeHpMax)
            }
            val walkCells = (distanceUnit.parseToCells(speedText) ?: sheet.speed).coerceIn(0, 200)
            val swimCells = (distanceUnit.parseToCells(swimSpeedText) ?: sheet.swimSpeed).coerceIn(0, 200)
            val flyCells = (distanceUnit.parseToCells(flySpeedText) ?: sheet.flySpeed).coerceIn(0, 200)
            onSave(
                sheet.copy(
                    name = name.trim().ifBlank { "Personaggio" },
                    className = className.trim(),
                    level = safeLevel,
                    hpMax = safeHpMax,
                    hpCurrent = safeHpCurrent,
                    speed = walkCells,
                    swimSpeed = swimCells,
                    flySpeed = flyCells,
                    hitDie = DnDConstants.HIT_DIE_SIZES[hitDieIdx],
                    hitDiceUsed = sheet.hitDiceUsed.coerceIn(0, safeLevel),
                    portraitUri = portraitUri,
                    isSpellcaster = isSpellcaster,
                    castingAbility = DnDConstants.CASTING_ABILITY_KEYS[castingAbilityIdx],
                    weaponProficiencies = weaponProfs,
                    armorProficiencies = armorProfs
                )
            )
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            CharacterPortrait(uriOrPath = portraitUri, bridge = bridge, size = 64.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SmallActionButton(
                    label = "SCEGLI FOTO",
                    color = AppColors.Teal,
                    onClick = { bridge.pickPortraitImage { selected -> portraitUri = selected } },
                    height = 42.dp
                )
                if (portraitUri.isNotBlank()) {
                    SmallActionButton(
                        label = "RIMUOVI FOTO",
                        color = AppColors.RedAccent,
                        onClick = { portraitUri = "" },
                        height = 36.dp
                    )
                }
            }
        }

        AppTextField("Nome personaggio", name, { name = it })
        AppTextField("Classe (facoltativa)", className, { className = it })
        AppIntField("Livello", level, { level = it })
        AppIntField("Punti ferita massimi", hpMax, { hpMax = it })
        AppTextField("Velocità a terra (${distanceUnit.shortLabel})", speedText, { speedText = it })
        AppTextField("Velocità in acqua (${distanceUnit.shortLabel})", swimSpeedText, { swimSpeedText = it })
        AppTextField("Velocità di volo (${distanceUnit.shortLabel})", flySpeedText, { flySpeedText = it })
        DropdownSelector("Dado vita", DnDConstants.HIT_DIE_LABELS, hitDieIdx, { hitDieIdx = it })
        AppCheckRow("Incantatore di incantesimi", isSpellcaster, { isSpellcaster = it })
        if (isSpellcaster) {
            DropdownSelector(
                label = "Caratteristica da incantatore",
                options = DnDConstants.CASTING_ABILITY_LABELS,
                selectedIndex = castingAbilityIdx,
                onSelect = { castingAbilityIdx = it }
            )
        }

        HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
        Text("COMPETENZE NELLE ARMI", color = AppColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        DnDConstants.WEAPON_CATEGORIES.forEach { cat ->
            val checked = weaponProfs[cat] == true
            AppCheckRow(cat, checked, { next ->
                weaponProfs = weaponProfs.toMutableMap().apply { put(cat, next) }
            })
        }

        HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
        Text("COMPETENZE NELLE ARMATURE", color = AppColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        DnDConstants.ARMOR_PROFICIENCY_CATEGORIES.forEach { cat ->
            val checked = armorProfs[cat] == true
            AppCheckRow(cat, checked, { next ->
                armorProfs = armorProfs.toMutableMap().apply { put(cat, next) }
            })
        }
    }
}
