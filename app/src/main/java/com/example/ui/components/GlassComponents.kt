package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanBright
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassFill
import com.example.ui.theme.GreenGlassBg
import com.example.ui.theme.GreenGlassBorder
import com.example.ui.theme.GreenGlassCardFill
import com.example.ui.theme.GreenGlassDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBright
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnLight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AmbientMidnightBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "bg_pulse").animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_alpha"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A1D3D), MidnightDeep, MidnightBg)
                )
            )
            .drawBehind {
                // Top-left cyan liquid orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricCyan.copy(alpha = 0.24f * pulse), Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.06f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.2f, size.height * 0.06f)
                )
                // Right violet ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricViolet.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.34f),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.92f, size.height * 0.34f)
                )
                // Bottom electric blue glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.45f, size.height * 0.92f),
                        radius = size.width * 0.78f
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.45f, size.height * 0.92f)
                )
                // Subtle starlight particles (lightweight on budget Android)
                val pts = listOf(
                    0.12f to 0.14f, 0.84f to 0.11f, 0.64f to 0.22f,
                    0.28f to 0.42f, 0.79f to 0.56f, 0.15f to 0.74f,
                    0.52f to 0.83f, 0.91f to 0.78f
                )
                pts.forEachIndexed { idx, (px, py) ->
                    drawCircle(
                        color = Color.White.copy(alpha = if (idx % 2 == 0) 0.18f else 0.10f),
                        radius = if (idx % 3 == 0) 2.2f else 1.5f,
                        center = Offset(size.width * px, size.height * py)
                    )
                }
            },
        content = content
    )
}

@Composable
fun AmbientGreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF143D22), GreenGlassDeep, GreenGlassBg)
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LimeAccent.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.04f),
                        radius = size.width * 0.75f
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.5f, size.height * 0.04f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(EmeraldAccent.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.62f),
                        radius = size.width * 0.68f
                    ),
                    radius = size.width * 0.68f,
                    center = Offset(size.width * 0.88f, size.height * 0.62f)
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    fillColor: Color = GlassFill,
    borderColor: Color = GlassBorder,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.12f),
                    fillColor,
                    Color(0x2208162E)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    borderColor.copy(alpha = 0.75f),
                    GlassBorderSubtle,
                    borderColor.copy(alpha = 0.30f)
                )
            ),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Box(modifier = baseModifier.padding(contentPadding), content = content)
}

@Composable
fun GreenGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0x40A3E635).copy(alpha = 0.14f),
                    GreenGlassCardFill,
                    Color(0x450A2214)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    GreenGlassBorder.copy(alpha = 0.75f),
                    Color(0x2268B85B),
                    GreenGlassBorder.copy(alpha = 0.25f)
                )
            ),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Box(modifier = baseModifier.padding(contentPadding), content = content)
}

@Composable
fun GradientPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    colors: List<Color> = listOf(ElectricViolet, ElectricBlue, ElectricCyan),
    textColor: Color = TextPrimary,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(28.dp)
    val appliedMod = modifier
        .height(52.dp)
        .let { if (testTag != null) it.testTag(testTag) else it }
        .clip(shape)
        .background(
            if (enabled) Brush.horizontalGradient(colors)
            else Brush.horizontalGradient(listOf(Color(0xFF283A56), Color(0xFF1F2F47)))
        )
        .border(
            width = 1.dp,
            color = if (enabled) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f),
            shape = shape
        )
        .clickable(enabled = enabled, onClick = onClick)

    Box(modifier = appliedMod, contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) textColor else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) textColor else TextMuted
            )
        }
    }
}

