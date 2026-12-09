package com.mindspace.app.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindspace.app.data.model.PlanSection
import com.mindspace.app.ui.components.MindSpaceBackdrop
import com.mindspace.app.ui.components.MindSpaceQuotePanel
import com.mindspace.app.ui.components.MindSpaceTabBar
import com.mindspace.app.ui.theme.PrimaryFixedDim
import com.mindspace.app.ui.theme.SecondaryFixedDim
import com.mindspace.app.ui.theme.TertiaryFixedDim
import com.mindspace.app.ui.viewmodel.SessionUiState

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DashboardScreen(
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    uiState: SessionUiState,
    onStartReflection: () -> Unit,
    onAnchorClick: (String, List<String>) -> Unit = { _, _ -> },
    onTabClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (uiState !is SessionUiState.Success) {
        // Show empty state or loading
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Start a reflection to see your dashboard",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val plan = uiState.response
    val energy = plan.classification.energy.lowercase()

    // Determine accent color and copy based on energy
    val accentColor = when (energy) {
        "low" -> TertiaryFixedDim
        "ready" -> PrimaryFixedDim
        else -> PrimaryFixedDim // steady default
    }

    val headerText = when (energy) {
        "low" -> "Just one thing, gently."
        "ready" -> plan.header
        else -> plan.header
    }

    val backdropHue = when (energy) {
        "low" -> "tertiary"
        else -> "primary"
    }

    Box(modifier = modifier.fillMaxSize()) {
        MindSpaceBackdrop(
            modifier = Modifier.fillMaxSize(),
            hue = backdropHue
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    top = 32.dp,
                    bottom = 140.dp
                )
            ) {
                // Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 32.dp)
                    ) {
                        // Session metadata kicker
                        Text(
                            text = buildAnnotatedString {
                                // Get current day and time for display
                                val now = java.time.LocalDateTime.now()
                                val dayName = now.dayOfWeek.getDisplayName(
                                    java.time.format.TextStyle.FULL,
                                    java.util.Locale.getDefault()
                                )
                                append(dayName.uppercase())
                                append(" · ")
                                append("SESSION")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.18.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "Clarity Dashboard",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 32.sp,
                                lineHeight = 38.sp,
                                letterSpacing = (-0.64).sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = headerText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sections as document
                itemsIndexed(plan.sections) { index, section ->
                    when (index) {
                        0 -> AnchorSection(
                            section = section,
                            accentColor = accentColor,
                            onClick = { anchor ->
                                val gentleSteps = plan.sections.getOrNull(1)?.items ?: emptyList()
                                onAnchorClick(anchor, gentleSteps)
                            }
                        )
                        1 -> GentleSection(
                            section = section,
                            accentColor = accentColor,
                            maxItems = if (energy == "low") 1 else 3
                        )
                        else -> RestSection(section)
                    }
                }

                // Quote panel
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                    MindSpaceQuotePanel(
                        quote = plan.closing,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Tab bar at bottom
        MindSpaceTabBar(
            activeTab = "plan",
            onTabClick = onTabClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun AnchorSection(
    section: PlanSection,
    accentColor: Color = PrimaryFixedDim,
    onClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        // Kicker
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            Text(
                text = "ANCHOR · 01",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.outline
            )
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )

        // Items
        section.items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick(item) }
                    .padding(vertical = 18.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Colored dot
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(6.dp)
                        .background(accentColor, CircleShape)
                )

                // Item text
                Text(
                    text = item,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.005).sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            if (index < section.items.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                )
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun GentleSection(
    section: PlanSection,
    accentColor: Color = SecondaryFixedDim,
    maxItems: Int = 3
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        // Kicker
        Text(
            text = "GENTLE · 5 MIN EACH",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 0.14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )

        // Items (limited by maxItems for low energy)
        section.items.take(maxItems).forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Colored dot
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(5.dp)
                        .background(accentColor, CircleShape)
                )

                // Item text
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            lineHeight = 21.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "5 minutes.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            if (index < section.items.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                )
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun RestSection(section: PlanSection) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Kicker
        Text(
            text = "REST · NOT TODAY",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 0.14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )

        // Items
        section.items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Colored dot
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(4.dp)
                        .background(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            CircleShape
                        )
                )

                // Item text
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.weight(1f)
                )
            }

            if (index < section.items.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)
                )
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}
