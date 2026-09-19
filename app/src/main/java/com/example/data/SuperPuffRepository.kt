package com.example.data

import com.example.temporal.Dragon9ClockEngine
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.util.UUID

class SuperPuffRepository(private val database: SuperPuffDatabase) {
    private val memoryDao = database.memoryDao()
    private val ledgerDao = database.ledgerDao()
    private val manifestDao = database.manifestDao()
    private val securityLogsDao = database.securityLogsDao()

    val allMemories: Flow<List<MemoryEntity>> = memoryDao.getAllMemories()
    val allLedgerEntries: Flow<List<LedgerEntity>> = ledgerDao.getAllEntries()
    val totalCredits: Flow<Double?> = ledgerDao.getTotalNecCredits()
    val totalDebits: Flow<Double?> = ledgerDao.getTotalNecDebits()
    val allManifests: Flow<List<ManifestEntity>> = manifestDao.getAllManifests()
    val allSecurityLogs: Flow<List<SecurityLogs>> = securityLogsDao.getLogsOrderedByDragon9Timestamp()
    val securityLogsChronological: Flow<List<SecurityLogs>> = securityLogsDao.getLogsOrderedByDragon9TimestampAsc()

    suspend fun insertMemory(
        sender: String,
        content: String,
        category: String = "CHAT",
        isImportant: Boolean = false
    ): Long {
        val currentD9 = Dragon9ClockEngine.calculateDragon9Time()
        return memoryDao.insertMemory(
            MemoryEntity(
                sender = sender,
                content = content,
                d9Timestamp = "${currentD9.displayD9String} [pee dub]",
                category = category,
                isImportant = isImportant
            )
        )
    }

    suspend fun insertLedgerEntry(
        title: String,
        entryType: String,
        amount: Double,
        currency: String = "NEC",
        description: String,
        assetManifestRef: String? = null
    ): Long {
        val currentD9 = Dragon9ClockEngine.calculateDragon9Time()
        val signatureSource = "$title|$entryType|$amount|$currency|${System.currentTimeMillis()}|PortWaikato"
        val signature = hashSha256(signatureSource)

        return ledgerDao.insertEntry(
            LedgerEntity(
                title = title,
                entryType = entryType,
                currency = currency,
                amount = amount,
                description = description,
                assetManifestRef = assetManifestRef,
                digitalSignature = "SIG-D9-" + signature.take(12).uppercase(),
                d9Timestamp = "${currentD9.displayD9String} [pee dub]"
            )
        )
    }

    suspend fun insertManifest(
        title: String,
        category: String,
        details: String,
        metadataJson: String? = null
    ): Long {
        val currentD9 = Dragon9ClockEngine.calculateDragon9Time()
        val code = "MAN-D9-" + UUID.randomUUID().toString().take(6).uppercase()

        return manifestDao.insertManifest(
            ManifestEntity(
                manifestCode = code,
                title = title,
                category = category,
                details = details,
                metadataJson = metadataJson,
                d9Timestamp = "${currentD9.displayD9String} [pee dub]"
            )
        )
    }

    suspend fun insertSecurityLog(
        eventType: String,
        actor: String,
        summary: String,
        details: String,
        securityLevel: String = "INFO"
    ): Long {
        val currentD9 = Dragon9ClockEngine.calculateDragon9Time()
        return securityLogsDao.insertAndManageSize(
            SecurityLogs(
                eventType = eventType,
                actor = actor,
                summary = summary,
                details = details,
                securityLevel = securityLevel,
                d9Timestamp = "${currentD9.displayD9String} [pee dub]"
            ),
            maxLogsToKeep = 500
        )
    }

    suspend fun insertSecurityLogs(logs: List<SecurityLogs>): List<Long> {
        return securityLogsDao.insertLogs(logs)
    }

    suspend fun trimOlderSecurityLogs(maxLogsToKeep: Int = 200): Int {
        return securityLogsDao.trimOlderLogs(maxLogsToKeep)
    }

    suspend fun deleteOldestSecurityLogs(count: Int): Int {
        return securityLogsDao.deleteOldestLogs(count)
    }

    suspend fun deleteSecurityLogsOlderThan(cutoffTimestampMs: Long): Int {
        return securityLogsDao.deleteLogsOlderThan(cutoffTimestampMs)
    }

    suspend fun deleteSecurityLogsOlderThanD9(cutoffD9Timestamp: String): Int {
        return securityLogsDao.deleteLogsOlderThanD9Timestamp(cutoffD9Timestamp)
    }

    suspend fun clearSecurityLogs() {
        securityLogsDao.clearAllLogs()
    }

