package com.example.movesmart.models

import androidx.compose.ui.graphics.Color

/**
 * Shared data models used throughout the application to represent 
 * navigation, health metrics, and UI configurations.
 */

// Navigation items for the bottom bar
enum class NavigationItem {
    HOME, SUMMARY, INSIGHTS, LUMI_AI, SETTINGS
}

// Sleep statistics for display
data class SleepData(
    val duration: String,
    val percentageChange: String,
    val isPositive: Boolean,
    val weeklyData: List<Float> // 7 days of sleep hours
)

// Immediate recovery metrics
data class RecoveryMetrics(
    val hrv: Int,
    val restingHR: Int,
    val status: String
)

// Activity Load
data class ActivityLoad(
    val score: Int,
    val status: String,
    val statusColor: Color,
    val weeklyData: List<Int> // 7 days of activity scores
)

// Insight Card
data class InsightCard(
    val title: String,
    val subtitle: String,
    val status: String,
    val description: String,
    val iconGradient: List<Color>,
    val iconType: InsightIconType
)

enum class InsightIconType {
    MOON, HEART, ACTIVITY, LIGHTBULB, TRENDING
}

// Settings Section
data class SettingItem(
    val title: String,
    val subtitle: String,
    val iconGradient: List<Color>,
    val iconType: SettingIconType,
    val hasChevron: Boolean = true
)

enum class SettingIconType {
    USER, SHIELD, BELL, HEALTH, MOON, GLOBE, PALETTE
}

data class SettingsSection(
    val title: String,
    val items: List<SettingItem>
)

// User Profile
data class UserProfile(
    val name: String,
    val email: String
)


/**
 * Write comment here
 */
object SampleData {

    /**
     * Write comment here
     */
    val sleepData = SleepData(
        duration = "7h 32m",
        percentageChange = "+8% vs avg",
        isPositive = true,
        weeklyData = listOf(7.2f, 6.8f, 7.5f, 7.1f, 7.8f, 7.3f, 7.4f)
    )

    val recoveryMetrics = RecoveryMetrics(
        hrv = 58,
        restingHR = 68,
        status = "Fair"
    )

    /**
     * Write comment here
     */
    val activityLoad = ActivityLoad(
        score = 142,
        status = "Moderate",
        statusColor = Color(0xFF155DFC),
        weeklyData = listOf(120, 95, 145, 75, 130, 160, 115)
    )

    val insights = listOf(
        InsightCard(
            title = "Sleep Quality",
            subtitle = "Status: Good",
            status = "Good",
            description = "You've maintained 7 hours of sleep for 5 consecutive nights which is good for recovery and increasing energy levels",
            iconGradient = listOf(Color(0xFF7C86FF), Color(0xFF4F39F6)),
            iconType = InsightIconType.MOON
        ),
        InsightCard(
            title = "Sleep Quality",
            subtitle = "Status: Good",
            status = "Good",
            description = "Your HRV is 12% lower than your baseline meaning your body needs more recovery time so consider doing lighter activities",
            iconGradient = listOf(Color(0xFFFB64B6), Color(0xFFE60076)),
            iconType = InsightIconType.HEART
        ),
        InsightCard(
            title = "Activity Load",
            subtitle = "Status: Good",
            status = "Good",
            description = "Your activity load is in the optimal zone so you're building fitness while allowing adequate recovery",
            iconGradient = listOf(Color(0xFF05DF72), Color(0xFF00A63E)),
            iconType = InsightIconType.ACTIVITY
        ),
        InsightCard(
            title = "Energy Levels",
            subtitle = "Status: Good",
            status = "Good",
            description = "Based on your patterns, you typically have high energy between 10 AM - 2 PM so schedule important tasks in this period",
            iconGradient = listOf(Color(0xFFFDC700), Color(0xFFD08700)),
            iconType = InsightIconType.LIGHTBULB
        ),
        InsightCard(
            title = "Weekly Improvement",
            subtitle = "Status: Good",
            status = "Good",
            description = "Your average daily steps increased by 15% this week compared to last week so keep up the momentum",
            iconGradient = listOf(Color(0xFF51A2FF), Color(0xFF155DFC)),
            iconType = InsightIconType.TRENDING
        )
    )


    /**
     * Write comment here
     */
    val accountSettings = SettingsSection(
        title = "Account",
        items = listOf(
            SettingItem(
                title = "Profile",
                subtitle = "Edit your personal information",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.USER,
                hasChevron = true
            ),
            SettingItem(
                title = "Privacy",
                subtitle = "Manage your data & privacy",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.SHIELD,
                hasChevron = true
            )
        )
    )

    /**
     * Write comment here
     */
    val preferencesSettings = SettingsSection(
        title = "Preferences",
        items = listOf(
            SettingItem(
                title = "Notifications",
                subtitle = "Push notifications & alerts",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.BELL,
                hasChevron = true
            ),
            SettingItem(
                title = "Health Connect",
                subtitle = "Manage data sync",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.HEALTH,
                hasChevron = true
            ),
            SettingItem(
                title = "Dark Mode",
                subtitle = "Toggle dark theme",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.MOON,
                hasChevron = true
            ),
            SettingItem(
                title = "Language",
                subtitle = "English",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.GLOBE,
                hasChevron = true
            ),
            SettingItem(
                title = "Theme",
                subtitle = "Customise app appearance",
                iconGradient = listOf(Color(0xFFDBEAFE), Color(0xFFDCFCE7)),
                iconType = SettingIconType.PALETTE,
                hasChevron = true
            )
        )
    )
}
