package com.photobeat.app.data.project

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Keeps the videos the user made in a folder of their own, with a small JSON index beside
 * them. Nothing here touches the cache, so "فيديو جديد" or a system cleanup cannot delete a
 * project.
 */
class ProjectStore(context: Context) {

    private val appContext = context.applicationContext
    private val folder = File(appContext.filesDir, "projects")
    private val indexFile = File(folder, "index.json")

    suspend fun list(): List<Project> = withContext(Dispatchers.IO) {
        readIndex().filter { project -> File(folder, project.fileName).exists() }
            .let { ProjectOrdering.newestFirst(it) }
    }

    /** Takes ownership of a freshly exported file and records it. */
    suspend fun add(source: File, songName: String, durationMs: Long): Project? = withContext(Dispatchers.IO) {
        runCatching {
            folder.mkdirs()
            val id = "project-${System.currentTimeMillis()}"
            val target = File(folder, "$id.mp4")
            if (source.absolutePath != target.absolutePath) {
                source.copyTo(target, overwrite = true)
                source.delete()
            }
            val project = Project(
                id = id,
                fileName = target.name,
                name = null,
                songName = ProjectOrdering.defaultName(songName),
                createdAtMs = System.currentTimeMillis(),
                durationMs = durationMs,
                sizeBytes = target.length()
            )
            writeIndex(readIndex() + project)
            project
        }.getOrNull()
    }

    suspend fun delete(project: Project): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            File(folder, project.fileName).delete()
            writeIndex(readIndex().filterNot { it.id == project.id })
            true
        }.getOrDefault(false)
    }

    suspend fun rename(project: Project, name: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val cleaned = name.trim()
            writeIndex(
                readIndex().map { existing ->
                    if (existing.id == project.id) existing.copy(name = cleaned.ifEmpty { null }) else existing
                }
            )
            true
        }.getOrDefault(false)
    }

    fun fileOf(project: Project): File = File(folder, project.fileName)

    private fun readIndex(): List<Project> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val array = JSONArray(indexFile.readText())
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val id = item.optString("id", "")
                val fileName = item.optString("fileName", "")
                if (id.isEmpty() || fileName.isEmpty()) {
                    null
                } else {
                    Project(
                        id = id,
                        fileName = fileName,
                        name = item.optString("name", "").takeIf { it.isNotEmpty() },
                        songName = item.optString("songName", "فيديو"),
                        createdAtMs = item.optLong("createdAtMs", 0L),
                        durationMs = item.optLong("durationMs", 0L),
                        sizeBytes = item.optLong("sizeBytes", 0L)
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeIndex(projects: List<Project>) {
        folder.mkdirs()
        val array = JSONArray()
        projects.forEach { project ->
            array.put(
                JSONObject().apply {
                    put("id", project.id)
                    put("fileName", project.fileName)
                    put("name", project.name ?: "")
                    put("songName", project.songName)
                    put("createdAtMs", project.createdAtMs)
                    put("durationMs", project.durationMs)
                    put("sizeBytes", project.sizeBytes)
                }
            )
        }
        indexFile.writeText(array.toString())
    }
}
