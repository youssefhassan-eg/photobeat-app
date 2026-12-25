package com.photobeat.app.data.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectOrderingTest {

    private fun project(id: String, created: Long, name: String? = null, song: String = "أغنية") =
        Project(
            id = id,
            fileName = "$id.mp4",
            name = name,
            songName = song,
            createdAtMs = created,
            durationMs = 60_000,
            sizeBytes = 1_000
        )

    @Test
    fun theNewestVideoComesFirst() {
        val projects = listOf(project("a", 100), project("b", 300), project("c", 200))
        assertEquals(listOf("b", "c", "a"), ProjectOrdering.newestFirst(projects).map { it.id })
    }

    @Test
    fun aUserGivenNameWinsOverTheSongName() {
        val named = project("a", 100, name = "فيديو العيد", song = "أغنية")
        assertEquals("فيديو العيد", ProjectOrdering.displayName(named))
    }

    @Test
    fun anEmptyNameFallsBackToTheSong() {
        val blank = project("a", 100, name = "   ", song = "أغنية")
        assertEquals("أغنية", ProjectOrdering.displayName(blank))
        assertNull(project("b", 100).name)
    }

    @Test
    fun aProjectAlwaysHasAName() {
        assertEquals("فيديو", ProjectOrdering.defaultName("   "))
        assertEquals("أغنية", ProjectOrdering.defaultName(" أغنية "))
    }
}
