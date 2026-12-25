package com.photobeat.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Remembers what the user picked, so leaving the app and coming back does not start over:
 * the song, the photos, and where he was.
 */
class SessionStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("photobeat_session", Context.MODE_PRIVATE)

    /** One row of the distribution as the user left it: which photo, when, how long. */
    data class SavedSlot(
        val uri: String,
        val startMs: Long,
        val durationMs: Long,
        val zoomIn: Boolean
    )

    data class SavedSession(
        val audioUri: String?,
        val audioName: String?,
        val durationMs: Long,
        val photoUris: List<String>,
        val slots: List<SavedSlot>,
        val screen: String
    )

    fun save(session: SavedSession) {
        val json = JSONObject().apply {
            put("audioUri", session.audioUri)
            put("audioName", session.audioName)
            put("durationMs", session.durationMs)
            put("photos", JSONArray(session.photoUris))
            put(
                "slots",
                JSONArray(
                    session.slots.map { slot ->
                        JSONObject().apply {
                            put("uri", slot.uri)
                            put("startMs", slot.startMs)
                            put("durationMs", slot.durationMs)
                            put("zoomIn", slot.zoomIn)
                        }
                    }
                )
            )
            put("screen", session.screen)
        }
        prefs.edit().putString(KEY, json.toString()).apply()
    }

    fun load(): SavedSession? = runCatching {
        val raw = prefs.getString(KEY, null) ?: return null
        val json = JSONObject(raw)
        val photos = json.optJSONArray("photos") ?: JSONArray()
        val slots = json.optJSONArray("slots") ?: JSONArray()
        SavedSession(
            audioUri = json.optString("audioUri", "").takeIf { it.isNotEmpty() },
            audioName = json.optString("audioName", "").takeIf { it.isNotEmpty() },
            durationMs = json.optLong("durationMs", 0L),
            photoUris = (0 until photos.length()).mapNotNull { index ->
                photos.optString(index, "").takeIf { it.isNotEmpty() }
            },
            slots = (0 until slots.length()).mapNotNull { index ->
                slots.optJSONObject(index)?.let { slot ->
                    val uri = slot.optString("uri", "")
                    if (uri.isEmpty()) {
                        null
                    } else {
                        SavedSlot(
                            uri = uri,
                            startMs = slot.optLong("startMs", 0L),
                            durationMs = slot.optLong("durationMs", 0L),
                            zoomIn = slot.optBoolean("zoomIn", true)
                        )
                    }
                }
            },
            screen = json.optString("screen", "HOME")
        )
    }.getOrNull()

    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private companion object {
        const val KEY = "session"
    }
}
