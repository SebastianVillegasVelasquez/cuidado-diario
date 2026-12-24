package com.sebastian.cuidado_diario.domain

import com.google.common.truth.Truth.assertThat
import com.sebastian.cuidado_diario.domain.DoseStatus.PENDING
import com.sebastian.cuidado_diario.domain.DoseStatus.RINGING
import com.sebastian.cuidado_diario.domain.DoseStatus.SNOOZED
import com.sebastian.cuidado_diario.domain.DoseStatus.TAKEN
import com.sebastian.cuidado_diario.domain.DoseStatus.UNCONFIRMED
import org.junit.Test

class DoseTransitionsTest {
    @Test
    fun take_recordsWhenItWasConfirmed() {
        val taken = dose("14:00", RINGING).take(at("14:05"))

        assertThat(taken.status).isEqualTo(TAKEN)
        assertThat(taken.answeredAt).isEqualTo(at("14:05").toInstant())
        assertThat(taken.ringAt).isNull()
    }

    @Test
    fun take_twice_keepsTheFirstTime() {
        val taken = dose("14:00", RINGING).take(at("14:05")).take(at("14:30"))

        assertThat(taken.answeredAt).isEqualTo(at("14:05").toInstant())
    }

    @Test
    fun pendingDose_canBeTakenFromSixtyMinutesBefore() {
        val pending = dose("14:00", PENDING)

        assertThat(pending.canTake(at("12:59"))).isFalse()
        assertThat(pending.take(at("12:59"))).isEqualTo(pending)
        assertThat(pending.take(at("13:00")).status).isEqualTo(TAKEN)
    }

    @Test
    fun snoozedAndUnconfirmedDoses_canBeTaken() {
        assertThat(dose("14:00", SNOOZED).take(at("14:08")).status).isEqualTo(TAKEN)
        assertThat(dose("14:00", UNCONFIRMED).take(at("20:00")).status).isEqualTo(TAKEN)
    }

    @Test
    fun snooze_ringsAgainTenMinutesLater() {
        val snoozed = dose("14:00", RINGING).snooze(at("14:03"))

        assertThat(snoozed.status).isEqualTo(SNOOZED)
        assertThat(snoozed.ringAt).isEqualTo(at("14:13").toInstant())
        assertThat(snoozed.snoozeCount).isEqualTo(1)
    }

    @Test
    fun dose_canBeSnoozedThreeTimes() {
        var dose = dose("14:00", RINGING)
        repeat(3) {
            assertThat(dose.canSnooze).isTrue()
            dose = dose.snooze(at("14:03")).ring(at("14:13"))
        }

        assertThat(dose.canSnooze).isFalse()
        assertThat(dose.snooze(at("14:40"))).isEqualTo(dose)
    }

    @Test
    fun noAnswer_countsAsASnooze() {
        val dose = dose("14:00", RINGING).noAnswer(at("14:03"))

        assertThat(dose.status).isEqualTo(SNOOZED)
        assertThat(dose.snoozeCount).isEqualTo(1)
    }

    @Test
    fun noAnswerToTheLastWarning_leavesTheDoseUnconfirmed() {
        val dose = dose("14:00", RINGING).copy(snoozeCount = 3).noAnswer(at("14:42"))

        assertThat(dose.status).isEqualTo(UNCONFIRMED)
        assertThat(dose.ringAt).isNull()
    }

    @Test
    fun undo_dependsOnWhetherTheHourHasPassed() {
        val taken = dose("14:00", PENDING).take(at("13:30"))

        assertThat(taken.undo(at("13:40")).status).isEqualTo(PENDING)
        assertThat(taken.undo(at("14:01")).status).isEqualTo(UNCONFIRMED)
        assertThat(taken.undo(at("14:01")).answeredAt).isNull()
    }

    @Test
    fun undo_onlyAppliesToTakenDoses() {
        val snoozed = dose("14:00", SNOOZED)

        assertThat(snoozed.undo(at("14:05"))).isEqualTo(snoozed)
    }
}
