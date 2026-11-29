package com.attention.app.fuguang.cardspec

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object CardSpecColors {
    val paper = Color(0xFFFBF5E6)
    val paper2 = Color(0xFFF5ECD7)
    val card = Color(0xFFFBF5E6)
    val ink = Color(0xFF4F2028)
    val ink2 = Color(0xFF7A4A50)
    val ink3 = Color(0xFFB58A8E)
    val line = Color(0xFFE7DEC4)
    val pink = Color(0xFFFED0D6)
    val hot = Color(0xFFFF82A2)
    val hotDeep = Color(0xFFCC3A62)
    val lime = Color(0xFFE4F6A9)
    val limeDeep = Color(0xFF8FA83C)
    val sage = Color(0xFFBDDE93)
    val sageDeep = Color(0xFF4F6B33)
    val ai = Color(0xFFDBE2C5)
    val me = Color(0xFFFFD4DD)
    val white = Color(0xFFFFFFFF)

    val course = Color(0xFFFED0D6)
    val task = Color(0xFFE4F6A9)
    val ielts = Color(0xFFBDDE93)
    val prep = Color(0xFFFF82A2)
    val meeting = Color(0xFFDBE2C5)
    val move = Color(0xFFDBE2C5)

    val feishuHeader = Color(0xFFF4F6FB)
    val feishuBody = Color(0xFF28303F)
    val feishuMuted = Color(0xFF667085)
    val feishuBorder = Color(0x144A222B)
    val feishuFact = Color(0xFFE9EDF5)
    val feishuWarn = Color(0xFFFDE7EC)
    val feishuWarnText = Color(0xFFB31E43)
}

@Immutable
data class CardSpecType(
    val display: TextStyle = style(25.sp, 31.sp, FontWeight.ExtraBold),
    val section: TextStyle = style(20.sp, 27.sp, FontWeight.ExtraBold),
    val title: TextStyle = style(14.sp, 21.sp, FontWeight.ExtraBold),
    val body: TextStyle = style(12.sp, 19.sp, FontWeight.Bold),
    val bodyStrong: TextStyle = style(12.sp, 19.sp, FontWeight.ExtraBold),
    val label: TextStyle = style(11.sp, 17.sp, FontWeight.Bold),
    val caption: TextStyle = style(10.sp, 15.sp, FontWeight.Bold),
    val micro: TextStyle = style(9.sp, 13.sp, FontWeight.Bold),
    val number: TextStyle = style(22.sp, 25.sp, FontWeight.ExtraBold),
)

val cardSpecType = CardSpecType()

val CardSpecScreenHorizontal = 14.dp
val CardSpecCardRadius = 16.dp
val CardSpecSmallRadius = 10.dp

private fun style(
    size: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    weight: FontWeight,
) = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontSize = size,
    lineHeight = lineHeight,
    fontWeight = weight,
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)
