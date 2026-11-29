package com.attention.app.fuguang.cardspec

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.floor

private data class CardSpecTone(
    val background: Color,
    val foreground: Color,
)

private val cardSpecAdjustmentTones = listOf(
    CardSpecTone(CardSpecColors.lime, Color(0xFF33420F)),
    CardSpecTone(CardSpecColors.me, Color(0xFF7A2E42)),
    CardSpecTone(CardSpecColors.sage, Color(0xFF2F4118)),
    CardSpecTone(CardSpecColors.pink, Color(0xFF7A1F35)),
)

@Composable
fun CardSpecAdjustmentCard(
    items: List<CardSpecAdjustment>,
    selfEditing: Boolean,
    onToggle: (String) -> Unit,
    onChooseAlternative: (String, String) -> Unit,
    onSelfEdit: () -> Unit,
    onSaveSelfEdit: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CardSpecCard(
        modifier = modifier.testTag("cardspec-c1"),
        testTag = "cardspec-c1-card",
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, top = 13.dp, end = 14.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("调整后的安排", style = cardSpecType.title, color = CardSpecColors.ink)
                Spacer(Modifier.weight(1f))
                CardSpecTinyTag(
                    text = "影响 4 天",
                    background = CardSpecColors.pink,
                    foreground = CardSpecColors.hotDeep,
                )
            }
            items.forEachIndexed { index, item ->
                val tone = cardSpecAdjustmentTones[index % cardSpecAdjustmentTones.size]
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.4.dp)
                            .drawBehind {
                                drawLine(
                                    color = CardSpecColors.ink.copy(alpha = 0.26f),
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(3.5.dp.toPx(), 4.5.dp.toPx()),
                                    ),
                                )
                            },
                    )
                }
                CardSpecAdjustmentRow(
                    number = index + 1,
                    item = item,
                    tone = tone,
                    selfEditing = selfEditing,
                    onToggle = { onToggle(item.id) },
                    onChooseAlternative = { onChooseAlternative(item.id, it) },
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "已采纳 ${items.count { it.accepted }}/${items.size}",
                    style = cardSpecType.caption,
                    color = CardSpecColors.ink3,
                    modifier = Modifier.weight(1f),
                )
                CardSpecButton(
                    label = if (selfEditing) "存下这一版" else "我自己调",
                    onClick = if (selfEditing) onSaveSelfEdit else onSelfEdit,
                    style = CardSpecButtonStyle.GHOST,
                    testTag = "cardspec-c1-self-edit",
                )
                CardSpecButton(
                    label = "就按这个改",
                    onClick = onContinue,
                    testTag = "cardspec-c1-continue",
                )
            }
        }
    }
}

