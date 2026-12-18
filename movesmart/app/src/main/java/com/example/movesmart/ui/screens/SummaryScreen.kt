/*
 * This file implements the Summary Screen, providing a detailed visual breakdown of the user's health metrics over the past week.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.components.MetricCard
import com.example.movesmart.components.MetricHeader
import com.example.movesmart.ui.theme.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.example.movesmart.models.SampleData

/**
 * This code performs the rendering of the summary dashboard, displaying various health cards in a scrollable view.
 */
@Composable
fun SummaryScreen(
    modifier: Modifier = Modifier,
) {
    // This code retrieves and formats the current date to display in the header
    val currentDate = java.time.LocalDate.now().format(
        java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"),
    )
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // This code defines the top header section with the screen title and the current date
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Text(
                text = currentDate,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        
        // This code renders the main content area, including cards for sleep, recovery, and activity trends
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // This code displays a summary of sleep quality over the last week
            SleepQualityCard()
            
            // This code displays the current recovery status based on heart metrics
            RecoveryStatusCard()
            
            // This code visualises the activity load trends for the user
            ActivityLoadCard()
            
            // This code adds bottom padding to ensure content is visible above the bottom navigation bar
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

/**
 * This code performs the rendering of a sleep quality summary card, including a weekly trend chart.
 */
@Composable
fun SleepQualityCard() {
    MetricCard {
        // This code renders the header for the sleep card with an appropriate icon and primary value
        MetricHeader(
            icon = Icons.Default.NightlightRound,
            iconGradient = BgGradientPurple,
            title = "Sleep Quality",
            subtitle = "Last 7 days",
            value = "7h 32m",
            valueSubtext = "Good",
            valueColor = StatusGood
        )

        Spacer(modifier = Modifier.height(12.dp))

        // This code renders a line chart representing sleep duration for the past seven days
        SleepLineChart(data = SampleData.sleepData.weeklyData)
    }
}

/**
 * This code defines a line chart component used to visualise sleep duration trends.
 */
@Composable
fun SleepLineChart(data: List<Float>) {
    // This code defines the day labels for the horizontal axis
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Transparent)
        ) {
            // This code renders the individual data points as vertical bars representing duration
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                data.forEach { value ->
                    // This code calculates the relative height of each bar based on the sleep value
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight((value / 10f).coerceIn(0.05f, 1f))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(Brush.verticalGradient(listOf(ChartLineLight, ChartLine)))
                    )
                }
            }
        }

        // This code renders the day labels along the bottom of the chart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { day ->
                Text(
                    text = day,
                    fontSize = 11.sp,
                    color = ChartAxis
                )
            }
        }
    }
}

/**
 * This code performs the rendering of a recovery status card, showing key biometrics like HRV and Resting HR.
 */
@Composable
fun RecoveryStatusCard() {
    MetricCard {
        // This code defines the header for the recovery status section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // This code renders a heart icon within a themed gradient box
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(BgGradientPink)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color(0xFFE60076)
                )
            }

            // This code displays the title and subtitle describing the recovery analysis
            Column {
                Text(
                    text = "Recovery Status",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = "Based on HRV & heart rate",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // This code renders a row of individual recovery metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // This code shows the current heart rate variability (HRV) measurement
            RecoveryMetricItem(
                value = "58 ms",
                label = "HRV"
            )
            // This code shows the user's current resting heart rate
            RecoveryMetricItem(
                value = "62",
                label = "Resting HR"
            )
            // This code shows the overall trend of the user's recovery metrics
            RecoveryMetricItem(
                value = "Stable",
                label = "Trend"
            )
        }
    }
}

/**
 * This code defines a single metric item used within the recovery status summary.
 */
@Composable
fun RecoveryMetricItem(value: String, label: String) {
    Column(
        modifier = Modifier.width(87.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // This code displays the primary value of the metric
        Text(
            text = value,
            fontSize = 20.sp,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        // This code displays the label for the metric below the value
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextSecondary
        )
    }
}

/**
 * This code performs the rendering of an activity load card, providing a visual of the week's movement.
 */
@Composable
fun ActivityLoadCard() {
    MetricCard {
        // This code renders the header for the activity card with a running icon and the week's summary value
        MetricHeader(
            icon = Icons.AutoMirrored.Filled.DirectionsRun,
            iconGradient = BgGradientGreen,
            title = "Activity Load",
            subtitle = "Last 7 days",
            value = "142",
            valueSubtext = "Optimal",
            valueColor = StatusGood
        )

        Spacer(modifier = Modifier.height(12.dp))

        // This code renders a bar chart representing activity levels for each day of the past week
        ActivityBarChart(data = SampleData.activityLoad.weeklyData)
    }
}

/**
 * This code defines a bar chart component used to visualise daily activity load trends.
 */
@Composable
fun ActivityBarChart(data: List<Int>) {
    // This code defines the day labels for the horizontal axis of the activity chart
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        // This code renders a series of bars representing the activity load for each day
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEach { value ->
                // This code calculates the height of each bar relative to the maximum expected activity load
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .fillMaxHeight((value / 200f).coerceIn(0.1f, 1f))
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .background(ChartBarGreen)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // This code renders the day labels along the bottom of the activity bar chart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { day ->
                Text(
                    text = day,
                    fontSize = 11.sp,
                    color = ChartAxis,
                    modifier = Modifier.width(28.dp)
                )
            }
        }
    }
}

/**
 * This code provides a preview for the Summary screen within the Android Studio layout editor.
 */
@Preview(showBackground = true)
@Composable
fun SummaryScreenPreview() {
    MoveSmartTheme {
        SummaryScreen()
    }
}
