package com.photobeat.app.engine

import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.schedule.AdaptiveScheduler
import java.io.File
import org.junit.Test

/** Writes the computed plan to JSON so the pacing can be rendered and inspected outside a device. */
class PlanDumpTest {

    @Test
    fun dumpPlan() {
        val songMs = 30_000L
        val plan = AdaptiveScheduler.plan(
            photoCount = 5,
            songMs = songMs,
            beatsMs = emptyList(),
            beatConfident = false,
            settings = AppSettings()
        ) ?: error("plan refused")
        val json = buildString {
            append("{\"songMs\":").append(songMs).append(",\"slots\":[")
            plan.timings.forEachIndexed { index, timing ->
                if (index > 0) append(',')
                append("{\"index\":").append(index)
                append(",\"startMs\":").append(timing.startMs)
                append(",\"durationMs\":").append(timing.durationMs)
                append(",\"zoomIn\":").append(timing.zoomIn)
                append('}')
            }
            append("],\"totalMs\":").append(plan.totalMs).append('}')
        }
        File("/tmp/plan.json").writeText(json)
    }
}