@Composable
private fun CardSpecAdjustmentRow(
    number: Int,
    item: CardSpecAdjustment,
    tone: CardSpecTone,
    selfEditing: Boolean,
    onToggle: () -> Unit,
    onChooseAlternative: (String) -> Unit,
) {
    val bodyAlpha = if (item.accepted) 1f else 0.72f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cardspec-adjustment-${item.id}")
            .drawBehind {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            tone.background.copy(alpha = 0.3f),
                            Color.Transparent,
                        ),
                        endX = size.width * 0.68f,
                    ),
                )
                if (!item.accepted) {
                    drawRect(CardSpecColors.ink.copy(alpha = 0.035f))
                }
            }
            .clickable(onClick = onToggle)
            .padding(horizontal = 13.dp, vertical = 10.dp)
            .alpha(bodyAlpha),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(
                    if (item.accepted) tone.background else CardSpecColors.ink.copy(alpha = 0.08f),
                    RoundedCornerShape(8.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                number.toString(),
                style = cardSpecType.label,
                color = if (item.accepted) tone.foreground else CardSpecColors.ink3,
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.title,
                    style = cardSpecType.bodyStrong,
                    color = if (item.accepted) CardSpecColors.ink else CardSpecColors.ink3,
                    textDecoration = if (item.accepted) {
                        TextDecoration.None
                    } else {
                        TextDecoration.LineThrough
                    },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(7.dp))
                Surface(
                    shape = CircleShape,
                    color = if (item.accepted) CardSpecColors.hot else Color.Transparent,
                    border = if (item.accepted) {
                        null
                    } else {
                        BorderStroke(1.2.dp, CardSpecColors.ink.copy(alpha = 0.24f))
                    },
                ) {
                    Text(
                        if (item.accepted) "✓ 采纳" else "↺ 保持原样",
                        style = cardSpecType.micro,
                        color = if (item.accepted) CardSpecColors.ink else CardSpecColors.ink2,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item.flows.forEachIndexed { index, flow ->
                    if (index > 0) {
                        Text(
                            "+",
                            style = cardSpecType.label,
                            color = CardSpecColors.hotDeep,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = CardSpecColors.lime,
                    ) {
                        Text(
                            flow,
                            style = cardSpecType.micro,
                            color = Color(0xFF33420F),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(5.dp))
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (item.accepted) tone.background else Color.Transparent,
                border = if (item.accepted) {
                    BorderStroke(1.2.dp, CardSpecColors.ink.copy(alpha = 0.13f))
                } else {
                    BorderStroke(1.2.dp, CardSpecColors.ink.copy(alpha = 0.2f))
                },
            ) {
                Text(
                    text = if (item.accepted) item.note else "这一版不改，保持原时刻",
                    style = cardSpecType.caption,
                    color = tone.foreground,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                )
            }
            if (selfEditing) {
                Spacer(Modifier.height(7.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    item.alternatives.forEach { alternative ->
                        val selected = item.selectedAlternative == alternative
                        Surface(
                            onClick = { onChooseAlternative(alternative) },
                            shape = CircleShape,
                            color = if (selected) CardSpecColors.hotDeep else CardSpecColors.paper,
                            border = if (selected) {
                                null
                            } else {
                                BorderStroke(1.2.dp, CardSpecColors.ink.copy(alpha = 0.24f))
                            },
                        ) {
                            Text(
                                alternative,
                                style = cardSpecType.micro,
                                color = if (selected) CardSpecColors.white else CardSpecColors.ink2,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardSpecRequirementTicket(
    requirements: List<CardSpecRequirement>,
    committed: Boolean,
    editingId: String?,
    editingDraft: String,
    onEditingDraftChange: (String) -> Unit,
    onToggle: (String) -> Unit,
    onStartEditing: (String) -> Unit,
    onSaveEditing: () -> Unit,
    onCancelEditing: () -> Unit,
    onConfirmAll: () -> Unit,
    onCommit: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val left = requirements.count { !it.confirmed }
    val trayColor = if (committed) CardSpecColors.lime else CardSpecColors.ai
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cardspec-c2")
            .drawBehind {
                drawRoundRect(
                    color = trayColor,
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
                drawRoundRect(
                    color = CardSpecColors.ink.copy(alpha = 0.22f),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(1.6.dp.toPx()),
                )
                drawRoundRect(
                    color = CardSpecColors.ink.copy(alpha = 0.12f),
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = size.copy(height = size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(1.dp.toPx()),
                )
            }
            .padding(11.dp),
    ) {
        if (committed) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(CardSpecColors.sageDeep, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = CardSpecColors.lime,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = buildString {
                        append("${requirements.size} 条要求都对")
                        val edited = requirements.count { it.edited }
                        if (edited > 0) append(" · 你改了 $edited 条")
                        append(" · 影响 4 天")
                    },
                    style = cardSpecType.bodyStrong,
                    color = CardSpecColors.ink,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "再对一遍",
                    style = cardSpecType.caption.copy(textDecoration = TextDecoration.Underline),
                    color = CardSpecColors.ink2,
                    modifier = Modifier
                        .clickable(onClick = onReset)
                        .padding(5.dp),
                )
            }
        } else {
            val ticketShape = RoundedCornerShape(7.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cardspec-c2-ticket")
                    .drawBehind {
                        drawRoundRect(
                            color = CardSpecColors.paper,
                            cornerRadius = CornerRadius(7.dp.toPx()),
                        )
                        val radius = 4.7.dp.toPx()
                        val spacing = 13.dp.toPx()
                        var x = 7.dp.toPx() + radius
                        while (x < size.width - 7.dp.toPx()) {
                            drawCircle(
                                color = trayColor,
                                radius = radius,
                                center = Offset(x, size.height),
                            )
                            drawCircle(
                                color = CardSpecColors.ink.copy(alpha = 0.15f),
                                radius = radius + 0.3.dp.toPx(),
                                center = Offset(x, size.height),
                                style = Stroke(0.6.dp.toPx()),
                            )
                            x += spacing
                        }
                    }
                    .clip(ticketShape),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 9.dp, end = 12.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("我来确定一下你的要求", style = cardSpecType.bodyStrong, color = CardSpecColors.ink)
                    Spacer(Modifier.width(7.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .drawBehind {
                                drawLine(
                                    CardSpecColors.ink.copy(alpha = 0.25f),
                                    Offset.Zero,
                                    Offset(size.width, 0f),
                                    strokeWidth = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(1.4.dp.toPx(), 3.dp.toPx()),
                                    ),
                                )
                            },
                    )
                    Spacer(Modifier.width(7.dp))
                    CardSpecTinyTag(
                        "听成 ${requirements.size} 条",
                        CardSpecColors.pink,
                        CardSpecColors.hotDeep,
                    )
                }
                requirements.forEachIndexed { index, item ->
                    CardSpecRequirementItem(
                        item = item,
                        index = index,
                        trayColor = trayColor,
                        editing = editingId == item.id,
                        editingDraft = editingDraft,
                        onEditingDraftChange = onEditingDraftChange,
                        onToggle = { onToggle(item.id) },
                        onStartEditing = { onStartEditing(item.id) },
                        onSaveEditing = onSaveEditing,
                        onCancelEditing = onCancelEditing,
                    )
                }
                CardSpecRequirementStub(
                    confirmedCount = requirements.size - left,
                    totalCount = requirements.size,
                    left = left,
                    trayColor = trayColor,
                    onConfirmAll = onConfirmAll,
                    onCommit = onCommit,
                )
            }
        }
    }
}

@Composable
private fun CardSpecRequirementItem(
    item: CardSpecRequirement,
    index: Int,
    trayColor: Color,
    editing: Boolean,
    editingDraft: String,
    onEditingDraftChange: (String) -> Unit,
    onToggle: () -> Unit,
    onStartEditing: () -> Unit,
    onSaveEditing: () -> Unit,
    onCancelEditing: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawWithContent {
                drawContent()
                if (index > 0) {
                    drawLine(
                        color = CardSpecColors.ink.copy(alpha = 0.34f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(3.dp.toPx(), 3.4.dp.toPx()),
                        ),
                    )
                    clipRect(top = 0f) {
                        val radius = 8.1.dp.toPx()
                        listOf(0f, size.width).forEach { x ->
                            drawCircle(
                                color = trayColor,
                                radius = radius,
                                center = Offset(x, 0f),
                            )
                            drawCircle(
                                color = CardSpecColors.ink.copy(alpha = 0.15f),
                                radius = radius + 0.4.dp.toPx(),
                                center = Offset(x, 0f),
                                style = Stroke(0.6.dp.toPx()),
                            )
                        }
                    }
                }
            }
            .background(
                if (item.confirmed && !editing) {
                    CardSpecColors.sage.copy(alpha = 0.58f)
                } else {
                    Color.Transparent
                },
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("cardspec-requirement-${item.id}"),
    ) {
        if (editing) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
                color = CardSpecColors.paper,
                border = BorderStroke(1.9.dp, CardSpecColors.hotDeep),
            ) {
                BasicTextField(
                    value = editingDraft,
                    onValueChange = onEditingDraftChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                        .testTag("cardspec-requirement-edit"),
                    textStyle = cardSpecType.body.copy(color = CardSpecColors.ink),
                    singleLine = true,
                    cursorBrush = SolidColor(CardSpecColors.hotDeep),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSaveEditing() }),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "只改这一条要求，另外 ${2} 条不动",
                style = cardSpecType.micro,
                color = CardSpecColors.ink3,
            )
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                CardSpecButton(
                    label = "存下这条",
                    onClick = onSaveEditing,
                    modifier = Modifier.weight(1f),
                    testTag = "cardspec-requirement-save",
                )
                CardSpecButton(
                    label = "算了",
                    onClick = onCancelEditing,
                    modifier = Modifier.weight(1f),
                    style = CardSpecButtonStyle.GHOST,
                    testTag = "cardspec-requirement-cancel",
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    style = cardSpecType.bodyStrong,
                    color = CardSpecColors.ink,
                    modifier = Modifier.weight(1f),
                )
                if (item.edited) {
                    CardSpecTinyTag(
                        "改过",
                        CardSpecColors.sage,
                        Color(0xFF2F4118),
                    )
                } else {
                    Text(
                        item.fact,
                        style = cardSpecType.micro,
                        color = CardSpecColors.ink2.copy(alpha = 0.74f),
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                item.detail,
                style = cardSpecType.caption,
                color = CardSpecColors.ink2.copy(alpha = 0.76f),
            )
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                CardSpecButton(
                    label = if (item.confirmed) "✓ 这条说对了" else "对，是这意思",
                    onClick = onToggle,
                    modifier = Modifier.weight(1.35f),
                    style = if (item.confirmed) CardSpecButtonStyle.INK else CardSpecButtonStyle.PRIMARY,
                    testTag = "cardspec-requirement-toggle-${item.id}",
                )
                CardSpecButton(
                    label = "改一下",
                    onClick = onStartEditing,
                    modifier = Modifier.weight(1f),
                    style = CardSpecButtonStyle.GHOST,
                    testTag = "cardspec-requirement-edit-${item.id}",
                )
            }
        }
    }
}

@Composable
private fun CardSpecRequirementStub(
    confirmedCount: Int,
    totalCount: Int,
    left: Int,
    trayColor: Color,
    onConfirmAll: () -> Unit,
    onCommit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawWithContent {
                drawContent()
                drawLine(
                    color = CardSpecColors.ink.copy(alpha = 0.34f),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(3.dp.toPx(), 3.4.dp.toPx()),
                    ),
                )
                clipRect(top = 0f) {
                    val radius = 8.1.dp.toPx()
                    listOf(0f, size.width).forEach { x ->
                        drawCircle(trayColor, radius, Offset(x, 0f))
                        drawCircle(
                            CardSpecColors.ink.copy(alpha = 0.15f),
                            radius + 0.4.dp.toPx(),
                            Offset(x, 0f),
                            style = Stroke(0.6.dp.toPx()),
                        )
                    }
                }
            }
            .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 9.dp),
    ) {
        if (left > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(totalCount) { index ->
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    if (index < confirmedCount) CardSpecColors.sageDeep else Color.Transparent,
                                    CircleShape,
                                )
                                .then(
                                    if (index < confirmedCount) {
                                        Modifier
                                    } else {
                                        Modifier.drawBehind {
                                            drawCircle(
                                                CardSpecColors.ink.copy(alpha = 0.25f),
                                                radius = size.minDimension / 2f - 0.7.dp.toPx(),
                                                style = Stroke(1.4.dp.toPx()),
                                            )
                                        }
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (index < confirmedCount) "✓" else "${index + 1}",
                                style = cardSpecType.micro,
                                color = if (index < confirmedCount) {
                                    Color(0xFFF2F8E2)
                                } else {
                                    CardSpecColors.ink2
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    buildString {
                        append("还没写进表 · 还差 ")
                        append(left)
                        append(" 条没对过")
                    },
                    style = cardSpecType.micro,
                    color = CardSpecColors.ink2,
                )
            }
            Spacer(Modifier.height(6.dp))
            CardSpecButton(
                label = if (left == totalCount) {
                    "$totalCount 条全听对了，一次确认"
                } else {
                    "剩下的全听对了，一次确认"
                },
                onClick = onConfirmAll,
                modifier = Modifier.fillMaxWidth(),
                style = CardSpecButtonStyle.GHOST,
                testTag = "cardspec-requirement-confirm-all",
            )
        } else {
            CardSpecButton(
                label = "都对，往下算 ›",
                onClick = onCommit,
                modifier = Modifier.fillMaxWidth(),
                testTag = "cardspec-requirement-commit",
            )
        }
    }
}

@Composable
fun CardSpecConflictCard(
    conflicts: List<CardSpecConflictChoice>,
    onSelect: (String, CardSpecConflictOption) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val remaining = conflicts.count { it.selected == null }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cardspec-c3")
            .drawBehind {
                drawRoundRect(
                    color = CardSpecColors.ai,
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
                drawRoundRect(
                    color = CardSpecColors.ink.copy(alpha = 0.22f),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                    style = Stroke(1.7.dp.toPx()),
                )
            }
            .padding(11.dp),
    ) {
        Column {
            conflicts.forEachIndexed { index, choice ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 5.dp)
                            .height(1.4.dp)
                            .drawBehind {
                                drawLine(
                                    color = CardSpecColors.ink.copy(alpha = 0.3f),
                                    start = Offset.Zero,
                                    end = Offset(size.width, 0f),
                                    strokeWidth = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(3.5.dp.toPx(), 4.5.dp.toPx()),
                                    ),
                                )
                            },
                    )
                }
                CardSpecConflictTicket(
                    choice = choice,
                    onSelect = { onSelect(choice.conflict.id, it) },
                )
            }
            Spacer(Modifier.height(9.dp))
            CardSpecButton(
                label = if (remaining > 0) "还有 $remaining 处没拍" else "就按这个排 ›",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                enabled = remaining == 0,
                testTag = "cardspec-c3-continue",
            )
        }
    }
}

