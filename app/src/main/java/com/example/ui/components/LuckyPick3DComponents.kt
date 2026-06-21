package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

/**
 * A highly tactile 3D Button.
 * It has a base color "3D ledge" beneath it. When pressed, the button physically 
 * translates downwards, simulating a real spring mechanical keycap or bumper button.
 */
@Composable
fun ThreeDButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    baseColor: Color = BluePrimaryDark,
    topColor: Color = BluePrimary,
    glowColor: Color = AccentCyan,
    cornerRadius: Dp = 16.dp,
    bevelHeight: Dp = 6.dp,
    testTagStr: String = "",
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Smooth spring translation downward when pressed
    val translationY by animateDpAsState(
        targetValue = if (isPressed && enabled) bevelHeight else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "Button3DPress"
    )

    val view = LocalView.current

    Box(
        modifier = modifier
            .then(if (testTagStr.isNotEmpty()) Modifier.testTag(testTagStr) else Modifier)
            .padding(bottom = bevelHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    try {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                    } catch (e: Exception) {
                        // ignore
                    }
                    onClick()
                }
            )
    ) {
        // 1. The 3D Ledge Underneath
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = bevelHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(baseColor, baseColor.copy(alpha = 0.85f))
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
        )

        // 2. The Floating Front Plate (Gradient filled, glossy border, neon edge)
        Box(
            modifier = Modifier
                .offset(y = translationY)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (enabled) {
                            listOf(topColor, topColor.copy(alpha = 0.9f))
                        } else {
                            listOf(Color.Gray.copy(alpha = 0.5f), Color.DarkGray.copy(alpha = 0.5f))
                        }
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.5f),
                            glowColor.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .drawBehind {
                    // Glossy Specular Light Highlight on the top curve
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.3f
                        ),
                        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                    )
                }
                .padding(vertical = 14.dp, horizontal = 24.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

/**
 * A highly premium 3D Card utilizing beautiful gradients, smooth stacked shadows, 
 * glass reflections, and volumetric double-borders to produce deep material pop.
 */
@Composable
fun ThreeDCard(
    modifier: Modifier = Modifier,
    glowColor: Color = BluePrimary.copy(alpha = 0.15f),
    cornerRadius: Dp = 24.dp,
    useRadialGloss: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()

    Card(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = if (isDark) Color.Black else BluePrimary.copy(alpha = 0.35f),
                spotColor = if (isDark) AccentCyan.copy(alpha = 0.6f) else BluePrimary.copy(alpha = 0.5f)
            ),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) DarkSurface else IceWhite
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(DarkSurface, DarkSurface.copy(alpha = 0.95f))
                        } else {
                            listOf(Color.White, IceWhite)
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(Color.White.copy(alpha = 0.15f), DarkCardBorder, Color.White.copy(alpha = 0.05f))
                        } else {
                            listOf(Color.White, BluePrimary.copy(alpha = 0.2f), Color.White.copy(alpha = 0.4f))
                        }
                    ),
                    shape = RoundedCornerShape(cornerRadius)
                )
                .drawBehind {
                    if (useRadialGloss) {
                        // Drawing glossy radial reflection on top-left to establish depth
                        drawArc(
                            color = Color.White.copy(alpha = if (isDark) 0.04f else 0.4f),
                            startAngle = 180f,
                            sweepAngle = 90f,
                            useCenter = false,
                            topLeft = Offset(-50f, -50f),
                            size = Size(size.width * 0.4f, size.width * 0.4f),
                            style = Stroke(width = 25f)
                        )
                    }
                }
                .padding(20.dp),
            content = content
        )
    }
}

/**
 * Realistic Glassmorphism container. It provides a frosted-glass 
 * look with high transparency and neon border flares, looking gorgeous over gradients.
 */
@Composable
fun GlassyCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) GlassOverlayDark else GlassOverlayLight

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.25f else 0.7f),
                        AccentCyan.copy(alpha = if (isDark) 0.3f else 0.2f),
                        Color.White.copy(alpha = if (isDark) 0.05f else 0.3f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1000f)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(cornerRadius),
                clip = false
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            content = content
        )
    }
}

/**
 * A circular 3D glass Orb designed to frame symbols and icons in an ultra-premium aesthetic.
 * Simulates a shiny 3D bubble or pill with specular reflections.
 */
@Composable
fun ThreeDIconContainer(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    themeColor: Color = BluePrimary,
    glowColor: Color = AccentCyan,
    size: Dp = 56.dp
) {
    val isDark = isSystemInDarkTheme()
    
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(50),
                ambientColor = themeColor.copy(alpha = 0.5f),
                spotColor = glowColor
            )
            .background(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(themeColor.copy(alpha = 0.8f), DarkSurface)
                    } else {
                        listOf(themeColor.copy(alpha = 0.15f), themeColor.copy(alpha = 0.03f))
                    },
                    radius = 120f
                ),
                shape = RoundedCornerShape(50)
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.6f),
                        themeColor.copy(alpha = 0.3f),
                        glowColor.copy(alpha = 0.8f)
                    )
                ),
                shape = RoundedCornerShape(50)
            )
            .drawBehind {
                // Shiny specular dot highlight on top-left of the orb
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = size.toPx() * 0.08f,
                    center = Offset(size.toPx() * 0.3f, size.toPx() * 0.3f)
                )
                // Bottom reflective ring
                drawCircle(
                    color = glowColor.copy(alpha = 0.15f),
                    radius = size.toPx() * 0.42f,
                    center = Offset(size.toPx() * 0.5f, size.toPx() * 0.5f),
                    style = Stroke(width = 4f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isDark) AccentCyan else themeColor,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}
