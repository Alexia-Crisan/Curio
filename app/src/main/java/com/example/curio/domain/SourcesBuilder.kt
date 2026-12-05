package com.example.curio.domain

data class SourceEntry(
    val name: String,
    val license: String,
    val url: String,
    val attributions: List<String>,
    val cardCount: Int,
)

object SourcesBuilder {
    fun build(discoveries: List<Discovery>): List<SourceEntry> {
        val pairs = mutableListOf<Pair<Source, String>>()
        for (d in discoveries) {
            pairs.add(d.source to "content")
            d.mediaSource?.let { ms ->
                val prefix = if (d.type == ContentType.IMAGE) "Imagine: " else "Video: "
                pairs.add(ms.copy(name = prefix + ms.name) to "media")
            }
        }
        return pairs
            .groupBy { it.first.name.trim().lowercase() to it.first.license.trim().lowercase() }
            .values
            .map { group ->
                val first = group.first().first
                SourceEntry(
                    name = first.name.trim(),
                    license = first.license.trim(),
                    url = group.map { it.first.url }.firstOrNull { it.isNotBlank() } ?: first.url,
                    attributions = group.map { it.first.attribution.trim() }.filter { it.isNotEmpty() }.distinct().sorted(),
                    cardCount = group.size,
                )
            }
            .sortedWith(compareBy({ it.name.lowercase() }, { it.license.lowercase() }))
    }
}
