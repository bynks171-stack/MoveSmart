/*
 * This file contains the ScoreViewModel, which coordinates the calculation of health scores and manages the UI state for health-related features.
 */

package com.example.movesmart.scoring

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movesmart.database.ActivityRecordEntity
import com.example.movesmart.database.EnergyScoreEntity
import com.example.movesmart.database.HealthDataRepository
import com.example.movesmart.database.UserProfileEntity
import com.example.movesmart.health.HealthConnectManager
import com.example.movesmart.models.InsightCard
import com.example.movesmart.models.InsightIconType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * This code defines the ScoreViewModel class which bridges the gap between raw health data and the user's dashboard.
 */
class ScoreViewModel(
    private val repository: HealthDataRepository,
    private val healthConnectManager: HealthConnectManager,
    private val userId: String
) : ViewModel() {

    // This code creates an instance of the calculator to perform energy score logic
    private val calculator = HealthScoreCalculator()

    // This code manages the state of the user's profile for display in the UI
    private val _userProfile = MutableStateFlow<UserProfileEntity?>(null)
    val userProfile: StateFlow<UserProfileEntity?> = _userProfile.asStateFlow()

    // This code stores the most recent activity record found in the database
    private val _latestActivity = MutableStateFlow<ActivityRecordEntity?>(null)
    val latestActivity: StateFlow<ActivityRecordEntity?> = _latestActivity.asStateFlow()

    // This code holds the calculated energy score object for the current day
    private val _energyScore = MutableStateFlow<EnergyScore?>(null)
    val energyScore: StateFlow<EnergyScore?> = _energyScore.asStateFlow()

    // This code provides a list of sleep duration values for the weekly chart
    private val _weeklySleepData = MutableStateFlow<List<Float>>(emptyList())
    val weeklySleepData: StateFlow<List<Float>> = _weeklySleepData.asStateFlow()

    // This code provides a list of activity scores for the weekly chart
    private val _weeklyActivityData = MutableStateFlow<List<Int>>(emptyList())
    val weeklyActivityData: StateFlow<List<Int>> = _weeklyActivityData.asStateFlow()

    // This code provides a list of HRV values for the weekly chart
    private val _weeklyHrvData = MutableStateFlow<List<Int>>(emptyList())
    val weeklyHrvData: StateFlow<List<Int>> = _weeklyHrvData.asStateFlow()

    // This code provides the day-of-week labels used in all weekly charts
    private val _weeklyLabels = MutableStateFlow<List<String>>(emptyList())
    val weeklyLabels: StateFlow<List<String>> = _weeklyLabels.asStateFlow()

    // This code manages the list of dynamic health insights generated for the user
    private val _dynamicInsights = MutableStateFlow<List<InsightCard>>(emptyList())
    val dynamicInsights: StateFlow<List<InsightCard>> = _dynamicInsights.asStateFlow()

    // This code tracks whether the view model is currently performing a background operation
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // This code captures any error messages that should be displayed to the user
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /**
     * This code performs the initialisation of the view model, triggering the first data fetch and synchronisation.
     */
    init {
        Log.d("ScoreViewModel", "Initializing for user: $userId")
        // This code fetches the user's profile information immediately on startup
        fetchUserProfile()
        
        // This code performs the initial health score calculation using available local data
        calculateScores()
        
        // This code initiates a background sync with Health Connect if a user is logged in
        if (userId.isNotEmpty()) {
            syncHealthData()
        }
    }

    /**
     * This code performs the retrieval of the user profile from the repository, with a retry mechanism for new accounts.
     */
    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                // This code attempts to fetch the profile associated with the current user ID
                var profile = repository.getUserProfile(userId)
                Log.d("ScoreViewModel", "Fetched profile: ${profile?.displayName}")
                
                // This code performs a delayed retry if the profile is not immediately found (common for new sign-ups)
                if (profile == null) {
                    kotlinx.coroutines.delay(1500)
                    profile = repository.getUserProfile(userId)
                    Log.d("ScoreViewModel", "Retry fetched profile: ${profile?.displayName}")
                }
                
                // This code updates the observable state with the retrieved profile
                _userProfile.value = profile
            } catch (e: Exception) {
                // This code logs any errors encountered while fetching the profile
                Log.e("ScoreViewModel", "Error fetching profile: ${e.message}")
            }
        }
    }

    /**
     * This code performs the comprehensive calculation of all daily health scores and populates the weekly trend data.
     */
    fun calculateScores() {
        viewModelScope.launch {
            // This code indicates that score calculation has started
            _isLoading.value = true
            _error.value = null

            try {
                Log.d("ScoreViewModel", "Calculating scores for $userId")
                
                // This code fetches the latest activity records from the local repository
                val activities = repository.getActivityRecords(userId, limit = 7)
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                
                // This code identifies the activity record for today to show on the dashboard
                _latestActivity.value = activities.find { it.date == today } ?: activities.firstOrNull()
                Log.d("ScoreViewModel", "Latest activity steps: ${_latestActivity.value?.steps}")

                // This code retrieves the last 7 days of biometric data from the local repository
                val sleepRecords = repository.getSleepRecords(userId, limit = 7)
                val hrvRecords = repository.getHrvRecords(userId, limit = 7)
                val rhrRecords = repository.getRhrRecords(userId, limit = 7)
                val activityRecords = repository.getActivityRecords(userId, limit = 7)

                // This code performs the energy score calculation using the gathered biometric data
                val energyScoreResult = calculator.calculateDailyEnergyScore(
                    sleepRecords = sleepRecords,
                    hrvRecords = hrvRecords,
                    rhrRecords = rhrRecords,
                    activityRecords = activityRecords
                )
                
                // This code updates the energy score state for the UI
                _energyScore.value = energyScoreResult
                Log.d("ScoreViewModel", "Calculated Energy Score: ${energyScoreResult.totalScore}")

                // This code identifies the last seven days to align graph data correctly
                val last7Days = (0..6).map { LocalDate.now().minusDays(it.toLong()) }.reversed()
                
                // This code generates the day-of-week labels for the charts
                _weeklyLabels.value = last7Days.map { date -> 
                    date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
                }

                // This code populates the weekly sleep duration chart data
                _weeklySleepData.value = last7Days.map { date ->
                    val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val record = sleepRecords.find { 
                        Instant.ofEpochMilli(it.startTime).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString() == dateStr
                    }
                    record?.let { it.durationMinutes / 60f } ?: 0f
                }

                // This code populates the weekly activity score chart data
                _weeklyActivityData.value = last7Days.map { date ->
                    val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val record = activityRecords.find { it.date == dateStr }
                    record?.activityScore ?: 0
                }

                // This code populates the weekly HRV trend chart data
                _weeklyHrvData.value = last7Days.map { date ->
                    val dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val record = hrvRecords.find { 
                        Instant.ofEpochMilli(it.timestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString() == dateStr
                    }
                    record?.hrvMs ?: 0
                }

                // This code generates dynamic health insights based on the final energy score
                _dynamicInsights.value = generateInsights(energyScoreResult)

                // This code saves the final calculated score into the local and cloud databases
                saveScoresToDatabase(energyScoreResult)

            } catch (e: Exception) {
                // This code reports any failures during the score calculation process
                _error.value = "Failed to calculate scores: ${e.message}"
                Log.e("ScoreViewModel", "Calculation error: ${e.message}")
            } finally {
                // This code ensures the loading state is turned off after calculation completes
                _isLoading.value = false
            }
        }
    }

    /**
     * This code performs a simple refresh of all health scores.
     */
    fun refreshScores() {
        calculateScores()
    }

    /**
     * This code performs a full synchronisation of data with Health Connect and then updates the local scores.
     */
    fun syncHealthData() {
        viewModelScope.launch {
            // This code indicates that a data synchronisation is in progress
            _isLoading.value = true
            try {
                Log.d("ScoreViewModel", "Starting manual sync...")
                
                // This code pulls the latest data from Health Connect into the app's repository
                healthConnectManager.syncToDatabase(repository, userId)
                
                // This code performs a full cloud push of all local data for redundancy
                repository.archiveOldData(userId)
                
                // This code refreshes the profile and scores once the new data is synchronised
                fetchUserProfile()
                calculateScores()
            } catch (e: Exception) {
                // This code logs and displays any errors that occur during synchronisation
                _error.value = "Sync failed: ${e.message}"
                Log.e("ScoreViewModel", "Sync error: ${e.message}")
            } finally {
                // This code turns off the loading indicator after the sync process ends
                _isLoading.value = false
            }
        }
    }

    /**
     * This code performs the persistence of the daily energy score to the local SQLite database.
     */
    private fun saveScoresToDatabase(energyScore: EnergyScore) {
        viewModelScope.launch {
            // This code determines the unique identifier for the daily score record
            val date = LocalDate.now().toString()
            val id = "${userId}_$date"

            // This code builds the energy score entity for storage
            val energyEntity = EnergyScoreEntity(
                id = id,
                userId = userId,
                date = date,
                totalScore = energyScore.totalScore,
                sleepScore = energyScore.sleepScore.score,
                recoveryScore = energyScore.recoveryScore.score,
                activityScore = energyScore.loadBalance.score,
                level = energyScore.level,
                createdAt = System.currentTimeMillis()
            )
            // This code saves the score entity through the repository
            repository.saveEnergyScore(userId, energyEntity)
        }
    }

    /**
     * This code performs the mapping of an energy level to a specific theme colour for the UI.
     */
    fun getEnergyLevelColor(level: String): androidx.compose.ui.graphics.Color {
        return when (level) {
            "high" -> androidx.compose.ui.graphics.Color(0xFF00C950)
            "good" -> androidx.compose.ui.graphics.Color(0xFF51A2FF)
            "medium" -> androidx.compose.ui.graphics.Color(0xFFFDC700)
            "low" -> androidx.compose.ui.graphics.Color(0xFFFB2C36)
            else -> androidx.compose.ui.graphics.Color(0xFF99A1AF)
        }
    }

    /**
     * This code performs the formatting of the score number for display.
     */
    fun getScoreText(score: Int): String {
        return "$score/100"
    }

    /**
     * This code performs the mapping of an energy level to a helpful text description for the user.
     */
    fun getEnergyLevelDescription(level: String): String {
        return when (level) {
            "high" -> "You're feeling great! Your energy is at its peak."
            "good" -> "Good energy levels. Keep up the great work!"
            "medium" -> "Moderate energy. Consider getting more rest."
            "low" -> "Low energy detected. Focus on recovery today."
            else -> "Not enough data to calculate energy level."
        }
    }

    /**
     * This code performs the generation of personalised health recommendations based on current metrics.
     */
    fun getRecommendations(): List<String> {
        val recommendations = mutableListOf<String>()

        _energyScore.value?.let { energy ->
            // This code checks if sleep quality or duration needs improvement
            if (energy.sleepScore.score < 60) {
                if (energy.sleepScore.duration < 7.0) {
                    recommendations.add("Try to get 7-9 hours of sleep tonight")
                }
                if (energy.sleepScore.consistency < 15) {
                    recommendations.add("Maintain a consistent sleep schedule")
                }
            }

            // This code checks if recovery metrics like HRV are lower than ideal
            if (energy.recoveryScore.score < 60) {
                if (energy.recoveryScore.trend == "declining") {
                    recommendations.add("Consider taking an extra rest day")
                }
                if (energy.recoveryScore.hrv < 50) {
                    recommendations.add("Focus on stress management and relaxation")
                }
            }

            // This code provides advice based on activity load balance
            if (energy.loadBalance.status == "overtraining") {
                recommendations.add("Reduce training intensity - you may be overtraining")
            } else if (energy.loadBalance.status == "undertraining") {
                recommendations.add("Gradually increase your activity level")
            }
        }

        // This code returns a default positive message if no specific concerns are found
        return recommendations.ifEmpty {
            listOf("Keep up the great work! Your health metrics look good.")
        }
    }


    /**
     * This code performs the creation of detailed health insight cards based on the final energy score level.
     */
    private fun generateInsights(energyScore: EnergyScore): List<InsightCard> {
        val status = energyScore.level.lowercase()
        return when (status) {
            "low" -> listOf(
                // This code defines a set of critical insights for users with low energy
                InsightCard(
                    title = "Sleep Quality",
                    subtitle = "Status: Low",
                    status = "Low",
                    description = "Your sleep has been below your recommended duration for several nights, which may impact recovery and mood. " +
                            "Prioritise earlier wind-down routines and reducing screen time before bed.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFF7C86FF), androidx.compose.ui.graphics.Color(0xFF4F39F6)),
                    iconType = InsightIconType.MOON
                ),
                InsightCard(
                    title = "HRV",
                    subtitle = "Status: Low",
                    status = "Low",
                    description = "Your HRV is significantly below baseline, indicating your body is under stress or not fully recovered. " +
                            "Focus on rest, hydration, and avoiding high-intensity training.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFFFB64B6), androidx.compose.ui.graphics.Color(0xFFE60076)),
                    iconType = InsightIconType.HEART
                ),
                InsightCard(
                    title = "Energy Levels",
                    subtitle = "Status: Low",
                    status = "Low",
                    description = "Your energy levels have been irregular, with noticeable dips throughout the day. " +
                            "Prioritise rest, nutrition, and low-stress tasks until your recovery improves.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFFFDC700), androidx.compose.ui.graphics.Color(0xFFD08700)),
                    iconType = InsightIconType.LIGHTBULB
                )
            )
            "medium" -> listOf(
                // This code defines moderate insights for users with medium energy scores
                InsightCard(
                    title = "Sleep Quality",
                    subtitle = "Status: Medium",
                    status = "Medium",
                    description = "Your sleep duration has been inconsistent this week, averaging slightly below your ideal range. " +
                            "Aim to stabilise your bedtime routine to support better recovery.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFF7C86FF), androidx.compose.ui.graphics.Color(0xFF4F39F6)),
                    iconType = InsightIconType.MOON
                ),
                InsightCard(
                    title = "HRV",
                    subtitle = "Status: Medium",
                    status = "Medium",
                    description = "Your HRV is slightly below your normal baseline, suggesting mild stress or fatigue. " +
                            "Prioritise hydration, balanced meals, and moderate-intensity activity.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFFFB64B6), androidx.compose.ui.graphics.Color(0xFFE60076)),
                    iconType = InsightIconType.HEART
                ),
                InsightCard(
                    title = "Energy Levels",
                    subtitle = "Status: Medium",
                    status = "Medium",
                    description = "Your energy levels fluctuate throughout the day. You tend to perform best late morning, " +
                            "so schedule demanding tasks during this window when possible.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFFFDC700), androidx.compose.ui.graphics.Color(0xFFD08700)),
                    iconType = InsightIconType.LIGHTBULB
                )
            )
            else -> listOf(
                // This code defines positive insights for users with good or high energy scores
                InsightCard(
                    title = "Sleep Quality",
                    subtitle = "Status: Good",
                    status = "Good",
                    description = "Your recent sleep patterns have been consistent and restorative, " +
                            "supporting strong recovery and stable energy throughout the day.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFF7C86FF), androidx.compose.ui.graphics.Color(0xFF4F39F6)),
                    iconType = InsightIconType.MOON
                ),
                InsightCard(
                    title = "HRV",
                    subtitle = "Status: Good",
                    status = "Good",
                    description = "Your HRV trends indicate your body is handling stress well and recovering effectively, " +
                            "suggesting you're in a balanced physiological state.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFFFB64B6), androidx.compose.ui.graphics.Color(0xFFE60076)),
                    iconType = InsightIconType.HEART
                ),
                InsightCard(
                    title = "Energy Levels",
                    subtitle = "Status: Good",
                    status = "Good",
                    description = "Your energy has been steady, with a clear window of strong performance " +
                            "during the day that's ideal for important or demanding tasks.",
                    iconGradient = listOf(androidx.compose.ui.graphics.Color(0xFFFDC700), androidx.compose.ui.graphics.Color(0xFFD08700)),
                    iconType = InsightIconType.LIGHTBULB
                )
            )
        }
    }
}


/**
 * This code defines a factory class to correctly initialise the ScoreViewModel with its required dependencies.
 */
class ScoreViewModelFactory(
    private val repository: HealthDataRepository,
    private val healthConnectManager: HealthConnectManager,
    private val userId: String
) : androidx.lifecycle.ViewModelProvider.Factory {
    // This code performs the creation of the view model instance if the correct class is provided
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScoreViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScoreViewModel(repository, healthConnectManager, userId) as T
        }
        // This code throws an exception if an unknown view model class is requested
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
