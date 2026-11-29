package com.attention.app.fuguang.cardspec

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Polyline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.attention.app.R

@Composable
fun CardSpecPhoneShell(
    input: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onBack: (() -> Unit)?,
    onNavigateAgenda: () -> Unit,
    onTabMessage: (String) -> Unit,
    selectedTab: Int = 3,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardSpecColors.paper2),
    ) {
        CardSpecTopBar(onBack = onBack)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            content()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSpecColors.paper)
                .padding(horizontal = 16.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(CardSpecColors.ink, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "助手只读 · 改表要你点头",
                style = cardSpecType.micro,
                color = CardSpecColors.ink2,
            )
        }
        CardSpecComposer(
            value = input,
            onValueChange = onInputChange,
            onSend = onSend,
        )
        CardSpecTabBar(
            selectedIndex = selectedTab,
            onSelect = { index ->
                when (index) {
                    0 -> onNavigateAgenda()
                    3 -> onTabMessage("已经在对话里")
                    else -> onTabMessage("这一版只做对话与日程")
                }
            },
        )
    }
}

fun Modifier.cardSpecGridBackground(
    paper: Color = CardSpecColors.paper2,
    ink: Color = CardSpecColors.ink,
): Modifier = drawBehind {
    drawRect(paper)
    val small = 20.dp.toPx()
    val minorColor = ink.copy(alpha = 0.075f)
    val majorColor = ink.copy(alpha = 0.09f)
    var x = 0f
    while (x <= size.width) {
        drawLine(
            color = if ((x / small).toInt() % 5 == 0) majorColor else minorColor,
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.dp.toPx(),
        )
        x += small
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(
            color = if ((y / small).toInt() % 5 == 0) majorColor else minorColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
        )
        y += small
    }
}

@Composable
fun CardSpecTopBar(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CardSpecColors.paper)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(32.dp)
                    .testTag("cardspec-back"),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    "返回上一拍",
                    tint = CardSpecColors.ink2,
                )
            }
            Spacer(Modifier.width(5.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSpecColors.pink),
                contentAlignment = Alignment.Center,
            ) {
                Text("光", style = cardSpecType.label, color = CardSpecColors.hotDeep)
            }
            Spacer(Modifier.width(9.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "浮光主 Agent",
                style = cardSpecType.title,
                color = CardSpecColors.ink,
            )
            Text(
                "已接入飞书 · 3 个群 · 2 位小助手",
                style = cardSpecType.micro,
                color = CardSpecColors.ink3,
            )
        }
        Surface(
            shape = CircleShape,
            color = CardSpecColors.lime,
        ) {
            Text(
                "目标 7.5",
                style = cardSpecType.micro,
                color = CardSpecColors.sageDeep,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(CardSpecColors.line),
    )
}

@Composable
fun CardSpecCat(
    @DrawableRes drawable: Int,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(drawable),
        contentDescription = null,
        modifier = modifier.size(size),
    )
}

@Composable
fun CardSpecCard(
    modifier: Modifier = Modifier,
    background: Color = CardSpecColors.card,
    gradient: Boolean = true,
    testTag: String = "cardspec-card",
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(CardSpecCardRadius)
    val fill = if (gradient) {
        Brush.verticalGradient(
            listOf(
                Color(0xFFFFFCF2),
                background,
                Color(0xFFF9F1DC),
            ),
        )
    } else {
        SolidColor(background)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.dp,
                shape = shape,
                ambientColor = CardSpecColors.ink.copy(alpha = 0.18f),
                spotColor = CardSpecColors.ink.copy(alpha = 0.24f),
            )
            .clip(shape)
            .background(brush = fill)
            .testTag(testTag),
    ) {
        content()
    }
}

@Composable
fun CardSpecCardHeader(
    title: String,
    badge: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = cardSpecType.title,
                color = CardSpecColors.ink,
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.56f to Color.Transparent,
                            0.56f to CardSpecColors.lime,
                            0.93f to CardSpecColors.lime,
                            0.93f to Color.Transparent,
                        ),
                    )
                    .padding(horizontal = 2.dp),
            )
            Spacer(Modifier.weight(1f))
            CardSpecTinyTag(
                text = badge,
                background = CardSpecColors.pink,
                foreground = Color(0xFF7A1F35),
            )
        }
        Spacer(Modifier.height(7.dp))
        CardSpecDashedDivider()
    }
}

