package com.photobeat.app.domain.export

import android.os.Parcelable
import com.photobeat.app.domain.model.AppSettings
import com.photobeat.app.domain.model.PlannedSlot
import kotlinx.parcelize.Parcelize

/**
 * Everything the export service needs, handed over as a typed parcel instead of a string
 * that has to be parsed and validated by hand.
 */
@Parcelize
data class ExportRequest(
    val audioUri: String,
    val slots: List<PlannedSlot>,
    val songDurationMs: Long,
    val settings: AppSettings
) : Parcelable
