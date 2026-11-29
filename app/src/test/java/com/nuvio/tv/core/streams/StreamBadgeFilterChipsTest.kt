package com.nuvio.tv.core.streams

import com.nuvio.tv.domain.model.Stream
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamBadgeFilterChipsTest {
    @Test
    fun `showAsFilter defaults to false and is read when set`() {
        val import = StreamBadgeRulesParser.parse("https://example.com/badges.json", payload())

        assertEquals(listOf(true, false), import.groups.map { it.showAsFilter })
    }

    @Test
    fun `showAsFilter survives a settings round trip and old settings read as false`() {
        val rules = StreamBadgeRules(imports = listOf(StreamBadgeRulesParser.parse("one", payload())))
        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

        val restored = json.decodeFromString(StreamBadgeRules.serializer(), json.encodeToString(StreamBadgeRules.serializer(), rules))
        val old = json.decodeFromString(
            StreamBadgeRules.serializer(),
            """{"imports":[{"sourceUrl":"one","filters":[{"name":"4K","pattern":"4k"}],"groups":[{"id":"quality","name":"Quality"}]}]}"""
        )

        assertEquals(rules, restored)
        assertFalse(old.imports.single().groups.single().showAsFilter)
    }

    @Test
    fun `only opted-in groups of the active import become filter groups`() {
        val rules = StreamBadgeRules(imports = listOf(StreamBadgeRulesParser.parse("one", payload())))

        val groups = StreamBadgeFilterGroups.from(rules)

        assertEquals(listOf("quality"), groups.map { it.id })
        // The disabled 720p filter isn't offered.
        assertEquals(listOf("4K", "1080p"), groups.single().options.map { it.name })
        assertTrue(StreamBadgeFilterGroups.from(StreamBadgeRules()).isEmpty())
    }

    @Test
    fun `filters streams by the badges they matched, with Other and counts`() {
        val rules = StreamBadgeRules(imports = listOf(StreamBadgeRulesParser.parse("one", payload())))
        val groups = StreamBadgeFilterGroups.from(rules)
        val compiled = StreamBadgeMatcher.compile(rules)
        val streams = listOf(
            stream("A", "Movie 2160p HDR"),
            stream("A", "Movie 1080p"),
            stream("B", "Movie 4K DV"),
            stream("B", "Movie 480p")
        ).map { it.copy(badges = StreamBadgeMatcher.matchedBadges(it, compiled)) }
        val quality = groups.single()

        assertEquals(mapOf("4K" to 2, "1080p" to 1, STREAM_BADGE_FILTER_OTHER to 1), quality.counts(streams))
        assertEquals(
            listOf("Movie 2160p HDR", "Movie 4K DV"),
            streams.filterByAddonAndBadges(null, groups, mapOf("quality" to "4K")).map { it.title }
        )
        assertEquals(
            listOf("Movie 4K DV"),
            streams.filterByAddonAndBadges("B", groups, mapOf("quality" to "4K")).map { it.title }
        )
        assertEquals(
            listOf("Movie 480p"),
            streams.filterByAddonAndBadges(null, groups, mapOf("quality" to STREAM_BADGE_FILTER_OTHER)).map { it.title }
        )
        // No selection, or a selection for a group that is no longer shown: everything stays.
        assertEquals(streams, streams.filterByAddonAndBadges(null, groups, emptyMap()))
        assertEquals(streams, streams.filterByAddonAndBadges(null, groups, mapOf("gone" to "4K")))
    }

    private fun stream(addon: String, title: String) = Stream(
        name = addon,
        title = title,
        description = null,
        url = "https://example.com/$title",
        ytId = null,
        infoHash = null,
        fileIdx = null,
        externalUrl = null,
        behaviorHints = null,
        addonName = addon,
        addonLogo = null
    )

    private fun payload(): String =
        """
        {
          "groups": [
            { "id": "quality", "name": "Quality", "showAsFilter": true },
            { "id": "hdr", "name": "HDR" }
          ],
          "filters": [
            { "id": "4k", "groupId": "quality", "name": "4K", "pattern": "(?i)\\b(2160p|4k|uhd)\\b" },
            { "id": "1080p", "groupId": "quality", "name": "1080p", "pattern": "(?i)\\b1080[pi]\\b" },
            { "id": "720p", "groupId": "quality", "name": "720p", "pattern": "(?i)\\b720p\\b", "isEnabled": false },
            { "id": "dv", "groupId": "hdr", "name": "DV", "pattern": "(?i)\\b(dv|dolby vision)\\b" }
          ]
        }
        """.trimIndent()
}
