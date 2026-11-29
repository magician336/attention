package com.attention.app.fuguang.cardspec

import androidx.annotation.DrawableRes
import com.attention.app.R

enum class CardSpecBeat(
    val index: Int,
    val title: String,
    val timestamp: String,
) {
    SAY_EVENT(0, "说出事件", "今天 21:47"),
    CONFIRM(1, "确认要求", "今天 21:48"),
    CONFLICTS(2, "三处冲突", "今天 21:49"),
    WEEK_RESULT(3, "改完的这周", "今天 21:50"),
    DAY(4, "一天一屏", "今天 21:51"),
    FEISHU(5, "飞书又来一条", "次日 13:52"),
    RELOCATION(6, "三个落点", "次日 13:53"),
    WEEK_DETAIL(7, "整周详细", "次日 13:54"),
}

enum class CardSpecConflictOption {
    A,
    B,
}

enum class CardSpecEventKind {
    COURSE,
    TASK,
    IELTS,
    PREP,
    MEETING,
    MOVE,
    REST,
}

data class CardSpecRequirement(
    val id: String,
    val title: String,
    val fact: String,
    val detail: String,
    val confirmed: Boolean = false,
    val edited: Boolean = false,
)

data class CardSpecConflict(
    val id: String,
    val question: String,
    val fact: String,
    val why: String,
    val optionATitle: String,
    val optionACost: String,
    val optionBTitle: String,
    val optionBCost: String,
)

data class CardSpecConflictChoice(
    val conflict: CardSpecConflict,
    val selected: CardSpecConflictOption? = null,
)

data class CardSpecAdjustment(
    val id: String,
    val title: String,
    val flows: List<String>,
    val note: String,
    val alternatives: List<String>,
    val accepted: Boolean = true,
    val selectedAlternative: String? = null,
)

data class CardSpecRelocationOption(
    val id: Char,
    val time: String,
    val place: String,
    val cost: String,
    val recommended: Boolean = false,
)

data class CardSpecEvent(
    val id: String,
    val title: String,
    val place: String,
    val startMinute: Int,
    val endMinute: Int,
    val kind: CardSpecEventKind,
    val added: Boolean = false,
    val canceled: Boolean = false,
)

data class CardSpecDay(
    val id: String,
    val weekday: String,
    val date: String,
    val changeLabel: String?,
    val comment: String,
    val detail: String,
    val events: List<CardSpecEvent>,
)

data class CardSpecExtraMessage(
    val user: String,
    val assistant: String,
)

fun cardSpecDefaultRequirements(): List<CardSpecRequirement> = listOf(
    CardSpecRequirement(
        id = "sunday",
        title = "周日一整天不排事",
        fact = "周日 · 全天",
        detail = "你说的「一整天都不在」—— 从早到晚在北京，一件也塞不进",
    ),
    CardSpecRequirement(
        id = "move",
        title = "这两件挪到周中",
        fact = "2 件事",
        detail = "你点名的「概率论第三单元习题」和「管理会计复习」，都别留在周日",
    ),
    CardSpecRequirement(
        id = "after_class",
        title = "但要等这门课下课",
        fact = "周五 12:45 后",
        detail = "你说的「一定要在这门课上完之后」—— 不能挪进周五上午的课里",
    ),
)

