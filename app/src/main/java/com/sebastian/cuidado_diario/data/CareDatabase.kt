package com.sebastian.cuidado_diario.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Upsert
import com.sebastian.cuidado_diario.domain.Dose
import com.sebastian.cuidado_diario.domain.Medication
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow

@Database(entities = [Medication::class, Dose::class], version = 1)
@TypeConverters(TimeConverters::class)
abstract class CareDatabase : RoomDatabase() {
    abstract fun careDao(): CareDao

    companion object {
        /** Device protected storage can be read after a restart, before the phone is unlocked (RNF-05). */
        fun open(context: Context): CareDatabase =
            Room.databaseBuilder(context.createDeviceProtectedStorageContext(), CareDatabase::class.java, "care.db")
                .build()
    }
}

@Dao
interface CareDao {
    @Query("SELECT * FROM medication")
    fun observeMedications(): Flow<List<Medication>>

    @Query("SELECT * FROM dose WHERE scheduled_at >= :from")
    fun observeDosesSince(from: LocalDateTime): Flow<List<Dose>>

    @Query("SELECT * FROM medication")
    suspend fun medications(): List<Medication>

    @Query("SELECT * FROM dose WHERE scheduled_at >= :from")
    suspend fun dosesSince(from: LocalDateTime): List<Dose>

    @Query("SELECT * FROM dose WHERE id = :id")
    suspend fun dose(id: Long): Dose?

    @Query("SELECT * FROM dose WHERE medication_id = :medicationId AND scheduled_at = :scheduledAt")
    suspend fun dose(medicationId: Long, scheduledAt: LocalDateTime): Dose?

    @Upsert
    suspend fun saveMedications(medications: List<Medication>)

    @Upsert
    suspend fun saveDoses(doses: List<Dose>)

    @Query("DELETE FROM dose WHERE medication_id = :medicationId AND status = 'PENDING'")
    suspend fun deletePendingDoses(medicationId: Long)
}

/** ISO text sorts in time order, so SQL can compare it. */
class TimeConverters {
    @TypeConverter
    fun fromLocalTime(value: LocalTime): String = value.toString()

    @TypeConverter
    fun toLocalTime(value: String): LocalTime = LocalTime.parse(value)

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime): String = value.toString()

    @TypeConverter
    fun toLocalDateTime(value: String): LocalDateTime = LocalDateTime.parse(value)

    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)
}
