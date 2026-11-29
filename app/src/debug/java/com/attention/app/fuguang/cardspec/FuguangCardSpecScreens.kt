package com.attention.app.fuguang.cardspec

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.roundToInt

data class CardSpecActions(
    val goTo: (CardSpecBeat) -> Unit,
    val toggleRequirement: (String) -> Unit,
    val beginRequirementEdit: (String) -> Unit,
    val updateRequirementDraft: (String) -> Unit,
    val saveRequirementEdit: () -> Unit,
    val cancelRequirementEdit: () -> Unit,
    val confirmAllRequirements: () -> Unit,
    val commitRequirements: () -> Unit,
    val resetRequirements: () -> Unit,
    val toggleConflict: (String, CardSpecConflictOption) -> Unit,
    val continueConflicts: () -> Unit,
    val toggleAdjustment: (String) -> Unit,
    val selectAdjustmentAlternative: (String, String) -> Unit,
    val beginSelfEdit: () -> Unit,
    val saveSelfEdit: () -> Unit,
    val continueFromAdjustments: () -> Unit,
    val selectDay: (Int) -> Unit,
    val toggleFeishuLater: () -> Unit,
    val selectRelocation: (Char) -> Unit,
    val toggleSkipWeek: () -> Unit,
    val applyRelocation: () -> Unit,
    val toggleWeekReverted: () -> Unit,
    val toast: (String) -> Unit,
)

@Composable
fun FuguangCardSpecScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state.beat) {
            CardSpecBeat.SAY_EVENT -> CardSpecSayEventScreen(state, extraMessages, actions)
            CardSpecBeat.CONFIRM -> CardSpecConfirmScreen(state, extraMessages, actions)
            CardSpecBeat.CONFLICTS -> CardSpecConflictScreen(state, extraMessages, actions)
            CardSpecBeat.WEEK_RESULT -> CardSpecWeekResultScreen(state, extraMessages, actions)
            CardSpecBeat.DAY -> CardSpecDayScreen(state, extraMessages, actions)
            CardSpecBeat.FEISHU -> CardSpecFeishuScreen(state, extraMessages, actions)
            CardSpecBeat.RELOCATION -> CardSpecRelocationScreen(state, extraMessages, actions)
            CardSpecBeat.WEEK_DETAIL -> CardSpecWeekDetailScreen(state, extraMessages, actions)
        }
    }
}

@Composable
private fun CardSpecSayEventScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-say-event",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "今天 21:47 · 这段对话刚刚开始",
            collapsedCount = 0,
            onReceiptClick = {},
        )
        item {
            CardSpecUserBubble(
                "这周日一整天都不在，要去北京面试；概率论第三单元习题和管理会计复习" +
                    "你帮我挪到周中吧，但是一定要在这门课上完之后。",
            )
        }
        item {
            CardSpecAssistantBubble(
                text = "先复述，不改表。你说了三件事：周日不排事、" +
                    "两件任务挪到周中、但要等周五这门课下课。",
                highlights = listOf("周日不排事", "挪到周中", "等周五这门课下课"),
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                CardSpecCat(
                    drawable = state.beat.catBody(),
                    size = 112.dp,
                    modifier = Modifier.padding(end = 5.dp),
                )
            }
        }
        item {
            CardSpecInfoBar(
                title = "我还是只读",
                detail = "下面只确认我有没有听错；每一条都要你点头，表才会动。",
                tone = CardSpecInfoTone.SOFT,
            )
        }
        item {
            CardSpecButton(
                label = "看要求 ›",
                onClick = { actions.goTo(CardSpecBeat.CONFIRM) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cardspec-say-event-next"),
            )
        }
    }
}

