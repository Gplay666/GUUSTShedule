package ru.uust.schedule.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.uust.schedule.data.Group
import ru.uust.schedule.data.GroupTarget
import ru.uust.schedule.data.Lesson

private val PreviewGroup = GroupTarget(
    Group(
        id = 1,
        title = "ТОП-2015",
        faculty = "ИММРТ",
        course = 2,
    ),
)

private val PreviewLessons = listOf(
    Lesson(
        id = "preview-lecture",
        subject = "Алгоритмы и структуры данных",
        weekday = 1,
        pair = 1,
        time = "08:30–10:00",
        type = "Лекция",
        teacher = "Иванов Иван Иванович",
        room = "А-310",
        building = "Корпус 3",
        weeks = listOf(17, 19),
        comment = "",
    ),
    Lesson(
        id = "preview-practice",
        subject = "Математический анализ",
        weekday = 1,
        pair = 2,
        time = "10:10–11:40",
        type = "Практика",
        teacher = "Петрова Анна Сергеевна",
        room = "Б-204",
        building = "Корпус 2",
        weeks = listOf(17),
        comment = "",
    ),
    Lesson(
        id = "preview-lab",
        subject = "Компьютерные сети",
        weekday = 1,
        pair = 3,
        time = "12:10–13:40",
        type = "Лабораторная работа",
        teacher = "Сидоров Алексей Петрович",
        room = "Л-12",
        building = "Лабораторный корпус",
        weeks = listOf(16, 17, 18),
        comment = "",
    ),
)

@Composable
private fun PreviewFrame(
    darkTheme: Boolean,
    palette: ThemePalette,
    content: @Composable () -> Unit,
) {
    UustScheduleTheme(darkTheme = darkTheme, palette = palette) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(Modifier.fillMaxSize().padding(16.dp)) {
                content()
            }
        }
    }
}

@Preview(name = "Расписание · GShedule", widthDp = 760, heightDp = 640)
@Composable
fun DaySchedulePreview() {
    PreviewFrame(darkTheme = false, palette = ThemePalette.Current) {
        DaySection(
            day = 1,
            dateLabel = "23 декабря",
            lessons = PreviewLessons,
            compact = false,
        )
    }
}

@Preview(name = "Расписание · Night City", widthDp = 760, heightDp = 640)
@Composable
fun NightCityDaySchedulePreview() {
    PreviewFrame(darkTheme = true, palette = ThemePalette.NightCity) {
        DaySection(
            day = 1,
            dateLabel = "23 декабря",
            lessons = PreviewLessons,
            compact = false,
        )
    }
}

@Preview(name = "Карточка группы · GShedule", widthDp = 360, heightDp = 220)
@Composable
fun SelectedGroupCardPreview() {
    PreviewFrame(darkTheme = false, palette = ThemePalette.Current) {
        SelectedTargetCardContent(
            target = PreviewGroup,
            lessonCount = 22,
            selectedWeek = 17,
        )
    }
}

@Preview(name = "Карточка группы · Night City", widthDp = 360, heightDp = 220)
@Composable
fun NightCitySelectedGroupCardPreview() {
    PreviewFrame(darkTheme = true, palette = ThemePalette.NightCity) {
        SelectedTargetCardContent(
            target = PreviewGroup,
            lessonCount = 22,
            selectedWeek = 17,
        )
    }
}
