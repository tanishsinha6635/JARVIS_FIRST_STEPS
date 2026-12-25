package com.jarvis.firststeps.assistant

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Answers a deliberately small, transparent set of questions from data already stored on-device. */
object OfflineDataAssistant {
    fun answer(input: String, tasks: List<String>, timetable: List<String>, study: List<String>, workouts: List<String>): String? {
        val q = input.lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N} ]"), " ").replace(Regex("\\s+"), " ").trim()
        if (q.isBlank()) return null
        val taskRecords = tasks.map { it.split('|') }
        val pending = taskRecords.filter { it.size >= 3 && it[2].equals("false", true) }
        val completed = taskRecords.size - pending.size
        val today = SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(Date())
        fun dueToday(parts: List<String>): Boolean = parts.size >= 2 && parts[1].toLongOrNull()?.let { it > 0 && SimpleDateFormat("yyyyMMdd", Locale.ROOT).format(Date(it)) == today } == true
        return when {
            q.contains("task") && (q.contains("today") || q.contains("have") || q.contains("pending") || q == "my tasks") -> {
                val todays = taskRecords.filter { dueToday(it) && it.size >= 4 && !it[2].equals("true", true) }
                val lines = todays.mapNotNull { it.getOrNull(3)?.let { title -> runCatching { android.net.Uri.decode(title) }.getOrDefault(title) } }
                if (lines.isNotEmpty()) "You have ${lines.size} pending task(s) due today: ${lines.joinToString(", ")}."
                else "You have ${pending.size} pending task(s) in total. I don't see any pending task with a due date today."
            }
            q.contains("task") && (q.contains("completed") || q.contains("done")) -> "Your saved task list contains $completed completed and ${pending.size} pending task(s)."
            q.contains("task") && (q.contains("how many") || q.contains("count") || q.contains("list")) -> "Your saved task list contains ${tasks.size} task(s), including $completed completed and ${pending.size} pending."
            (q.contains("next class") || q.contains("timetable") || q.contains("schedule")) -> if (timetable.isEmpty()) "Your timetable is currently empty. Add classes in the Timetable section first." else "I found ${timetable.size} timetable entr(y/ies): ${timetable.take(5).joinToString("; ")}. Open Timetable for the full list."
            q.contains("study") && (q.contains("history") || q.contains("session") || q.contains("how much") || q.contains("record")) -> if (study.isEmpty()) "No study sessions are saved yet." else "You have ${study.size} saved study record(s). Open Study Tracker to review the details."
            q.contains("gym") || q.contains("workout") -> if (workouts.isEmpty()) "No workout records are saved yet. Open Gym to start logging a workout." else "You have ${workouts.size} saved workout record(s). Open Gym to review them."
            else -> null
        }
    }
}
