package com.jarvis.firststeps.settings

import android.content.Context

/**
 * Adjustable preferences for JARVIS adaptive proactivity.
 * This stores preferences; it does not itself implement mood detection
 * or the adaptive decision engine.
 */
enum class ProactivityLevel { LOW, BALANCED, HIGH }

enum class MoodHandling {
    ASK_WHEN_UNCERTAIN,
    EXPLICIT_SELECTION_ONLY,
    SUGGEST_AND_CONFIRM
}

data class AdaptiveProactivityPreferences(
    val adaptiveEnabled: Boolean = true,
    val maximumProactivity: ProactivityLevel = ProactivityLevel.HIGH,
    val moodHandling: MoodHandling = MoodHandling.ASK_WHEN_UNCERTAIN
)

class AdaptiveProactivityPreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences(
        "adaptive_proactivity_preferences",
        Context.MODE_PRIVATE
    )

    fun load(): AdaptiveProactivityPreferences {
        val level = runCatching {
            ProactivityLevel.valueOf(
                prefs.getString("maximum_proactivity", ProactivityLevel.HIGH.name)
                    ?: ProactivityLevel.HIGH.name
            )
        }.getOrDefault(ProactivityLevel.HIGH)

        val mood = runCatching {
            MoodHandling.valueOf(
                prefs.getString("mood_handling", MoodHandling.ASK_WHEN_UNCERTAIN.name)
                    ?: MoodHandling.ASK_WHEN_UNCERTAIN.name
            )
        }.getOrDefault(MoodHandling.ASK_WHEN_UNCERTAIN)

        return AdaptiveProactivityPreferences(
            adaptiveEnabled = prefs.getBoolean("adaptive_enabled", true),
            maximumProactivity = level,
            moodHandling = mood
        )
    }

    fun save(value: AdaptiveProactivityPreferences) {
        prefs.edit()
            .putBoolean("adaptive_enabled", value.adaptiveEnabled)
            .putString("maximum_proactivity", value.maximumProactivity.name)
            .putString("mood_handling", value.moodHandling.name)
            .apply()
    }
}