@Composable
private fun CardSpecConfirmScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-confirm",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "已收起「说出事件」 · 你还没让我改表",
            collapsedCount = 1,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            CardSpecAssistantBubble(
                text = "我把你那段话拆成 3 条要求。先别管怎么排，只看我有没有听错。",
                highlights = listOf("3 条要求"),
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                CardSpecCat(
                    drawable = state.beat.catBody(),
                    size = 78.dp,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
        item {
            CardSpecRequirementTicket(
                requirements = state.requirements,
                committed = state.requirementsCommitted,
                editingId = state.editingRequirementId,
                editingDraft = state.editingDraft,
                onEditingDraftChange = actions.updateRequirementDraft,
                onToggle = actions.toggleRequirement,
                onStartEditing = actions.beginRequirementEdit,
                onSaveEditing = actions.saveRequirementEdit,
                onCancelEditing = actions.cancelRequirementEdit,
                onConfirmAll = actions.confirmAllRequirements,
                onCommit = actions.commitRequirements,
                onReset = actions.resetRequirements,
            )
        }
        if (state.requirementsCommitted) {
            item {
                CardSpecInfoBar(
                    title = "要求已记下",
                    detail = "还差一步：三处冲突需要你各自拍一下，助手不会替你决定。",
                    tone = CardSpecInfoTone.LIME,
                )
            }
        }
    }
}

@Composable
private fun CardSpecConflictScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-conflicts",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "3 条要求已确认 · 现在只算冲突",
            collapsedCount = 2,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            CardSpecAssistantBubble(
                text = "三处都撞上了。每题只能选一个代价，选完我才往下排。",
                highlights = listOf("只能选一个代价"),
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                CardSpecCat(
                    drawable = state.beat.catBody(),
                    size = 76.dp,
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }
        item {
            CardSpecConflictCard(
                conflicts = state.conflicts,
                onSelect = actions.toggleConflict,
                onContinue = actions.continueConflicts,
            )
        }
    }
}

@Composable
private fun CardSpecWeekResultScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-week-result",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "三处冲突已拍完 · 现在给你看改法",
            collapsedCount = 3,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            CardSpecAssistantBubble(
                text = "我按你刚拍的三处代价，先把影响摊开。还没有写进表，你可以逐条摘掉。",
                highlights = listOf("还没有写进表", "逐条摘掉"),
            )
        }
        item {
            CardSpecResultStrip(latestEndTime = state.latestEndTime)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                CardSpecCat(
                    drawable = state.beat.catBody(),
                    size = 82.dp,
                    modifier = Modifier.padding(end = 5.dp),
                )
            }
        }
        item {
            CardSpecAdjustmentCard(
                items = state.adjustments,
                selfEditing = state.selfEditing,
                onToggle = actions.toggleAdjustment,
                onChooseAlternative = actions.selectAdjustmentAlternative,
                onSelfEdit = actions.beginSelfEdit,
                onSaveSelfEdit = actions.saveSelfEdit,
                onContinue = actions.continueFromAdjustments,
            )
        }
    }
}

@Composable
private fun CardSpecDayScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    val days = cardSpecWeek(showMovedVersion = !state.weekReverted)
    val day = days[state.dayIndex.coerceIn(days.indices)]
    val gap = cardSpecLargestGap(day)

    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-day",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "调整后的安排已展开 · 现在一天一天看",
            collapsedCount = 3,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${day.date} ${day.weekday} · 一天一屏",
                        style = cardSpecType.section,
                        color = CardSpecColors.ink,
                    )
                    Text(
                        "只改当日这一格，整周后面再对。",
                        style = cardSpecType.caption,
                        color = CardSpecColors.ink3,
                    )
                }
                CardSpecTinyTag(
                    text = "11/2–11/8",
                    background = CardSpecColors.ai,
                    foreground = CardSpecColors.ink2,
                )
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardSpecColors.paper,
                border = BorderStroke(1.dp, CardSpecColors.ink.copy(alpha = 0.16f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                ) {
                    days.forEachIndexed { index, itemDay ->
                        CardSpecDayChip(
                            weekday = itemDay.weekday,
                            date = itemDay.date,
                            selected = index == state.dayIndex,
                            marker = cardSpecDayMarker(itemDay, state.weekReverted),
                            modifier = Modifier.weight(1f),
                            onClick = { actions.selectDay(index) },
                        )
                    }
                }
            }
        }
        item {
            CardSpecInfoBar(
                title = day.comment,
                detail = day.detail,
                tone = CardSpecInfoTone.SOFT,
                cat = state.beat.catHead(),
            )
        }
        item {
            CardSpecDayTimeline(day = day)
        }
        if (gap != null) {
            item {
                CardSpecInfoBar(
                    title = "当天最大空档 ${cardSpecFormatHour(gap.first)}–${cardSpecFormatHour(gap.second)}",
                    detail = "这段时间没有被任何课程或任务占住。",
                    tone = CardSpecInfoTone.LIME,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardSpecButton(
                    label = "‹ 调整条目",
                    onClick = { actions.goTo(CardSpecBeat.WEEK_RESULT) },
                    modifier = Modifier.weight(1f),
                    style = CardSpecButtonStyle.GHOST,
                )
                CardSpecButton(
                    label = "继续 · 下一条 ›",
                    onClick = { actions.goTo(CardSpecBeat.FEISHU) },
                    modifier = Modifier.weight(1.25f),
                    testTag = "cardspec-day-next",
                )
            }
        }
    }
}

