package com.example.movesmart.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*

/**
 * The main entry point for the Wear OS (watch) application.
 * It provides a glanceable view of health metrics like Energy Score and Wellness Level.
 */
class WearMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearApp()
        }
    }
}

/**
 * The main Wear OS application layout.
 * Tapping anywhere on the screen toggles between the Energy Score and Wellness Level pages.
 */
@Composable
fun WearApp() {
    var showWellness by remember { mutableStateOf(false) }

    Scaffold(
        timeText = { TimeText() },
        modifier = Modifier.fillMaxSize().clickable { showWellness = !showWellness }
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!showWellness) {
                    EnergyPage(score = 82)
                } else {
                    WellnessPage(level = "Good")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shared Bottom Metrics
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsRun, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.LightGray)
                        Text("8,542", fontSize = 10.sp, color = Color.White)
                    }
                    Text("|", color = Color.Gray, fontSize = 10.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Nightlight, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.LightGray)
                        Text("7h 32m", fontSize = 10.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("Tap to flip", fontSize = 8.sp, color = Color.Gray)
            }
        }
    }
}

/**
 * Page displaying the daily Energy Score with a circular progress indicator.
 */
@Composable
fun EnergyPage(score: Int) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
        CircularProgressIndicator(
            progress = score / 100f,
            modifier = Modifier.fillMaxSize(),
            startAngle = 295f,
            endAngle = 245f,
            indicatorColor = Color(0xFF155DFC),
            trackColor = Color.DarkGray,
            strokeWidth = 4.dp
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFF155DFC), modifier = Modifier.size(20.dp))
            Text("$score", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Energy", fontSize = 12.sp, color = Color.LightGray)
        }
    }
}

/**
 * Page displaying the current Wellness Level with a pill-shaped heart icon.
 */
@Composable
fun WellnessPage(level: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 80.dp, height = 50.dp)
                .background(Color(0xFF00C950), shape = CircleShape), // Pill shape
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(level, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Wellness Level", fontSize = 12.sp, color = Color.LightGray)
    }
}