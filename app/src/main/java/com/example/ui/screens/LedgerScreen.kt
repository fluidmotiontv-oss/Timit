package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LedgerEntity
import com.example.ui.components.InstallToPCButton
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DarkVoid
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.viewmodel.SuperPuffViewModel
import java.text.DecimalFormat

@Composable
fun LedgerScreen(
    viewModel: SuperPuffViewModel,
    modifier: Modifier = Modifier
) {
    val ledgerEntries by viewModel.ledgerEntries.collectAsState()
    val totalCredits by viewModel.totalCredits.collectAsState()
    val totalDebits by viewModel.totalDebits.collectAsState()
    val netBalance by viewModel.netBalance.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    val formatter = remember { DecimalFormat("#,##0.00") }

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

        // Treasury Card: Native Electronic Currency (NEC)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("treasury_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, Brush.linearGradient(listOf(AmberGold, CyberCyan)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Savings,
                                contentDescription = "NEC",
                                tint = AmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "NATIVE ELECTRONIC CURRENCY REGISTER",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = AmberGold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldSafe.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, EmeraldSafe)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = EmeraldSafe,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("VALIDATED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EmeraldSafe)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "${formatter.format(netBalance)} NEC",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimary
                    )

                    Text(
                        text = "Native sovereign ledger anchored to 1,440-minute day harmonic",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("record_entry_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = DarkVoid),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Entry", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.sendBodyguardMessage("Super Puff, execute full cryptographic audit on all NEC ledger entries and asset manifests.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("audit_ledger_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberCyan)
                        ) {
                            Icon(imageVector = Icons.Default.Fingerprint, contentDescription = "Audit", tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Audit Hashes", fontSize = 13.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Ledger Summary Breakdown
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = "Credit", tint = EmeraldSafe, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Total Inflow", fontSize = 11.sp, color = TextTertiary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "+${formatter.format(totalCredits)} NEC",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = EmeraldSafe
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = "Debit", tint = AmberGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Node Staking", fontSize = 11.sp, color = TextTertiary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "36,000.00 D9",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricViolet
                        )
                    }
                }
            }
        }

        // Transaction History Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Economic Register Audit Trail",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${ledgerEntries.size} Verified Entries",
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }
        }

        // Ledger Entries List
        items(ledgerEntries, key = { it.id }) { entry ->
            LedgerItemCard(entry = entry, formatter = formatter)
        }
    }

    if (showAddDialog) {
        NewLedgerEntryDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, type, amount, currency, desc, ref ->
                viewModel.addLedgerEntry(title, type, amount, currency, desc, ref)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun LedgerItemCard(entry: LedgerEntity, formatter: DecimalFormat) {
    val isCredit = entry.entryType == "CREDIT"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ledger_entry_${entry.id}"),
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
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${if (isCredit) "+" else "-"}${formatter.format(entry.amount)} ${entry.currency}",
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (isCredit) EmeraldSafe else CrimsonAlert
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = entry.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (entry.assetManifestRef != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ElectricViolet.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "MANIFEST: ${entry.assetManifestRef}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricViolet,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = entry.digitalSignature,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextTertiary
                )

                Text(
                    text = entry.d9Timestamp,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CyberCyan
                )
            }
        }
    }
}

@Composable
fun NewLedgerEntryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, String, String, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var entryType by remember { mutableStateOf("CREDIT") }
    var amountText by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("NEC") }
    var description by remember { mutableStateOf("") }
    var manifestRef by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Record Sovereign Ledger Entry", fontWeight = FontWeight.Bold, color = CyberCyan)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. E-Book Licensing Royalty") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_title_field"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, unfocusedBorderColor = BorderSubtle)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { entryType = "CREDIT" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (entryType == "CREDIT") EmeraldSafe else SurfaceCard
                        )
                    ) {
                        Text("Credit (+)")
                    }

                    Button(
                        onClick = { entryType = "DEBIT" },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (entryType == "DEBIT") CrimsonAlert else SurfaceCard
                        )
                    ) {
                        Text("Debit (-)")
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("entry_amount_field"),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, unfocusedBorderColor = BorderSubtle)
                    )

                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it },
                        label = { Text("Currency") },
                        modifier = Modifier.weight(0.8f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, unfocusedBorderColor = BorderSubtle)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, unfocusedBorderColor = BorderSubtle)
                )

                OutlinedTextField(
                    value = manifestRef,
                    onValueChange = { manifestRef = it },
                    label = { Text("Asset Manifest Reference (Optional)") },
                    placeholder = { Text("e.g. MAN-D9-002") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, unfocusedBorderColor = BorderSubtle)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0) {
                        onConfirm(title, entryType, amt, currency, description, manifestRef.ifBlank { null })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = DarkVoid),
                modifier = Modifier.testTag("confirm_entry_button")
            ) {
                Text("Sign & Record", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextTertiary)
            }
        },
        containerColor = SurfaceCard
    )
}
