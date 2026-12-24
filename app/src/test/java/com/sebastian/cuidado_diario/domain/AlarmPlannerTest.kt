package com.sebastian.cuidado_diario.domain

import com.google.common.truth.Truth.assertThat
import com.sebastian.cuidado_diario.domain.DoseStatus.PENDING
import com.sebastian.cuidado_diario.domain.DoseStatus.RINGING
import com.sebastian.cuidado_diario.domain.DoseStatus.SNOOZED
import com.sebastian.cuidado_diario.domain.DoseStatus.TAKEN
import com.sebastian.cuidado_diario.domain.DoseStatus.UNCONFIRMED
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Test

class AlarmPlannerTest {
    private val past = recordedDays(1, 2, 3)

    @Test
    fun nextAlarm_isTheEarliestDoseStillAhead() {
        val medications = listOf(medication("14:00", 1), medication("16:00", 2), medication("18:00", 3))

        assertThat(next(medications, now = at("13:00"))).isEqualTo(at("14:00").toInstant())
        val taken = listOf(dose("14:00", TAKEN))
        assertThat(next(medications, taken, at("14:05"))).isEqualTo(at("16:00").toInstant())
    }

    @Test
    fun nextAlarm_isTomorrow_whenTodayIsDone() {
        val plan = next(listOf(medication("14:00")), listOf(dose("14:00", TAKEN)), at("14:05"))

        assertThat(plan).isEqualTo(at("14:00", day = 11).toInstant())
    }

    @Test
    fun noMedications_noAlarm() {
        assertThat(next(emptyList(), now = at("13:00"))).isNull()
    }

    @Test
    fun medicationAddedAfterItsHour_startsTomorrow() {
        val added = medication("14:00", from = local("15:00"))

        val plan = planAlarms(listOf(added), emptyList(), at("15:00"))

        assertThat(plan.changedDoses).isEmpty()
        assertThat(plan.nextAlarm).isEqualTo(at("14:00", day = 11).toInstant())
        assertThat(dosesOfDay(listOf(added), emptyList(), at("15:00").toLocalDate())).isEmpty()
    }

    @Test
    fun alarm_ringsTheDoseThatIsDue() {
        val plan = fire(listOf(medication("14:00")), now = at("14:00"))

        assertThat(plan.ringing?.scheduledAt).isEqualTo(local("14:00"))
        assertThat(plan.ringing?.status).isEqualTo(RINGING)
        assertThat(plan.changedDoses).containsExactly(plan.ringing)
    }

    @Test
    fun twoMedicationsAtTheSameHour_ringOneAfterTheOther() {
        val medications = listOf(medication("14:00", 1, "Calcio"), medication("14:00", 2, "Vitamina D"))

        val first = fire(medications, now = at("14:00"))
        assertThat(first.ringing?.medicationName).isEqualTo("Calcio")

        val answered = first.changedDoses.map { if (it.status == RINGING) it.take(at("14:02")) else it }
        val second = fire(medications, answered, at("14:02"))
        assertThat(second.ringing?.medicationName).isEqualTo("Vitamina D")

        val done = answered.filter { it.status == TAKEN } + second.ringing!!.take(at("14:04"))
        assertThat(fire(medications, done, at("14:04")).ringing).isNull()
    }

    @Test
    fun manyUnansweredMedicationsAtTheSameHour_allRing() {
        val medications = (1L..8L).map { medication("08:00", it, "Calcio $it", from = local("00:00")) }
        var doses = emptyList<Dose>()
        var now = at("08:00")
        val rang = mutableListOf<String>()

        repeat(8) {
            val plan = planAlarms(medications, doses, now, firedFor = now.toInstant())
            doses = doses.updatedWith(plan.changedDoses)
            rang += plan.ringing!!.medicationName
            now = now.plusMinutes(3)
            doses = doses.updatedWith(listOf(plan.ringing!!.copy(snoozeCount = 3).noAnswer(now)))
        }

        assertThat(rang).containsExactlyElementsIn(medications.map { it.name }).inOrder()
    }