@Composable
private fun CardSpecFeishuScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-feishu",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "周日已留白 · 飞书又改了一条课",
            collapsedCount = 4,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            CardSpecAssistantBubble(
                text = "飞书来消息了：周二下午的课换到周四。原来的冲突刚解决，这一下又只剩 20 分钟。",
                highlights = listOf("又只剩 20 分钟"),
            )
        }
        item {
            CardSpecFeishuCard()
        }
        item {
            CardSpecOnlyTwentyMinuteCard(
                later = state.feishuLater,
                onToggleLater = actions.toggleFeishuLater,
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CardSpecCat(
                    drawable = state.beat.catBody(),
                    size = 76.dp,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (state.feishuLater) {
                        "已记下先搁着；下面只是看一个落点，不会偷偷改表。"
                    } else {
                        "你可以先搁着，也可以让我把代价摆出来再选。"
                    },
                    style = cardSpecType.caption,
                    color = CardSpecColors.ink2,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            CardSpecButton(
                label = "帮我找位置 →",
                onClick = { actions.goTo(CardSpecBeat.RELOCATION) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cardspec-feishu-next"),
            )
        }
    }
}

@Composable
private fun CardSpecOnlyTwentyMinuteCard(
    later: Boolean,
    onToggleLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CardSpecCard(
        modifier = modifier.testTag("cardspec-c5-20min"),
        testTag = "cardspec-c5-20min-card",
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "换课后只剩 20 分钟",
                        style = cardSpecType.title,
                        color = CardSpecColors.ink,
                    )
                    Text(
                        "原来周四 13:30–14:00 的空档被 FA2 吃掉了",
                        style = cardSpecType.caption,
                        color = CardSpecColors.ink2,
                    )
                }
                CardSpecTinyTag(
                    text = if (later) "已搁着" else "别硬塞",
                    background = if (later) CardSpecColors.lime else CardSpecColors.pink,
                    foreground = if (later) CardSpecColors.sageDeep else CardSpecColors.hotDeep,
                )
            }
            Spacer(Modifier.height(9.dp))
            CardSpecInfoBar(
                title = "20 分钟不是一块能写进雅思的时间",
                detail = "要写就找完整落点；不想这周动，就把它先记成 0 小时。",
                tone = CardSpecInfoTone.SOFT,
            )
            Spacer(Modifier.height(9.dp))
            CardSpecButton(
                label = if (later) "已记下，先搁着 ✓" else "先搁着",
                onClick = onToggleLater,
                modifier = Modifier.fillMaxWidth(),
                style = CardSpecButtonStyle.GHOST,
                testTag = "cardspec-feishu-later",
            )
        }
    }
}

