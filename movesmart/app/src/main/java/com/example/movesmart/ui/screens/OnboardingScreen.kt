/*
 * This file implements the Onboarding Screen, which introduces new users to the core features and benefits of the MoveSmart application.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.ui.theme.*

/**
 * This code performs the rendering of the Onboarding Screen, displaying a series of feature cards and a call-to-action button.
 */
@Composable
fun OnboardingScreen(
    onContinueClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // This code defines the main title for the onboarding introduction
            Text(
                text = "How MoveSmart Works",
                fontSize = 30.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // This code provides a short summary of how the app uses Health Connect data
            Text(
                text = "MoveSmart will collect data from Health Connect to provide you with personalised wellness insights",
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // This code renders a feature card explaining the Daily Energy Score
            FeatureCard(
                icon = painterResource(com.example.movesmart.R.drawable.energyscoreicon),
                title = "Daily Energy Score",
                description = "Measures how much energy your body has for the day"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // This code renders a feature card describing the biometric tracking capabilities
            FeatureCard(
                icon = painterResource(com.example.movesmart.R.drawable.metricsicon),
                title = "Track Key Health Metrics",
                description = "This includes metrics such as HRV, Sleep, activity load etc"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // This code renders a feature card introducing the Lumi AI Chatbot assistant
            FeatureCard(
                icon = painterResource(com.example.movesmart.R.drawable.hearticon),
                title = "Lumi AI Chatbot",
                description = "Ask our chatbot, Lumi, for any help or to provide guidance"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // This code defines the "Continue" button with a gradient background to proceed to the next setup step
            Button(
                onClick = onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(10.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2B7FFF),
                                    Color(0xFF00C950)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // This code displays the text for the continue button
                    Text(
                        text = "Continue",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * This code performs the rendering of an individual feature card, including an icon, title, and description.
 */
@Composable
fun FeatureCard(
    icon: Painter,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // This code displays the specific feature icon
            Image(
                painter = icon,
                contentDescription = title,
                modifier = Modifier.size(48.dp)
            )

            // This code displays the feature's title and its detailed description text
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

/**
 * This code provides a preview for the Onboarding Screen for visual testing in the IDE.
 */
@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    MoveSmartTheme {
        OnboardingScreen()
    }
}