    @Test
    fun anotherAlarmWhileOneRings_waitsItsTurn() {
        val ringing = dose("14:00", RINGING).copy(ringAt = at("14:00").toInstant())

        val plan = fire(listOf(medication("14:00", 1), medication("14:01", 2)), listOf(ringing), at("14:01"))

        assertThat(plan.ringing).isEqualTo(ringing)
        assertThat(plan.changedDoses.single().status).isEqualTo(PENDING)
        assertThat(plan.changedDoses.single().ringAt).isEqualTo(at("14:01").toInstant())
    }

    @Test
    fun planningWithoutAFiredAlarm_neverRings() {
        val plan = planAlarms(listOf(medication("14:00")), past, at("14:00"))

        assertThat(plan.ringing).isNull()
        assertThat(plan.changedDoses).isEmpty()
        assertThat(plan.nextAlarm).isEqualTo(at("14:00").toInstant())
    }

    @Test
    fun snoozedDose_ringsAtItsNewTime() {
        val snoozed = dose("14:00", RINGING).snooze(at("14:03"))
        val medications = listOf(medication("14:00"))

        assertThat(next(medications, listOf(snoozed), at("14:03"))).isEqualTo(at("14:13").toInstant())
        assertThat(fire(medications, listOf(snoozed), at("14:13")).ringing?.id).isEqualTo(snoozed.id)
    }

    @Test
    fun snoozedDoseThatCrossesMidnight_belongsToItsDay() {
        val medications = listOf(medication("23:55"))
        val snoozed = dose("23:55", RINGING).snooze(at("23:58"))

        val plan = fire(medications, listOf(snoozed), at("00:08", day = 11))

        assertThat(plan.ringing?.scheduledAt).isEqualTo(local("23:55"))
        assertThat(plan.nextAlarm).isLessThan(at("23:55", day = 11).toInstant())
        val today = dosesOfDay(medications, listOf(plan.ringing!!), local("00:08", day = 11).toLocalDate())
        assertThat(today.map { it.scheduledAt }).containsExactly(local("23:55", day = 11))
    }

    @Test
    fun doseAtMidnight_belongsToTheNewDay() {
        val plan = fire(listOf(medication("00:00", from = local("12:00"))), now = at("00:00", day = 11))

        assertThat(plan.ringing?.scheduledAt).isEqualTo(local("00:00", day = 11))
    }

    @Test
    fun doseTakenEarlyBeforeMidnight_doesNotRingAfterIt() {
        val taken = dose("00:30", PENDING, day = 11).take(at("23:45"))
        val medications = listOf(medication("00:30"))

        assertThat(fire(medications, listOf(taken), at("00:30", day = 11)).ringing).isNull()
        assertThat(next(medications, listOf(dose("00:30", TAKEN, id = 2), taken), at("23:46")))
            .isEqualTo(at("00:30", day = 12).toInstant())
    }

    @Test
    fun doseTakenEarlyAndUndone_ringsAtItsHour() {
        val undone = dose("14:00", PENDING).take(at("13:30")).undo(at("13:40"))

        assertThat(next(listOf(medication("14:00")), listOf(undone), at("13:40"))).isEqualTo(at("14:00").toInstant())
        assertThat(fire(listOf(medication("14:00")), listOf(undone), at("14:00")).ringing?.id).isEqualTo(undone.id)
    }

    @Test
    fun phoneOffAtTheHour_leavesTheDoseUnconfirmed() {
        val plan = planAlarms(listOf(medication("14:00")), past, at("18:00"))

        assertThat(plan.changedDoses.single().status).isEqualTo(UNCONFIRMED)
        assertThat(plan.changedDoses.single().scheduledAt).isEqualTo(local("14:00"))
        assertThat(plan.nextAlarm).isEqualTo(at("14:00", day = 11).toInstant())
    }

    @Test
    fun phoneBackOnMinutesAfterTheHour_stillRings() {
        val plan = planAlarms(listOf(medication("14:00")), past, at("14:10"))

        assertThat(plan.changedDoses).isEmpty()
        assertThat(plan.nextAlarm).isEqualTo(at("14:00").toInstant())
    }

    @Test
    fun alarmDeliveredVeryLate_ringsAnyway() {
        val plan = planAlarms(listOf(medication("14:00")), past, at("14:50"), firedFor = at("14:00").toInstant())

        assertThat(plan.ringing?.scheduledAt).isEqualTo(local("14:00"))
    }