@Composable
fun CircularProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    strokeWidth: Dp = 6.dp,
    activeColor: Color = LimeAccent,
    trackColor: Color = Color.White.copy(alpha = 0.12f),
    centerText: String? = null
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "ring_progress"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(this.size.width - strokePx, this.size.height - strokePx)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(activeColor.copy(alpha = 0.7f), activeColor, LimeBright)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(this.size.width - strokePx, this.size.height - strokePx)
            )
        }
        if (centerText != null) {
            Text(
                text = centerText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun GlowingWeeklyBarChart(
    dayMinutes: List<Int>,
    modifier: Modifier = Modifier
) {
    val labels = listOf("M", "T", "W", "T", "F", "S", "S")
    val safeValues = if (dayMinutes.size == 7) dayMinutes else List(7) { 0 }
    val maxVal = (safeValues.maxOrNull() ?: 60).coerceAtLeast(30)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            safeValues.forEachIndexed { index, mins ->
                val targetRatio = (mins.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = tween(durationMillis = 600, delayMillis = index * 50),
                    label = "bar_$index"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(12.dp)
                            .weight(1f)
                    ) {
                        val radius = CornerRadius(size.width / 2f, size.width / 2f)
                        // Background track capsule
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.08f),
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = radius
                        )
                        // Active lime gradient bar
                        val barH = size.height * animatedRatio
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(LimeBright, LimeAccent, Color(0xFF4D7C0F)),
                                startY = size.height - barH,
                                endY = size.height
                            ),
                            topLeft = Offset(0f, size.height - barH),
                            size = Size(size.width, barH),
                            cornerRadius = radius
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = labels[index],
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mins > 0) LimeBright else TextMuted,
                        fontWeight = if (mins > 0) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun StudyOSLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(ElectricCyan, ElectricViolet, EmeraldAccent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "StudyOS logo",
                tint = TextOnLight,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = "STUDYOS",
            style = MaterialTheme.typography.titleLarge.copy(
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )
    }
}

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    LEARN("learn", "Learn"),
    AI_TUTOR("ai_tutor", "AI Tutor"),
    PROGRESS("progress", "Progress"),
    PROFILE("profile", "Profile")
}

@Composable
fun FloatingGlassBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isGreenMode = currentTab == MainTab.PROGRESS
    val barFill = if (isGreenMode) Color(0xD80D2B1A) else Color(0xD80B1932)
    val barBorder = if (isGreenMode) GreenGlassBorder else GlassBorder

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Glass Pill Container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(32.dp),
            color = barFill,
            border = BorderStroke(1.dp, barBorder.copy(alpha = 0.65f)),
            shadowElevation = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavIconItem(
                    label = "Home",
                    selected = currentTab == MainTab.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    accent = if (isGreenMode) LimeAccent else ElectricCyan,
                    testTag = "nav_home",
                    onClick = { onSelectTab(MainTab.HOME) }
                )
                BottomNavIconItem(
                    label = "Learn",
                    selected = currentTab == MainTab.LEARN,
                    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                    accent = if (isGreenMode) LimeAccent else ElectricCyan,
                    testTag = "nav_learn",
                    onClick = { onSelectTab(MainTab.LEARN) }
                )
                // Spacer slot for elevated central AI button
                Spacer(modifier = Modifier.width(64.dp))
                BottomNavIconItem(
                    label = "Progress",
                    selected = currentTab == MainTab.PROGRESS,
                    selectedIcon = Icons.Filled.BarChart,
                    unselectedIcon = Icons.Outlined.BarChart,
                    accent = if (isGreenMode) LimeAccent else ElectricCyan,
                    testTag = "nav_progress",
                    onClick = { onSelectTab(MainTab.PROGRESS) }
                )
                BottomNavIconItem(
                    label = "Profile",
                    selected = currentTab == MainTab.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    accent = if (isGreenMode) LimeAccent else ElectricCyan,
                    testTag = "nav_profile",
                    onClick = { onSelectTab(MainTab.PROFILE) }
                )
            }
        }

        // Elevated Floating Central AI Tutor Button
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(62.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = ElectricCyanBright,
                    spotColor = ElectricViolet
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(ElectricCyanBright, ElectricBlue, ElectricViolet)
                    )
                )
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = if (currentTab == MainTab.AI_TUTOR) 0.9f else 0.45f),
                    shape = CircleShape
                )
                .testTag("nav_ai_tutor")
                .clickable { onSelectTab(MainTab.AI_TUTOR) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Open AI Tutor",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavIconItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .size(width = 52.dp, height = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) accent else TextSecondary.copy(alpha = 0.72f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) accent else TextSecondary.copy(alpha = 0.72f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBrush: Brush = Brush.horizontalGradient(listOf(ElectricBlue, ElectricCyan)),
    leadingIcon: ImageVector? = null,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .let { if (testTag != null) it.testTag(testTag) else it }
            .height(48.dp)
            .clip(shape)
            .background(
                if (selected) selectedBrush
                else Brush.horizontalGradient(listOf(GlassFill, GlassFill))
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.45f) else GlassBorderSubtle,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) TextPrimary else TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) TextPrimary else TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.48f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
