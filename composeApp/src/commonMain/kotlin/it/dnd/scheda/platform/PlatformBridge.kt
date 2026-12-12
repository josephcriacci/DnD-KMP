package it.dnd.scheda.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import it.dnd.scheda.domain.model.AppSettings
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.ui.i18n.AppStrings
import it.dnd.scheda.ui.i18n.StringsEn

interface PlatformBridge {
    fun loadCharacters(): List<CharacterSheet>
    fun saveCharacters(characters: List<CharacterSheet>)
    fun pickPortraitImage(onSelected: (uriOrPath: String) -> Unit)
    fun decodePortrait(uriOrPath: String): ImageBitmap?
    fun encodePortraitToBase64(uriOrPath: String): String?
    fun saveBase64Portrait(base64Data: String): String?
    fun exportJsonFile(suggestedFileName: String, jsonContent: String, onResult: (String) -> Unit)
    fun importJsonFile(onLoaded: (jsonContent: String) -> Unit, onError: (String) -> Unit)

    fun loadSettings(): AppSettings = AppSettings()
    fun saveSettings(settings: AppSettings) {}
    fun exportPdfFile(suggestedFileName: String, sheet: CharacterSheet, onResult: (String) -> Unit)
}

@Composable
expect fun rememberPlatformBridge(stringsProvider: () -> AppStrings = { StringsEn }): PlatformBridge