@Composable
private fun CardSpecConflictTicket(
    choice: CardSpecConflictChoice,
    onSelect: (CardSpecConflictOption) -> Unit,
) {
    val done = choice.selected != null
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cardspec-conflict-${choice.conflict.id}"),
        shape = RoundedCornerShape(10.dp),
        color = if (done) CardSpecColors.sage else CardSpecColors.paper,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    "「${choice.conflict.question}」",
                    style = cardSpecType.bodyStrong,
                    color = CardSpecColors.ink,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    choice.conflict.fact,
                    style = cardSpecType.micro,
                    color = CardSpecColors.ink2,
                    textAlign = TextAlign.End,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                choice.conflict.why,
                style = cardSpecType.caption,
                color = CardSpecColors.ink2,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                CardSpecConflictOptionButton(
                    title = choice.conflict.optionATitle,
                    cost = choice.conflict.optionACost,
                    selected = choice.selected == CardSpecConflictOption.A,
                    onClick = { onSelect(CardSpecConflictOption.A) },
                    modifier = Modifier.weight(1f),
                    testTag = "cardspec-conflict-${choice.conflict.id}-a",
                )
                CardSpecConflictOptionButton(
                    title = choice.conflict.optionBTitle,
                    cost = choice.conflict.optionBCost,
                    selected = choice.selected == CardSpecConflictOption.B,
                    onClick = { onSelect(CardSpecConflictOption.B) },
                    modifier = Modifier.weight(1f),
                    testTag = "cardspec-conflict-${choice.conflict.id}-b",
                )
            }
        }
    }
}

