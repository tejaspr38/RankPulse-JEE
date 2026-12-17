package com.vajrajee.app.domain.model

enum class Subject(val displayName: String, val shortName: String) {
    PHYSICS("Physics", "PHY"),
    CHEMISTRY("Chemistry", "CHEM"),
    MATHEMATICS("Mathematics", "MATH")
}

enum class TaskType(val label: String) {
    LECTURE("Lecture"),
    DPP_MODULE("DPP / Module"),
    PYQS("PYQs")
}

enum class Priority(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class BacklogStatus(val label: String) {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    MASTERED("Mastered")
}

enum class TimerMode(
    val title: String,
    val subtitle: String,
    val focusMinutes: Int,
    val breakMinutes: Int,
    val isStopwatch: Boolean = false
) {
    POMODORO_50_10("Deep 50/10", "50m Focus • 10m Break", 50, 10),
    POMODORO_25_5("Sprint 25/5", "25m Focus • 5m Break", 25, 5),
    STOPWATCH("Open Stopwatch", "Count up • Pure flow", 0, 0, isStopwatch = true),
    JEE_CBT_180("3-Hr JEE CBT", "180m Exam Simulation", 180, 0)
}

enum class StatsRange(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    ALL_TIME("All Time")
}

data class SubjectHours(
    val physicsHours: Float = 0f,
    val chemistryHours: Float = 0f,
    val mathHours: Float = 0f
) {
    val totalHours: Float get() = physicsHours + chemistryHours + mathHours
}

data class DailySubjectBar(
    val dayLabel: String,
    val dateEpochDay: Long,
    val physicsHours: Float,
    val chemistryHours: Float,
    val mathHours: Float
) {
    val totalHours: Float get() = physicsHours + chemistryHours + mathHours
}

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean
)
