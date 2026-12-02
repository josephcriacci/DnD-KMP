package it.dnd.scheda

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

@Composable
fun CharacterSheetScreen(
    sheet: CharacterSheet,
    bridge: PlatformBridge,
    onUpdateSheet: (CharacterSheet) -> Unit,
    onBackToRoster: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }

    val tabTitles = listOf("Personaggio", "Equipaggiamento", "Capacità", "Incantesimi")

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
                                0 -> CharacterTabContent(sheet, onUpdateSheet)
                                1 -> EquipmentTabContent(sheet, onUpdateSheet)
                                2 -> FeaturesTabContent(sheet, onUpdateSheet)
                                3 -> SpellsTabContent(sheet, onUpdateSheet)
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
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    CharacterHeaderSection(
                        sheet = sheet,
                        currentTabTitle = tabTitles[selectedTab],
                        bridge = bridge,
                        onBack = onBackToRoster,
                        onEdit = { showEditProfile = true }
                    )
                    Spacer(Modifier.height(14.dp))
                    when (selectedTab) {
                        0 -> CharacterTabContent(sheet, onUpdateSheet)
                        1 -> EquipmentTabContent(sheet, onUpdateSheet)
                        2 -> FeaturesTabContent(sheet, onUpdateSheet)
                        3 -> SpellsTabContent(sheet, onUpdateSheet)
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        EditCharacterProfileDialog(
            sheet = sheet,
            bridge = bridge,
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
            text = "AVVENTURE • 5E 2014",
            color = AppColors.Teal,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )

        Spacer(Modifier.height(8.dp))

        SmallActionButton(
            label = "‹ PERSONAGGI",
            color = AppColors.Teal,
            onClick = onBack,
            height = 38.dp
        )

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            CharacterPortrait(
                uriOrPath = sheet.portraitUri,
                bridge = bridge,
                size = 68.dp
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = sheet.name.ifBlank { "Personaggio" },
                color = AppColors.Text,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            SmallActionButton(
                label = "MODIFICA",
                color = AppColors.Teal,
                onClick = onEdit,
                height = 44.dp
            )
        }

        val subtitle = buildString {
            if (sheet.className.isNotBlank()) {
                append(sheet.className.trim()).append("  ·  ")
            }
            append("Livello ").append(sheet.level)
        }
        Text(
            text = subtitle,
            color = AppColors.Muted,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = currentTabTitle,
            color = AppColors.Gold,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}