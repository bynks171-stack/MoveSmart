package com.example.movesmart.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.models.NavigationItem
import com.example.movesmart.ui.theme.*

/**
 * This file contains the design UI components used across multiple
 * screens such as the navigation bar and follows the app's design system
 * to maintains visual consistency
 */

@Composable
fun BottomNavigationBar(
    selectedItem: NavigationItem,
    onItemSelected: (NavigationItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(65.dp)
            .shadow(8.dp),
        color = SurfaceWhite,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 1.dp)
                .border(width = 1.dp, color = BorderLight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationBarItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = selectedItem == NavigationItem.HOME,
                onClick = { onItemSelected(NavigationItem.HOME) }
            )
            NavigationBarItem(
                icon = Icons.Default.BarChart,
                label = "Summary",
                isSelected = selectedItem == NavigationItem.SUMMARY,
                onClick = { onItemSelected(NavigationItem.SUMMARY) }
            )
            NavigationBarItem(
                icon = Icons.Default.Lightbulb,
                label = "Insights",
                isSelected = selectedItem == NavigationItem.INSIGHTS,
                onClick = { onItemSelected(NavigationItem.INSIGHTS) }
            )
            NavigationBarItem(
                icon = Icons.Default.ChatBubble,
                label = "Lumi AI",
                isSelected = selectedItem == NavigationItem.LUMI_AI,
                onClick = { onItemSelected(NavigationItem.LUMI_AI) }
            )
            NavigationBarItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = selectedItem == NavigationItem.SETTINGS,
                onClick = { onItemSelected(NavigationItem.SETTINGS) }
            )
        }
    }
}

/**
 * This code renders an individual item in the bottom navigation bar, showing an icon and a label.
 */
@Composable
fun NavigationBarItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = if (isSelected) PrimaryBlue else TextTertiary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) PrimaryBlue else TextTertiary
        )
    }
}

/**
 * This code creates a standardized card container for metrics with consistent shadow and styling.
 */
@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            content = content
        )
    }
}

/**
 * Write comment here
 */
@Composable
fun MetricHeader(
    icon: ImageVector,
    iconGradient: List<Color>,
    title: String,
    subtitle: String,
    value: String,
    valueSubtext: String? = null,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with gradient background
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(iconGradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (iconGradient[0].luminance() > 0.5f) TextPrimary else Color.White
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = value,
                fontSize = 24.sp,
                color = valueColor
            )
            valueSubtext?.let {
                Text(
                    text = it,
                    fontSize = 12.sp,
                    color = valueColor
                )
            }
        }
    }
}

/**
 * Write comment here
 */
@Composable
fun GradientButton(
    text: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(8.dp, RoundedCornerShape(15.dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(15.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                icon?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                }
                Text(
                    text = text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}


/**
 * Write comment here
 */
@Composable
fun CustomSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(48.dp)
            .height(28.dp)
            .clip(CircleShape)
            .then(
                if (checked) {
                    Modifier.background(Brush.linearGradient(listOf(Color(0xFF2B7FFF), Color(0xFF00C950))))
                } else {
                    Modifier.background(ToggleInactive)
                }
            )
            .clickable { onCheckedChange(!checked) }
            .padding(4.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
                .shadow(4.dp, CircleShape)
        )
    }
}

/**
 * This code creates a text header used to separate different sections of the app, like "Account" or "Preferences".
 */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
    }
}
