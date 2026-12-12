package it.dnd.scheda.ui.tabs.spells

import androidx.compose.runtime.*
import it.dnd.scheda.domain.model.HitDieEntry
import it.dnd.scheda.domain.model.SpellItem
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.DnDConstants
import it.dnd.scheda.ui.components.AppCheckRow
import it.dnd.scheda.ui.components.AppTextField
import it.dnd.scheda.ui.components.DetailsOverlayDialog
import it.dnd.scheda.ui.components.DropdownSelector
import it.dnd.scheda.ui.components.FormDialog
import java.util.UUID

@Composable
internal fun SpellFormDialog(
    initialSpell: SpellItem,
    spellcastingClasses: List<HitDieEntry>,
    defaultCasterClassId: String,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (SpellItem) -> Unit
) {
    var name by remember { mutableStateOf(initialSpell.name) }
    var levelIdx by remember { mutableIntStateOf(initialSpell.level.coerceIn(0, 9)) }
    var schoolIdx by remember {
        mutableIntStateOf(DnDConstants.SPELL_SCHOOLS.indexOf(initialSpell.school).coerceAtLeast(0))
    }
    var casterIdx by remember {
        val targetId = initialSpell.casterClassId.ifBlank { defaultCasterClassId }
        val found = spellcastingClasses.indexOfFirst { it.id == targetId }
        mutableIntStateOf(if (found >= 0) found else 0)
    }
    var concentration by remember { mutableStateOf(initialSpell.concentration) }
    var ritual by remember { mutableStateOf(initialSpell.ritual) }
    var alwaysPrepared by remember { mutableStateOf(initialSpell.alwaysPrepared) }
    var description by remember { mutableStateOf(initialSpell.description) }

    val casterOptions = remember(spellcastingClasses) {
        spellcastingClasses.mapIndexed { idx, entry ->
            val label = CharacterRules.casterClassDisplayName(entry, idx)
            val abil = CharacterRules.abilityName(entry.castingAbility.ifBlank { "int" })
            "$label ($abil)"
        }
    }

    val selectedCaster = spellcastingClasses.getOrNull(casterIdx)
    val canBeAlwaysPrepared = levelIdx > 0 && selectedCaster?.isPreparedCaster == true
    val wasSelected = if (initialSpell.level == 0) initialSpell.cantripKnown else initialSpell.prepared

    FormDialog(
        title = if (isNew) "Nuovo incantesimo" else "Modifica incantesimo",
        onDismiss = onDismiss,
        onSave = {
            val chosenCaster = spellcastingClasses.getOrNull(casterIdx)
            val chosenCasterId = chosenCaster?.id ?: defaultCasterClassId
            val isAlwaysPrepared = levelIdx > 0 && (chosenCaster?.isPreparedCaster == true) && alwaysPrepared
            onSave(
                initialSpell.copy(
                    id = initialSpell.id.ifBlank { UUID.randomUUID().toString() },
                    name = name.trim().ifBlank { "Incantesimo" },
                    level = levelIdx,
                    school = DnDConstants.SPELL_SCHOOLS[schoolIdx],
                    concentration = concentration,
                    ritual = ritual,
                    cantripKnown = levelIdx == 0 && wasSelected,
                    prepared = levelIdx > 0 && wasSelected && !isAlwaysPrepared,
                    alwaysPrepared = isAlwaysPrepared,
                    description = description.trim(),
                    casterClassId = chosenCasterId
                )
            )
        }
    ) {
        AppTextField("Nome", name, { name = it })
        if (spellcastingClasses.size > 1) {
            DropdownSelector(
                label = "Classe incantatore",
                options = casterOptions,
                selectedIndex = casterIdx.coerceIn(0, casterOptions.lastIndex),
                onSelect = { casterIdx = it }
            )
        }
        DropdownSelector("Livello", DnDConstants.SPELL_LEVEL_LABELS, levelIdx, { levelIdx = it })
        DropdownSelector("Scuola di magia", DnDConstants.SPELL_SCHOOLS, schoolIdx, { schoolIdx = it })
        AppCheckRow("Richiede concentrazione", concentration, { concentration = it })
        AppCheckRow("Lanciabile come rituale", ritual, { ritual = it })
        if (canBeAlwaysPrepared) {
            AppCheckRow(
                label = "Sempre preparato (non conta nel limite)",
                checked = alwaysPrepared,
                onCheckedChange = { alwaysPrepared = it }
            )
        }
        AppTextField("Descrizione", description, { description = it }, singleLine = false, minLines = 3)
    }
}

@Composable
internal fun SpellDetailsDialog(
    spell: SpellItem,
    casterClassName: String?,
    isPreparedCaster: Boolean,
    onDismiss: () -> Unit
) {
    val lvlLabel = DnDConstants.SPELL_LEVEL_LABELS.getOrElse(spell.level) { "Trucchetto" }
    val meta = buildList {
        if (!casterClassName.isNullOrBlank()) add("Classe" to casterClassName)
        if (spell.concentration) add("Concentrazione" to "Sì")
        if (isPreparedCaster && spell.level == 0 && spell.cantripKnown) add("Stato" to "Conosciuto")
        if (isPreparedCaster && spell.level > 0) {
            when {
                spell.alwaysPrepared -> add("Stato" to "Sempre preparato")
                spell.prepared -> add("Stato" to "Preparato")
            }
        }
    }
    val subtitle = buildString {
        append(lvlLabel)
        if (spell.school.isNotBlank()) append(" · ").append(spell.school)
        if (spell.ritual) append(" (Rituale)")
    }

    DetailsOverlayDialog(
        title = spell.name,
        subtitle = subtitle,
        metadata = meta,
        description = spell.description,
        onDismiss = onDismiss
    )
}
