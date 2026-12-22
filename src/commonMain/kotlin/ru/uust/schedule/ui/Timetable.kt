package ru.uust.schedule.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.uust.schedule.data.Lesson
import ru.uust.schedule.util.formatShortDate

private val TimeColumnWidth = 84.dp
private val MinDayColumnWidth = 150.dp
private val MinCellHeight = 112.dp
private val TableGap = 8.dp

private val StandardPairTimes = mapOf(
    1 to "08:00-09:20",
    2 to "09:35-10:55",
    3 to "11:35-12:55",
    4 to "13:10-14:30",
    5 to "15:10-16:30",
    6 to "16:45-18:05",
    7 to "18:20-19:40",
)

/**
 * Desktop timetable: weekdays are columns, pair numbers are rows.
 *
 * Empty cells are rendered intentionally and all cells in a row share the same height,
 * so the result reads as a real timetable rather than a list of lessons.
 */
@Composable
fun Timetable(
    state: ScheduleState,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val isNightCity = LocalThemePalette.current == ThemePalette.NightCity
    val days = state.availableWeekdays
    val pairs = state.pairs
    val lessonsByCell = state.lessonsByCell
    val lessonsByDay = state.lessonsByDay
    val allLessons = state.visibleLessons
    val selectedWeek = state.selectedWeek
    val dateLabels = remember(days, selectedWeek) {
        days.associateWith { day ->
            state.dateForWeekday(day)?.let(::formatShortDate)
        }
    }
    val pairTimes = remember(allLessons) {
        buildMap {
            for (lesson in allLessons) {
                val pair = lesson.pair ?: continue
                if (lesson.time.isBlank() || lesson.time == "Время не указано") continue
                if (!containsKey(pair)) put(pair, lesson.time)
            }
        }
    }
    val horizontalScroll = rememberScrollState()
    val verticalScroll = rememberScrollState()

    BoxWithConstraints(modifier.fillMaxSize()) {
        val minWidth = TimeColumnWidth +
            MinDayColumnWidth * days.size.toFloat() +
            TableGap * (days.size + 2)
        val tableWidth = maxOf(maxWidth, minWidth)

        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll),
        ) {
            Box(
                Modifier.horizontalScroll(horizontalScroll),
            ) {
                Column(
                    Modifier
                        .width(tableWidth)
                        .padding(bottom = 24.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = if (isNightCity) {
                            RoundedCornerShape(24.dp)
                        } else {
                            RoundedCornerShape(
                                topStart = 38.dp,
                                topEnd = 24.dp,
                                bottomEnd = 38.dp,
                                bottomStart = 24.dp,
                            )
                        },
                        color = scheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            scheme.outlineVariant.copy(alpha = if (isNightCity) 0.55f else 0.30f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TableGap),
                            verticalArrangement = Arrangement.spacedBy(TableGap),
                        ) {
                            TimetableHeader(
                                days = days,
                                selectedWeek = selectedWeek,
                                dateLabels = dateLabels,
                                lessonsByDay = lessonsByDay,
                                today = state.todayWeekday,
                            )
                            pairs.forEach { pair ->
                                TimetableRow(
                                    pair = pair,
                                    days = days,
                                    lessonsByCell = lessonsByCell,
                                    pairTimes = pairTimes,
                                    today = state.todayWeekday,
                                    showWeeks = selectedWeek == null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun TimetableHeader(
    days: List<Int>,
    selectedWeek: Int?,
    dateLabels: Map<Int, String?>,
    lessonsByDay: Map<Int, List<Lesson>>,
    today: Int,
) {
    val scheme = MaterialTheme.colorScheme

    Row(
        Modifier
            .fillMaxWidth()
            .height(100.dp),
        horizontalArrangement = Arrangement.spacedBy(TableGap),
    ) {
        Surface(
            Modifier
                .width(TimeColumnWidth)
                .fillMaxHeight(),
            shape = RoundedCornerShape(24.dp),
            color = scheme.surfaceContainerHighest,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "ПАРА",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp,
                )
                Text(
                    selectedWeek?.let { "нед. $it" } ?: "все",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                )
            }
        }

        days.forEach { day ->
            val accent = weekdayAccent(day, scheme)
            val count = lessonsByDay[day]?.size ?: 0
            val isToday = day == today

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = if (isToday) {
                    RoundedCornerShape(
                        topStart = 28.dp,
                        topEnd = 16.dp,
                        bottomEnd = 28.dp,
                        bottomStart = 16.dp,
                    )
                } else {
                    RoundedCornerShape(20.dp)
                },
                color = if (isToday) {
                    accent.copy(alpha = 0.15f)
                } else {
                    scheme.surfaceContainerHighest
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            weekdayShort(day),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = if (isToday) accent else scheme.onSurfaceVariant,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            lessonCountText(count),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    Text(
                        weekdayName(day),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val subtitle = listOfNotNull(
                        dateLabels[day],
                        "сегодня".takeIf { day == today },
                    ).joinToString(" · ")
                    Text(
                        subtitle.ifEmpty { " " },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) accent else scheme.onSurfaceVariant,
                        fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
@Composable
private fun TimetableRow(
    pair: Int,
    days: List<Int>,
    lessonsByCell: Map<Pair<Int, Int>, List<Lesson>>,
    pairTimes: Map<Int, String>,
    today: Int,
    showWeeks: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val time = pairTimes[pair] ?: StandardPairTimes[pair].orEmpty()

    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(TableGap),
    ) {
        Surface(
            Modifier
                .width(TimeColumnWidth)
                .fillMaxHeight()
                .defaultMinSize(minHeight = MinCellHeight)
                .padding(top = 2.dp, bottom = 2.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 28.dp,
                bottomEnd = 18.dp,
                bottomStart = 28.dp,
            ),
            color = scheme.surfaceContainerHighest,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    pair.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = scheme.primary,
                )
                Text(
                    time,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        days.forEach { day ->
            TimetableCell(
                day = day,
                lessons = lessonsByCell[day to pair].orEmpty(),
                isToday = day == today,
                showWeeks = showWeeks,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .defaultMinSize(minHeight = MinCellHeight),
            )
        }
    }
}

@Composable
private fun TimetableCell(
    day: Int,
    lessons: List<Lesson>,
    isToday: Boolean,
    showWeeks: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = weekdayAccent(day, scheme)
    val cellShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .background(
                if (isToday) {
                    accent.copy(alpha = 0.055f)
                } else {
                    scheme.surfaceContainer
                },
                shape = cellShape,
            )
            .padding(6.dp),
    ) {
        if (lessons.isEmpty()) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "—",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.outlineVariant.copy(alpha = 0.45f),
                )
            }
        } else if (lessons.size == 1) {
            val lesson = lessons.first()
            TimetableLessonCard(
                lesson = lesson,
                accent = rememberLessonAccent(lesson.type),
                showWeeks = showWeeks,
                fillHeight = true,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                lessons.forEachIndexed { index, lesson ->
                    TimetableLessonCard(
                        lesson = lesson,
                        accent = rememberLessonAccent(lesson.type),
                        showWeeks = showWeeks,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (index < lessons.lastIndex) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TimetableLessonCard(
    lesson: Lesson,
    accent: Color,
    showWeeks: Boolean,
    fillHeight: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val isNightCity = LocalThemePalette.current == ThemePalette.NightCity
    val shape = if (isNightCity) RoundedCornerShape(8.dp) else RoundedCornerShape(12.dp)
    val cardContentColor = lessonForegroundColor()

    Surface(
        modifier = modifier,
        shape = shape,
        color = accent,
        contentColor = cardContentColor,
        border = BorderStroke(
            1.dp,
            if (isNightCity) {
                scheme.outlineVariant.copy(alpha = 0.6f)
            } else {
                cardContentColor.copy(alpha = 0.3f)
            },
        ),
    ) {
        if (fillHeight) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
            ) {
                LessonTypeRow(
                    lesson = lesson,
                    contentColor = cardContentColor,
                    showWeeks = showWeeks,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        lesson.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                LessonMetaRow(lesson = lesson, contentColor = cardContentColor)
            }
        } else {
            Column(
                Modifier
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                LessonTypeRow(
                    lesson = lesson,
                    contentColor = cardContentColor,
                    showWeeks = showWeeks,
                )
                Text(
                    lesson.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                LessonMetaRow(lesson = lesson, contentColor = cardContentColor)
            }
        }
    }
}

@Composable
private fun LessonTypeRow(
    lesson: Lesson,
    contentColor: Color,
    showWeeks: Boolean,
) {
    val typeLabel = remember(lesson.type) { shortLessonType(lesson.type) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            typeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (showWeeks && lesson.weeks.isNotEmpty()) {
            val weeksText = remember(lesson.weeks) { formatWeeks(lesson.weeks) }
            Text(
                "нед. $weeksText",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LessonMetaRow(lesson: Lesson, contentColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            Icons.Rounded.MeetingRoom,
            contentDescription = null,
            modifier = Modifier.size(11.dp),
            tint = contentColor,
        )
        Text(
            lesson.room,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
        )
        val secondary = lesson.group.ifBlank { lesson.teacher }
        if (secondary.isNotBlank()) {
            Text(
                "·",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
            )
            if (lesson.group.isNotBlank()) {
                Icon(
                    Icons.Rounded.Groups,
                    contentDescription = null,
                    modifier = Modifier.size(11.dp),
                    tint = contentColor,
                )
            }
            Text(
                secondary,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