@Composable
private fun CardSpecRelocationScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-relocation",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = "飞书冲突还未落点 · 这一步只挑位置",
            collapsedCount = 5,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            CardSpecAssistantBubble(
                text = "三个落点都有代价。你挑一个，我再把这版整周摊开给你看。",
                highlights = listOf("都有代价"),
            )
        }
        item {
            CardSpecRelocationCard(
                options = cardSpecRelocationOptions,
                picked = state.selectedRelocation,
                skipWeek = state.skipWeek,
                onPick = actions.selectRelocation,
                onSkipWeek = actions.toggleSkipWeek,
                onApply = actions.applyRelocation,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CardSpecWeekDetailScreen(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    actions: CardSpecActions,
) {
    val reverted = state.weekReverted
    val days = cardSpecWeek(showMovedVersion = !reverted)
    val pagerState = rememberPagerState(
        initialPage = state.dayIndex.coerceIn(0, days.lastIndex),
        pageCount = { days.size },
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                if (page != state.dayIndex) actions.selectDay(page)
            }
    }
    LaunchedEffect(state.dayIndex) {
        if (!pagerState.isScrollInProgress && pagerState.currentPage != state.dayIndex) {
            pagerState.animateScrollToPage(state.dayIndex)
        }
    }

    CardSpecBeatList(
        state = state,
        extraMessages = extraMessages,
        testTag = "cardspec-screen-week-detail",
    ) {
        cardSpecBeatHeader(
            beat = state.beat,
            receiptText = if (reverted) {
                "已撤回整周 · 现在看到的是改课前"
            } else {
                "落点已选 · 现在摊开整周"
            },
            collapsedCount = 6,
            onReceiptClick = { actions.goTo(CardSpecBeat.SAY_EVENT) },
        )
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "整周详细",
                        style = cardSpecType.section,
                        color = CardSpecColors.ink,
                    )
                    Text(
                        "11/2 – 11/8 · 整天连空档",
                        style = cardSpecType.micro,
                        color = CardSpecColors.ink3,
                    )
                }
                CardSpecButton(
                    label = if (reverted) "恢复这版" else "撤回整周",
                    onClick = actions.toggleWeekReverted,
                    style = CardSpecButtonStyle.GHOST,
                    testTag = "cardspec-week-undo",
                )
            }
        }
        item {
            CardSpecWeekLegend()
        }
        item {
            CardSpecWeekBar(
                days = days,
                selectedIndex = state.dayIndex,
                reverted = reverted,
                onSelect = actions.selectDay,
            )
        }
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val pageWidth = maxWidth - 22.dp
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(470.dp),
                    pageSize = PageSize.Fixed(pageWidth),
                    pageSpacing = 8.dp,
                    contentPadding = PaddingValues(end = 22.dp),
                ) { page ->
                    CardSpecWeekDayCard(
                        day = days[page],
                        reverted = reverted,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        item {
            CardSpecInfoBar(
                title = if (reverted) {
                    "已回到改课前，三处改动都撤了"
                } else {
                    "虚线是空档，颜色是事情类型"
                },
                detail = "左右滑看下一天；点上面的日期条也会同步跳过去。",
                tone = CardSpecInfoTone.SOFT,
                cat = state.beat.catHead(),
            )
        }
    }
}

@Composable
private fun CardSpecBeatList(
    state: CardSpecState,
    extraMessages: List<CardSpecExtraMessage>,
    testTag: String,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .cardSpecGridBackground()
            .testTag(testTag),
        contentPadding = PaddingValues(
            start = CardSpecScreenHorizontal,
            top = 14.dp,
            end = CardSpecScreenHorizontal,
            bottom = 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        content()
        cardSpecExtraThread(extraMessages)
        item {
            Text(
                "第 ${state.beat.index + 1}/8 拍 · ${state.beat.title}",
                style = cardSpecType.micro,
                color = CardSpecColors.ink3.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun LazyListScope.cardSpecBeatHeader(
    beat: CardSpecBeat,
    receiptText: String,
    collapsedCount: Int,
    onReceiptClick: () -> Unit,
) {
    item {
        CardSpecReceipt(
            text = receiptText,
            collapsedCount = collapsedCount,
            onClick = onReceiptClick,
        )
    }
    item {
        Text(
            beat.timestamp,
            style = cardSpecType.caption,
            color = CardSpecColors.ink3,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
    }
}

private fun cardSpecFormatHour(value: Float): String {
    val totalMinutes = (value * 60f).roundToInt()
    return "%02d:%02d".format(totalMinutes / 60, totalMinutes % 60)
}
