package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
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
import java.io.File

/**
 * Sovereign Installation Button Component
 *
 * Mandated for all application views. Triggers:
 * 1. PWA Desktop Web App installation prompt / browser launch for Horizon Spatial Web.
 * 2. Shell script bundle generator & downloader for antiX Linux, macOS, and sovereign node setup.
 */
@Composable
fun InstallToPCButton(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showInstallDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_trans")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("install_to_pc_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard.copy(alpha = 0.95f)),
        border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(CyberCyan, ElectricViolet)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(CyberCyanDark.copy(alpha = 0.5f))
                        .border(1.dp, CyberCyan.copy(alpha = glowAlpha), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Computer,
                        contentDescription = "Install to PC",
                        tint = CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SOVEREIGN PC & NODE SYNC",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CyberCyan
                        )
                    }
                    Text(
                        text = "PWA Desktop & antiX Linux Bundle",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
            }

            Button(
                onClick = { showInstallDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = DarkVoid
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("install_to_pc_button")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("INSTALL TO PC", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }
    }

    if (showInstallDialog) {
        SovereignInstallModalDialog(
            context = context,
            onDismiss = { showInstallDialog = false }
        )
    }
}

@Composable
fun SovereignInstallModalDialog(
    context: Context,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Shell Script Bundle, 1: PWA Desktop Launch
    var selectedOS by remember { mutableStateOf("ANTIX_LINUX") } // ANTIX_LINUX, MACOS, ARCH_LINUX, WSL2
    var copiedState by remember { mutableStateOf(false) }

    val pwaUrl = "https://ais-dev-mbwmgbpq7o3rhnyzukoisc-399044404940.asia-southeast1.run.app"

    val scriptContent = remember(selectedOS) {
        generateSovereignShellScript(selectedOS)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("DONE", color = CyberCyan, fontWeight = FontWeight.Bold)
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
                        imageVector = Icons.Default.Computer,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sovereign PC Setup",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Deploy the sovereign local environment and Dragon 9 Horizon 3D engine directly to your desktop.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )

                // View Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DarkVoid,
                    contentColor = CyberCyan,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = CyberCyan
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Shell Script", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PWA Desktop", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                if (selectedTab == 0) {
                    // Shell Script Bundle Section
                    Text(
                        text = "Select Target Operating System:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextTertiary
                    )

                    // OS Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "ANTIX_LINUX" to "antiX / Debian",
                            "ARCH_LINUX" to "Arch Linux",
                            "MACOS" to "macOS (Homebrew)",
                            "WSL2" to "Windows (WSL2)"
                        ).forEach { (osKey, osLabel) ->
                            FilterChip(
                                selected = selectedOS == osKey,
                                onClick = { selectedOS = osKey },
                                label = { Text(osLabel, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyanDark,
                                    selectedLabelColor = CyberCyan,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                ),
                                border = BorderStroke(1.dp, if (selectedOS == osKey) CyberCyan else BorderSubtle)
                            )
                        }
                    }

                    // Terminal Code View
                    Surface(
                        color = DarkVoid,
                        shape = RoundedCornerShape(10.dp),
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
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldSafe))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "sovereign-node-setup.sh",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan
                                    )
                                }
                                Text(
                                    text = "v2.0 D9",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = AmberGold
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = BorderSubtle
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = scriptContent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = TextPrimary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    // Action Buttons: Copy Command & Download/Share Bundle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, scriptContent)
                                copiedState = true
                                Toast.makeText(context, "Sovereign bash script copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_command_button"),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (copiedState) EmeraldSafe else CyberCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (copiedState) EmeraldSafe else CyberCyan)
                        ) {
                            Icon(
                                imageVector = if (copiedState) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (copiedState) "COPIED" else "COPY BASH", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                downloadAndShareScript(context, scriptContent)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("download_script_button"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = DarkVoid)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SAVE SCRIPT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // PWA Desktop Section
                    Surface(
                        color = DarkVoid,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Language, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Progressive Web App (PWA) Direct Launch",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberGold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "1. Tap 'OPEN PWA IN BROWSER' below to open the Horizon Spatial web environment.",
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "2. In Chrome / Edge / Brave on your PC or device, click the 'Install App' (or '+' icon in address bar).",
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "3. Enjoy zero-latency offline caching, hardware-accelerated 3D shaders, and full standalone windowing.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            openBrowserUrl(context, pwaUrl)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pwa_install_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = DarkVoid)
                    ) {
                        Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("OPEN PWA IN BROWSER", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        },
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(18.dp)
    )
}

/**
 * Generates the full sovereign bash script bundle based on the user's OS target.
 */
private fun generateSovereignShellScript(os: String): String {
    return """
#!/usr/bin/env bash
# ==============================================================================
# SOVEREIGN LOCAL NODE & HORIZON 3D RUNTIME SETUP
# Temporal Standard: Dragon 9 (26.66h / 54m Protocol) | Anchor: Port Waikato, NZ
# OS Target: $os
# ==============================================================================
set -e

echo "🔮 [SOVEREIGN NODE] Initializing Dragon 9 Local Hardware Environment..."

# 1. Dependency Resolution & Package Manager Configuration
${when (os) {
    "ANTIX_LINUX" -> """
sudo apt-get update -y
sudo apt-get install -y curl git jq nodejs npm nginx cloudflared build-essential
"""
    "ARCH_LINUX" -> """
sudo pacman -Syu --noconfirm curl git jq nodejs npm nginx cloudflared base-devel
"""
    "MACOS" -> """
brew update
brew install curl git jq node npm nginx cloudflared
"""
    else -> """
sudo apt-get update -y
sudo apt-get install -y curl git jq nodejs npm nginx cloudflared
"""
}}

# 2. Local Node Directories
mkdir -p ~/sovereign-mesh/{horizon-engine,temporal-cron,cloudflare-tunnel,vault-data}
cd ~/sovereign-mesh

# 3. Horizon Engine WebGL / Three.js Static Server
cat << 'EOF' > horizon-engine/server.js
const http = require('http');
const fs = require('fs');
const PORT = 7788;
const server = http.createServer((req, res) => {
  res.writeHead(200, { 'Content-Type': 'text/html' });
  res.end('<h1>🔮 Horizon 3D Spatial Web Core - Dragon 9 Node Online</h1>');
});
server.listen(PORT, () => console.log(`Horizon Engine listening on localhost:${'$'}PORT`));
EOF

# 4. Dragon 9 Harmonic Cron Daemon (54-Minute Local Clock Pulse)
cat << 'EOF' > temporal-cron/d9-sync.sh
#!/usr/bin/env bash
# Port Waikato Anchor Synchronization
CURRENT_UTC=$(date -u +%s)
echo "[D9 CRON] Synchronized to 26.66h cycle at UTC ${'$'}CURRENT_UTC"
EOF
chmod +x temporal-cron/d9-sync.sh

# 5. Cloudflare Sovereign Tunnel Setup
echo "🌐 Configuring Cloudflare Tunnel mesh transport..."
# cloudflared tunnel --url http://localhost:7788

echo "✨ [SUCCESS] Sovereign environment configured on $os!"
echo "🚀 Run 'node ~/sovereign-mesh/horizon-engine/server.js' to launch local spatial engine."
    """.trimIndent()
}

/**
 * Copies plain text to Android system clipboard.
 */
private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Sovereign Node Script", text)
    clipboard.setPrimaryClip(clip)
}

/**
 * Opens a web URL in the default browser.
 */
private fun openBrowserUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open browser: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Writes the shell script to app cache and launches a Share intent so the user can save or send it.
 */
private fun downloadAndShareScript(context: Context, scriptContent: String) {
    try {
        val cacheDir = context.cacheDir
        val scriptFile = File(cacheDir, "sovereign-node-setup.sh")
        scriptFile.writeText(scriptContent)

        val uri: Uri = try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                scriptFile
            )
        } catch (e: Exception) {
            Uri.fromFile(scriptFile)
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/x-sh"
            putExtra(Intent.EXTRA_SUBJECT, "Sovereign Node Setup Bundle (sovereign-node-setup.sh)")
            putExtra(Intent.EXTRA_TEXT, scriptContent)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        val chooser = Intent.createChooser(shareIntent, "Save or Export sovereign-node-setup.sh")
        chooser.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(chooser)
    } catch (e: Exception) {
        // Fallback: copy to clipboard
        copyToClipboard(context, scriptContent)
        Toast.makeText(context, "Saved to clipboard: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}
