package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ManifestEntity
import com.example.ui.components.InstallToPCButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanDark
import com.example.ui.theme.DarkVoid
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.SuperPuffViewModel

@Composable
fun StudioScreen(
    viewModel: SuperPuffViewModel,
    modifier: Modifier = Modifier
) {
    val manifests by viewModel.manifests.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    var selectedMode by remember { mutableStateOf("COMEDY_LOCALIZATION") }
    var targetLanguage by remember { mutableStateOf("DE") }
    var promptInput by remember {
        mutableStateOf("The 54-minute hour makes my morning coffee routine feel like time travel.")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            InstallToPCButton()
        }

        // Studio Engine Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_hero_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, Brush.linearGradient(listOf(ElectricViolet, CyberCyan)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CREATIVE MEDIA & LOCALIZATION STUDIO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = ElectricViolet
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberCyanDark.copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, CyberCyan)
                        ) {
                            Text(
                                text = "AI DRIVEN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Content Producer & Humor Equivalence Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        text = "Translates Dragon 9 temporal concepts into e-books, scripts, and localized stand-up comedy with strict timing markers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mode Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "COMEDY_LOCALIZATION" to "Stand-Up Comedy",
                            "E_BOOK" to "E-Book Packaging",
                            "MEDIA_SCRIPT" to "Media Cues Script"
                        ).forEach { (mode, title) ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = {
                                    selectedMode = mode
                                    promptInput = when (mode) {
                                        "COMEDY_LOCALIZATION" -> "The 54-minute hour makes my morning coffee routine feel like time travel."
                                        "E_BOOK" -> "Dragon 9: The 54-Minute Hour Harmonic Guide to Sovereign Time"
                                        else -> "Fluid Motion of the Future: Planetary Synchronization from Port Waikato"
                                    }
                                },
                                label = { Text(title, fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (mode) {
                                            "COMEDY_LOCALIZATION" -> Icons.Default.TheaterComedy
                                            "E_BOOK" -> Icons.Default.Bookmark
                                            else -> Icons.Default.Movie
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricViolet.copy(alpha = 0.25f),
                                    selectedLabelColor = ElectricViolet,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                ),
                                border = BorderStroke(1.dp, if (selectedMode == mode) ElectricViolet else BorderSubtle)
                            )
                        }
                    }

                    // If Comedy Localization is selected, show language selector
                    if (selectedMode == "COMEDY_LOCALIZATION") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Target Language:", fontSize = 11.sp, color = TextTertiary)
                            listOf(
                                "DE" to "DE (German)",
                                "ES" to "ES (Spanish)",
                                "FR" to "FR (French)",
                                "JA" to "JA (Japanese)"
                            ).forEach { (code, label) ->
                                FilterChip(
                                    selected = targetLanguage == code,
                                    onClick = { targetLanguage = code },
                                    label = { Text(label, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyanDark,
                                        selectedLabelColor = CyberCyan,
                                        containerColor = SurfaceCard,
                                        labelColor = TextSecondary
                                    ),
                                    border = BorderStroke(1.dp, if (targetLanguage == code) CyberCyan else BorderSubtle)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = {
                            Text(
                                text = when (selectedMode) {
                                    "COMEDY_LOCALIZATION" -> "Stand-up Bit / Script Chunk"
                                    "E_BOOK" -> "Book Topic & Value Proposition"
                                    else -> "Video Topic / Voiceover Outline"
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (promptInput.isNotBlank()) {
                                viewModel.generateStudioAsset(selectedMode, promptInput, targetLanguage)
                            }
                        },
                        enabled = promptInput.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_asset_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricViolet,
                            contentColor = DarkVoid
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = DarkVoid,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating Studio Asset with gemini-2.5-flash...")
                        } else {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Generate", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate & Register in Manifests", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Project Manifests Vault Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Project Histories & Asset Manifests",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${manifests.size} Vault Assets",
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }
        }

        // Manifest Cards List
        items(manifests, key = { it.id }) { manifest ->
            ManifestItemCard(manifest = manifest)
        }
    }
}

@Composable
fun ManifestItemCard(manifest: ManifestEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manifest_card_${manifest.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CyberCyanDark.copy(alpha = 0.3f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = manifest.manifestCode,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AmberGold.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = manifest.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = manifest.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = manifest.details,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "STATUS: ${manifest.status}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ElectricViolet
                )

                Text(
                    text = manifest.d9Timestamp,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextTertiary
                )
            }
        }
    }
}
