package com.photobeat.app.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** A photo paired with its timing: what the distribution screen lists and edits. */
@Parcelize
data class PlannedSlot(
    val photo: PhotoRef,
    val startMs: Long,
    val durationMs: Long,
    val zoomIn: Boolean
) : Parcelable {
    val endMs: Long get() = startMs + durationMs
}
