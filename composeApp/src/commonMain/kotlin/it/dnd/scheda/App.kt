package it.dnd.scheda

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.dnd.scheda.domain.model.AppSettings
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.platform.rememberPlatformBridge
import it.dnd.scheda.ui.i18n.AppStrings
import it.dnd.scheda.ui.i18n.LocalStrings
import it.dnd.scheda.ui.i18n.StringsEn
import it.dnd.scheda.ui.i18n.stringsFor
import it.dnd.scheda.ui.screens.CharacterListScreen
import it.dnd.scheda.ui.screens.CharacterSheetScreen
import it.dnd.scheda.ui.screens.OptionsScreen
import it.dnd.scheda.ui.theme.AppColors
import kotlinx.coroutines.launch

@Composable
fun DnDSchedaApp() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val stringsRef = remember { object { var value: AppStrings = StringsEn } }
    val bridge = rememberPlatformBridge { stringsRef.value }
    var settings by remember { mutableStateOf(bridge.loadSettings()) }
    val activeStrings = remember(settings.language) { stringsFor(settings.language) }
    stringsRef.value = activeStrings

    var characters by remember { mutableStateOf(bridge.loadCharacters()) }
    var activeCharacterId by remember { mutableStateOf<String?>(null) }
    var showOptions by remember { mutableStateOf(false) }

    fun persist(updatedList: List<CharacterSheet>) {
        characters = updatedList
        bridge.saveCharacters(updatedList)
    }

    fun persistSettings(updatedSettings: AppSettings) {
        settings = updatedSettings
        bridge.saveSettings(updatedSettings)
    }

    val colorScheme = darkColorScheme(
        primary = AppColors.Teal,
        secondary = AppColors.Gold,
        background = AppColors.Bg,
        surface = AppColors.Card,
        onPrimary = AppColors.Bg,
        onSecondary = AppColors.Bg,
        onBackground = AppColors.Text,
        onSurface = AppColors.Text
    )

    CompositionLocalProvider(LocalStrings provides activeStrings) {
        MaterialTheme(colorScheme = colorScheme) {
            Box(modifier = Modifier.fillMaxSize()) {
                val activeSheet = characters.find { it.id == activeCharacterId }

                when {
                    showOptions -> {
                        OptionsScreen(
                            settings = settings,
                            onUpdateSettings = ::persistSettings,
                            onBack = { showOptions = false }
                        )
                    }
                    activeSheet != null -> {
                        CharacterSheetScreen(
                            sheet = activeSheet,
                            bridge = bridge,
                            distanceUnit = settings.distanceUnit,
                            weightUnit = settings.weightUnit,
                            onUpdateSheet = { updated ->
                                persist(characters.map { if (it.id == updated.id) updated else it })
                            },
                            onBackToRoster = { activeCharacterId = null }
                        )
                    }
                    else -> {
                        CharacterListScreen(
                            characters = characters,
                            bridge = bridge,
                            onCreateCharacter = {
                                val created = CharacterSheet(name = activeStrings.defaultNewCharacterName)
                                persist(characters + created)
                                activeCharacterId = created.id
                            },
                            onOpenCharacter = { sheet -> activeCharacterId = sheet.id },
                            onOpenOptions = { showOptions = true },
                            onImportCharacter = { imported ->
                                persist(characters + imported)
                            },
                            onDeleteCharacter = { id ->
                                persist(characters.filterNot { it.id == id })
                            },
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = AppColors.CardLight,
                        contentColor = AppColors.Text
                    )
                }
            }
        }
    }
}
