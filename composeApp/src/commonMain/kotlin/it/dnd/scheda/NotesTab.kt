package it.dnd.scheda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import java.util.UUID

// ==================== TAB NOTE ====================

@Composable
fun NotesTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    val currentSheet by rememberUpdatedState(sheet)
    val currentOnUpdateSheet by rememberUpdatedState(onUpdateSheet)

    var expandedCategories by remember(sheet.id) { mutableStateOf(setOf<String>()) }
    var editingNote by remember { mutableStateOf<Pair<Int, NoteItem>?>(null) }
    var inspectNote by remember { mutableStateOf<NoteItem?>(null) }

    val availableCategories = remember(sheet.notes) {
        val custom = sheet.notes
            .map { it.category.trim() }
            .filter { it.isNotBlank() && it !in DnDConstants.DEFAULT_NOTE_CATEGORIES }
            .distinct()
        val sortedCustom = CharacterRules.sortByItalianName(custom).map { custom[it] }
        DnDConstants.DEFAULT_NOTE_CATEGORIES + sortedCustom
    }

    val groupedNotesByCategory = remember(sheet.notes) {
        val groups = linkedMapOf<String, MutableList<Int>>()
        sheet.notes.forEachIndexed { idx, note ->
            val cat = note.category.trim().ifBlank { "Generale" }
            groups.getOrPut(cat) { mutableListOf() }.add(idx)
        }
        val catNames = groups.keys.toList()
        val sortedCatOrder = CharacterRules.sortByItalianName(catNames).map { catNames[it] }

        sortedCatOrder.associateWith { cat ->
            val indices = groups[cat].orEmpty()
            val sortedWithin = CharacterRules.sortByItalianName(indices.map { sheet.notes[it].title })
            sortedWithin.map { indices[it] }
        }
    }

    fun deleteNote(index: Int, note: NoteItem) {
        val list = currentSheet.notes.toMutableList()
        val targetIdx = if (note.id.isNotBlank()) {
            list.indexOfFirst { it.id == note.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list.removeAt(targetIdx)
            currentOnUpdateSheet(currentSheet.copy(notes = list))
        }
    }

    fun saveNote(index: Int, saved: NoteItem) {
        val cleanCategory = saved.category.trim().ifBlank { "Generale" }
        val normalized = saved.copy(
            id = saved.id.ifBlank { UUID.randomUUID().toString() },
            title = saved.title.trim().ifBlank { "Nota" },
            category = cleanCategory,
            description = saved.description.trim()
        )
        val list = currentSheet.notes.toMutableList()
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
        expandedCategories = expandedCategories + cleanCategory
        currentOnUpdateSheet(currentSheet.copy(notes = list))
    }

    SectionCard(
        title = "NOTE DI CAMPAGNA",
        icon = "✎",
        accent = AppColors.Teal
    ) {
        Text(
            text = "Note salvate: ${sheet.notes.size}  ·  Categorie: ${groupedNotesByCategory.size}",
            color = AppColors.Text,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (sheet.notes.isEmpty()) {
            Text(
                text = "Nessuna nota aggiunta.",
                color = AppColors.Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        } else {
            groupedNotesByCategory.forEach { (category, sortedIndices) ->
                val isExpanded = category in expandedCategories
                val headerText = "${if (isExpanded) "▾  " else "▸  "}${category.uppercase(Locale.ITALIAN)} (${sortedIndices.size})"

                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(AppColors.CardLight, RoundedCornerShape(10.dp))
                            .clickable {
                                expandedCategories = if (isExpanded) {
                                    expandedCategories - category
                                } else {
                                    expandedCategories + category
                                }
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
                            sortedIndices.forEach { idx ->
                                val note = sheet.notes[idx]
                                key(note.id.ifBlank { "note_$idx" }) {
                                    NoteCardItem(
                                        note = note,
                                        onEdit = { editingNote = idx to note },
                                        onDelete = { deleteNote(idx, note) },
                                        onInspect = { inspectNote = note }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        SmallActionButton(
            label = "+ AGGIUNGI NOTA",
            color = AppColors.Teal,
            onClick = { editingNote = -1 to NoteItem() },
            modifier = Modifier.fillMaxWidth(),
            height = 48.dp
        )
    }

    editingNote?.let { (index, note) ->
        NoteFormDialog(
            initialNote = note,
            existingCategories = availableCategories,
            isNew = index < 0,
            onDismiss = { editingNote = null },
            onSave = { saved ->
                saveNote(index, saved)
                editingNote = null
            }
        )
    }

    inspectNote?.let { note ->
        DetailsOverlayDialog(
            title = note.title,
            subtitle = note.category,
            metadata = emptyList(),
            description = note.description,
            onDismiss = { inspectNote = null }
        )
    }
}

@Composable
private fun NoteCardItem(
    note: NoteItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppColors.CardLight,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = note.title,
                    color = AppColors.Text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                ItemOptionsMenu(onEdit = onEdit, onDelete = onDelete)
            }

            if (note.description.isNotBlank()) {
                Text(
                    text = "Descrizione",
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

// ==================== DIALOGO CREAZIONE / MODIFICA NOTA ====================

@Composable
private fun NoteFormDialog(
    initialNote: NoteItem,
    existingCategories: List<String>,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (NoteItem) -> Unit
) {
    val newCategoryOption = "+ Nuova categoria..."
    val dropdownOptions = remember(existingCategories) {
        existingCategories + newCategoryOption
    }

    val initialCatClean = initialNote.category.trim().ifBlank { "Generale" }
    val initialDropdownIdx = remember(initialCatClean, dropdownOptions) {
        val found = dropdownOptions.indexOf(initialCatClean)
        if (found >= 0) found else dropdownOptions.lastIndex
    }

    var title by remember { mutableStateOf(initialNote.title) }
    var selectedCategoryIdx by remember { mutableIntStateOf(initialDropdownIdx) }
    var customCategoryName by remember {
        mutableStateOf(if (initialDropdownIdx == dropdownOptions.lastIndex) initialCatClean else "")
    }
    var description by remember { mutableStateOf(initialNote.description) }

    val isCustomCategory = selectedCategoryIdx == dropdownOptions.lastIndex

    FormDialog(
        title = if (isNew) "Nuova nota" else "Modifica nota",
        onDismiss = onDismiss,
        onSave = {
            val resolvedCategory = if (isCustomCategory) {
                customCategoryName.trim().ifBlank { "Generale" }
            } else {
                dropdownOptions[selectedCategoryIdx]
            }
            onSave(
                initialNote.copy(
                    id = initialNote.id.ifBlank { UUID.randomUUID().toString() },
                    title = title.trim().ifBlank { "Nota" },
                    category = resolvedCategory,
                    description = description.trim()
                )
            )
        }
    ) {
        AppTextField("Titolo", title, { title = it })
        DropdownSelector(
            label = "Categoria",
            options = dropdownOptions,
            selectedIndex = selectedCategoryIdx,
            onSelect = { selectedCategoryIdx = it }
        )
        if (isCustomCategory) {
            AppTextField("Nome nuova categoria", customCategoryName, { customCategoryName = it })
        }
        AppTextField(
            label = "Descrizione",
            value = description,
            onValueChange = { description = it },
            singleLine = false,
            minLines = 4
        )
    }
}