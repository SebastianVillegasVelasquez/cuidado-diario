package com.sebastian.cuidado_diario.domain

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime

/** A pill taken every day at [time]. Nothing is due before [effectiveFrom]. */
@Entity(tableName = "medication")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val time: LocalTime,
    @ColumnInfo(name = "effective_from") val effectiveFrom: LocalDateTime,
    val active: Boolean = true,
)

enum class DoseStatus { PENDING, RINGING, SNOOZED, TAKEN, UNCONFIRMED }

/**
 * A medication on one day. [scheduledAt] is a local time, so a new time zone neither moves nor repeats it.
 *
 * [ringAt] is when it started ringing, when it will ring again after a snooze, or since when it waits for
 * another alarm to finish.
 */
@Entity(
    tableName = "dose",
    foreignKeys = [
        ForeignKey(entity = Medication::class, parentColumns = ["id"], childColumns = ["medication_id"]),
    ],
    indices = [Index("medication_id", "scheduled_at", unique = true)],
)
data class Dose(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "medication_id") val medicationId: Long,
    @ColumnInfo(name = "medication_name") val medicationName: String,
    @ColumnInfo(name = "scheduled_at") val scheduledAt: LocalDateTime,
    val status: DoseStatus = DoseStatus.PENDING,
    @ColumnInfo(name = "answered_at") val answeredAt: Instant? = null,
    @ColumnInfo(name = "snooze_count") val snoozeCount: Int = 0,
    @ColumnInfo(name = "ring_at") val ringAt: Instant? = null,
)
