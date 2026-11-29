package com.attention.app.fuguang.cardspec

data class CardSpecState(
    val beat: CardSpecBeat = CardSpecBeat.SAY_EVENT,
    val requirements: List<CardSpecRequirement> = cardSpecDefaultRequirements(),
    val requirementsCommitted: Boolean = false,
    val editingRequirementId: String? = null,
    val editingDraft: String = "",
    val conflicts: List<CardSpecConflictChoice> = cardSpecDefaultConflicts(),
    val adjustments: List<CardSpecAdjustment> = cardSpecDefaultAdjustments(),
    val selfEditing: Boolean = false,
    val dayIndex: Int = 3,
    val feishuLater: Boolean = false,
    val selectedRelocation: Char? = null,
    val skipWeek: Boolean = false,
    val weekReverted: Boolean = false,
) {
    val allRequirementsConfirmed: Boolean
        get() = requirements.isNotEmpty() && requirements.all { it.confirmed }

    val requirementsReady: Boolean
        get() = allRequirementsConfirmed && requirementsCommitted

    val allConflictsDecided: Boolean
        get() = conflicts.isNotEmpty() && conflicts.all { it.selected != null }

    val remainingConflictCount: Int
        get() = conflicts.count { it.selected == null }

    val latestEndTime: String
        get() = if (conflicts.firstOrNull { it.conflict.id == "meals" }?.selected == CardSpecConflictOption.B) {
            "22:40"
        } else {
            "22:00"
        }

    fun advance(): CardSpecState {
        val next = when (beat) {
            CardSpecBeat.SAY_EVENT -> CardSpecBeat.CONFIRM
            CardSpecBeat.CONFIRM -> if (requirementsReady) CardSpecBeat.CONFLICTS else beat
            CardSpecBeat.CONFLICTS -> if (allConflictsDecided) CardSpecBeat.WEEK_RESULT else beat
            CardSpecBeat.WEEK_RESULT -> CardSpecBeat.DAY
            CardSpecBeat.DAY -> CardSpecBeat.FEISHU
            CardSpecBeat.FEISHU -> CardSpecBeat.RELOCATION
            CardSpecBeat.RELOCATION -> if (selectedRelocation != null || skipWeek) {
                CardSpecBeat.WEEK_DETAIL
            } else {
                beat
            }
            CardSpecBeat.WEEK_DETAIL -> beat
        }
        return if (next == beat) this else copy(beat = next)
    }

    fun goTo(target: CardSpecBeat): CardSpecState = copy(beat = target)

    fun back(): CardSpecState {
        val target = when (beat) {
            CardSpecBeat.SAY_EVENT -> CardSpecBeat.SAY_EVENT
            CardSpecBeat.CONFIRM -> CardSpecBeat.SAY_EVENT
            CardSpecBeat.CONFLICTS -> CardSpecBeat.CONFIRM
            CardSpecBeat.WEEK_RESULT -> CardSpecBeat.CONFLICTS
            CardSpecBeat.DAY -> CardSpecBeat.WEEK_RESULT
            CardSpecBeat.FEISHU -> CardSpecBeat.DAY
            CardSpecBeat.RELOCATION -> CardSpecBeat.FEISHU
            CardSpecBeat.WEEK_DETAIL -> CardSpecBeat.RELOCATION
        }
        return copy(beat = target)
    }

    fun toggleRequirement(id: String): CardSpecState = copy(
        requirements = requirements.map {
            if (it.id == id) it.copy(confirmed = !it.confirmed) else it
        },
        requirementsCommitted = false,
    )

    fun confirmAllRequirements(): CardSpecState = copy(
        requirements = requirements.map { it.copy(confirmed = true) },
        requirementsCommitted = false,
        editingRequirementId = null,
        editingDraft = "",
    )

    fun commitRequirements(): CardSpecState =
        if (allRequirementsConfirmed) copy(requirementsCommitted = true) else this

    fun startEditingRequirement(id: String): CardSpecState {
        val item = requirements.firstOrNull { it.id == id } ?: return this
        return copy(
            editingRequirementId = id,
            editingDraft = item.title,
            requirementsCommitted = false,
        )
    }

    fun updateEditingDraft(value: String): CardSpecState = copy(editingDraft = value)

    fun saveEditingRequirement(): CardSpecState {
        val id = editingRequirementId ?: return this
        val value = editingDraft.trim()
        if (value.isEmpty()) return this
        return copy(
            requirements = requirements.map {
                if (it.id == id) it.copy(title = value, confirmed = true, edited = true) else it
            },
            editingRequirementId = null,
            editingDraft = "",
            requirementsCommitted = false,
        )
    }

    fun cancelEditingRequirement(): CardSpecState = copy(
        editingRequirementId = null,
        editingDraft = "",
    )

    fun resetRequirements(): CardSpecState = copy(
        requirements = requirements.map { it.copy(confirmed = false) },
        requirementsCommitted = false,
        editingRequirementId = null,
        editingDraft = "",
    )

    fun toggleConflict(id: String, option: CardSpecConflictOption): CardSpecState = copy(
        conflicts = conflicts.map {
            if (it.conflict.id == id) {
                it.copy(selected = if (it.selected == option) null else option)
            } else {
                it
            }
        },
    )

    fun toggleAdjustment(id: String): CardSpecState = copy(
        adjustments = adjustments.map {
            if (it.id == id) it.copy(accepted = !it.accepted) else it
        },
    )

    fun setSelfEditing(enabled: Boolean): CardSpecState = copy(selfEditing = enabled)

    fun selectAdjustmentAlternative(id: String, alternative: String): CardSpecState = copy(
        adjustments = adjustments.map {
            if (it.id == id) {
                it.copy(
                    selectedAlternative = if (it.selectedAlternative == alternative) null else alternative,
                )
            } else {
                it
            }
        },
    )

    fun selectDay(index: Int): CardSpecState = copy(dayIndex = index.coerceIn(0, 6))

    fun toggleFeishuLater(): CardSpecState = copy(feishuLater = !feishuLater)

    fun selectRelocation(id: Char): CardSpecState = copy(
        selectedRelocation = id,
        skipWeek = false,
    )

    fun toggleSkipWeek(): CardSpecState = copy(
        skipWeek = !skipWeek,
        selectedRelocation = null,
    )

    fun toggleWeekReverted(): CardSpecState = copy(weekReverted = !weekReverted)

    fun selectedRelocationOption(): CardSpecRelocationOption? =
        cardSpecRelocationOptions.firstOrNull { it.id == selectedRelocation }
}