@Composable
fun CardSpecDashedDivider(
    modifier: Modifier = Modifier,
    color: Color = CardSpecColors.ink.copy(alpha = 0.14f),
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .drawBehind {
                drawLine(
                    color = color,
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

@Composable
fun CardSpecButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CardSpecButtonStyle = CardSpecButtonStyle.PRIMARY,
    enabled: Boolean = true,
    testTag: String = "cardspec-button",
) {
    val background = when {
        !enabled -> CardSpecColors.ink.copy(alpha = 0.08f)
        style == CardSpecButtonStyle.PRIMARY -> CardSpecColors.lime
        style == CardSpecButtonStyle.INK -> CardSpecColors.ink
        else -> Color.Transparent
    }
    val foreground = when {
        !enabled -> CardSpecColors.ink3
        style == CardSpecButtonStyle.PRIMARY -> Color(0xFF33420F)
        style == CardSpecButtonStyle.INK -> CardSpecColors.lime
        else -> CardSpecColors.ink2
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 40.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(11.dp),
        color = background,
        border = if (style == CardSpecButtonStyle.GHOST) {
            BorderStroke(1.4.dp, CardSpecColors.ink.copy(alpha = 0.2f))
        } else {
            null
        },
        shadowElevation = if (enabled && style != CardSpecButtonStyle.GHOST) 2.dp else 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = cardSpecType.label,
                color = foreground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
        }
    }
}

enum class CardSpecButtonStyle {
    PRIMARY,
    INK,
    GHOST,
}

@Composable
fun CardSpecReceipt(
    text: String,
    collapsedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    color = CardSpecColors.ink.copy(alpha = 0.15f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                    style = Stroke(
                        width = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
                        ),
                    ),
                )
            }
            .testTag("cardspec-receipt"),
        shape = RoundedCornerShape(10.dp),
        color = CardSpecColors.paper.copy(alpha = 0.68f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(14.dp)
                    .background(CardSpecColors.sage, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("✓", style = cardSpecType.micro, color = Color(0xFF2F4118))
            }
            Spacer(Modifier.width(7.dp))
            Text(
                text,
                style = cardSpecType.caption,
                color = CardSpecColors.ink3,
                modifier = Modifier.weight(1f),
            )
            if (collapsedCount > 0) {
                Text(
                    "前 $collapsedCount 步已收起",
                    style = cardSpecType.micro,
                    color = CardSpecColors.ink3.copy(alpha = 0.72f),
                )
                Spacer(Modifier.width(6.dp))
            }
            Text("回看 ›", style = cardSpecType.caption, color = CardSpecColors.ink3)
        }
    }
}

@Composable
fun CardSpecAssistantBubble(
    text: String,
    modifier: Modifier = Modifier,
    highlights: List<String> = emptyList(),
    showAvatar: Boolean = true,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        if (showAvatar) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(CardSpecColors.ink),
                contentAlignment = Alignment.Center,
            ) {
                Text("光", style = cardSpecType.micro, color = CardSpecColors.lime)
            }
            Spacer(Modifier.width(8.dp))
        } else {
            Spacer(Modifier.width(36.dp))
        }
        Surface(
            modifier = Modifier.widthIn(max = 290.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomEnd = 16.dp,
                bottomStart = 5.dp,
            ),
            color = CardSpecColors.ai,
            border = BorderStroke(1.2.dp, Color(0xFFB5BB9F)),
        ) {
            Text(
                text = cardSpecAnnotated(text, highlights),
                style = cardSpecType.body,
                color = CardSpecColors.ink,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
fun CardSpecUserBubble(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            modifier = Modifier.widthIn(max = 270.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomEnd = 5.dp,
                bottomStart = 16.dp,
            ),
            color = CardSpecColors.me,
            border = BorderStroke(1.2.dp, Color(0xFFD5ABB3)),
        ) {
            Text(
                text = text,
                style = cardSpecType.body,
                color = CardSpecColors.ink,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
fun CardSpecTinyTag(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = background,
        border = BorderStroke(1.dp, CardSpecColors.ink.copy(alpha = 0.12f)),
    ) {
        Text(
            text,
            style = cardSpecType.micro,
            color = foreground,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun CardSpecInfoBar(
    title: String,
    detail: String,
    modifier: Modifier = Modifier,
    tone: CardSpecInfoTone = CardSpecInfoTone.LIME,
    cat: Int? = null,
) {
    val background = when (tone) {
        CardSpecInfoTone.LIME -> CardSpecColors.lime
        CardSpecInfoTone.PINK -> CardSpecColors.pink
        CardSpecInfoTone.SOFT -> CardSpecColors.card
    }
    val foreground = when (tone) {
        CardSpecInfoTone.LIME -> Color(0xFF33420F)
        CardSpecInfoTone.PINK -> Color(0xFF7A2E42)
        CardSpecInfoTone.SOFT -> CardSpecColors.ink2
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        color = background,
        border = BorderStroke(1.2.dp, CardSpecColors.ink.copy(alpha = 0.13f)),
        shadowElevation = if (tone == CardSpecInfoTone.SOFT) 0.dp else 1.dp,
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 12.dp,
                        top = 10.dp,
                        end = if (cat == null) 12.dp else 58.dp,
                        bottom = 10.dp,
                    ),
            ) {
                Text(title, style = cardSpecType.bodyStrong, color = foreground)
                Text(
                    detail,
                    style = cardSpecType.caption,
                    color = foreground.copy(alpha = 0.74f),
                )
            }
            if (cat != null) {
                CardSpecCat(
                    drawable = cat,
                    size = 48.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 4.dp, bottom = 2.dp),
                )
            }
        }
    }
}

enum class CardSpecInfoTone {
    LIME,
    PINK,
    SOFT,
}

@Composable
fun CardSpecComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSpecColors.paper)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(40.dp),
            shape = CircleShape,
            color = CardSpecColors.card,
            border = BorderStroke(1.dp, CardSpecColors.ink.copy(alpha = 0.18f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            "说点什么…",
                            style = cardSpecType.body,
                            color = CardSpecColors.ink3,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cardspec-input"),
                        textStyle = cardSpecType.body.copy(color = CardSpecColors.ink),
                        singleLine = true,
                        cursorBrush = SolidColor(CardSpecColors.ink),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSend() }),
                    )
                }
                Icon(
                    Icons.Filled.Mic,
                    "语音",
                    tint = CardSpecColors.ink3,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            onClick = onSend,
            enabled = value.isNotBlank(),
            modifier = Modifier
                .size(40.dp)
                .testTag("cardspec-send"),
            shape = CircleShape,
            color = if (value.isNotBlank()) {
                CardSpecColors.ink
            } else {
                CardSpecColors.ink.copy(alpha = 0.08f)
            },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "↑",
                    style = cardSpecType.title,
                    color = if (value.isNotBlank()) CardSpecColors.lime else CardSpecColors.ink3,
                )
            }
        }
    }
}

