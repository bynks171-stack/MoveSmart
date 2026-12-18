/*
 * This file implements the Home Screen, which serves as the primary dashboard for users to view their daily energy score and key health metrics.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.components.MetricCard
import com.example.movesmart.scoring.ScoreViewModel
import com.example.movesmart.R
import com.example.movesmart.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * This code performs the rendering of the home dashboard, combining the score card and metrics grid into a scrollable column.
 */
@Composable
fun HomeScreen(viewModel: ScoreViewModel) {
    // This code observes the current state of energy scores, user profile, and activity from the view model
    val energyScore by viewModel.energyScore.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val latestActivity by viewModel.latestActivity.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // This code displays the header with the user's name and the synchronisation button
        HomeHeader(
            displayName = userProfile?.displayName ?: "User",
            onSyncClick = { viewModel.syncHealthData() },
            isSyncing = isLoading
        )

        Spacer(modifier = Modifier.height(16.dp))

        // This code renders the large card showing today's calculated energy score
        EnergyScoreCard(
            score = energyScore?.totalScore ?: 0,
            level = energyScore?.level?.replaceFirstChar { it.uppercase() } ?: "Good"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // This code displays a grid of core health metrics like steps, sleep, and heart rate
        HealthMetricsGrid(
            steps = latestActivity?.steps ?: 0,
            sleepDuration = energyScore?.sleepScore?.duration ?: 0.0,
            restingHr = energyScore?.recoveryScore?.restingHR ?: 0,
            hrv = energyScore?.recoveryScore?.hrv ?: 0
        )

        // This code provides extra space at the bottom to ensure all content is accessible above the navigation bar
        Spacer(modifier = Modifier.height(100.dp))
    }
}

/**
 * This code defines the top header section, which includes a welcome message and a data refresh trigger.
 */
@Composable
fun HomeHeader(
    displayName: String,
    onSyncClick: () -> Unit,
    isSyncing: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            // This code shows a loading state or a personalised welcome message based on the sync status
            val welcomeText = if (displayName == "User" && isSyncing) "Loading..." else "Welcome $displayName"
            Text(
                text = welcomeText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                // This code retrieves and formats the current date for the dashboard
                val currentDate = remember { 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.getDefault()))
                }
                Text(
                    text = currentDate,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // This code shows a progress indicator while syncing or a refresh button when idle
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = PrimaryBlue
                    )
                } else {
                    IconButton(
                        onClick = onSyncClick,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // This code displays the application's logo in the top right corner
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "app logo",
            modifier = Modifier.size(40.dp)
        )
    }
}

/**
 * This code performs the rendering of the Energy Score Card, using a gradient to highlight the user's daily status.
 */
@Composable
fun EnergyScoreCard(score: Int, level: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 24.dp)
            .shadow(12.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = Brush.linearGradient(listOf(Color(0xFF2B7FFF), Color(0xFF00C950))))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.Center
            ) {
                // This code displays the label for the daily energy score
                Text(
                    text = "Today's Energy Score",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // This code shows the large numerical score and the total possible value
                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "$score",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "/100",
                        fontSize = 24.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp, start = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // This code displays the condition level associated with the score
                Text(
                    text = "Condition: $level",
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * This code performs the layout of the health metrics grid, organising individual metric cards into rows.
 */
@Composable
fun HealthMetricsGrid(
    steps: Int,
    sleepDuration: Double,
    restingHr: Int,
    hrv: Int
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp)
    ) {
        // This code displays the first row of metrics, focusing on steps and sleep
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HomeMetricCard(
                icon = Icons.AutoMirrored.Filled.DirectionsRun,
                title = "Steps",
                value = String.format(Locale.getDefault(), "%,d", steps),
                subtitle = "/10,000",
                gradientColors = GradientBlueLight,
                modifier = Modifier.weight(1f)
            )
            // This code performs a conversion from sleep duration hours into a formatted string
            val hours = sleepDuration.toInt()
            val minutes = ((sleepDuration - hours) * 60).toInt()
            HomeMetricCard(
                icon = Icons.Default.Nightlight,
                title = "Sleep",
                value = "${hours}h ${minutes}m",
                subtitle = "Good",
                gradientColors = GradientPurple,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // This code displays the second row of metrics, focusing on heart rate and HRV
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HomeMetricCard(
                icon = Icons.Default.Favorite,
                title = "Heart Rate",
                value = "$restingHr bpm",
                subtitle = "Resting",
                gradientColors = GradientPink,
                modifier = Modifier.weight(1f)
            )
            HomeMetricCard(
                icon = Icons.Default.MonitorHeart,
                title = "HRV",
                value = "$hrv ms",
                subtitle = "Normal",
                gradientColors = GradientGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * This code defines an individual metric card used within the home screen grid.
 */
@Composable
fun HomeMetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    MetricCard(modifier = modifier.height(160.dp)) {
        // This code renders the icon with a specific gradient background
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    brush = Brush.linearGradient(colors = gradientColors),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // This code displays the title of the metric
        Text(
            text = title,
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(6.dp))

        // This code displays the current value of the metric
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )

        // This code displays a secondary subtitle or target for the metric
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = TextTertiary
        )
    }
}
