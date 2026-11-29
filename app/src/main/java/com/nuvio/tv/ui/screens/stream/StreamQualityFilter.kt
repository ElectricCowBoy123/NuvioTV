package com.nuvio.tv.ui.screens.stream

import com.nuvio.tv.domain.model.Stream

/**
 * Resolution buckets for the stream-list quality filter (4K / 1080p / 720p / SD).
 * Works for every addon: the resolution is read from what the addon and the torrent
 * metadata already say (stream name first, then filenames and titles). Same rules as
 * the Nuvio Desktop fork, so both apps sort a stream the same way.
 */
enum class StreamQuality(val label: String) {
    UHD("4K"),
    FHD("1080p"),
    HD("720p"),
    SD("SD"),
}

private val uhdPattern = Regex("""(?i)(?<![a-z0-9])(2160p|4k|uhd)(?![a-z0-9])""")
private val fhdPattern = Regex("""(?i)(?<![a-z0-9])(1080[pi]|1440p|fhd)(?![a-z0-9])""")
private val hdPattern = Regex("""(?i)(?<![a-z0-9])(720p)(?![a-z0-9])""")

private fun qualityIn(text: String?): StreamQuality? {
    if (text.isNullOrBlank()) return null
    return when {
        uhdPattern.containsMatchIn(text) -> StreamQuality.UHD
        fhdPattern.containsMatchIn(text) -> StreamQuality.FHD
        hdPattern.containsMatchIn(text) -> StreamQuality.HD
        else -> null
    }
}

/** The quality bucket of a stream; anything without a 720p-or-better tag is SD. */
val Stream.qualityBucket: StreamQuality
    get() {
        val raw = clientResolve?.stream?.raw
        // The addon's own label (e.g. Torrentio's "4k HDR" line) wins, then parsed
        // metadata, then file and torrent names, then the free-text title.
        val sources = sequenceOf(
            name,
            quality,
            raw?.parsed?.resolution,
            raw?.filename,
            clientResolve?.filename,
            behaviorHints?.filename,
            raw?.torrentName,
            clientResolve?.torrentName,
            title,
            description,
        )
        return sources.firstNotNullOfOrNull(::qualityIn) ?: StreamQuality.SD
    }

/** Streams of [addonName] (null = all) and [quality] (null = any). */
fun List<Stream>.filterAddonAndQuality(addonName: String?, quality: StreamQuality?): List<Stream> =
    if (addonName == null && quality == null) this
    else filter { (addonName == null || it.addonName == addonName) && (quality == null || it.qualityBucket == quality) }

/** The chosen quality, kept for the whole app session so picking 4K once applies everywhere. */
object StreamQualityFilterStore {
    @Volatile
    var selected: StreamQuality? = null
}
