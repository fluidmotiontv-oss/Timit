package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.temporal.CountryClockNode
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
import com.example.viewmodel.SuperPuffViewModel
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Dragon9ClockScreen(
    viewModel: SuperPuffViewModel,
    modifier: Modifier = Modifier
) {
    val d9Time by viewModel.d9Time.collectAsState()
    val globalNodes by viewModel.globalNodes.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") } // "ALL", "PACIFIC", "AMERICAS", "EUR_AFRICA"

    val filteredNodes = globalNodes.filter { node ->
        val matchesQuery = searchQuery.isBlank() ||
                node.country.contains(searchQuery, ignoreCase = true) ||
                node.city.contains(searchQuery, ignoreCase = true) ||
                node.zoneId.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "PACIFIC" -> node.zoneId.startsWith("Pacific") || node.zoneId.startsWith("Asia") || node.zoneId.startsWith("Australia")
            "AMERICAS" -> node.zoneId.startsWith("America")
            "EUR_AFRICA" -> node.zoneId.startsWith("Europe") || node.zoneId.startsWith("Africa") || node.zoneId.startsWith("Atlantic")
            else -> true
        }

        matchesQuery && matchesFilter
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Master Clock Header: 54-Minute Dial Visualizer
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dragon9_dial_card"),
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
                    Text(
                        text = "DRAGON 9 TEMPORAL STANDARD",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = CyberCyan
                    )

                    Text(
                        text = "Anchored: Port Waikato / 'pee dub', NZ",
                        fontSize = 11.sp,
                        color = AmberGold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Circular 54-Minute Hour Canvas Clock
                    Box(
                        modifier = Modifier.size(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 8.dp.toPx()
                            val radius = (size.minDimension - strokeWidth) / 2
                            val centerOffset = Offset(size.width / 2, size.height / 2)

                            // Outer 54-unit graduation ring
                            drawCircle(
                                color = BorderSubtle,
                                radius = radius,
                                center = centerOffset,
                                style = Stroke(width = strokeWidth)
                            )

                            // 54 tick marks around circle
                            for (i in 0 until 54) {
                                val angleDeg = (i * 360f / 54f) - 90f
                                val angleRad = Math.toRadians(angleDeg.toDouble())
                                val isMajorTick = i % 9 == 0
                                val tickLength = if (isMajorTick) 10.dp.toPx() else 5.dp.toPx()
                                val startR = radius - (strokeWidth / 2)
                                val endR = startR - tickLength

                                val startX = centerOffset.x + (startR * cos(angleRad)).toFloat()
                                val startY = centerOffset.y + (startR * sin(angleRad)).toFloat()
                                val endX = centerOffset.x + (endR * cos(angleRad)).toFloat()
                                val endY = centerOffset.y + (endR * sin(angleRad)).toFloat()

                                drawLine(
                                    color = if (isMajorTick) AmberGold else TextTertiary,
                                    start = Offset(startX, startY),
                                    end = Offset(endX, endY),
                                    strokeWidth = if (isMajorTick) 2.5f else 1.2f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // Active progress arc for current 54m pulse
                            val sweepAngle = d9Time.hourProgressPercent * 360f
                            drawArc(
                                brush = Brush.sweepGradient(listOf(CyberCyan, ElectricViolet, AmberGold)),
                                startAngle = -90f,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        // Digital Readout in Dial Center
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.US, "H%02d", d9Time.dragonHour),
                                fontSize = 34.sp,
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
                                text = "54m Hour Cycle",
                                fontSize = 10.sp,
                                color = TextTertiary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Intermission Status Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (d9Time.intermission) {
                            IntermissionType.NONE -> CyberCyanDark.copy(alpha = 0.3f)
                            else -> AmberGold.copy(alpha = 0.2f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (d9Time.intermission == IntermissionType.NONE) CyberCyan.copy(alpha = 0.5f) else AmberGold
                        )
                    ) {
                        Text(
                            text = d9Time.statusSummary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (d9Time.intermission == IntermissionType.NONE) CyberCyan else AmberGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Earth Gregorian Anchor Info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Earth Gregorian: ${d9Time.gregorianFormatted}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = d9Time.gregorianDate,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // 1,440-Minute Daily Harmonic Reallocation Breakdown
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("harmonic_reallocation_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1,440-Minute Daily Harmonic Reallocation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${d9Time.totalMinutesOfDay} / 1440m",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { d9Time.dailyProgressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = CyberCyan,
                        trackColor = BorderSubtle
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("26 Active Hours", fontSize = 11.sp, color = TextTertiary)
                            Text("1,404 min (26 × 54m)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                        }
                        Column {
                            Text("Midday Intermission", fontSize = 11.sp, color = TextTertiary)
                            Text("18 min (Zenith)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberGold)
                        }
                        Column {
                            Text("Midnight Intermission", fontSize = 11.sp, color = TextTertiary)
                            Text("18 min (Reset)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElectricViolet)
                        }
                    }
                }
            }
        }

        // 36 Global Country Nodes Section Header
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "36 Nodes",
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "36 Global Country Nodes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = "fluidmotiontv-oss/Fluidmotiontv-clock",
                        fontSize = 11.sp,
                        color = CyberCyan
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filter node by country, city or timezone...", fontSize = 13.sp, color = TextTertiary) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = TextTertiary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("node_search_field"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "ALL" to "All 36 Nodes",
                        "PACIFIC" to "Pacific/Asia",
                        "AMERICAS" to "Americas",
                        "EUR_AFRICA" to "Europe/Africa"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = selectedFilter == key,
                            onClick = { selectedFilter = key },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyanDark,
                                selectedLabelColor = CyberCyan,
                                containerColor = SurfaceCard,
                                labelColor = TextSecondary
                            ),
                            border = BorderStroke(1.dp, if (selectedFilter == key) CyberCyan else BorderSubtle)
                        )
                    }
                }
            }
        }

        // Nodes List
        items(filteredNodes, key = { it.id }) { node ->
            CountryNodeCard(node = node)
        }
    }
}

@Composable
fun CountryNodeCard(node: CountryClockNode) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("node_card_${node.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (node.isAnchor) CyberCyanDark.copy(alpha = 0.25f) else SurfaceCard
        ),
        border = BorderStroke(
            1.dp,
            if (node.isAnchor) CyberCyan else BorderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = node.flagEmoji,
                    fontSize = 24.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "#%02d %s".format(node.id, node.city),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (node.isAnchor) CyberCyan else TextPrimary
                        )
                        if (node.isAnchor) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AmberGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, AmberGold)
                            ) {
                                Text(
                                    text = "ANCHOR",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${node.country} • ${node.utcOffsetString}",
                        fontSize = 11.sp,
                        color = TextTertiary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.US, "D9 %02d:%02d", node.d9Hour, node.d9Minute),
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(EmeraldSafe, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${node.gregorianTime} (Gregorian)",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
