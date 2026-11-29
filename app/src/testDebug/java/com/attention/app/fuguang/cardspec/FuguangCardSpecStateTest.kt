package com.attention.app.fuguang.cardspec

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FuguangCardSpecStateTest {
    @Test
    fun `requirements gate blocks next beat`() {
        val state = CardSpecState().advance()
        assertEquals(CardSpecBeat.CONFIRM, state.beat)

        val stillConfirm = state.advance()
        assertEquals(CardSpecBeat.CONFIRM, stillConfirm.beat)
    }

    @Test
    fun `confirm all only marks requirements and does not jump`() {
        val state = CardSpecState(beat = CardSpecBeat.CONFIRM).confirmAllRequirements()

        assertTrue(state.allRequirementsConfirmed)
        assertFalse(state.requirementsCommitted)
        assertEquals(CardSpecBeat.CONFIRM, state.beat)
        assertEquals(CardSpecBeat.CONFIRM, state.advance().beat)
    }

    @Test
    fun `committed requirements unlock conflict beat`() {
        val state = CardSpecState(beat = CardSpecBeat.CONFIRM)
            .confirmAllRequirements()
            .commitRequirements()

        assertTrue(state.requirementsReady)
        assertEquals(CardSpecBeat.CONFLICTS, state.advance().beat)
    }

    @Test
    fun `conflicts must all be selected`() {
        var state = CardSpecState(beat = CardSpecBeat.CONFLICTS)
        state = state.toggleConflict("weekday", CardSpecConflictOption.A)
        state = state.toggleConflict("meals", CardSpecConflictOption.A)

        assertFalse(state.allConflictsDecided)
        assertEquals(CardSpecBeat.CONFLICTS, state.advance().beat)

        state = state.toggleConflict("sunday_load", CardSpecConflictOption.B)
        assertTrue(state.allConflictsDecided)
        assertEquals(CardSpecBeat.WEEK_RESULT, state.advance().beat)
    }

    @Test
    fun `clicking same conflict choice again clears it`() {
        val state = CardSpecState(beat = CardSpecBeat.CONFLICTS)
            .toggleConflict("weekday", CardSpecConflictOption.B)
            .toggleConflict("weekday", CardSpecConflictOption.B)

        assertNull(state.conflicts.first { it.conflict.id == "weekday" }.selected)
    }

    @Test
    fun `latest time follows meal conflict`() {
        val default = CardSpecState(beat = CardSpecBeat.WEEK_RESULT)
        assertEquals("22:00", default.latestEndTime)

        val late = default.toggleConflict("meals", CardSpecConflictOption.B)
        assertEquals("22:40", late.latestEndTime)
    }

    @Test
    fun `relocation gate blocks before a choice`() {
        val state = CardSpecState(beat = CardSpecBeat.RELOCATION)
        assertEquals(CardSpecBeat.RELOCATION, state.advance().beat)
        assertEquals(CardSpecBeat.WEEK_DETAIL, state.selectRelocation('A').advance().beat)
    }

    @Test
    fun `skip week counts as a relocation decision`() {
        val state = CardSpecState(beat = CardSpecBeat.RELOCATION).toggleSkipWeek()

        assertTrue(state.skipWeek)
        assertEquals(CardSpecBeat.WEEK_DETAIL, state.advance().beat)
    }

    @Test
    fun `eight beats advance in order`() {
        val ready = CardSpecState()
            .advance()
            .confirmAllRequirements()
            .commitRequirements()
            .advance()
            .toggleConflict("weekday", CardSpecConflictOption.A)
            .toggleConflict("meals", CardSpecConflictOption.A)
            .toggleConflict("sunday_load", CardSpecConflictOption.A)
            .advance()
            .advance()
            .advance()
            .selectRelocation('B')
            .advance()
            .advance()

        assertEquals(CardSpecBeat.WEEK_DETAIL, ready.beat)
        assertEquals(CardSpecBeat.RELOCATION, ready.back().beat)
    }
}
