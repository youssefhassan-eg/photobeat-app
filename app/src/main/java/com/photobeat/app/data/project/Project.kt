package com.photobeat.app.data.project

/**
 * One finished video, kept where the user can find it again. The file lives in the app's own
 * durable folder, not in the cache, so clearing cache never deletes something the user made.
 */
data class Project(
    val id: String,
    val fileName: String,
    /** What the user called it, or null to fall back to the song name. */
    val name: String?,
    val songName: String,
    val createdAtMs: Long,
    val durationMs: Long,
    val sizeBytes: Long
) {
    val displayName: String
        get() = name?.takeIf { it.isNotBlank() } ?: songName
}

/**
 * The rules for showing projects, kept apart from files and Android so they can be tested
 * without a device.
 */
object ProjectOrdering {

    /** Newest first: the video someone just made is the one they are looking for. */
    fun newestFirst(projects: List<Project>): List<Project> =
        projects.sortedByDescending { it.createdAtMs }

    fun displayName(project: Project): String = project.displayName

    /** The default name of a new project: the song it was built from. */
    fun defaultName(songName: String): String = songName.trim().ifEmpty { "فيديو" }
}