@Composable
private fun CardSpecConflictOptionButton(
    title: String,
    cost: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 74.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(9.dp),
        color = if (selected) CardSpecColors.sageDeep else CardSpecColors.paper2.copy(alpha = 0.72f),
        border = BorderStroke(
            if (selected) 1.6.dp else 1.4.dp,
            if (selected) Color(0xFF2F4118) else CardSpecColors.ink.copy(alpha = 0.22f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                title,
                style = cardSpecType.label,
                color = if (selected) Color(0xFFF4F9E6) else CardSpecColors.ink,
            )
            Text(
                cost,
                style = cardSpecType.micro,
                color = if (selected) {
                    Color(0xFFF4F9E6).copy(alpha = 0.82f)
                } else {
                    CardSpecColors.ink2
                },
            )
        }
    }
}

@Composable
fun CardSpecResultStrip(
    latestEndTime: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cardspec-c4"),
        shape = RoundedCornerShape(12.dp),
        color = CardSpecColors.lime,
        border = BorderStroke(1.4.dp, CardSpecColors.sageDeep.copy(alpha = 0.56f)),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(17.dp)
                    .background(CardSpecColors.sageDeep, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = CardSpecColors.lime,
                    modifier = Modifier.size(11.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("排完了 · 影响 4 天", style = cardSpecType.bodyStrong, color = CardSpecColors.ink)
                Text(
                    "面试当天不留任务，周六 18:00 收工",
                    style = cardSpecType.micro,
                    color = CardSpecColors.sageDeep.copy(alpha = 0.72f),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(latestEndTime, style = cardSpecType.number, color = CardSpecColors.ink)
                Text("周三最晚", style = cardSpecType.micro, color = CardSpecColors.sageDeep.copy(alpha = 0.72f))
            }
        }
    }
}