    @Test
    fun processKilledWhileRinging_ringsAgainAsASnooze() {
        val ringing = dose("14:00", RINGING).copy(ringAt = at("14:00").toInstant())
        val medications = listOf(medication("14:00"))

        val watchdog = next(medications, listOf(ringing), at("14:00"))!!
        assertThat(watchdog).isGreaterThan(at("14:03").toInstant())
        assertThat(watchdog).isLessThan(at("14:04").toInstant())

        val plan = planAlarms(medications, past + ringing, at("14:04"), firedFor = watchdog)
        assertThat(plan.ringing).isNull()
        assertThat(plan.changedDoses.single().status).isEqualTo(SNOOZED)
        assertThat(plan.nextAlarm).isEqualTo(at("14:13").toInstant())
    }

    @Test
    fun timeZoneChange_keepsTheLocalHourAndDoesNotRepeatTheDose() {
        val medications = listOf(medication("14:00"))
        val madrid = ZonedDateTime.of(local("10:00"), ZoneId.of("Europe/Madrid"))
        assertThat(next(medications, now = madrid)).isEqualTo(madrid.withHour(14).toInstant())

        val mexico = ZonedDateTime.of(local("13:30"), ZoneId.of("America/Mexico_City"))
        val plan = next(medications, listOf(dose("14:00", TAKEN)), mexico)
        assertThat(plan).isEqualTo(mexico.withDayOfMonth(11).withHour(14).withMinute(0).toInstant())
    }

    @Test
    fun clockSetBack_doesNotSilenceDosesStillAhead() {
        val medications = listOf(medication("14:00"))
        val markedWhileAhead = dose("14:00", UNCONFIRMED)

        assertThat(next(medications, listOf(markedWhileAhead), at("10:00"))).isEqualTo(at("14:00").toInstant())
    }

    @Test
    fun medicationAddedWithTheClockAhead_stillRingsWhenItIsCorrected() {
        val added = medication("14:00", from = local("09:00", day = 28))

        val plan = planAlarms(listOf(added), emptyList(), at("10:00"))

        assertThat(plan.nextAlarm).isEqualTo(at("14:00").toInstant())
        assertThat(plan.changedMedications.single().effectiveFrom).isEqualTo(local("10:00"))
    }

    @Test
    fun changingTheHour_doesNotRepeatADoseAlreadyAnsweredToday() {
        assertThat(startAfterChange(1, listOf(dose("14:00", TAKEN)), at("14:30"))).isEqualTo(local("00:00", day = 11))
        assertThat(startAfterChange(1, past, at("13:00"))).isEqualTo(local("13:00"))
    }

    @Test
    fun history_showsEveryDoseOfTheDayInOrder() {
        val medications = listOf(medication("18:00", 1), medication("08:00", 2))

        val today = dosesOfDay(medications, past + dose("08:00", TAKEN, medicationId = 2), local("12:00").toLocalDate())

        assertThat(today.map { it.status }).containsExactly(TAKEN, PENDING).inOrder()
    }

    @Test
    fun history_keepsDosesOfRemovedMedications() {
        val removed = medication("08:00").copy(active = false)

        val today = dosesOfDay(listOf(removed), listOf(dose("08:00", TAKEN)), local("12:00").toLocalDate())
        val tomorrow = dosesOfDay(listOf(removed), listOf(dose("08:00", TAKEN)), local("12:00", 11).toLocalDate())

        assertThat(today).hasSize(1)
        assertThat(tomorrow).isEmpty()
    }

    private fun next(medications: List<Medication>, doses: List<Dose> = emptyList(), now: ZonedDateTime) =
        planAlarms(medications, past + doses, now).nextAlarm

    private fun fire(medications: List<Medication>, doses: List<Dose> = emptyList(), now: ZonedDateTime) =
        planAlarms(medications, past + doses, now, firedFor = now.toInstant())

    private fun List<Dose>.updatedWith(changed: List<Dose>) =
        (changed + this).distinctBy { it.medicationId to it.scheduledAt }
}
