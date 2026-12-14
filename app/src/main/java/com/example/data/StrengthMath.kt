package com.example.data

import kotlin.math.roundToInt

/**
 * One place for training maths so every screen shows the same numbers.
 */
object StrengthMath {

    /** Carries, holds and other timed work: the "reps" field holds seconds, so 1RM and volume don't apply. */
    fun isTimedExercise(exerciseName: String, repRange: String = ""): Boolean {
        val name = exerciseName.lowercase()
        val range = repRange.lowercase()
        return name.contains("carry") || name.contains("walk") || name.contains("plank") ||
            name.contains("hold") || name.contains("hang") ||
            Regex("""\d+\s*s\b""").containsMatchIn(range) || range.contains("sec")
    }

    /** Warm-up sets are tagged by the warm-up ladder and never count towards records. */
    fun isWarmup(set: LoggedSetEntity): Boolean = set.jointFeel == "Warmup"

    /**
     * Epley estimate. Returns null where it isn't meaningful: timed work, no load,
     * or more than 12 reps (the formula gets unreliable past that).
     */
    fun estimatedOneRepMax(exerciseName: String, weightLbs: Float, reps: Int): Float? {
        if (isTimedExercise(exerciseName) || weightLbs <= 0f || reps <= 0 || reps > 12) return null
        return if (reps == 1) weightLbs else weightLbs * (1f + reps / 30f)
    }

    /** Load × reps for strength sets only; timed work and warm-ups add nothing. */
    fun setVolume(set: LoggedSetEntity): Float =
        if (isWarmup(set) || isTimedExercise(set.exerciseName)) 0f else set.weightLbs * set.repsCompleted

    fun averageRatedRpe(sets: List<LoggedSetEntity>): Float? {
        val rated = sets.filter { it.rpeActual > 0 && !isWarmup(it) }
        if (rated.isEmpty()) return null
        return (rated.sumOf { it.rpeActual } * 10f / rated.size).roundToInt() / 10f
    }
}
