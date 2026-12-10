package it.dnd.scheda

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

private data class HitDieDraft(
    val id: String = UUID.randomUUID().toString(),
    val className: String = "",
    val dieSizeIdx: Int = 1, // default d8
    val count: Int = 1
)

private data class CharacterProfileDraft(
    val name: String,
    val hitDice: List<HitDieDraft>,
    val hpMax: Int,
    val speedText: String,
    val swimSpeedText: String,
    val flySpeedText: String,
    val portraitUri: String,
    val isSpellcaster: Boolean,
    val castingAbilityIdx: Int,
    val weaponProfs: Map<String, Boolean>,
    val armorProfs: Map<String, Boolean>
) {
    val totalLevel: Int
        get() = hitDice.sumOf { maxOf(1, it.count) }.coerceAtLeast(1)
}

private fun CharacterSheet.toProfileDraft(distanceUnit: DistanceUnit): CharacterProfileDraft {
    val initialEntries = effectiveHitDice.map { entry ->
        HitDieDraft(
            id = entry.id.ifBlank { UUID.randomUUID().toString() },
            className = entry.className,
            dieSizeIdx = DnDConstants.HIT_DIE_SIZES.indexOf(entry.dieSize).coerceAtLeast(0),
            count = entry.count.coerceAtLeast(1)
        )
    }

    return CharacterProfileDraft(
        name = name,
        hitDice = initialEntries,
        hpMax = hpMax,
        speedText = distanceUnit.format(speed, includeUnit = false),
        swimSpeedText = distanceUnit.format(swimSpeed, includeUnit = false),
        flySpeedText = distanceUnit.format(flySpeed, includeUnit = false),
        portraitUri = portraitUri,
        isSpellcaster = isSpellcaster,
        castingAbilityIdx = DnDConstants.CASTING_ABILITY_KEYS.indexOf(castingAbility).coerceAtLeast(0),
        weaponProfs = weaponProficiencies,
        armorProfs = armorProficiencies
    )
}

private fun CharacterSheet.applyProfileDraft(
    draft: CharacterProfileDraft,
    distanceUnit: DistanceUnit
): CharacterSheet {
    val normalizedEntries = draft.hitDice
        .map { item ->
            HitDieEntry(
                id = item.id.ifBlank { UUID.randomUUID().toString() },
                className = item.className.trim(),
                dieSize = DnDConstants.HIT_DIE_SIZES[item.dieSizeIdx],
                count = item.count.coerceIn(1, 20)
            )
        }
        .ifEmpty {
            listOf(HitDieEntry(className = "", dieSize = 8, count = 1))
        }

    val newTotalLevel = normalizedEntries.sumOf { it.count }.coerceAtLeast(1)
    val totalsBySize = normalizedEntries
        .groupBy { it.dieSize }
        .mapValues { (_, items) -> items.sumOf { it.count } }

    val previousTotalsBySize = effectiveHitDice
        .groupBy { it.dieSize }
        .mapValues { (_, items) -> items.sumOf { it.count } }

    val effectivePreviousUsedBySize =
        if (hitDiceUsedBySize.isEmpty() && hitDiceUsed > 0 && previousTotalsBySize.size == 1) {
            mapOf(previousTotalsBySize.keys.first() to hitDiceUsed)
        } else {
            hitDiceUsedBySize
        }

    // Mantiene i dadi già spesi entro i nuovi massimali per ciascuna taglia di dado
    val clampedUsedBySize = totalsBySize.mapValues { (dieSize, maxForDie) ->
        (effectivePreviousUsedBySize[dieSize] ?: 0).coerceIn(0, maxForDie)
    }

    val safeHpMax = draft.hpMax.coerceIn(1, 9999)
    val safeHpCurrent = if (hpCurrent >= hpMax) safeHpMax else hpCurrent.coerceIn(0, safeHpMax)
    val walkCells = (distanceUnit.parseToCells(draft.speedText) ?: speed).coerceIn(0, 200)
    val swimCells = (distanceUnit.parseToCells(draft.swimSpeedText) ?: swimSpeed).coerceIn(0, 200)
    val flyCells = (distanceUnit.parseToCells(draft.flySpeedText) ?: flySpeed).coerceIn(0, 200)

    val primaryEntry = normalizedEntries.first()

    return copy(
        name = draft.name.trim().ifBlank { "Personaggio" },
        hitDice = normalizedEntries,
        hitDiceUsedBySize = clampedUsedBySize,
        shortRestsUsed = shortRestsUsed.coerceIn(0, newTotalLevel),
        // Campi legacy mantenuti allineati per retrocompatibilità
        className = normalizedEntries
            .mapNotNull { it.className.takeIf(String::isNotBlank) }
            .joinToString(" / "),
        level = newTotalLevel,
        hitDie = primaryEntry.dieSize,
        hitDiceUsed = clampedUsedBySize.values.sum().coerceIn(0, newTotalLevel),
        hpMax = safeHpMax,
        hpCurrent = safeHpCurrent,
        speed = walkCells,
        swimSpeed = swimCells,
        flySpeed = flyCells,
        portraitUri = draft.portraitUri,
        isSpellcaster = draft.isSpellcaster,
        castingAbility = DnDConstants.CASTING_ABILITY_KEYS[draft.castingAbilityIdx],
        weaponProficiencies = draft.weaponProfs,
        armorProficiencies = draft.armorProfs
    )
}