private data class CardSpecTab(
    val label: String,
    val icon: ImageVector,
)

@Composable
private fun CardSpecTabBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val tabs = remember {
        listOf(
            CardSpecTab("日程", Icons.Filled.CalendarMonth),
            CardSpecTab("目标树", Icons.Filled.Polyline),
            CardSpecTab("统计", Icons.Filled.Insights),
            CardSpecTab("对话", Icons.Filled.ChatBubbleOutline),
        )
    }
    Column(modifier = Modifier.fillMaxWidth().background(CardSpecColors.paper)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(CardSpecColors.line),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        tab.icon,
                        tab.label,
                        tint = if (selected) CardSpecColors.ink else CardSpecColors.ink3,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        tab.label,
                        style = cardSpecType.micro,
                        color = if (selected) CardSpecColors.ink else CardSpecColors.ink3,
                    )
                }
            }
        }
    }
}

@Composable
fun CardSpecToast(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = CardSpecColors.ink,
        shadowElevation = 4.dp,
    ) {
        Text(
            text,
            style = cardSpecType.caption,
            color = CardSpecColors.lime,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Composable
fun CardSpecDayChip(
    weekday: String,
    date: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    marker: CardSpecDayMarker = CardSpecDayMarker.NONE,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("cardspec-day-$weekday"),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) CardSpecColors.ink else Color.Transparent,
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    weekday.replace("周", ""),
                    style = cardSpecType.caption,
                    color = if (selected) CardSpecColors.paper else CardSpecColors.ink2,
                )
                if (date.isNotBlank()) {
                    Text(
                        date,
                        style = cardSpecType.micro,
                        color = if (selected) CardSpecColors.paper else CardSpecColors.ink3,
                    )
                }
            }
            if (marker != CardSpecDayMarker.NONE) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 3.dp, end = 4.dp)
                        .size(5.dp)
                        .background(
                            when (marker) {
                                CardSpecDayMarker.CHANGED -> CardSpecColors.sage
                                CardSpecDayMarker.CONFLICT -> CardSpecColors.hotDeep
                                CardSpecDayMarker.NONE -> Color.Transparent
                            },
                            CircleShape,
                        ),
                )
            }
        }
    }
}

enum class CardSpecDayMarker {
    NONE,
    CHANGED,
    CONFLICT,
}

fun cardSpecAnnotated(
    text: String,
    highlights: List<String> = emptyList(),
): AnnotatedString = buildAnnotatedString {
    append(text)
    highlights.forEach { phrase ->
        val index = text.indexOf(phrase)
        if (index >= 0) {
            addStyle(
                SpanStyle(
                    color = CardSpecColors.hotDeep,
                    fontWeight = FontWeight.ExtraBold,
                ),
                index,
                index + phrase.length,
            )
        }
    }
}

fun LazyListScope.cardSpecExtraThread(messages: List<CardSpecExtraMessage>) {
    messages.forEach { message ->
        item {
            CardSpecUserBubble(message.user)
        }
        item {
            CardSpecAssistantBubble(message.assistant)
        }
    }
}

