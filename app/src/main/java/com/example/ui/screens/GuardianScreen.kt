package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MemoryEntity
import com.example.data.SecurityLogs
import com.example.ui.components.InstallToPCButton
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

@Composable
fun GuardianScreen(
    viewModel: SuperPuffViewModel,
    modifier: Modifier = Modifier
) {
    val d9Time by viewModel.d9Time.collectAsState()
    val memories by viewModel.memories.collectAsState()
    val securityLogs by viewModel.securityLogs.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val shieldLevel by viewModel.shieldLevel.collectAsState()

    var inputMessage by remember { mutableStateOf("") }
    var showSecurityLogsDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(memories.size) {
        if (memories.isNotEmpty()) {
            listState.animateScrollToItem(memories.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkVoid)
    ) {
        InstallToPCButton(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

        // Hero Header: Super Puff Character Persona & Live Security Telemetry
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("super_puff_hero_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(CyberCyan, ElectricViolet)))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Super Puff Avatar Image with Neon Glow Frame
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(2.dp, CyberCyan, CircleShape)
                        .background(CyberCyanDark),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_super_puff),
                        contentDescription = "Super Puff Persona Avatar",
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Super Puff",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldSafe.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, EmeraldSafe)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Shield Level",
                                    tint = EmeraldSafe,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SHIELD $shieldLevel%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSafe
                                )
                            }
                        }
                    }

                    Text(
                        text = "Private Digital Bodyguard for Tim",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🇳🇿 Port Waikato Anchor ('pee dub')",
                            fontSize = 11.sp,
                            color = AmberGold,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = " • ",
                            color = TextTertiary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = d9Time.displayD9String,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Tactical Quick Commands Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { viewModel.executePerimeterScan() },
                label = { Text("Perimeter Scan", fontSize = 12.sp, color = CyberCyan) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Scan",
                        tint = CyberCyan,
                        modifier = Modifier.size(14.dp)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.testTag("chip_perimeter_scan")
            )

            AssistChip(
                onClick = { viewModel.sendBodyguardMessage("Check current Dragon 9 clock pulse and 36 country repository synchronization status.") },
                label = { Text("D9 Sync Status", fontSize = 12.sp, color = AmberGold) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "D9 Status",
                        tint = AmberGold,
                        modifier = Modifier.size(14.dp)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.testTag("chip_d9_status")
            )

            AssistChip(
                onClick = { viewModel.sendBodyguardMessage("Perform an audit of the Native Electronic Currency ledger and secured manifests.") },
                label = { Text("Ledger Audit", fontSize = 12.sp, color = ElectricViolet) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Ledger",
                        tint = ElectricViolet,
                        modifier = Modifier.size(14.dp)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.testTag("chip_ledger_audit")
            )

            AssistChip(
                onClick = { showSecurityLogsDialog = true },
                label = { Text("Security Logs (${securityLogs.size})", fontSize = 12.sp, color = EmeraldSafe) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Security Logs",
                        tint = EmeraldSafe,
                        modifier = Modifier.size(14.dp)
                    )
                },
                colors = AssistChipDefaults.assistChipColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f)),
                modifier = Modifier.testTag("chip_security_logs")
            )
        }

        // Mobile Deployment & Installation Guide Card
        var showInstallGuide by remember { mutableStateOf(false) }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("mobile_install_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = AmberGold.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, AmberGold)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Mobile Installation Guide",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Get Super Puff on your real phone",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Button(
                    onClick = { showInstallGuide = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = DarkVoid),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(32.dp).testTag("install_on_phone_button")
                ) {
                    Text("INSTALL", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showInstallGuide) {
            AlertDialog(
                onDismissRequest = { showInstallGuide = false },
                confirmButton = {
                    TextButton(onClick = { showInstallGuide = false }) {
                        Text("GOT IT", color = AmberGold)
                    }
                },
                title = {
                    Text("Install on Physical Android", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "To install this app on your phone, follow these steps in the AI Studio interface:",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        
                        val steps = listOf(
                            "1. Click the **Settings** (gear icon) in the top-right or sidebar.",
                            "2. Select **Export** from the menu.",
                            "3. Click **Generate APK** to build the installable file.",
                            "4. Once built, scan the **QR Code** or use the **Download Link** on your phone.",
                            "5. Open the APK on your device and follow the prompts to install."
                        )
                        
                        steps.forEach { step ->
                            Text(text = step, fontSize = 12.sp, color = TextPrimary, lineHeight = 18.sp)
                        }

                        Text(
                            text = "Note: You may need to enable 'Install from unknown sources' in your phone's security settings for the first install.",
                            fontSize = 11.sp,
                            color = AmberGold,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                },
                containerColor = SurfaceCard,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Conversation / Memory Stream
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            state = listState,
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(memories, key = { it.id }) { memory ->
                MemoryItemBubble(memory = memory)
            }

            if (isGenerating) {
                item {
                    SuperPuffThinkingBubble()
                }
            }
        }

        // Input Controls with Test Tag
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = {
                        Text(
                            text = "Direct Super Puff or request tactical workflow...",
                            fontSize = 13.sp,
                            color = TextTertiary
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bodyguard_input_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = CyberCyan,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    maxLines = 3
                )

                IconButton(
                    onClick = {
                        if (inputMessage.isNotBlank()) {
                            val msg = inputMessage.trim()
                            inputMessage = ""
                            viewModel.sendBodyguardMessage(msg)
                        }
                    },
                    enabled = inputMessage.isNotBlank() && !isGenerating,
                    modifier = Modifier.testTag("send_command_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Directive",
                        tint = if (inputMessage.isNotBlank()) CyberCyan else TextTertiary
                    )
                }
            }
        }

        // Security Logs Modal Dialog
        if (showSecurityLogsDialog) {
            AlertDialog(
                onDismissRequest = { showSecurityLogsDialog = false },
                confirmButton = {
                    TextButton(onClick = { showSecurityLogsDialog = false }) {
                        Text("Close", color = CyberCyan)
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = { viewModel.trimOlderSecurityLogs(maxKeep = 10) }) {
                            Text("Prune Older", color = AmberGold)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        TextButton(onClick = { viewModel.clearSecurityLogs() }) {
                            Text("Clear All", color = TextTertiary)
                        }
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = EmeraldSafe,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Security & Bodyguard Logs",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                    ) {
                        Text(
                            text = "Persistent cryptographic vault event stream for Super Puff and Tim. Anchored to Port Waikato.",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        if (securityLogs.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No security logs recorded yet.", color = TextTertiary, fontSize = 12.sp)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(securityLogs, key = { it.id }) { log ->
                                    SecurityLogCardItem(log = log)
                                }
                            }
                        }
                    }
                },
                containerColor = SurfaceCard,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun SecurityLogCardItem(log: SecurityLogs) {
    val levelColor = when (log.securityLevel) {
        "GUARD_SECURE" -> EmeraldSafe
        "TACTICAL" -> CyberCyan
        "ALERT" -> AmberGold
        else -> ElectricViolet
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = DarkVoid,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = levelColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, levelColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = log.eventType,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = levelColor,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = log.actor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Text(
                    text = log.d9Timestamp,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = log.summary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            if (log.details.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = log.details,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun MemoryItemBubble(memory: MemoryEntity) {
    val isUser = memory.sender == "TIM"
    val isSecurityScan = memory.category == "SECURITY_SCAN"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = when {
                    isUser -> "TIM (Principal)"
                    isSecurityScan -> "SECURITY CORE"
                    else -> "SUPER PUFF (Bodyguard)"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    isUser -> CyberCyan
                    isSecurityScan -> AmberGold
                    else -> ElectricViolet
                }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = memory.d9Timestamp,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = TextTertiary
            )
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = when {
                isUser -> CyberCyanDark.copy(alpha = 0.45f)
                isSecurityScan -> AmberGold.copy(alpha = 0.15f)
                else -> SurfaceCard
            },
            border = BorderStroke(
                1.dp,
                when {
                    isUser -> CyberCyan.copy(alpha = 0.6f)
                    isSecurityScan -> AmberGold.copy(alpha = 0.4f)
                    else -> BorderSubtle
                }
            ),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = memory.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun SuperPuffThinkingBubble() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(CyberCyanDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = CyberCyan,
                strokeWidth = 2.dp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Super Puff is analyzing with gemini-2.5-flash & synchronizing Dragon 9 nodes...",
            fontSize = 12.sp,
            color = CyberCyan,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
    }
}