fun cardSpecDefaultConflicts(): List<CardSpecConflictChoice> = listOf(
    CardSpecConflict(
        id = "weekday",
        question = "「挪到周中」和「等下课」",
        fact = "周五 08:00–12:45",
        why = "课在周五上午 —— 周中三天没有这门课，只能守一条。",
        optionATitle = "周五课后就写",
        optionACost = "守「课后」，放弃「周中」",
        optionBTitle = "周三先写一遍",
        optionBCost = "守「周中」，周五课后不重写",
    ),
    CardSpecConflict(
        id = "meals",
        question = "「两件事」和「留饭点」",
        fact = "周三 / 周四",
        why = "两块 90 分钟连排，会把午饭和晚饭各压到 20 分钟。",
        optionATitle = "拆成 40 分钟两段",
        optionACost = "守住饭点，放弃整块复习",
        optionBTitle = "各留一整块",
        optionBCost = "守住效率，晚饭推到 22:40",
    ),
    CardSpecConflict(
        id = "sunday_load",
        question = "「周日全天不在」和「复习不能少」",
        fact = "周日 · 06:30–16:00",
        why = "高铁和面试占满白天，返程后只剩 6 小时。",
        optionATitle = "本周少排 90 分钟",
        optionACost = "守住休息，放弃本周全部任务",
        optionBTitle = "返程后补 90 分钟",
        optionBCost = "守住任务量，周日晚上不留空闲",
    ),
).map(::CardSpecConflictChoice)

fun cardSpecDefaultAdjustments(): List<CardSpecAdjustment> = listOf(
    CardSpecAdjustment(
        id = "probability",
        title = "概率论第三单元习题",
        flows = listOf("周五 14:00–15:30", "周六 10:00–11:30"),
        note = "下课后 · 共 3 小时",
        alternatives = listOf("周五 14:00", "周六 10:00", "周六 14:00"),
    ),
    CardSpecAdjustment(
        id = "accounting",
        title = "管理会计复习",
        flows = listOf("周三 20:30–22:00"),
        note = "原周日 · 移入周中",
        alternatives = listOf("周三 20:30", "周四 21:00", "周六 16:00"),
    ),
    CardSpecAdjustment(
        id = "group",
        title = "群面案例练习",
        flows = listOf("每天 40 分钟"),
        note = "6 天 · 共 4 小时",
        alternatives = listOf("每天 40 分钟", "隔天 80 分钟", "只排工作日"),
    ),
    CardSpecAdjustment(
        id = "sunday_events",
        title = "周日 7 处日程",
        flows = listOf("全部移出"),
        note = "面试当天 · 只留往返",
        alternatives = listOf("全部移出", "只留晚上 1 小时"),
    ),
)

val cardSpecRelocationOptions = listOf(
    CardSpecRelocationOption(
        id = 'A',
        time = "周五 21:10–22:10",
        place = "寝室 · 线上",
        cost = "代价：周五从早八点连到晚上十点十分。",
        recommended = true,
    ),
    CardSpecRelocationOption(
        id = 'B',
        time = "周六 18:00–19:00",
        place = "图书馆 · 接在整块自习后面",
        cost = "代价：周六从 17:50 延到 19:00 收工。",
    ),
    CardSpecRelocationOption(
        id = 'C',
        time = "下周一 10:00–11:00",
        place = "商学院自习区",
        cost = "代价：跨周，本周雅思写作记 0 小时。",
    ),
)

