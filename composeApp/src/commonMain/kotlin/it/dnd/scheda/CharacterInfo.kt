package it.dnd.scheda

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class CharacterProfileDraft(
    val name: String,
    val className: String,
    val level: Int,
    val hpMax: Int,
    val speedText: String,
    val swimSpeedText: String,
    val flySpeedText: String,
    val hitDieIdx: Int,
    val portraitUri: String,
    val isSpellcaster: Boolean,
    val castingAbilityIdx: Int,
    val weaponProfs: Map<String, Boolean>,
    val armorProfs: Map<String, Boolean>
)

private fun CharacterSheet.toProfileDraft(distanceUnit: DistanceUnit) = CharacterProfileDraft(
    name = name,
    className = className,
    level = level,
    hpMax = hpMax,
    speedText = distanceUnit.format(speed, includeUnit = false),
    swimSpeedText = distanceUnit.format(swimSpeed, includeUnit = false),
    flySpeedText = distanceUnit.format(flySpeed, includeUnit = false),
    hitDieIdx = DnDConstants.HIT_DIE_SIZES.indexOf(hitDie).coerceAtLeast(0),
    portraitUri = portraitUri,
    isSpellcaster = isSpellcaster,
    castingAbilityIdx = DnDConstants.CASTING_ABILITY_KEYS.indexOf(castingAbility).coerceAtLeast(0),
    weaponProfs = weaponProficiencies,
    armorProfs = armorProficiencies
)

private fun CharacterSheet.applyProfileDraft(
    draft: CharacterProfileDraft,
    distanceUnit: DistanceUnit
): CharacterSheet {
    val safeLevel = draft.level.coerceIn(1, 20)
    val safeHpMax = draft.hpMax.coerceIn(1, 9999)
    val safeHpCurrent = if (hpCurrent >= hpMax) safeHpMax else hpCurrent.coerceIn(0, safeHpMax)
    val walkCells = (distanceUnit.parseToCells(draft.speedText) ?: speed).coerceIn(0, 200)
    val swimCells = (distanceUnit.parseToCells(draft.swimSpeedText) ?: swimSpeed).coerceIn(0, 200)
    val flyCells = (distanceUnit.parseToCells(draft.flySpeedText) ?: flySpeed).coerceIn(0, 200)

    return copy(
        name = draft.name.trim().ifBlank { "Personaggio" },
        className = draft.className.trim(),
        level = safeLevel,
        hpMax = safeHpMax,
        hpCurrent = safeHpCurrent,
        speed = walkCells,
        swimSpeed = swimCells,
        flySpeed = flyCells,
        hitDie = DnDConstants.HIT_DIE_SIZES[draft.hitDieIdx],
        hitDiceUsed = hitDiceUsed.coerceIn(0, safeLevel),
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
        AppTextField("Classe (facoltativa)", draft.className, { draft = draft.copy(className = it) })
        AppIntField("Livello", draft.level, { draft = draft.copy(level = it) })
        AppIntField("Punti ferita massimi", draft.hpMax, { draft = draft.copy(hpMax = it) })
        AppTextField("Velocità a terra (${distanceUnit.shortLabel})", draft.speedText, { draft = draft.copy(speedText = it) })
        AppTextField("Velocità in acqua (${distanceUnit.shortLabel})", draft.swimSpeedText, { draft = draft.copy(swimSpeedText = it) })
        AppTextField("Velocità di volo (${distanceUnit.shortLabel})", draft.flySpeedText, { draft = draft.copy(flySpeedText = it) })
        DropdownSelector("Dado vita", DnDConstants.HIT_DIE_LABELS, draft.hitDieIdx, { draft = draft.copy(hitDieIdx = it) })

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