package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldCrown
import com.example.ui.theme.LocalStoryAiPalette
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VividPurple

@Composable
fun AtmosphericBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalStoryAiPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgBottom, palette.bgTop)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.neonGlow.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.width * 0.85f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.neonGlow.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                    radius = size.width * 0.7f
                )
            )
        }
        content()
    }
}

@Composable
fun StoryTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalStoryAiPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .testTag("top_bar_back_button")
                    .clip(CircleShape)
                    .background(palette.cardElevated.copy(alpha = 0.75f))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun NeonGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    startColor: Color = VividPurple,
    endColor: Color = NeonPurple,
    height: Dp = 54.dp,
    testTag: String = "neon_button"
) {
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(startColor, endColor))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF33264D), Color(0xFF3F315A)))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = startColor.copy(alpha = 0.6f),
                spotColor = endColor.copy(alpha = 0.6f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(gradient)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color.White else Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = LocalStoryAiPalette.current.neonBorder,
    backgroundColor: Color = LocalStoryAiPalette.current.cardBg.copy(alpha = 0.92f),
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val base = modifier
        .clip(shape)
        .background(backgroundColor)
        .border(1.dp, borderColor.copy(alpha = 0.7f), shape)
    val clickableMod = if (onClick != null) base.clickable(onClick = onClick) else base
    Box(modifier = clickableMod, content = content)
}

@Composable
fun CrownEmblem(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.74f)
            lineTo(w * 0.08f, h * 0.34f)
            lineTo(w * 0.33f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.67f, h * 0.52f)
            lineTo(w * 0.92f, h * 0.34f)
            lineTo(w * 0.86f, h * 0.74f)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(listOf(GoldCrown, GoldAmber))
        )
        drawRoundRect(
            color = GoldCrown,
            topLeft = Offset(w * 0.15f, h * 0.78f),
            size = androidx.compose.ui.geometry.Size(w * 0.70f, h * 0.10f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )
        drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.18f))
        drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(w * 0.09f, h * 0.34f))
        drawCircle(color = Color.White, radius = w * 0.035f, center = Offset(w * 0.91f, h * 0.34f))
    }
}

@Composable
fun PreviewModeNoticeBanner(
    modifier: Modifier = Modifier,
    text: String = "Preview Mode: Live Gemini AI requires Firebase AI Logic. Showing clearly labeled sample Hindi stories & storyboard cards."
) {
    val palette = LocalStoryAiPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.noticeBg.copy(alpha = 0.9f))
            .border(1.dp, palette.noticeText.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = "Preview notice",
            tint = palette.noticeText,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
            color = palette.noticeText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun PulsingAiOrb(modifier: Modifier = Modifier, size: Dp = 170.dp) {
    val palette = LocalStoryAiPalette.current
    val infinite = rememberInfiniteTransition(label = "orb_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_angle"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.neonGlow.copy(alpha = 0.45f), Color.Transparent),
                    center = c,
                    radius = r * pulse
                ),
                radius = r * pulse,
                center = c
            )
            // Orbital ring 1
            drawCircle(
                color = palette.neonGlow.copy(alpha = 0.5f),
                radius = r * 0.72f,
                center = c,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )
            val rad1 = Math.toRadians(rotation.toDouble())
            val dot1 = Offset(
                x = c.x + (r * 0.72f * Math.cos(rad1)).toFloat(),
                y = c.y + (r * 0.72f * Math.sin(rad1)).toFloat()
            )
            drawCircle(color = GoldCrown, radius = 9f, center = dot1)

            val rad2 = Math.toRadians((-rotation * 1.4).toDouble())
            val dot2 = Offset(
                x = c.x + (r * 0.56f * Math.cos(rad2)).toFloat(),
                y = c.y + (r * 0.56f * Math.sin(rad2)).toFloat()
            )
            drawCircle(color = Color.White, radius = 6f, center = dot2)

            // Core glowing AI circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE9D5FF), VividPurple, Color(0xFF3B0764)),
                    center = Offset(c.x - r * 0.12f, c.y - r * 0.12f),
                    radius = r * 0.55f
                ),
                radius = r * 0.44f,
                center = c
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "AI",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "STORY",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun BottomSafeSpacer() {
    Spacer(modifier = Modifier.navigationBarsPadding().height(20.dp))
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format("%.2f MB", mb)
}