fun cardSpecWeek(showMovedVersion: Boolean = true): List<CardSpecDay> {
    val fa2 = if (showMovedVersion) {
        listOf(
            event("thu-fa2", "财务会计 FA2", "二主楼 B301", 14 * 60, 16 * 60 + 40, CardSpecEventKind.COURSE, added = true),
        )
    } else {
        emptyList()
    }
    return listOf(
        CardSpecDay(
            id = "mon",
            weekday = "周一",
            date = "11/2",
            changeLabel = null,
            comment = "三段课都在二主楼",
            detail = "中午到傍晚没缝隙。",
            events = listOf(
                event("mon-ethics", "企业伦理", "二主楼 B405", 8 * 60, 9 * 60 + 40, CardSpecEventKind.COURSE),
                event("mon-exchange", "留学与国际学术交流", "在线", 10 * 60, 11 * 60 + 40, CardSpecEventKind.COURSE),
                event("mon-ma", "管理会计 MA", "二主楼 B301", 14 * 60, 15 * 60 + 40, CardSpecEventKind.COURSE),
            ),
        ),
        CardSpecDay(
            id = "tue",
            weekday = "周二",
            date = "11/3",
            changeLabel = if (showMovedVersion) "待换课 · 1 处" else null,
            comment = "下午空出一整块",
            detail = "财务会计等飞书确认。",
            events = listOf(
                event("tue-macro", "宏观经济学", "二主楼 B301", 10 * 60, 11 * 60 + 40, CardSpecEventKind.COURSE),
                event(
                    "tue-fa2",
                    "财务会计 FA2",
                    "等待飞书更新",
                    14 * 60,
                    16 * 60 + 40,
                    CardSpecEventKind.COURSE,
                    canceled = showMovedVersion,
                ),
                event("tue-marketing", "市场营销", "二主楼 A514", 18 * 60 + 30, 20 * 60 + 10, CardSpecEventKind.COURSE),
            ),
        ),
        CardSpecDay(
            id = "wed",
            weekday = "周三",
            date = "11/4",
            changeLabel = "新增 1 处",
            comment = "晚上留下 90 分钟整块",
            detail = "22:00 收工。",
            events = listOf(
                event("wed-history", "中国近现代史纲要", "二主楼 A403", 14 * 60, 15 * 60 + 40, CardSpecEventKind.COURSE),
                event("wed-listening", "雅思听力 50min", "二主楼自习区", 15 * 60 + 50, 16 * 60 + 40, CardSpecEventKind.IELTS),
                event("wed-group", "群面练习 ①", "二主楼空教室", 16 * 60 + 50, 17 * 60 + 30, CardSpecEventKind.PREP),
                event("wed-big-data", "大数据与会计分析", "二主楼 B301", 18 * 60 + 30, 20 * 60 + 10, CardSpecEventKind.COURSE),
                event("wed-accounting", "管理会计复习", "二主楼自习区", 20 * 60 + 30, 22 * 60, CardSpecEventKind.TASK, added = true),
            ),
        ),
        CardSpecDay(
            id = "thu",
            weekday = "周四",
            date = "11/5",
            changeLabel = if (showMovedVersion) "换课 · 撞 1 处" else "改过",
            comment = "中午到傍晚没缝隙",
            detail = "例会 → 二主楼 → FA2。",
            events = listOf(
                event("thu-group", "群面练习 ②", "寝室", 9 * 60 + 10, 9 * 60 + 50, CardSpecEventKind.PREP),
                event("thu-reading", "雅思阅读 + 词汇", "商学院自习区", 10 * 60, 11 * 60 + 30, CardSpecEventKind.IELTS),
                event("thu-meeting", "第一党支部例会", "商学院 A502", 12 * 60 + 30, 13 * 60 + 30, CardSpecEventKind.MEETING),
            ) + fa2 + listOf(
                event("thu-notes", "记 FA2 笔记", "二主楼自习区", 17 * 60, 18 * 60 + 30, CardSpecEventKind.TASK),
                event("thu-homework", "FA2 作业 ①", "二主楼自习区", 19 * 60 + 30, 20 * 60 + 30, CardSpecEventKind.TASK),
            ),
        ),
        CardSpecDay(
            id = "fri",
            weekday = "周五",
            date = "11/6",
            changeLabel = "新增雅思写作",
            comment = "早八连到夜里十点十分",
            detail = "雅思写作放最后一格。",
            events = listOf(
                event("fri-prob", "概率论与数理统计", "二主楼 A311", 8 * 60, 12 * 60 + 45, CardSpecEventKind.COURSE),
                event("fri-prob-task", "概率论第三单元习题 ①", "二主楼自习区", 14 * 60, 15 * 60 + 30, CardSpecEventKind.TASK),
                event("fri-ob", "组织行为学", "二主楼 A104", 16 * 60, 17 * 60 + 40, CardSpecEventKind.COURSE),
                event("fri-data", "大数据与会计分析", "二主楼 B301", 18 * 60 + 30, 20 * 60 + 10, CardSpecEventKind.COURSE),
                event("fri-speaking", "雅思写作", "寝室 · 线上", 21 * 60 + 10, 22 * 60 + 10, CardSpecEventKind.IELTS, added = true),
            ),
        ),
        CardSpecDay(
            id = "sat",
            weekday = "周六",
            date = "11/7",
            changeLabel = "接住雅思写作",
            comment = "18:00 收工",
            detail = "下午整块留给图书馆。",
            events = listOf(
                event("sat-group", "群面练习 ④", "寝室", 9 * 60 + 10, 9 * 60 + 50, CardSpecEventKind.PREP),
                event("sat-prob", "概率论第三单元习题 ②", "图书馆", 10 * 60, 11 * 60 + 30, CardSpecEventKind.TASK),
                event("sat-macro", "宏观经济学刷题", "图书馆", 12 * 60 + 50, 14 * 60 + 20, CardSpecEventKind.TASK),
                event("sat-notes", "记 MA 笔记", "图书馆", 14 * 60 + 30, 16 * 60, CardSpecEventKind.TASK),
                event("sat-homework", "FA2 作业 ②", "图书馆", 16 * 60 + 10, 17 * 60 + 10, CardSpecEventKind.TASK),
                event("sat-rest", "休息 · 1 小时", "不排事", 17 * 60 + 10, 18 * 60, CardSpecEventKind.REST),
            ),
        ),
        CardSpecDay(
            id = "sun",
            weekday = "周日",
            date = "11/8",
            changeLabel = "全部移出",
            comment = "面试当天不留任务",
            detail = "只留赴京、面试和返程。",
            events = listOf(
                event("sun-train", "赴北京", "高铁", 6 * 60 + 30, 9 * 60, CardSpecEventKind.MOVE),
                event("sun-interview", "面试 · 群面全英案例", "北京 China", 9 * 60, 12 * 60, CardSpecEventKind.PREP),
                event("sun-return", "返程", "高铁上补 40min 练习", 12 * 60, 16 * 60, CardSpecEventKind.MOVE),
                event("sun-rest", "休息 · 留白", "不排事", 16 * 60, 18 * 60, CardSpecEventKind.REST),
            ),
        ),
    )
}