@Composable
fun CardSpecFeishuCard(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cardspec-c5"),
        shape = RoundedCornerShape(14.dp),
        color = CardSpecColors.white,
        border = BorderStroke(1.2.dp, CardSpecColors.ink.copy(alpha = 0.08f)),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSpecColors.feishuHeader)
                    .padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF3D7BF7), Color(0xFF2B4ED6)),
                            ),
                            RoundedCornerShape(9.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("飞", style = cardSpecType.title, color = CardSpecColors.white)
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("刘老师", style = cardSpecType.label, color = CardSpecColors.feishuBody)
                    Text("管理会计 3 班", style = cardSpecType.micro, color = CardSpecColors.feishuMuted)
                }
                Text("13:52", style = cardSpecType.micro, color = CardSpecColors.feishuMuted)
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append("「周二下午的财务会计改到")
                        pushStyle(
                            SpanStyle(
                                background = CardSpecColors.lime,
                                color = Color(0xFF33420F),
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                        append("周四下午两点到四点四十")
                        pop()
                        append("，二主楼 B301。周二那节不上了。」")
                    },
                    style = cardSpecType.body,
                    color = CardSpecColors.feishuBody,
                )
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = CardSpecColors.feishuFact,
                    ) {
                        Text(
                            "1 移出 · 1 新增",
                            style = cardSpecType.micro,
                            color = CardSpecColors.feishuMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = CardSpecColors.feishuWarn,
                    ) {
                        Text(
                            "撞了 1 处",
                            style = cardSpecType.micro,
                            color = CardSpecColors.feishuWarnText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CardSpecRelocationCard(
    options: List<CardSpecRelocationOption>,
    picked: Char?,
    skipWeek: Boolean,
    onPick: (Char) -> Unit,
    onSkipWeek: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pickedOption = options.firstOrNull { it.id == picked }
    Box(modifier = modifier.fillMaxWidth()) {
        CardSpecCat(
            drawable = com.attention.app.R.drawable.fuguang_cat_reach,
            size = 54.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-2).dp, y = (-27).dp),
        )
        CardSpecCard(
            modifier = Modifier
                .padding(top = 20.dp)
                .testTag("cardspec-c6"),
            testTag = "cardspec-c6-card",
        ) {
            Column(modifier = Modifier.padding(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("雅思写作放哪天", style = cardSpecType.title, color = CardSpecColors.ink)
                    Spacer(Modifier.weight(1f))
                    Text("代价不一样", style = cardSpecType.caption, color = CardSpecColors.ink3)
                }
                Spacer(Modifier.height(10.dp))
                options.forEach { option ->
                    CardSpecRelocationOptionRow(
                        option = option,
                        selected = option.id == picked,
                        onClick = { onPick(option.id) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (skipWeek) {
                    CardSpecInfoBar(
                        title = "本周雅思写作记 0 小时",
                        detail = "下周补回来，眼下的整周先不塞。",
                        tone = CardSpecInfoTone.PINK,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardSpecButton(
                        label = if (skipWeek) "记 0 小时了" else "先不改",
                        onClick = onSkipWeek,
                        modifier = Modifier.weight(1f),
                        style = CardSpecButtonStyle.GHOST,
                        testTag = "cardspec-c6-skip",
                    )
                    CardSpecButton(
                        label = when {
                            skipWeek -> "记 0 小时后看整周 ›"
                            pickedOption != null -> "就放${pickedOption.time.substringBefore("–")}"
                            else -> "先挑一个落点"
                        },
                        onClick = onApply,
                        modifier = Modifier.weight(1.2f),
                        enabled = pickedOption != null || skipWeek,
                        testTag = "cardspec-c6-continue",
                    )
                }
            }
        }
    }
}

@Composable
private fun CardSpecRelocationOptionRow(
    option: CardSpecRelocationOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cardspec-relocation-${option.id}"),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) CardSpecColors.pink else CardSpecColors.paper,
        border = BorderStroke(
            if (selected) 2.2.dp else 1.6.dp,
            if (selected) CardSpecColors.hotDeep else CardSpecColors.ink.copy(alpha = 0.26f),
        ),
        shadowElevation = if (selected) 0.dp else 1.dp,
    ) {
        Row(modifier = Modifier.padding(11.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(CardSpecColors.pink, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("${option.id}", style = cardSpecType.micro, color = Color(0xFF7A2E42))
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(option.time, style = cardSpecType.label, color = CardSpecColors.ink)
                    if (option.recommended) {
                        Spacer(Modifier.width(6.dp))
                        CardSpecTinyTag(
                            "推荐",
                            CardSpecColors.lime,
                            CardSpecColors.sageDeep,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .background(CardSpecColors.hotDeep, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("✓", style = cardSpecType.micro, color = CardSpecColors.white)
                        }
                    }
                }
                Text(option.place, style = cardSpecType.caption, color = CardSpecColors.ink2)
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .drawBehind {
                            drawLine(
                                CardSpecColors.ink.copy(alpha = 0.2f),
                                Offset.Zero,
                                Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(3.dp.toPx(), 3.dp.toPx()),
                                ),
                            )
                        },
                )
                Spacer(Modifier.height(5.dp))
                Text(option.cost, style = cardSpecType.caption, color = CardSpecColors.ink2)
            }
        }
    }
}

@Composable
fun CardSpecDayTimeline(
    day: CardSpecDay,
    modifier: Modifier = Modifier,
) {
    val hourHeight = 40.dp
    val visibleEvents = day.events.filterNot { it.canceled }
    val earliestMinute = visibleEvents.minOfOrNull { it.startMinute } ?: (8 * 60)
    val startHour = maxOf(
        6f,
        floor(earliestMinute / 60f * 2f) / 2f - 0.5f,
    )
    val endHour = 22.5f
    val totalHeight = hourHeight * (endHour - startHour)
    val firstTick = (startHour * 2).toInt()
    val lastTick = (endHour * 2).toInt()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .testTag("cardspec-c7-timeline"),
    ) {
        for (halfHour in firstTick..lastTick) {
            val hour = halfHour / 2f
            val top = hourHeight * (hour - startHour)
            val isFullHour = halfHour % 2 == 0
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = top)
                    .height(if (isFullHour) 1.dp else 0.6.dp)
                    .background(
                        CardSpecColors.ink.copy(alpha = if (isFullHour) 0.16f else 0.075f),
                    ),
            )
            if (isFullHour && hour <= 22f) {
                Text(
                    text = "%02d:00".format(hour.toInt()),
                    style = cardSpecType.micro,
                    color = CardSpecColors.ink3,
                    modifier = Modifier
                        .width(37.dp)
                        .offset(y = top - 7.dp),
                    textAlign = TextAlign.End,
                )
            }
        }
        Box(
            modifier = Modifier
                .offset(x = 41.dp, y = 0.dp)
                .width(1.dp)
                .height(totalHeight)
                .background(CardSpecColors.ink.copy(alpha = 0.16f)),
        )
        day.events
            .filterNot { it.canceled }
            .sortedBy { it.startMinute }
            .forEach { event ->
                val top = hourHeight * ((event.startMinute / 60f) - startHour)
                val rawHeight = hourHeight * ((event.endMinute - event.startMinute) / 60f)
                val height = rawHeight.coerceAtLeast(26.dp) - 3.dp
                CardSpecTimelineBlock(
                    event = event,
                    compact = height < 52.dp,
                    modifier = Modifier
                        .offset(x = 44.dp, y = top)
                        .fillMaxWidth()
                        .padding(end = 3.dp)
                        .height(height),
                )
            }
    }
}

