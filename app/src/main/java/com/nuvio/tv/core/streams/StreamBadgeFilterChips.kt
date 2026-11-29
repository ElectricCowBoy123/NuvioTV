package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream

/** Selection key of the chip for streams that match none of a group's filters. */
const val STREAM_BADGE_FILTER_OTHER = "\u0000other"

/**
 * A badge group that opted in with `"showAsFilter": true`, shown as a row of filter chips
 * on the stream list. Each option is one enabled filter of the group, identified by the
 * same key the badge matcher dedupes badges by, so a stream belongs to an option when it
 * carries that filter's badge.
 */
data class StreamBadgeFilterGroup(
    val id: String,
    val name: String,
    val options: List<StreamBadgeFilterOption>
) {
    private val optionKeys: Set<String> = options.mapTo(linkedSetOf()) { it.key }

    /** Keys of this group's options that [stream] matches. */
    fun matchedKeys(stream: Stream): Set<String> {
        if (stream.badges.isEmpty()) return emptySet()
        return stream.badges.mapNotNullTo(linkedSetOf()) { badge ->
            badge.dedupeKey().takeIf { it in optionKeys }
        }
    }

    fun matches(stream: Stream, selectedKey: String): Boolean {
        val matched = matchedKeys(stream)
        return if (selectedKey == STREAM_BADGE_FILTER_OTHER) matched.isEmpty() else selectedKey in matched
    }

    /** Streams per option key, plus [STREAM_BADGE_FILTER_OTHER] for streams matching none. */
    fun counts(streams: List<Stream>): Map<String, Int> {
        val counts = HashMap<String, Int>()
        streams.forEach { stream ->
            val matched = matchedKeys(stream)
            if (matched.isEmpty()) {
                counts.merge(STREAM_BADGE_FILTER_OTHER, 1, Int::plus)
            } else {
                matched.forEach { counts.merge(it, 1, Int::plus) }
            }
        }
        return counts
    }
}

data class StreamBadgeFilterOption(
    val key: String,
    val name: String
)

object StreamBadgeFilterGroups {
    /** The active import's groups that opted in to filter chips, with their usable filters. */
    fun from(rules: StreamBadgeRules): List<StreamBadgeFilterGroup> {
        val import = rules.normalized().activeImport ?: return emptyList()
        return import.groups
            .filter { it.showAsFilter && it.id.isNotBlank() }
            .distinctBy { it.id }
            .mapNotNull { group ->
                val options = import.filters
                    .filter { it.groupId == group.id && it.isEnabled && it.name.isNotBlank() && it.pattern.isNotBlank() }
                    .map { filter ->
                        val key = filter.imageURL.takeIf { it.isNotBlank() } ?: filter.name
                        StreamBadgeFilterOption(key = key, name = filter.name)
                    }
                    .distinctBy { it.key }
                if (options.isEmpty()) return@mapNotNull null
                StreamBadgeFilterGroup(
                    id = group.id,
                    name = group.name.ifBlank { group.id },
                    options = options
                )
            }
    }
}

/**
 * Streams of [addonName] (null = all add-ons) that match every chip picked in [selection]
 * (group id to option key). Selections for groups that are no longer shown are ignored.
 */
fun List<Stream>.filterByAddonAndBadges(
    addonName: String?,
    groups: List<StreamBadgeFilterGroup>,
    selection: Map<String, String>
): List<Stream> {
    val active = selection.mapNotNull { (groupId, key) ->
        groups.firstOrNull { it.id == groupId }?.let { it to key }
    }
    if (addonName == null && active.isEmpty()) return this
    return filter { stream ->
        (addonName == null || stream.addonName == addonName) &&
            active.all { (group, key) -> group.matches(stream, key) }
    }
}
