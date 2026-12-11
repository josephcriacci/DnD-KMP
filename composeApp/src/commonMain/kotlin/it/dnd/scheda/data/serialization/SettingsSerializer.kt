package it.dnd.scheda.data.serialization

import it.dnd.scheda.domain.model.AppSettings
import kotlinx.serialization.encodeToString

object SettingsSerializer {
    fun encode(settings: AppSettings): String = SheetSerializer.json.encodeToString(settings)

    fun decode(raw: String): AppSettings {
        if (raw.isBlank()) return AppSettings()
        return runCatching {
            SheetSerializer.json.decodeFromString(AppSettings.serializer(), raw)
        }.getOrDefault(AppSettings())
    }
}