@Composable
private fun CardSpecTimelineBlock(
    event: CardSpecEvent,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val background = cardSpecEventColor(event.kind)
    Surface(
        modifier = modifier.testTag("cardspec-timeline-${event.id}"),
        shape = RoundedCornerShape(7.dp),
        color = background,
        border = if (event.added) BorderStroke(2.dp, CardSpecColors.hotDeep) else null,
    ) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(cardSpecEventAccent(event.kind)),
            )
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    event.title,
                    style = cardSpecType.caption,
                    color = CardSpecColors.ink,
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!compact) {
                    Text(
                        "${formatCardSpecMinute(event.startMinute)}–${formatCardSpecMinute(event.endMinute)} · ${event.place}",
                        style = cardSpecType.micro,
                        color = CardSpecColors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CardSpecWeekDayCard(
    day: CardSpecDay,
    reverted: Boolean,
    modifier: Modifier = Modifier,
) {
    val visibleEvents = day.events.filterNot { it.canceled }
    val change = if (reverted) {
        when (day.id) {
            "wed", "thu", "sat" -> "改过 1 处"
            else -> null
        }
    } else {
        day.changeLabel
    }
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .testTag("cardspec-week-day-${day.id}"),
        shape = RoundedCornerShape(14.dp),
        color = CardSpecColors.card,
        border = BorderStroke(1.dp, CardSpecColors.line),
    ) {
        Box {
            Column(modifier = Modifier.padding(start = 10.dp, top = 11.dp, end = 10.dp, bottom = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(day.weekday, style = cardSpecType.title, color = CardSpecColors.ink)
                    Spacer(Modifier.width(5.dp))
                    Text(day.date, style = cardSpecType.micro, color = CardSpecColors.ink3)
                    if (change != null) {
                        Spacer(Modifier.weight(1f))
                        CardSpecTinyTag(
                            change,
                            CardSpecColors.pink,
                            CardSpecColors.hotDeep,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                day.events.sortedBy { it.startMinute }.forEach { event ->
                    CardSpecWeekEventRow(event)
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(CardSpecColors.line),
                )
                Spacer(Modifier.height(7.dp))
                Column(
                    modifier = Modifier.padding(
                        end = if (visibleEvents.size <= 4) 50.dp else 0.dp,
                    ),
                ) {
                    Text(day.comment, style = cardSpecType.caption, color = CardSpecColors.ink2)
                    Text(day.detail, style = cardSpecType.micro, color = CardSpecColors.ink3)
                }
            }
            if (visibleEvents.size <= 4) {
                CardSpecCat(
                    drawable = com.attention.app.R.drawable.fuguang_cathead_sit,
                    size = 40.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp),
                )
            }
        }
    }
}

@Composable
private fun CardSpecWeekEventRow(event: CardSpecEvent) {
    val isRest = event.kind == CardSpecEventKind.REST
    val background = if (isRest) Color.Transparent else cardSpecEventColor(event.kind)
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .clip(shape)
            .background(background)
            .then(
                if (isRest) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = CardSpecColors.ink.copy(alpha = 0.22f),
                            cornerRadius = CornerRadius(9.dp.toPx()),
                            style = Stroke(1.3.dp.toPx()),
                        )
                    }
                } else if (event.added) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = CardSpecColors.hotDeep,
                            cornerRadius = CornerRadius(9.dp.toPx()),
                            style = Stroke(2.dp.toPx()),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .alpha(if (event.canceled) 0.42f else 1f)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${formatCardSpecMinute(event.startMinute)}–${formatCardSpecMinute(event.endMinute)}",
            style = cardSpecType.micro,
            color = CardSpecColors.ink2,
            modifier = Modifier.width(61.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    event.title,
                    style = cardSpecType.caption,
                    color = CardSpecColors.ink,
                    textDecoration = if (event.canceled) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (event.added) {
                    Spacer(Modifier.width(4.dp))
                    CardSpecTinyTag("新增", CardSpecColors.lime, CardSpecColors.sageDeep)
                }
            }
            if (!isRest) {
                Text(
                    event.place,
                    style = cardSpecType.micro,
                    color = CardSpecColors.ink3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun cardSpecEventColor(kind: CardSpecEventKind): Color = when (kind) {
    CardSpecEventKind.COURSE -> CardSpecColors.course
    CardSpecEventKind.TASK -> CardSpecColors.task
    CardSpecEventKind.IELTS -> CardSpecColors.ielts
    CardSpecEventKind.PREP -> CardSpecColors.prep
    CardSpecEventKind.MEETING -> CardSpecColors.meeting
    CardSpecEventKind.MOVE -> CardSpecColors.move
    CardSpecEventKind.REST -> Color.Transparent
}

private fun cardSpecEventAccent(kind: CardSpecEventKind): Color = when (kind) {
    CardSpecEventKind.COURSE -> CardSpecColors.hotDeep
    CardSpecEventKind.TASK -> CardSpecColors.limeDeep
    CardSpecEventKind.IELTS -> CardSpecColors.sageDeep
    CardSpecEventKind.PREP -> CardSpecColors.hotDeep
    CardSpecEventKind.MEETING -> CardSpecColors.ink2
    CardSpecEventKind.MOVE -> CardSpecColors.ink2
    CardSpecEventKind.REST -> CardSpecColors.ink3
}

@Composable
fun CardSpecWeekLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(
            "课程" to CardSpecColors.course,
            "任务" to CardSpecColors.task,
            "雅思" to CardSpecColors.ielts,
            "面试" to CardSpecColors.prep,
            "会议 / 出行" to CardSpecColors.meeting,
        ).forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .background(color, RoundedCornerShape(2.dp)),
                )
                Spacer(Modifier.width(4.dp))
                Text(label, style = cardSpecType.micro, color = CardSpecColors.ink2)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(10.dp)
                    .drawBehind {
                        drawRoundRect(
                            color = CardSpecColors.ink.copy(alpha = 0.28f),
                            cornerRadius = CornerRadius(2.dp.toPx()),
                            style = Stroke(1.dp.toPx()),
                        )
                    },
            )
            Spacer(Modifier.width(4.dp))
            Text("休息", style = cardSpecType.micro, color = CardSpecColors.ink2)
        }
    }
}

