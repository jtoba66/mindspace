package com.mindspace.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindspace.app.data.model.PlanResponse
import com.mindspace.app.ui.components.MindSpaceBackdrop
import com.mindspace.app.ui.components.MindSpaceTabBar
import com.mindspace.app.ui.theme.PrimaryFixedDim
import com.mindspace.app.ui.theme.SecondaryFixedDim
import com.mindspace.app.ui.theme.TertiaryFixedDim
import com.mindspace.app.ui.viewmodel.SessionViewModel

@Composable
fun JourneyScreen(
    viewModel: SessionViewModel,
    onStartReflection: () -> Unit,
    onTabClick: (String) -> Unit = {}
) {
    LaunchedEffect(Unit) {
        viewModel.fetchJourney()
    }

    val sessions = viewModel.journeyState

    Box(modifier = Modifier.fillMaxSize()) {
        MindSpaceBackdrop(
            modifier = Modifier.fillMaxSize(),
            hue = "secondary"
        ) {
            if (sessions.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Your rhythm will appear here after your first session. No hurry.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            fontStyle = FontStyle.Italic
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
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
                            Text(
                                text = "Your Journey",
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
                                text = "Current theme, finding balance. You've been gentler with yourself this week.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 14-day sparkline
                    item {
                        EnergySparkline(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 40.dp)
                        )
                    }

                    // Timeline entries
                    itemsIndexed(sessions) { index, session ->
                        TimelineEntry(
                            session = session,
                            isLast = index == sessions.lastIndex
                        )
                    }
                }
            }
        }

        // Tab bar at bottom
        MindSpaceTabBar(
            activeTab = "journey",
            onTabClick = onTabClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun EnergySparkline(modifier: Modifier = Modifier) {
    // Simplified 14-day energy sparkline
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // Mock data - would come from actual journey data
        val heights = listOf(0.3f, 0.5f, 0.4f, 0.6f, 0.7f, 0.5f, 0.4f, 0.6f, 0.8f, 0.7f, 0.5f, 0.6f, 0.7f, 0.9f)

        heights.forEach { height ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height((height * 60).dp)
                    .background(
                        SecondaryFixedDim.copy(alpha = 0.6f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(
                            topStart = 2.dp,
                            topEnd = 2.dp
                        )
                    )
            )
        }
    }
}

@Composable
private fun TimelineEntry(
    session: PlanResponse,
    isLast: Boolean
) {
    val energyColor = when (session.classification.energy.lowercase()) {
        "low" -> TertiaryFixedDim
        "ready" -> PrimaryFixedDim
        else -> SecondaryFixedDim
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (isLast) 0.dp else 32.dp)
    ) {
        // Timeline rail with bead
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(energyColor, CircleShape)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(60.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                )
            }
        }

        // Entry content
        Column(modifier = Modifier.weight(1f)) {
            // Dateline
            Text(
                text = "Today, 9:30am",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.08.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Energy word (italic)
            Text(
                text = session.classification.energy.lowercase(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Snippet (first item from first section)
            val snippet = session.sections.firstOrNull()?.items?.firstOrNull() ?: session.header
            Text(
                text = snippet,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )
        }
    }
}