    suspend fun initializeDefaultsIfNeeded() {
        if (memoryDao.getMemoryCount() == 0) {
            val d9Time = Dragon9ClockEngine.calculateDragon9Time()
            memoryDao.insertMemory(
                MemoryEntity(
                    sender = "SUPER_PUFF",
                    content = "Puff Shield Active! Greetings Tim. I am your dedicated mobile companion intelligence and private digital bodyguard under 'the fluid motion of the future' framework. Anchored to New Zealand (Port Waikato / 'pee dub') context, fully synchronized with the 36-country live repository backbone. All memory persistence, economic registers, and project histories are secured.",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]",
                    category = "DIRECTIVE",
                    isImportant = true
                )
            )
            memoryDao.insertMemory(
                MemoryEntity(
                    sender = "SECURITY_CORE",
                    content = "Perimeter Scan Complete: 36 global clock nodes checked against fluidmotiontv-oss/Fluidmotiontv-clock. Zero temporal drift detected. Port Waikato anchor locked.",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]",
                    category = "SECURITY_SCAN",
                    isImportant = false
                )
            )
        }

        if (ledgerDao.getEntryCount() == 0) {
            val d9Time = Dragon9ClockEngine.calculateDragon9Time()
            ledgerDao.insertEntry(
                LedgerEntity(
                    title = "Genesis Fluidmotion Treasury Allocation",
                    entryType = "CREDIT",
                    currency = "NEC",
                    amount = 144000.0,
                    description = "Master native electronic currency reserve aligned with 1,440-minute daily reallocation standard.",
                    assetManifestRef = "GENESIS-D9-000",
                    digitalSignature = "SIG-D9-7F8A9B0C1D2E",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
            ledgerDao.insertEntry(
                LedgerEntity(
                    title = "Node Staking - 36 Global Time Clusters",
                    entryType = "CREDIT",
                    currency = "D9_CREDITS",
                    amount = 36000.0,
                    description = "Synchronized backbone stake for fluidmotiontv-oss/Fluidmotiontv-clock country network.",
                    assetManifestRef = "MAN-D9-001",
                    digitalSignature = "SIG-D9-3636NODEA91B",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
        }

        if (manifestDao.getManifestCount() == 0) {
            val d9Time = Dragon9ClockEngine.calculateDragon9Time()
            manifestDao.insertManifest(
                ManifestEntity(
                    manifestCode = "MAN-D9-001",
                    title = "36 Global Country Nodes Live Temporal Backbone",
                    category = "CLOCK_BACKBONE",
                    details = "Live repository synchronization (fluidmotiontv-oss/Fluidmotiontv-clock) providing 54-minute hour temporal coordination across 36 planetary time clusters, anchored to Port Waikato / 'pee dub'.",
                    status = "DEPLOYED",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
            manifestDao.insertManifest(
                ManifestEntity(
                    manifestCode = "MAN-D9-002",
                    title = "Dragon 9 Alternative Temporal System E-Book & Audio Suite",
                    category = "E_BOOK",
                    details = "Complete publication package for 26.66-hour day, 54-minute hours, midday/midnight intermissions, Gumroad/Payhip storefront copy, and ambient audio voiceover script.",
                    status = "ACTIVE",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
            manifestDao.insertManifest(
                ManifestEntity(
                    manifestCode = "MAN-D9-003",
                    title = "Stand-Up Comedy Localization Engine (DE/ES/FR/JA)",
                    category = "COMEDY_LOCALIZATION",
                    details = "Automated humor equivalence translation matrix with strict syllable budgeting (+/-15%), last-word punchline rule, and [pause: X.Xs] voice synthesis markers.",
                    status = "ACTIVE",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
        }

        if (securityLogsDao.getLogCount() == 0) {
            val d9Time = Dragon9ClockEngine.calculateDragon9Time()
            securityLogsDao.insertLog(
                SecurityLogs(
                    eventType = "PROTOCOL_ACTIVATION",
                    actor = "SUPER_PUFF",
                    summary = "Puff Shield Genesis Protocol Initialized",
                    details = "Dedicated bodyguard instance activated for Tim. Identity anchors bound to Port Waikato ('pee dub'). Temporal heartbeat locked to Dragon 9 54-minute hour standard.",
                    securityLevel = "GUARD_SECURE",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
            securityLogsDao.insertLog(
                SecurityLogs(
                    eventType = "TEMPORAL_SYNC",
                    actor = "SECURITY_CORE",
                    summary = "36 Global Country Nodes Synchronized",
                    details = "Verified temporal integrity against fluidmotiontv-oss/Fluidmotiontv-clock network. Midday/midnight intermission calculations calibrated.",
                    securityLevel = "INFO",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
            securityLogsDao.insertLog(
                SecurityLogs(
                    eventType = "PERIMETER_SCAN",
                    actor = "SECURITY_CORE",
                    summary = "Perimeter Integrity Secure",
                    details = "Memory persistence vault, native electronic currency register, and digital bodyguard protocols active with 0 vulnerability vectors detected.",
                    securityLevel = "GUARD_SECURE",
                    d9Timestamp = "${d9Time.displayD9String} [pee dub]"
                )
            )
        }
    }

    private fun hashSha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