@Composable
fun CardSpecWeekBar(
    days: List<CardSpecDay>,
    selectedIndex: Int,
    reverted: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = CardSpecColors.paper,
        border = BorderStroke(1.dp, CardSpecColors.ink.copy(alpha = 0.18f)),
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            days.forEachIndexed { index, day ->
                CardSpecDayChip(
                    weekday = day.weekday,
                    date = "",
                    selected = index == selectedIndex,
                    marker = when {
                        reverted && index in setOf(2, 3, 5) -> CardSpecDayMarker.CHANGED
                        !reverted && index in setOf(2, 5) -> CardSpecDayMarker.CHANGED
                        !reverted && index == 3 -> CardSpecDayMarker.CONFLICT
                        else -> CardSpecDayMarker.NONE
                    },
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(index) },
                )
            }
        }
    }
}

fun cardSpecLargestGap(day: CardSpecDay): Pair<Float, Float>? {
    val events = day.events.filterNot { it.canceled }.sortedBy { it.startMinute }
    var cursor = 8 * 60f
    var bestStart = 0f
    var bestEnd = 0f
    fun consider(start: Float, end: Float) {
        if (end - start > bestEnd - bestStart) {
            bestStart = start
            bestEnd = end
        }
    }
    events.forEach { event ->
        if (event.startMinute > cursor) consider(cursor, event.startMinute.toFloat())
        cursor = maxOf(cursor, event.endMinute.toFloat())
    }
    if (cursor < 22.5f * 60) consider(cursor, 22.5f * 60)
    return if (bestEnd > bestStart) (bestStart / 60f) to (bestEnd / 60f) else null
}

fun cardSpecDayMarker(day: CardSpecDay, reverted: Boolean): CardSpecDayMarker = when {
    reverted && day.id in setOf("wed", "thu", "sat") -> CardSpecDayMarker.CHANGED
    !reverted && day.id in setOf("wed", "sat") -> CardSpecDayMarker.CHANGED
    !reverted && day.id == "thu" -> CardSpecDayMarker.CONFLICT
    else -> CardSpecDayMarker.NONE
}
