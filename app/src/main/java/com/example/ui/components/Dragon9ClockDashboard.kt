package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.temporal.Dragon9Time
import com.example.temporal.IntermissionType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanDark
import com.example.ui.theme.DarkVoid
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dragon 9 Clock Dashboard Component
 *
 * Visualizes the 26.66-hour day and 54-minute hour temporal protocol:
 * - 1,440 Earth minutes reallocated into 26 active hours of 54 minutes (1,404 min)
 * - 18-minute Solar Zenith Midday Intermission (720 min marker)
 * - 18-minute Midnight Reset Intermission (1,440 min marker)
 * - Anchored in Port Waikato ("pee dub"), New Zealand.
 */
@Composable
fun Dragon9ClockDashboard(
    d9Time: Dragon9Time,
    modifier: Modifier = Modifier,
    showControls: Boolean = true
) {
    var selectedViewMode by remember { mutableIntStateOf(0) } // 0: 54m Circular Dial, 1: 26.66h Horizon Breakdown

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_animation")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dragon9_clock_dashboard"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(CyberCyan, AmberGold)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header: Protocol Identification & Anchor
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CyberCyan.copy(alpha = pulseGlow))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DRAGON 9 TEMPORAL STANDARD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CyberCyan
                        )
                    }
                    Text(
                        text = "Anchor: Port Waikato / 'pee dub', NZ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = AmberGold
                    )
                }

                // Intermission Status Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (d9Time.intermission) {
                        IntermissionType.NONE -> CyberCyanDark.copy(alpha = 0.4f)
                        IntermissionType.MIDDAY_SOLAR_ZENITH -> AmberGold.copy(alpha = 0.2f)
                        IntermissionType.MIDNIGHT_RESET -> ElectricViolet.copy(alpha = 0.2f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when (d9Time.intermission) {
                            IntermissionType.NONE -> CyberCyan.copy(alpha = 0.6f)
                            IntermissionType.MIDDAY_SOLAR_ZENITH -> AmberGold
                            IntermissionType.MIDNIGHT_RESET -> ElectricViolet
                        }
                    )
                ) {
                    Text(
                        text = when (d9Time.intermission) {
                            IntermissionType.NONE -> "ACTIVE 54M PULSE"
                            IntermissionType.MIDDAY_SOLAR_ZENITH -> "SOLAR ZENITH"
                            IntermissionType.MIDNIGHT_RESET -> "MIDNIGHT RESET"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (d9Time.intermission) {
                            IntermissionType.NONE -> CyberCyan
                            IntermissionType.MIDDAY_SOLAR_ZENITH -> AmberGold
                            IntermissionType.MIDNIGHT_RESET -> ElectricViolet
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (showControls) {
                Spacer(modifier = Modifier.height(12.dp))

                // View Mode Tabs: Dial vs Harmonic Horizon
                TabRow(
                    selectedTabIndex = selectedViewMode,
                    containerColor = DarkVoid.copy(alpha = 0.5f),
                    contentColor = CyberCyan,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedViewMode]),
                            color = CyberCyan
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedViewMode == 0,
                        onClick = { selectedViewMode = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("54m Dial", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedViewMode == 1,
                        onClick = { selectedViewMode = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("26.66h Horizon", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Visualizer Body
            if (selectedViewMode == 0) {
                // Mode 0: 54-Minute Harmonic Dial Visualizer
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .testTag("dragon9_circular_dial"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 9.dp.toPx()
                        val radius = (size.minDimension - strokeWidth) / 2
                        val centerOffset = Offset(size.width / 2, size.height / 2)

                        // 1. Background Graduation Ring
                        drawCircle(
                            color = BorderSubtle,
                            radius = radius,
                            center = centerOffset,
                            style = Stroke(width = strokeWidth)
                        )

                        // 2. 54 Minute Tick Marks
                        for (i in 0 until 54) {
                            val angleDeg = (i * 360f / 54f) - 90f
                            val angleRad = Math.toRadians(angleDeg.toDouble())
                            val isMajorTick = i % 9 == 0 // Every 9 minutes (harmonic subdivisions)
                            val isHalfTick = i % 3 == 0
                            val tickLength = when {
                                isMajorTick -> 12.dp.toPx()
                                isHalfTick -> 7.dp.toPx()
                                else -> 4.dp.toPx()
                            }
                            val startR = radius - (strokeWidth / 2)
                            val endR = startR - tickLength

                            val startX = centerOffset.x + (startR * cos(angleRad)).toFloat()
                            val startY = centerOffset.y + (startR * sin(angleRad)).toFloat()
                            val endX = centerOffset.x + (endR * cos(angleRad)).toFloat()
                            val endY = centerOffset.y + (endR * sin(angleRad)).toFloat()

                            drawLine(
                                color = when {
                                    isMajorTick -> AmberGold
                                    isHalfTick -> CyberCyan.copy(alpha = 0.7f)
                                    else -> TextTertiary.copy(alpha = 0.4f)
                                },
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = if (isMajorTick) 3f else 1.5f,
                                cap = StrokeCap.Round
                            )
                        }

                        // 3. Active Progress Arc (54-Minute Pulse)
                        val sweepAngle = (d9Time.hourProgressPercent * 360f).coerceIn(0f, 360f)
                        drawArc(
                            brush = Brush.sweepGradient(listOf(CyberCyan, ElectricViolet, AmberGold, CyberCyan)),
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // 4. Second Tick Needle / Indicator
                        val secondProgress = d9Time.dragonSecond / 60f
                        val secondAngleDeg = (secondProgress * 360f) - 90f
                        val secondAngleRad = Math.toRadians(secondAngleDeg.toDouble())
                        val needleLength = radius * 0.75f
                        val needleX = centerOffset.x + (needleLength * cos(secondAngleRad)).toFloat()
                        val needleY = centerOffset.y + (needleLength * sin(secondAngleRad)).toFloat()

                        drawLine(
                            color = AmberGold,
                            start = centerOffset,
                            end = Offset(needleX, needleY),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )

                        // Center Pivot Dot
                        drawCircle(
                            color = CyberCyan,
                            radius = 4.dp.toPx(),
                            center = centerOffset
                        )
                    }

                    // Center Digital Readout
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "H%02d", d9Time.dragonHour),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimary
                        )
                        Text(
                            text = String.format(Locale.US, "%02d:%02d D9", d9Time.dragonMinute, d9Time.dragonSecond),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = CyberCyan
                        )
                        Text(
                            text = "54-Min Pulse",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextTertiary
                        )
                    }
                }
            } else {
                // Mode 1: 26.66-Hour Day & 1,440-Minute Harmonic Horizon
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dragon9_horizon_breakdown"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Daily Reallocation Progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "26.66-Hour Daily Horizon",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${d9Time.totalMinutesOfDay} / 1,440 min",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                    }

                    LinearProgressIndicator(
                        progress = { d9Time.dailyProgressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = CyberCyan,
                        trackColor = BorderSubtle
                    )

                    // Breakdown metric cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = DarkVoid.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("26 Active Hours", fontSize = 10.sp, color = TextTertiary)
                                Text("1,404 min", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                                Text("26 × 54 min", fontSize = 9.sp, color = TextSecondary)
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = DarkVoid.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Solar Zenith", fontSize = 10.sp, color = AmberGold)
                                Text("18 min", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberGold)
                                Text("Midday 720m", fontSize = 9.sp, color = TextSecondary)
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = DarkVoid.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Midnight Reset", fontSize = 10.sp, color = ElectricViolet)
                                Text("18 min", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricViolet)
                                Text("Cycle 1,440m", fontSize = 9.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer Status & Earth Synchronized Readout
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkVoid.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Earth Gregorian: ${d9Time.gregorianFormatted}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                        Text(
                            text = d9Time.gregorianDate,
                            fontSize = 10.sp,
                            color = TextTertiary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = d9Time.displayD9String,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = CyberCyan
                        )
                        Text(
                            text = d9Time.statusSummary,
                            fontSize = 10.sp,
                            color = AmberGold
                        )
                    }
                }
            }
        }
    }
}