@Composable
fun EditCharacterProfileDialog(
    sheet: CharacterSheet,
    bridge: PlatformBridge,
    distanceUnit: DistanceUnit,
    onDismiss: () -> Unit,
    onSave: (CharacterSheet) -> Unit
) {
    var draft by remember(sheet, distanceUnit) {
        mutableStateOf(sheet.toProfileDraft(distanceUnit))
    }

    FormDialog(
        title = "Scheda personaggio",
        onDismiss = onDismiss,
        onSave = { onSave(sheet.applyProfileDraft(draft, distanceUnit)) }
    ) {
        CharacterPortraitPickerRow(
            portraitUri = draft.portraitUri,
            bridge = bridge,
            onPortraitChange = { draft = draft.copy(portraitUri = it) }
        )

        AppTextField("Nome personaggio", draft.name, { draft = draft.copy(name = it) })

        HitDiceClassesEditor(
            entries = draft.hitDice,
            totalLevel = draft.totalLevel,
            onChange = { updated -> draft = draft.copy(hitDice = updated) }
        )

        AppIntField("Punti ferita massimi", draft.hpMax, { draft = draft.copy(hpMax = it) })
        AppTextField("Velocità a terra (${distanceUnit.shortLabel})", draft.speedText, { draft = draft.copy(speedText = it) })
        AppTextField("Velocità in acqua (${distanceUnit.shortLabel})", draft.swimSpeedText, { draft = draft.copy(swimSpeedText = it) })
        AppTextField("Velocità di volo (${distanceUnit.shortLabel})", draft.flySpeedText, { draft = draft.copy(flySpeedText = it) })

        AppCheckRow("Incantatore di incantesimi", draft.isSpellcaster, { draft = draft.copy(isSpellcaster = it) })
        if (draft.isSpellcaster) {
            DropdownSelector(
                label = "Caratteristica da incantatore",
                options = DnDConstants.CASTING_ABILITY_LABELS,
                selectedIndex = draft.castingAbilityIdx,
                onSelect = { draft = draft.copy(castingAbilityIdx = it) }
            )
        }

        ProficiencyChecklistSection(
            title = "COMPETENZE NELLE ARMI",
            categories = DnDConstants.WEAPON_CATEGORIES,
            proficiencies = draft.weaponProfs,
            onToggle = { cat, checked ->
                draft = draft.copy(weaponProfs = draft.weaponProfs.toMutableMap().apply { put(cat, checked) })
            }
        )

        ProficiencyChecklistSection(
            title = "COMPETENZE NELLE ARMATURE",
            categories = DnDConstants.ARMOR_PROFICIENCY_CATEGORIES,
            proficiencies = draft.armorProfs,
            onToggle = { cat, checked ->
                draft = draft.copy(armorProfs = draft.armorProfs.toMutableMap().apply { put(cat, checked) })
            }
        )
    }
}

@Composable
private fun HitDiceClassesEditor(
    entries: List<HitDieDraft>,
    totalLevel: Int,
    onChange: (List<HitDieDraft>) -> Unit
) {
    HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    ) {
        Text(
            text = "DADI VITA E CLASSI",
            color = AppColors.Gold,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "Livello totale: $totalLevel",
            color = AppColors.Teal,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.forEachIndexed { idx, entry ->
            key(entry.id) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.Bg.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .border(
                            width = 1.dp,
                            color = AppColors.Gold.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "CLASSE ${idx + 1}",
                            color = AppColors.Gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (entries.size > 1) {
                            SmallActionButton(
                                label = "Rimuovi",
                                color = AppColors.RedAccent,
                                onClick = {
                                    onChange(entries.toMutableList().apply { removeAt(idx) })
                                },
                                height = 30.dp
                            )
                        }
                    }

                    AppTextField(
                        label = "Classe associata (es. Mago, Bardo, Ladro)",
                        value = entry.className,
                        onValueChange = { newClass ->
                            onChange(entries.toMutableList().apply {
                                this[idx] = entry.copy(className = newClass)
                            })
                        }
                    )

                    DropdownSelector(
                        label = "Tipo dado vita",
                        options = DnDConstants.HIT_DIE_LABELS,
                        selectedIndex = entry.dieSizeIdx,
                        onSelect = { selectedIdx ->
                            onChange(entries.toMutableList().apply {
                                this[idx] = entry.copy(dieSizeIdx = selectedIdx)
                            })
                        }
                    )

                    AppIntField(
                        label = "Numero di dadi vita (livelli nella classe)",
                        value = entry.count,
                        onValueChange = { newCount ->
                            onChange(entries.toMutableList().apply {
                                this[idx] = entry.copy(count = maxOf(1, newCount))
                            })
                        }
                    )
                }
            }
        }
    }

    SmallActionButton(
        label = "+ Aggiungi dado vita / classe",
        color = AppColors.Teal,
        onClick = {
            onChange(entries + HitDieDraft())
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        height = 40.dp
    )
    HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
private fun CharacterPortraitPickerRow(
    portraitUri: String,
    bridge: PlatformBridge,
    onPortraitChange: (String) -> Unit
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
                onClick = { bridge.pickPortraitImage { selected -> onPortraitChange(selected) } },
                height = 42.dp
            )
            if (portraitUri.isNotBlank()) {
                SmallActionButton(
                    label = "RIMUOVI FOTO",
                    color = AppColors.RedAccent,
                    onClick = { onPortraitChange("") },
                    height = 36.dp
                )
            }
        }
    }
}

@Composable
private fun ProficiencyChecklistSection(
    title: String,
    categories: List<String>,
    proficiencies: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit
) {
    HorizontalDivider(color = AppColors.CardLight, modifier = Modifier.padding(vertical = 8.dp))
    Text(title, color = AppColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    categories.forEach { cat ->
        AppCheckRow(
            label = cat,
            checked = proficiencies[cat] == true,
            onCheckedChange = { onToggle(cat, it) }
        )
    }
}