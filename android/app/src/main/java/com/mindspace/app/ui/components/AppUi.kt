package com.mindspace.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.mindspace.app.ui.theme.Primary
import com.mindspace.app.ui.theme.PrimaryFixed
import com.mindspace.app.ui.theme.SecondaryFixed
import com.mindspace.app.ui.theme.TertiaryFixed

@Composable
fun MindSpaceBackdrop(
    modifier: Modifier = Modifier,
    hue: String = "primary",
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backdrop")
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(9000), RepeatMode.Reverse),
        label = "orb1"
    )
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(11000), RepeatMode.Reverse),
        label = "orb2"
    )

    val isDarkMode = MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Color mapping based on hue and theme
    val primaryOrbColor = if (isDarkMode) Color(0xFF3E1A36) else PrimaryFixed
    val secondaryOrbColor = if (isDarkMode) Color(0xFF2E1E44) else SecondaryFixed
    val tertiaryOrbColor = if (isDarkMode) Color(0xFF0D2E3F) else TertiaryFixed

    val mainOrbColor = when (hue) {
        "secondary" -> secondaryOrbColor
        "tertiary" -> tertiaryOrbColor
        else -> primaryOrbColor
    }

    val distantOrbColor = if (isDarkMode) Color(0xFF0A2338) else TertiaryFixed

    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Main distant wash - larger, more blurred effect
        DecorativeOrb(
            color = mainOrbColor,
            size = 460.dp,
            alpha = if (isDarkMode) 0.45f else 0.26f,
            alignment = Alignment.TopStart,
            offsetX = 100.dp,
            offsetY = 250.dp,
            scale = scale1
        )
        // Secondary very distant orb
        DecorativeOrb(
            color = distantOrbColor,
            size = 320.dp,
            alpha = if (isDarkMode) 0.35f else 0.14f,
            alignment = Alignment.TopEnd,
            offsetX = 60.dp,
            offsetY = (-40).dp,
            scale = scale2
        )
        content()
    }
}

@Composable
fun MindSpaceSectionHeader(
    title: String,
    tint: Color,
    symbol: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            ),
            color = tint
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MindSpaceQuotePanel(
    quote: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Primary.copy(alpha = 0.95f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.82f)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            DecorativeOrb(
                color = Color.White,
                size = 96.dp,
                alpha = 0.12f,
                alignment = Alignment.TopEnd,
                offsetX = 18.dp,
                offsetY = (-18).dp
            )
            DecorativeOrb(
                color = Color.White,
                size = 120.dp,
                alpha = 0.08f,
                alignment = Alignment.BottomStart,
                offsetX = (-26).dp,
                offsetY = 30.dp
            )
            Text(
                text = "\"$quote\"",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    lineHeight = 26.sp
                ),
                color = Color.White
            )
        }
    }
}

@Composable
fun MiniAvatarStack(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-10).dp)
    ) {
        listOf(
            Primary to "J",
            MaterialTheme.colorScheme.secondary to "M",
            MaterialTheme.colorScheme.tertiary to "A"
        ).forEach { (color, label) ->
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .border(2.dp, Color.White, CircleShape)
                    .background(color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun mindSpaceCardColor(
    lightAlpha: Float = 0.92f,
    darkAlpha: Float = 0.92f
): Color {
    val isDarkMode = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDarkMode) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = darkAlpha)
    } else {
        Color.White.copy(alpha = lightAlpha)
    }
}

@Composable
fun mindSpaceCardBorderColor(
    lightAlpha: Float = 0.4f,
    darkAlpha: Float = 0.82f
): Color {
    val isDarkMode = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (isDarkMode) darkAlpha else lightAlpha
    )
}

@Composable
private fun BoxScope.DecorativeOrb(
    color: Color,
    size: Dp,
    alpha: Float,
    alignment: Alignment,
    offsetX: Dp,
    offsetY: Dp,
    scale: Float = 1f
) {
    Box(
        modifier = Modifier
            .align(alignment)
            .offset(x = offsetX, y = offsetY)
            .size(size)
            .scale(scale)
            .alpha(alpha)
            .background(color, CircleShape)
    )
}

@Composable
fun MindSpaceTabBar(
    activeTab: String = "dump",
    onTabClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDarkMode = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Surface(
        modifier = modifier
            .padding(horizontal = 14.dp, vertical = 18.dp)
            .size(width = 380.dp, height = 62.dp),
        shape = CircleShape,
        color = if (isDarkMode) {
            Color(0xFF1F1822).copy(alpha = 0.75f)
        } else {
            Color.White.copy(alpha = 0.86f)
        },
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isDarkMode) {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            }
        ),
        shadowElevation = if (isDarkMode) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TabItem("dump", "Dump", activeTab == "dump") { onTabClick("dump") }
            TabItem("plan", "Plan", activeTab == "plan") { onTabClick("plan") }
            TabItem("journey", "Journey", activeTab == "journey") { onTabClick("journey") }
            TabItem("you", "You", activeTab == "you") { onTabClick("you") }
        }
    }
}

@Composable
private fun TabItem(
    id: String,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(6.dp)
    ) {
        // Simple icon placeholder (would be replaced with actual icons)
        Box(
            modifier = Modifier.size(22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when (id) {
                    "dump" -> "↓"
                    "plan" -> "≡"
                    "journey" -> "∼"
                    "you" -> "◯"
                    else -> "·"
                },
                fontSize = 18.sp,
                color = if (isActive) Primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 0.12.sp,
                fontWeight = FontWeight.Medium
            ),
            color = if (isActive) Primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )

        // Active dot indicator
        if (isActive) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(Primary, CircleShape)
            )
        } else {
            Box(modifier = Modifier.size(5.dp))
        }
    }
}

fun Modifier.squishyClick(
    interactionSource: MutableInteractionSource? = null,
    onClick: () -> Unit
): Modifier = composed {
    val actualInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by actualInteractionSource.collectIsPressedAsState()
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = 0.6f, // A bit of bounce but settles softly
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "squishyScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = actualInteractionSource,
            indication = null, // Disable default ripple for a cleaner squish feel
            onClick = {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
}
