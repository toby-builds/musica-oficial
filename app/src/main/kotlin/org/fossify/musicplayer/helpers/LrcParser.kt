package org.fossify.musicplayer.helpers

import org.fossify.musicplayer.models.LrcLine

/**
 * Minimal LRC reader. Handles the usual "[mm:ss.xx] text" lines, several timestamps on the same
 * line, and ignores the metadata tags ([ar:], [ti:], [offset:], ...).
 */
object LrcParser {
    private val timeTag = Regex("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]")
    private val metaTag = Regex("^\\[(ar|ti|al|by|offset|re|ve|length|au|encoding|tool):.*]$", RegexOption.IGNORE_CASE)

    // Etiquetas que traen algunos archivos dentro del verso: [musica], [canto], [instrumental]...
    private val etiquetaEnElVerso = Regex("\\[[^\\]]*]")

    fun parse(lrc: String?): List<LrcLine> {
        if (lrc.isNullOrBlank()) return emptyList()

        val crudas = ArrayList<Pair<Long, String>>()
        var offset = 0L

        lrc.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            if (metaTag.matches(line)) {
                if (line.startsWith("[offset:", ignoreCase = true)) {
                    offset = line.substringAfter(':').substringBefore(']').trim().toLongOrNull() ?: 0L
                }
                return@forEach
            }

            val times = timeTag.findAll(line).map { match ->
                val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                val fraction = when (match.groupValues[3].length) {
                    0 -> 0L
                    1 -> match.groupValues[3].toLongOrNull()?.times(100) ?: 0L
                    2 -> match.groupValues[3].toLongOrNull()?.times(10) ?: 0L
                    else -> match.groupValues[3].take(3).toLongOrNull() ?: 0L
                }
                (minutes * 60 + seconds) * 1000 + fraction
            }.toList()

            if (times.isEmpty()) return@forEach

            val text = etiquetaEnElVerso.replace(timeTag.replace(line, ""), "").replace(Regex("\\s+"), " ").trim()
            if (text.isEmpty()) return@forEach

            times.forEach { crudas.add((it - offset) to text) }
        }

        // Algunos archivos traen la traduccion en la linea siguiente con la misma marca de tiempo.
        // Cuando eso pasa, esa segunda linea se guarda como traduccion; si no hay, queda en null.
        val ordenadas = crudas.sortedBy { it.first }
        val result = ArrayList<LrcLine>()
        var i = 0
        while (i < ordenadas.size) {
            val tiempo = ordenadas[i].first
            val textos = ArrayList<String>()
            while (i < ordenadas.size && ordenadas[i].first == tiempo) {
                textos.add(ordenadas[i].second)
                i++
            }
            result.add(LrcLine(tiempo, textos[0], textos.getOrNull(1)))
        }
        return result
    }

    /** Splits plain, unsynced lyrics into lines, dropping empty ones. */
    fun splitPlain(plain: String?): List<String> {
        if (plain.isNullOrBlank()) return emptyList()
        return plain.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    /** Index of the line that is playing at [positionMs], or -1. */
    fun indexAt(lines: List<LrcLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var low = 0
        var high = lines.size - 1
        var found = -1
        while (low <= high) {
            val mid = (low + high) / 2
            if (lines[mid].timeMs <= positionMs) {
                found = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return found
    }
}