fun CardSpecBeat.catBody(): Int = when (this) {
    CardSpecBeat.SAY_EVENT -> R.drawable.fuguang_cat_wave2
    CardSpecBeat.CONFIRM -> R.drawable.fuguang_cat_tilthead
    CardSpecBeat.CONFLICTS -> R.drawable.fuguang_cat_hug
    CardSpecBeat.WEEK_RESULT -> R.drawable.fuguang_cat_sit
    CardSpecBeat.DAY -> R.drawable.fuguang_cat_doze
    CardSpecBeat.FEISHU -> R.drawable.fuguang_cat_shy
    CardSpecBeat.RELOCATION -> R.drawable.fuguang_cat_reach
    CardSpecBeat.WEEK_DETAIL -> R.drawable.fuguang_cat_loaf
}

@DrawableRes
fun CardSpecBeat.catHead(): Int = when (this) {
    CardSpecBeat.SAY_EVENT -> R.drawable.fuguang_cathead_wave2
    CardSpecBeat.CONFIRM -> R.drawable.fuguang_cathead_tilthead
    CardSpecBeat.CONFLICTS -> R.drawable.fuguang_cathead_hug
    CardSpecBeat.WEEK_RESULT -> R.drawable.fuguang_cathead_sit
    CardSpecBeat.DAY -> R.drawable.fuguang_cathead_doze
    CardSpecBeat.FEISHU -> R.drawable.fuguang_cathead_shy
    CardSpecBeat.RELOCATION -> R.drawable.fuguang_cathead_reach
    CardSpecBeat.WEEK_DETAIL -> R.drawable.fuguang_cathead_loaf
}

fun formatCardSpecMinute(minute: Int): String =
    "%02d:%02d".format(minute / 60, minute % 60)

private fun event(
    id: String,
    title: String,
    place: String,
    startMinute: Int,
    endMinute: Int,
    kind: CardSpecEventKind,
    added: Boolean = false,
    canceled: Boolean = false,
) = CardSpecEvent(id, title, place, startMinute, endMinute, kind, added, canceled)
