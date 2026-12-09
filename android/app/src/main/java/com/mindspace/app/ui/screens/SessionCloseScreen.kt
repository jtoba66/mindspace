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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindspace.app.ui.components.MindSpaceBackdrop
import com.mindspace.app.ui.components.squishyClick
import com.mindspace.app.ui.theme.PrimaryFixedDim

@Composable
fun SessionCloseScreen(
    onBackToHome: () -> Unit,
    onViewSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    MindSpaceBackdrop(
        modifier = modifier.fillMaxSize(),
        hue = "primary"
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.4f))

            // Main acknowledgment
            Text(
                text = "That's the one thing. The rest can wait.",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.56).sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.85f)
            )

            Spacer(modifier = Modifier.height(56.dp))

            // 7-day rhythm strip
            RhythmStrip(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(80.dp)
            )

            Spacer(modifier = Modifier.weight(0.4f))

            // Actions
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Primary action
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 6.dp,
                    modifier = Modifier.squishyClick(onClick = onBackToHome)
                ) {
                    Text(
                        text = "Back to home",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                    )
                }

                // Secondary link
                Text(
                    text = "See the full session",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier
                        .squishyClick(onClick = onViewSession)
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun RhythmStrip(modifier: Modifier = Modifier) {
    // Simplified 7-day rhythm strip
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // Mock data - last 7 days, today has pink bar
        val heights = listOf(0.4f, 0.3f, 0.5f, 0.6f, 0.4f, 0.5f, 0.8f)
        val isToday = listOf(false, false, false, false, false, false, true)

        heights.forEachIndexed { index, height ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height((height * 100).dp)
                    .background(
                        color = if (isToday[index]) {
                            PrimaryFixedDim
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        },
                        shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                    )
            )
        }
    }
}
