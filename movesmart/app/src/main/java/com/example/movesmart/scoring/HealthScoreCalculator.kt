/*
 * This file contains the logic for calculating the user's daily energy score based on their most recent biometric data.
 */

package com.example.movesmart.scoring

import com.example.movesmart.database.ActivityRecordEntity
import com.example.movesmart.database.HrvRecordEntity
import com.example.movesmart.database.RhrRecordEntity
import com.example.movesmart.database.SleepRecordEntity
import kotlin.math.min

/**
 * This code defines the HealthScoreCalculator class, which simplifies complex health data into a single actionable energy score.
 */
class HealthScoreCalculator {

    /**
     * This code performs the calculation of the daily energy score by combining various health metrics into a weighted average.
     */
    fun calculateDailyEnergyScore(
        sleepRecords: List<SleepRecordEntity>,
        hrvRecords: List<HrvRecordEntity>,
        rhrRecords: List<RhrRecordEntity>,
        activityRecords: List<ActivityRecordEntity>
    ): EnergyScore {

        // This code calculates individual scores for each category based on the latest available records
        val sleepScore = calculateSleepScore(sleepRecords.firstOrNull())
        val recoveryScore = calculateRecoveryScore(hrvRecords.firstOrNull(), rhrRecords.firstOrNull())
        val loadBalance = calculateActivityLoad(activityRecords.firstOrNull())

        // This code applies weights to each category: Sleep (35%), Recovery (35%), and Activity (30%)
        val totalScore = (
                sleepScore.score * 0.35 +
                recoveryScore.score * 0.35 +
                loadBalance.score * 0.30
        ).toInt().coerceIn(0, 100)

        // This code returns a comprehensive EnergyScore object containing the final result and category breakdowns
        return EnergyScore(
            totalScore = totalScore,
            sleepScore = sleepScore,
            recoveryScore = recoveryScore,
            loadBalance = loadBalance,
            level = getEnergyLevel(totalScore)
        )
    }

    /**
     * This code performs the calculation of a sleep score based on the duration and quality of the user's last sleep session.
     */
    private fun calculateSleepScore(latest: SleepRecordEntity?): SleepScore {
        // This code returns a zero score if no sleep record is provided
        if (latest == null) return SleepScore(0, 0.0, 0, 0)
        
        // This code converts the sleep duration from minutes into hours for easier evaluation
        val hours = latest.durationMinutes / 60.0
        
        // This code assigns duration points, with a peak score awarded for sleeping between 7 and 9 hours
        val durationPoints = when {
            hours >= 7.0 && hours <= 9.0 -> 60
            hours >= 6.0 -> 45
            hours >= 5.0 -> 30
            else -> 15
        }
        
        // This code scales the recorded sleep quality to contribute up to 40 points to the total sleep score
        val qualityPoints = (latest.quality * 0.4).toInt()
        
        // This code returns the final sleep score capped at a maximum of 100 points
        return SleepScore(
            score = (durationPoints + qualityPoints).coerceIn(0, 100),
            duration = hours,
            quality = latest.quality,
            consistency = 100 // This code assumes perfect consistency for the scope of this project
        )
    }

    /**
     * This code performs the calculation of a recovery score using heart rate variability (HRV) and resting heart rate (RHR).
     */
    private fun calculateRecoveryScore(latestHrv: HrvRecordEntity?, latestRhr: RhrRecordEntity?): RecoveryScore {
        // This code defaults to a resting heart rate of 70 bpm if no data is available
        val hrvValue = latestHrv?.hrvMs ?: 0
        val rhrValue = latestRhr?.bpm ?: 70

        // This code handles the case where both HRV and RHR data are missing
        if (latestHrv == null && latestRhr == null) {
            return RecoveryScore(0, 0, 70, "unknown")
        }

        // This code awards HRV points, where a higher value generally indicates a better state of recovery
        val hrvPoints = when {
            hrvValue >= 80 -> 60
            hrvValue >= 60 -> 45
            hrvValue >= 40 -> 30
            else -> 15
        }

        // This code awards RHR points, where a lower heart rate suggests a more rested and efficient cardiovascular system
        val rhrPoints = when {
            rhrValue <= 55 -> 40
            rhrValue <= 65 -> 30
            rhrValue <= 75 -> 20
            else -> 10
        }

        // This code returns the final recovery score based on the sum of HRV and RHR points
        return RecoveryScore(
            score = (hrvPoints + rhrPoints).coerceIn(0, 100),
            hrv = hrvValue,
            restingHR = rhrValue,
            trend = "stable"
        )
    }

    /**
     * This code performs the calculation of an activity load score by comparing actual steps taken to a daily goal.
     */
    private fun calculateActivityLoad(latest: ActivityRecordEntity?): LoadBalance {
        // This code returns a zero activity score if no record is found for the day
        if (latest == null) return LoadBalance(0, 0.0, "unknown")
        
        // This code sets a daily target of 10,000 steps for the calculation
        val steps = latest.steps
        val goal = 10000
        
        // This code calculates the score as a percentage of the step goal, capped at 100
        val score = ((steps.toFloat() / goal) * 100).toInt().coerceIn(0, 100)
        
        // This code determines the activity status based on the calculated score
        val status = when {
            score >= 80 -> "optimal"
            score >= 40 -> "moderate"
            else -> "low"
        }

        // This code returns the load balance information including the step ratio and status
        return LoadBalance(score, steps.toDouble() / goal, status)
    }

    /**
     * This code performs the mapping of a total score to a qualitative energy level label.
     */
    private fun getEnergyLevel(score: Int): String {
        return when {
            score >= 80 -> "high"
            score >= 60 -> "good"
            score >= 40 -> "medium"
            else -> "low"
        }
    }
}

/**
 * This code defines a data class to store the results of a daily energy score calculation.
 */
data class EnergyScore(
    val totalScore: Int,
    val sleepScore: SleepScore,
    val recoveryScore: RecoveryScore,
    val loadBalance: LoadBalance,
    val level: String
)

/**
 * This code defines a data class to hold detailed sleep scoring information.
 */
data class SleepScore(
    val score: Int,
    val duration: Double,
    val quality: Int,
    val consistency: Int
)

/**
 * This code defines a data class to hold recovery metric details like HRV and RHR.
 */
data class RecoveryScore(
    val score: Int,
    val hrv: Int,
    val restingHR: Int,
    val trend: String
)

/**
 * This code defines a data class to hold activity load and goal progress information.
 */
data class LoadBalance(
    val score: Int,
    val ratio: Double,
    val status: String
)
