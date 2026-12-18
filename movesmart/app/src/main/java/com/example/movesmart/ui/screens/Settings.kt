/*
 * This file implements the Settings Screen, where users can manage their account details and app preferences.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.components.GradientButton
import com.example.movesmart.components.SectionHeader
import com.example.movesmart.models.SampleData
import com.example.movesmart.models.SettingItem
import com.example.movesmart.models.SettingsSection
import com.example.movesmart.ui.theme.*

/**
 * This code performs the rendering of the Settings Screen, displaying account management options and preference toggles.
 */
@Composable
fun SettingsScreen(
    accountSettings: SettingsSection,
    preferencesSettings: SettingsSection,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // This code defines the top header section of the settings page with a shadow for separation
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .shadow(2.dp),
            color = SurfaceWhite
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // This code displays the "Settings" title and a short descriptive subtitle
                Column {
                    Text(
                        text = "Settings",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Manage your account",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
        
        // This code renders the scrollable list of setting sections and the logout button
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // This code displays the grouping of account-related settings
            SettingsSectionCard(
                section = accountSettings
            )

            // This code displays the grouping of application preference settings
            SettingsSectionCard(
                section = preferencesSettings
            )

            // This code renders the prominent red logout button at the bottom of the list
            GradientButton(
                text = "Logout",
                gradient = GradientRed,
                onClick = onLogout,
                icon = Icons.AutoMirrored.Filled.Logout
            )

            // This code adds bottom padding to ensure the final items are not hidden by the navigation bar
            Spacer(modifier = Modifier.height(85.dp))
        }
    }
}

/**
 * This code performs the rendering of a section card, containing multiple related settings items.
 */
@Composable
fun SettingsSectionCard(
    section: SettingsSection
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // This code displays the header for the specific section (e.g., "Account")
        SectionHeader(text = section.title)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // This code iterates through and renders each individual setting item in the section
                section.items.forEachIndexed { index, item ->
                    SettingItemRow(
                        item = item,
                        // This code determines if a divider should be shown after the current item
                        showDivider = index < (section.items.size - 1)
                    )
                }
            }
        }
    }
}

/**
 * This code performs the rendering of a single row representing an individual setting item.
 */
@Composable
fun SettingItemRow(
    item: SettingItem,
    showDivider: Boolean
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { /* This code would handle clicking on a specific setting */ }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // This code displays the main title for the individual setting item
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }
        }

        // This code conditionally renders a thin horizontal line between setting items
        if (showDivider) {
            HorizontalDivider(
                color = BorderMedium,
                thickness = 1.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
