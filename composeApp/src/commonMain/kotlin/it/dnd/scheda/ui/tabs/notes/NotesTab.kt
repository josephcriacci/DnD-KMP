package it.dnd.scheda.ui.tabs.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.NoteItem
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.DnDConstants
import it.dnd.scheda.domain.rules.sortedIndicesWhere
import it.dnd.scheda.ui.components.AppTextField
import it.dnd.scheda.ui.components.DetailsOverlayDialog
import it.dnd.scheda.ui.components.DropdownSelector
import it.dnd.scheda.ui.components.FormDialog
import it.dnd.scheda.ui.components.ItemOptionsMenu
import it.dnd.scheda.ui.components.SectionCard
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.theme.AppColors
import java.util.Locale
import java.util.UUID

@Composable
fun NotesTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    val currentSheet by rememberUpdatedState(sheet)
    val currentOnUpdateSheet by rememberUpdatedState(onUpdateSheet)

    var selectedCategory by remember(sheet.id) { mutableStateOf("") }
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

    val activeCategory = remember(availableCategories, selectedCategory) {
        if (selectedCategory in availableCategories) {
            selectedCategory
        } else {
            availableCategories.firstOrNull() ?: "Generale"
        }
    }

    val activeAccent = if (availableCategories.indexOf(activeCategory) == 0) {
        AppColors.Gold
    } else {
        AppColors.Teal
    }

    val sortedIndices = remember(sheet.notes, activeCategory) {
        sheet.notes.sortedIndicesWhere({ it.title }) { note ->
            val cat = note.category.trim().ifBlank { "Generale" }
            cat == activeCategory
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
        selectedCategory = cleanCategory
        currentOnUpdateSheet(currentSheet.copy(notes = list))
    }

    SectionCard(
        title = "NOTE DI CAMPAGNA",
        icon = "✎",
        accent = activeAccent
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            val useScroll = availableCategories.size > 4 && maxWidth < (availableCategories.size * 120).dp

            if (useScroll) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    availableCategories.forEachIndexed { idx, categoryName ->
                        val isSelected = categoryName == activeCategory
                        val btnAccent = if (idx == 0) AppColors.Gold else AppColors.Teal
                        NoteCategoryTabButton(
                            label = categoryName,
                            isSelected = isSelected,
                            accent = btnAccent,
                            onClick = { selectedCategory = categoryName },
                            modifier = Modifier
                                .widthIn(min = 104.dp)
                                .height(38.dp)
                        )
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    availableCategories.forEachIndexed { idx, categoryName ->
                        val isSelected = categoryName == activeCategory
                        val btnAccent = if (idx == 0) AppColors.Gold else AppColors.Teal
                        NoteCategoryTabButton(
                            label = categoryName,
                            isSelected = isSelected,
                            accent = btnAccent,
                            onClick = { selectedCategory = categoryName },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        )
                    }
                }
            }
        }

        if (sortedIndices.isEmpty()) {
            Text(
                text = "Nessuna nota in ${activeCategory.lowercase(Locale.ITALIAN)}",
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
                val columns = when {
                    maxWidth >= 980.dp -> 3
                    maxWidth >= 560.dp -> 2
                    else -> 1
                }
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
                                val note = sheet.notes[idx]
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                ) {
                                    key(note.id.ifBlank { "note_$idx" }) {
                                        NoteCardItem(
                                            note = note,
                                            modifier = Modifier.fillMaxHeight(),
                                            onEdit = { editingNote = idx to note },
                                            onDelete = { deleteNote(idx, note) },
                                            onInspect = { inspectNote = note }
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
            onClick = { editingNote = -1 to NoteItem(category = activeCategory) },
            modifier = Modifier.fillMaxWidth(),
            height = 42.dp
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
private fun NoteCategoryTabButton(
    label: String,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else Color.Transparent
        ),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = label.uppercase(Locale.ITALIAN),
                color = if (isSelected) accent else AppColors.Muted,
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

@Composable
private fun NoteCardItem(
    note: NoteItem,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AppColors.CardLight,
        modifier = modifier.fillMaxWidth()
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
