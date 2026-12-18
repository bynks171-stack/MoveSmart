/*
 * This file implements the Health Connect Permission Screen, which explains why the app needs access to health data and facilitates the permission request process.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.ui.theme.*

/**
 * This code performs the rendering of the Health Connect permission request screen, guiding the user through the data access setup.
 */
@Preview(showBackground = true)
@Composable
fun HealthConnectPermissionScreen(
    onAllowClick: () -> Unit = {},
    onSkipClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // This code displays the main title for the permission request
            Text(
                text = "Access Health Connect",
                fontSize = 30.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // This code provides a brief explanation of why MoveSmart requires these specific permissions
            Text(
                text = "MoveSmart requires your permission to read your health data and provide personalised insights",
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // This code renders a card highlighting the application's commitment to user privacy
            PrivacyCard()

            Spacer(modifier = Modifier.height(16.dp))

            // This code renders a card listing the specific types of data that the application will access
            AccessCard()

            Spacer(modifier = Modifier.height(32.dp))

            // This code defines the primary button used to trigger the system's permission request dialogue
            Button(
                onClick = onAllowClick,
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
                    // This code displays the text label for the allow access button
                    Text(
                        text = "Allow access to Health Connect",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // This code provides an option for the user to skip the permission setup for now
            TextButton(
                onClick = onSkipClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    text = "Skip for now",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }

            // This code adds extra space at the bottom to ensure the layout remains balanced
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * This code performs the rendering of the Privacy Card, which outlines the data protection principles for the application.
 */
@Composable
fun PrivacyCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // This code displays the title for the privacy section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Your privacy matters",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // This code lists individual privacy promises made by the application to the user
            PrivacyItem("- Your health data stays on your device")
            Spacer(modifier = Modifier.height(12.dp))
            PrivacyItem("- We never share your data with third parties")
            Spacer(modifier = Modifier.height(12.dp))
            PrivacyItem("- You can revoke access at any time")
            Spacer(modifier = Modifier.height(12.dp))
            PrivacyItem("- All data is encrypted and secure")
        }
    }
}

/**
 * This code defines a single privacy-related bullet point for the privacy card.
 */
@Composable
fun PrivacyItem(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // This code renders the text describing a specific privacy policy
        Text(
            text = text,
            fontSize = 14.sp,
            color = TextSecondary
        )
    }
}

/**
 * This code performs the rendering of the Access Card, identifying the health metrics that will be synchronised.
 */
@Composable
fun AccessCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // This code displays the header for the list of accessed data types
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "We'll access",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // This code lists the specific health metrics requested from the Health Connect system
            AccessItem("- Sleep duration and quality")
            Spacer(modifier = Modifier.height(8.dp))
            AccessItem("- Heart rate and HRV")
            Spacer(modifier = Modifier.height(8.dp))
            AccessItem("- Daily step count")
            Spacer(modifier = Modifier.height(8.dp))
            AccessItem("- Activity and exercise sessions")
            Spacer(modifier = Modifier.height(8.dp))
            AccessItem("- Training load metrics")
        }
    }
}

/**
 * This code defines a single item in the data access list, identifying one type of health metric.
 */
@Composable
fun AccessItem(text: String) {
    // This code renders the text for a specific health data permission request
    Text(
        text = text,
        fontSize = 14.sp,
        color = TextSecondary
    )
}
