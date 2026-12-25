package com.jarvis.firststeps.assistant

import java.text.Normalizer
import java.util.Locale

/** Deterministic offline intent router. It never pretends to be a general-purpose AI model. */
object AssistantCommandEngine {
    data class Reply(
        val text: String,
        val action: Action = Action.NONE,
        val intent: String = "unknown",
        val confidence: Float = 0f,
        val needsConfirmation: Boolean = false
    )

    enum class Action { NONE, OPEN_TIMETABLE, OPEN_GYM, OPEN_FOCUS, OPEN_TASKS, OPEN_STUDY }

    private data class Route(
        val action: Action,
        val intent: String,
        val response: String,
        val terms: Set<String>
    )

    private val routes = listOf(
        Route(Action.OPEN_TASKS, "navigation.tasks", "Opening your Tasks and reminders.", setOf("task", "tasks", "todo", "todos", "reminder", "reminders", "to do")),
        Route(Action.OPEN_TIMETABLE, "navigation.timetable", "Opening your timetable.", setOf("timetable", "schedule", "class", "classes", "calendar", "next class")),
        Route(Action.OPEN_GYM, "navigation.gym", "Opening your workout tracker.", setOf("gym", "workout", "workouts", "exercise", "exercises", "fitness")),
        Route(Action.OPEN_STUDY, "navigation.study", "Opening your Study Tracker.", setOf("study", "studies", "studying", "subject", "subjects", "study history")),
        Route(Action.OPEN_FOCUS, "navigation.focus", "Opening Focus Mode. Review your profile before starting a session.", setOf("focus", "focus mode", "deep work", "distraction blocker"))
    )

    fun respond(raw: String): Reply {
        val normalized = normalize(raw)
        if (normalized.isBlank()) return Reply("I didn't catch that. Please try again.")

        // Match navigation intent even when the user omits the exact registered phrase or says a singular noun.
        val candidates = routes.mapNotNull { route ->
            val score = route.terms.maxOfOrNull { term -> phraseScore(normalized, normalize(term)) } ?: 0f
            if (score >= 0.62f) route to score else null
        }.sortedByDescending { it.second }

        val best = candidates.firstOrNull()
        if (best != null) {
            val second = candidates.getOrNull(1)?.second ?: 0f
            if (second > 0f && best.second - second < 0.12f) {
                return Reply("Do you mean Tasks, Timetable, Gym, Study, or Focus Mode?", intent = "clarification.navigation", confidence = best.second)
            }
            return Reply(best.first.response, best.first.action, best.first.intent, best.second)
        }

        return when {
            normalized in setOf("hi", "hello", "hey", "hello jarvis", "hi jarvis", "hey jarvis") ->
                Reply("Hello. I'm ready. You can ask me to open Tasks, Timetable, Gym, Study, or Focus Mode.", intent = "conversation.greeting", confidence = 1f)
            normalized.contains("what can you do") || normalized == "help" ->
                Reply("I can open your app sections offline: Tasks, Timetable, Gym, Study, and Focus Mode. Natural-language record changes and general questions need an online AI service, which is not connected yet.", intent = "conversation.help", confidence = 1f)
            normalized.startsWith("open ") || normalized.startsWith("show ") || normalized.startsWith("go to ") ->
                Reply("I understand you want to open a section, but I'm not sure which one. Try saying 'open my tasks' or 'show my timetable'.", intent = "clarification.navigation", confidence = 0.35f)
            else -> Reply("I don't have an online AI model connected yet, so I can't reliably answer that or change records. I can still open Tasks, Timetable, Gym, Study, and Focus Mode.", intent = "unsupported", confidence = 0.1f)
        }
    }

    private fun normalize(input: String): String {
        val ascii = Normalizer.normalize(input.lowercase(Locale.ROOT), Normalizer.Form.NFKC)
        return ascii.replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .replace(Regex("\\b(my|the|please|can|you|could|would|jarvis|me|for)\\b"), " ")
            .replace(Regex("\\s+"), " ").trim()
    }

    private fun phraseScore(input: String, term: String): Float {
        if (input == term) return 1f
        if (input.contains(term) || term.contains(input)) return 0.92f
        val a = input.split(' ').filter { it.isNotBlank() }.toSet()
        val b = term.split(' ').filter { it.isNotBlank() }.toSet()
        if (a.isEmpty() || b.isEmpty()) return 0f
        val intersection = a.intersect(b).size.toFloat()
        val coverage = intersection / b.size
        val precision = intersection / a.size
        return if (coverage >= 0.5f) (coverage * 0.72f + precision * 0.28f) else 0f
    }
}
