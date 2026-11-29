package com.nuvio.tv.core.glass

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.nuvio.tv.domain.repository.WatchProgressRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Read-only Continue Watching list for the Glass TV launcher, which shows it on its
 * home screen in place of Stremio's.
 *
 *   content://<applicationId>.glass/continue_watching
 *
 * Guarded by a signature permission (see AndroidManifest), so only apps signed with
 * the same key as this build (Glass TV) can read it. One row per title, newest first.
 */
class ContinueWatchingProvider : ContentProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface GlassEntryPoint {
        fun watchProgressRepository(): WatchProgressRepository
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? {
        if (uri.lastPathSegment != PATH) return null
        val ctx = context ?: return null
        val repo = EntryPointAccessors.fromApplication(ctx.applicationContext, GlassEntryPoint::class.java)
            .watchProgressRepository()
        // The repository is a Flow over local storage; take its current value.
        val items = runBlocking { withTimeoutOrNull(3_000) { repo.continueWatching.first() } }.orEmpty()
        val cursor = MatrixCursor(COLUMNS)
        items.sortedByDescending { it.lastWatched }.forEach { p ->
            cursor.addRow(
                arrayOf<Any?>(
                    p.contentId, p.contentType, p.name, p.poster, p.backdrop, p.logo,
                    p.videoId, p.season, p.episode, p.episodeTitle,
                    p.position, p.duration, p.lastWatched,
                )
            )
        }
        return cursor
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.dir/vnd.nuvio.continue_watching"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        const val PATH = "continue_watching"
        val COLUMNS = arrayOf(
            "content_id", "content_type", "name", "poster", "backdrop", "logo",
            "video_id", "season", "episode", "episode_title",
            "position_ms", "duration_ms", "last_watched",
        )
    }
}
