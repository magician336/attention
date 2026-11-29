package com.attention.app.fuguang.cardspec

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FuguangCardSpecApp(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(CardSpecState()) }
    var input by remember { mutableStateOf("") }
    var toast by remember { mutableStateOf<String?>(null) }
    var extraMessages by remember { mutableStateOf(emptyList<CardSpecExtraMessage>()) }
    val scope = rememberCoroutineScope()

    fun showToast(message: String) {
        toast = message
    }

    LaunchedEffect(toast) {
        val current = toast ?: return@LaunchedEffect
        delay(1800)
        if (toast == current) toast = null
    }

    val actions = CardSpecActions(
        goTo = { target -> state = state.goTo(target) },
        toggleRequirement = { id -> state = state.toggleRequirement(id) },
        beginRequirementEdit = { id -> state = state.startEditingRequirement(id) },
        updateRequirementDraft = { value -> state = state.updateEditingDraft(value) },
        saveRequirementEdit = {
            state = state.saveEditingRequirement()
            showToast("改好了，再确认一次就能往下算")
        },
        cancelRequirementEdit = { state = state.cancelEditingRequirement() },
        confirmAllRequirements = {
            state = state.confirmAllRequirements()
            showToast("3 条都听到了，但还没写进表")
        },
        commitRequirements = {
            if (state.requirementsReady) {
                state = state.advance()
            } else if (state.allRequirementsConfirmed) {
                state = state.commitRequirements()
                showToast("要求已记下")
                scope.launch {
                    delay(880)
                    state = state.advance()
                }
            } else {
                showToast("还有要求没确认")
            }
        },
        resetRequirements = {
            state = state.resetRequirements()
            showToast("重新逐条对一遍")
        },
        toggleConflict = { id, option ->
            state = state.toggleConflict(id, option)
        },
        continueConflicts = {
            if (state.allConflictsDecided) {
                showToast("三处都拍完了，开始排")
                scope.launch {
                    delay(420)
                    state = state.advance()
                }
            } else {
                showToast("还有 ${state.remainingConflictCount} 处没拍")
            }
        },
        toggleAdjustment = { id -> state = state.toggleAdjustment(id) },
        selectAdjustmentAlternative = { id, alternative ->
            state = state.selectAdjustmentAlternative(id, alternative)
        },
        beginSelfEdit = {
            state = state.setSelfEditing(true)
            showToast("点下面的备选时间自己调")
        },
        saveSelfEdit = {
            state = state.setSelfEditing(false)
            showToast("这一版已记下")
            scope.launch {
                delay(520)
                state = state.goTo(CardSpecBeat.DAY)
            }
        },
        continueFromAdjustments = {
            if (state.adjustments.none { it.accepted }) {
                showToast("至少留一条要改的，或者先撤回整周")
            } else {
                state = state.advance()
            }
        },
        selectDay = { index -> state = state.selectDay(index) },
        toggleFeishuLater = {
            state = state.toggleFeishuLater()
            showToast(if (state.feishuLater) "已先搁着，不会偷偷改表" else "保持待处理")
        },
        selectRelocation = { id -> state = state.selectRelocation(id) },
        toggleSkipWeek = {
            state = state.toggleSkipWeek()
            showToast(if (state.skipWeek) "本周记 0 小时，先不硬塞" else "取消记 0 小时")
        },
        applyRelocation = {
            if (state.skipWeek) {
                showToast("本周雅思写作记 0 小时")
                scope.launch {
                    delay(420)
                    state = state.advance()
                }
            } else {
                val option = state.selectedRelocationOption()
                if (option == null) {
                    showToast("先挑一个落点")
                } else {
                    showToast("已放到${option.time.substringBefore("–")}")
                    scope.launch {
                        delay(420)
                        state = state.advance()
                    }
                }
            }
        },
        toggleWeekReverted = {
            state = state.toggleWeekReverted()
            showToast(if (state.weekReverted) "已撤回，整周回到改课前" else "已恢复这版安排")
        },
        toast = ::showToast,
    )

    Box(modifier = modifier.fillMaxSize()) {
        CardSpecPhoneShell(
            input = input,
            onInputChange = { input = it },
            onSend = {
                val text = input.trim()
                if (text.isNotEmpty()) {
                    extraMessages = extraMessages + CardSpecExtraMessage(
                        user = text,
                        assistant = "收到。我还是只读——要改表，得你点头。",
                    )
                    input = ""
                    showToast("已追加到这次对话（mock）")
                }
            },
            onBack = if (state.beat == CardSpecBeat.SAY_EVENT) {
                null
            } else {
                { state = state.back() }
            },
            onNavigateAgenda = {
                state = state.goTo(
                    if (state.beat.index <= CardSpecBeat.DAY.index) {
                        CardSpecBeat.DAY
                    } else {
                        CardSpecBeat.WEEK_DETAIL
                    },
                )
            },
            onTabMessage = ::showToast,
            selectedTab = if (
                state.beat == CardSpecBeat.DAY ||
                state.beat == CardSpecBeat.WEEK_DETAIL
            ) {
                0
            } else {
                3
            },
        ) {
            FuguangCardSpecScreen(
                state = state,
                extraMessages = extraMessages,
                actions = actions,
            )
        }

        toast?.let { message ->
            CardSpecToast(
                text = message,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 148.dp),
            )
        }
    }
}
