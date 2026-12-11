package it.dnd.scheda.domain.model

import kotlinx.serialization.Serializable
import java.util.Locale
import kotlin.math.roundToInt

@Serializable
enum class DistanceUnit(
    val label: String,
    val shortLabel: String,
    val perCell: Double
) {
    CELLS("Celle", "celle", 1.0),
    METERS("Metri", "m", 1.5),
    FEET("Piedi", "ft", 5.0);

    fun format(cells: Int, includeUnit: Boolean = true): String {
        val safeCells = maxOf(0, cells)
        val value = safeCells * perCell
        val formattedNumber = formatNumber(value)
        return if (includeUnit) {
            val unitText = if (this == CELLS && safeCells == 1) "cella" else shortLabel
            "$formattedNumber $unitText"
        } else {
            formattedNumber
        }
    }

    fun parseToCells(input: String): Int? {
        val normalized = input.trim().replace(",", ".").toDoubleOrNull() ?: return null
        if (normalized <= 0.0) return 0
        return (normalized / perCell).roundToInt()
    }

    /**
     * Converte una stringa memorizzata come numero di celle (es. "1" o "16/64")
     * nella rappresentazione nell'unità di misura selezionata.
     */
    fun formatCellRangeString(rawCells: String, includeUnit: Boolean = true): String {
        val trimmed = rawCells.trim()
        if (trimmed.isEmpty()) return ""
        val parts = trimmed.split("/").map { it.trim() }
        val cellValues = parts.map { it.toIntOrNull() }
        if (cellValues.any { it == null }) {
            return trimmed
        }
        val formattedParts = cellValues.map { format(it!!, includeUnit = false) }
        val joined = formattedParts.joinToString("/")
        if (!includeUnit) return joined
        val singleOneCell = this == CELLS && cellValues.size == 1 && cellValues[0] == 1
        val unitText = if (singleOneCell) "cella" else shortLabel
        return "$joined $unitText"
    }

    /**
     * Converte l'input dell'utente nell'unità attiva (es. "1,5", "30", "24/96")
     * in una stringa di celle da memorizzare internamente (es. "1", "6", "16/64").
     */
    fun parseRangeStringToCells(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        val cleaned = trimmed
            .replace(Regex("(?i)\\b(celle|cella|metri|metro|piedi|piede|ft\\.?|m)\\b"), "")
            .trim()
        val parts = cleaned.split("/").map { it.trim() }
        val parsedCells = parts.map { parseToCells(it) }
        if (parsedCells.any { it == null }) {
            return trimmed
        }
        return parsedCells.joinToString("/") { it.toString() }
    }

    private fun formatNumber(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.ITALIAN, "%.1f", rounded)
        }
    }
}

@Serializable
enum class WeightUnit(
    val label: String,
    val shortLabel: String,
    val poundsPerUnit: Double
) {
    POUNDS("Libbre", "lb", 1.0),
    KILOGRAMS("Chilogrammi", "kg", 2.0);

    fun format(pounds: Double, includeUnit: Boolean = true): String {
        val safePounds = maxOf(0.0, pounds)
        val value = safePounds / poundsPerUnit
        val formattedNumber = formatNumber(value)
        return if (includeUnit) "$formattedNumber $shortLabel" else formattedNumber
    }

    fun format(pounds: Long, includeUnit: Boolean = true): String =
        format(pounds.toDouble(), includeUnit)

    fun format(pounds: Int, includeUnit: Boolean = true): String =
        format(pounds.toDouble(), includeUnit)

    fun parseToPounds(input: String): Int? {
        val normalized = input.trim().replace(",", ".").toDoubleOrNull() ?: return null
        if (normalized <= 0.0) return 0
        return (normalized * poundsPerUnit).roundToInt()
    }

    private fun formatNumber(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.ITALIAN, "%.1f", rounded)
        }
    }
}

@Serializable
data class AppSettings(
    val distanceUnit: DistanceUnit = DistanceUnit.FEET,
    val weightUnit: WeightUnit = WeightUnit.POUNDS
)
