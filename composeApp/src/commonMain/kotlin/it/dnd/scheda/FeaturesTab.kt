package it.dnd.scheda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

@Composable
fun FeaturesTabContent(
    sheet: CharacterSheet,
    onUpdateSheet: (CharacterSheet) -> Unit
) {
    val currentSheet by rememberUpdatedState(sheet)
    val currentOnUpdateSheet by rememberUpdatedState(onUpdateSheet)

    var editingFeature by remember { mutableStateOf<Pair<Int, FeatureItem>?>(null) }
    var inspectFeature by remember { mutableStateOf<FeatureItem?>(null) }

    fun updateFeatureUsed(index: Int, feature: FeatureItem, newUsed: Int) {
        val list = currentSheet.features.toMutableList()
        val targetIdx = if (feature.id.isNotBlank()) {
            list.indexOfFirst { it.id == feature.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list[targetIdx] = list[targetIdx].copy(used = newUsed)
            currentOnUpdateSheet(currentSheet.copy(features = list))
        }
    }

    fun deleteFeature(index: Int, feature: FeatureItem) {
        val list = currentSheet.features.toMutableList()
        val targetIdx = if (feature.id.isNotBlank()) {
            list.indexOfFirst { it.id == feature.id }
        } else {
            index
        }
        if (targetIdx in list.indices) {
            list.removeAt(targetIdx)
            currentOnUpdateSheet(currentSheet.copy(features = list))
        }
    }

    fun saveFeature(index: Int, saved: FeatureItem) {
        val normalized = saved.copy(id = saved.id.ifBlank { UUID.randomUUID().toString() })
        val list = currentSheet.features.toMutableList()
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
        currentOnUpdateSheet(currentSheet.copy(features = list))
    }

    val sectionIcons = listOf("⚔", "✦", "◈")

    val categoryBlocks = DnDConstants.FEATURE_CATEGORIES.mapIndexed { catIdx, categoryName ->
        val block: @Composable () -> Unit = {
            val sortedIndices = remember(sheet.features, categoryName) {
                sheet.features.sortedIndicesWhere({ it.name }) { feature ->
                    if (feature.category in DnDConstants.FEATURE_CATEGORIES) {
                        feature.category == categoryName
                    } else {
                        categoryName == "Misc"
                    }
                }
            }
            val accent = if (catIdx == 0) AppColors.Gold else AppColors.Teal

            SectionCard(title = categoryName.uppercase(), icon = sectionIcons[catIdx], accent = accent) {
                if (sortedIndices.isEmpty()) {
                    Text(
                        text = "Nessuna voce in ${categoryName.lowercase()}",
                        color = AppColors.Muted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        sortedIndices.forEach { idx ->
                            val feature = sheet.features[idx]
                            key(feature.id.ifBlank { "feature_$idx" }) {
                                FeatureCardRow(
                                    sheet = sheet,
                                    feature = feature,
                                    onEdit = { editingFeature = idx to feature },
                                    onDelete = { deleteFeature(idx, feature) },
                                    onInspect = { inspectFeature = feature },
                                    onUpdateUsed = { newUsed -> updateFeatureUsed(idx, feature, newUsed) }
                                )
                            }
                        }
                    }
                }
                SmallActionButton(
                    label = "+ AGGIUNGI",
                    color = accent,
                    onClick = { editingFeature = -1 to FeatureItem(category = categoryName) },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )
            }
        }
        block
    }

    AdaptiveMasonryColumns(maxDesktopColumns = 3, blocks = categoryBlocks)

    editingFeature?.let { (index, feature) ->
        FeatureFormDialog(
            initialFeature = feature,
            isNew = index < 0,
            onDismiss = { editingFeature = null },
            onSave = { saved ->
                saveFeature(index, saved)
                editingFeature = null
            }
        )
    }

    inspectFeature?.let { feature ->
        val maxUses = CharacterRules.featureMaxUses(sheet, feature)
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
private fun FeatureCardRow(
    sheet: CharacterSheet,
    feature: FeatureItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInspect: () -> Unit,
    onUpdateUsed: (Int) -> Unit
) {
    val maxUses = CharacterRules.featureMaxUses(sheet, feature)
    val used = feature.used.coerceIn(0, maxUses)

    Column(
        modifier = Modifier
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
private fun FeatureFormDialog(
    initialFeature: FeatureItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (FeatureItem) -> Unit
) {
    var name by remember { mutableStateOf(initialFeature.name) }
    var catIdx by remember {
        mutableIntStateOf(DnDConstants.FEATURE_CATEGORIES.indexOf(initialFeature.category).coerceAtLeast(0))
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