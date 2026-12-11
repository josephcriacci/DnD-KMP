package it.dnd.scheda.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.WeightUnit
import it.dnd.scheda.platform.PlatformBridge
import it.dnd.scheda.ui.components.CharacterPortrait
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.tabs.character.CharacterTabContent
import it.dnd.scheda.ui.tabs.character.EditCharacterProfileDialog
import it.dnd.scheda.ui.tabs.companion.CompanionTabContent
import it.dnd.scheda.ui.tabs.equipment.EquipmentTabContent
import it.dnd.scheda.ui.tabs.features.FeaturesTabContent
import it.dnd.scheda.ui.tabs.notes.NotesTabContent
import it.dnd.scheda.ui.tabs.spells.SpellsTabContent
import it.dnd.scheda.ui.theme.AppColors
import it.dnd.scheda.ui.theme.NavIconCanvas

@Composable
fun CharacterSheetScreen(
    sheet: CharacterSheet,
    bridge: PlatformBridge,
    distanceUnit: DistanceUnit,
    weightUnit: WeightUnit,
    onUpdateSheet: (CharacterSheet) -> Unit,
    onBackToRoster: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }

    val tabTitles = listOf("Personaggio", "Equipaggiamento", "Capacità", "Incantesimi", "Companion", "Note")

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        val isDesktopWide = maxWidth >= 820.dp

        if (isDesktopWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = AppColors.Card,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(16.dp))
                    tabTitles.forEachIndexed { idx, _ ->
                        val selected = selectedTab == idx
                        NavigationRailItem(
                            selected = selected,
                            onClick = { selectedTab = idx },
                            icon = {
                                NavIconCanvas(
                                    page = idx,
                                    color = if (selected) AppColors.Teal else AppColors.Muted,
                                    selected = selected
                                )
                            },
                            alwaysShowLabel = false,
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = AppColors.Teal,
                                unselectedIconColor = AppColors.Muted,
                                indicatorColor = AppColors.CardLight
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 1560.dp)
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth()
                    ) {
                        Column {
                            CharacterHeaderSection(
                                sheet = sheet,
                                currentTabTitle = tabTitles[selectedTab],
                                bridge = bridge,
                                onBack = onBackToRoster,
                                onEdit = { showEditProfile = true }
                            )
                            Spacer(Modifier.height(14.dp))
                            when (selectedTab) {
                                0 -> CharacterTabContent(sheet, distanceUnit, onUpdateSheet)
                                1 -> EquipmentTabContent(sheet, distanceUnit, weightUnit, onUpdateSheet)
                                2 -> FeaturesTabContent(sheet, onUpdateSheet)
                                3 -> SpellsTabContent(sheet, onUpdateSheet)
                                4 -> CompanionTabContent(sheet, distanceUnit, weightUnit, onUpdateSheet)
                                5 -> NotesTabContent(sheet, onUpdateSheet)
                            }
                        }
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = AppColors.Bg,
                bottomBar = {
                    NavigationBar(containerColor = AppColors.Card) {
                        tabTitles.forEachIndexed { idx, _ ->
                            val selected = selectedTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    NavIconCanvas(
                                        page = idx,
                                        color = if (selected) AppColors.Teal else AppColors.Muted,
                                        selected = selected
                                    )
                                },
                                alwaysShowLabel = false,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AppColors.Teal,
                                    unselectedIconColor = AppColors.Muted,
                                    indicatorColor = AppColors.CardLight
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    CharacterHeaderSection(
                        sheet = sheet,
                        currentTabTitle = tabTitles[selectedTab],
                        bridge = bridge,
                        onBack = onBackToRoster,
                        onEdit = { showEditProfile = true }
                    )
                    Spacer(Modifier.height(12.dp))
                    when (selectedTab) {
                        0 -> CharacterTabContent(sheet, distanceUnit, onUpdateSheet)
                        1 -> EquipmentTabContent(sheet, distanceUnit, weightUnit, onUpdateSheet)
                        2 -> FeaturesTabContent(sheet, onUpdateSheet)
                        3 -> SpellsTabContent(sheet, onUpdateSheet)
                        4 -> CompanionTabContent(sheet, distanceUnit, weightUnit, onUpdateSheet)
                        5 -> NotesTabContent(sheet, onUpdateSheet = onUpdateSheet)
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        EditCharacterProfileDialog(
            sheet = sheet,
            bridge = bridge,
            distanceUnit = distanceUnit,
            onDismiss = { showEditProfile = false },
            onSave = { updated ->
                onUpdateSheet(updated)
                showEditProfile = false
            }
        )
    }
}

@Composable
private fun CharacterHeaderSection(
    sheet: CharacterSheet,
    currentTabTitle: String,
    bridge: PlatformBridge,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "ADVENTURE • 5E 2014",
            color = AppColors.Teal,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )

        Spacer(Modifier.height(6.dp))

        SmallActionButton(
            label = "‹ PERSONAGGI",
            color = AppColors.Teal,
            onClick = onBack,
            height = 36.dp
        )

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            CharacterPortrait(
                uriOrPath = sheet.portraitUri,
                bridge = bridge,
                size = 62.dp
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = sheet.name.ifBlank { "Personaggio" },
                color = AppColors.Text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            SmallActionButton(
                label = "MODIFICA",
                color = AppColors.Teal,
                onClick = onEdit,
                height = 40.dp
            )
        }

        val entries = sheet.effectiveHitDice
        val classLevels = linkedMapOf<String, Pair<String, Int>>()
        var unnamedCount = 0
        var unnamedTotal = 0

        entries.forEach { entry ->
            val cleanClass = entry.className.trim()
            val lvl = entry.count.coerceAtLeast(1)
            if (cleanClass.isNotBlank()) {
                val key = cleanClass.lowercase()
                val existing = classLevels[key]
                classLevels[key] = if (existing == null) {
                    cleanClass to lvl
                } else {
                    existing.first to (existing.second + lvl)
                }
            } else {
                unnamedCount++
                unnamedTotal += lvl
            }
        }

        val subtitle = buildString {
            val parts = mutableListOf<String>()
            val cleanRace = sheet.race.trim()
            if (cleanRace.isNotBlank()) {
                parts.add(cleanRace)
            }
            classLevels.values.forEach { (displayClass, lvl) ->
                parts.add("$displayClass $lvl")
            }
            if (unnamedCount > 0) {
                if (classLevels.isNotEmpty() || unnamedCount > 1) {
                    parts.add("Senza classe $unnamedTotal")
                } else {
                    parts.add("Livello $unnamedTotal")
                }
            }
            if (parts.isNotEmpty()) {
                append(parts.joinToString("  ·  "))
            } else {
                append("Livello ").append(sheet.totalLevel)
            }
        }

        Text(
            text = subtitle,
            color = AppColors.Muted,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 6.dp)
        )

        Text(
            text = currentTabTitle,
            color = AppColors.Gold,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}
