package it.dnd.scheda

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

interface PlatformBridge {
    fun loadCharacters(): List<CharacterSheet>
    fun saveCharacters(characters: List<CharacterSheet>)
    fun pickPortraitImage(onSelected: (uriOrPath: String) -> Unit)
    fun decodePortrait(uriOrPath: String): ImageBitmap?
    fun encodePortraitToBase64(uriOrPath: String): String?
    fun saveBase64Portrait(base64Data: String): String?
    fun exportJsonFile(suggestedFileName: String, jsonContent: String, onResult: (String) -> Unit)
    fun importJsonFile(onLoaded: (jsonContent: String) -> Unit, onError: (String) -> Unit)

    // Implementazioni di default per garantire la compilazione immediata;
    // sovrascrivile nelle classi platform-specific (Android/Desktop) per salvare su disco.
    fun loadSettings(): AppSettings = AppSettings()
    fun saveSettings(settings: AppSettings) {}
}

@Composable
expect fun rememberPlatformBridge(): PlatformBridge
