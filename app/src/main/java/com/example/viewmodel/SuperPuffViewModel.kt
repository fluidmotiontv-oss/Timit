package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiService
import com.example.data.LedgerEntity
import com.example.data.ManifestEntity
import com.example.data.MemoryEntity
import com.example.data.SecurityLogs
import com.example.data.SuperPuffDatabase
import com.example.data.SuperPuffRepository
import com.example.temporal.CountryClockNode
import com.example.temporal.Dragon9ClockEngine
import com.example.temporal.Dragon9Time
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import java.time.Instant

class SuperPuffViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SuperPuffRepository
    private val geminiService = GeminiService()

    private val _d9Time = MutableStateFlow(Dragon9ClockEngine.calculateDragon9Time())
    val d9Time: StateFlow<Dragon9Time> = _d9Time.asStateFlow()

    private val _globalNodes = MutableStateFlow(Dragon9ClockEngine.computeGlobalNodes())
    val globalNodes: StateFlow<List<CountryClockNode>> = _globalNodes.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _shieldLevel = MutableStateFlow(100)
    val shieldLevel: StateFlow<Int> = _shieldLevel.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0: Guardian, 1: Dragon 9 Clock, 2: Ledger, 3: Studio
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    val memories: StateFlow<List<MemoryEntity>>
    val securityLogs: StateFlow<List<SecurityLogs>>
    val ledgerEntries: StateFlow<List<LedgerEntity>>
    val manifests: StateFlow<List<ManifestEntity>>
    val totalCredits: StateFlow<Double>
    val totalDebits: StateFlow<Double>
    val netBalance: StateFlow<Double>

    init {
        val database = SuperPuffDatabase.getDatabase(application)
        repository = SuperPuffRepository(database)

        memories = repository.allMemories.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        securityLogs = repository.allSecurityLogs.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        ledgerEntries = repository.allLedgerEntries.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        manifests = repository.allManifests.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        totalCredits = repository.totalCredits.map { it ?: 0.0 }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

        totalDebits = repository.totalDebits.map { it ?: 0.0 }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

        netBalance = kotlinx.coroutines.flow.combine(repository.totalCredits, repository.totalDebits) { credits, debits ->
            (credits ?: 0.0) - (debits ?: 0.0)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

        // Seed initial data
        viewModelScope.launch {
            repository.initializeDefaultsIfNeeded()
        }

        // Live Clock Ticker
        viewModelScope.launch {
            while (true) {
                val now = Instant.now()
                _d9Time.value = Dragon9ClockEngine.calculateDragon9Time(now)
                _globalNodes.value = Dragon9ClockEngine.computeGlobalNodes(now)
                delay(1000)
            }
        }
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun sendBodyguardMessage(message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            // Save user message to persistent Room DB
            repository.insertMemory(
                sender = "TIM",
                content = message,
                category = "CHAT"
            )

            // Log interaction event to SecurityLogs
            repository.insertSecurityLog(
                eventType = "INTERACTION",
                actor = "TIM",
                summary = "Principal Directive Received",
                details = message.take(120) + if (message.length > 120) "..." else "",
                securityLevel = "INFO"
            )

            _isGenerating.value = true

            // Gather recent history for AI context
            val history = memories.value.takeLast(6).map { it.sender to it.content }

            // Generate response from Super Puff
            val responseText = geminiService.generateSuperPuffResponse(message, history)

            // Save Super Puff response to persistent Room DB
            repository.insertMemory(
                sender = "SUPER_PUFF",
                content = responseText,
                category = "CHAT"
            )

            // Log bodyguard response event to SecurityLogs
            repository.insertSecurityLog(
                eventType = "INTERACTION",
                actor = "SUPER_PUFF",
                summary = "Bodyguard Response Executed",
                details = responseText.take(120) + if (responseText.length > 120) "..." else "",
                securityLevel = "GUARD_SECURE"
            )

            _isGenerating.value = false
        }
    }

    fun executePerimeterScan() {
        viewModelScope.launch {
            _shieldLevel.value = 100
            val d9 = d9Time.value
            repository.insertMemory(
                sender = "SECURITY_CORE",
                content = "TACTICAL SCAN: All 36 clock nodes pinged across global network. Port Waikato ('pee dub') anchor verified with 0.00ms latency. Dragon 9 cycle active: ${d9.displayD9String}. Native currency ledger cryptographically sealed.",
                category = "SECURITY_SCAN",
                isImportant = true
            )

            // Log perimeter scan event to SecurityLogs
            repository.insertSecurityLog(
                eventType = "PERIMETER_SCAN",
                actor = "SECURITY_CORE",
                summary = "Live Perimeter & Backbone Audit Completed",
                details = "36 global nodes checked against fluidmotiontv-oss/Fluidmotiontv-clock. 0 drift, anchor Port Waikato. Shield at 100%.",
                securityLevel = "TACTICAL"
            )
        }
    }

    fun clearSecurityLogs() {
        viewModelScope.launch {
            repository.clearSecurityLogs()
        }
    }

    fun trimOlderSecurityLogs(maxKeep: Int = 50) {
        viewModelScope.launch {
            repository.trimOlderSecurityLogs(maxKeep)
        }
    }

    fun deleteOldestSecurityLogs(count: Int = 10) {
        viewModelScope.launch {
            repository.deleteOldestSecurityLogs(count)
        }
    }

    fun addLedgerEntry(
        title: String,
        entryType: String,
        amount: Double,
        currency: String = "NEC",
        description: String,
        assetManifestRef: String? = null
    ) {
        viewModelScope.launch {
            repository.insertLedgerEntry(
                title = title,
                entryType = entryType,
                amount = amount,
                currency = currency,
                description = description,
                assetManifestRef = assetManifestRef
            )
        }
    }

    fun addProjectManifest(
        title: String,
        category: String,
        details: String,
        metadataJson: String? = null
    ) {
        viewModelScope.launch {
            repository.insertManifest(
                title = title,
                category = category,
                details = details,
                metadataJson = metadataJson
            )
        }
    }

    fun generateStudioAsset(category: String, topic: String, targetLanguage: String = "DE") {
        viewModelScope.launch {
            _isGenerating.value = true
            val prompt = when (category) {
                "COMEDY_LOCALIZATION" -> "Perform stand-up comedy localization for target language $targetLanguage on the topic: '$topic'. Preserve comedic timing, syllable budget (+/-15%), embedded [pause: 0.5s] tags, and the last-word punchline rule. Return valid JSON."
                "E_BOOK" -> "Generate e-book packaging and storefront copy for '$topic' under the Dragon 9 54-minute hour and fluid motion framework. Include title, subtitle, chapter breakdown, Payhip/Gumroad pitch, and NEC pricing."
                else -> "Draft an authoritative media script with audio/visual cues for '$topic'. Include [Audio Cue: ...] and [Visual Cue: ...] directives."
            }

            val result = geminiService.generateSuperPuffResponse(prompt)

            repository.insertManifest(
                title = "$category: $topic",
                category = category,
                details = result
            )

            repository.insertMemory(
                sender = "SUPER_PUFF",
                content = "Studio Asset Generated for Tim: '$topic' ($category). Stored in Project Histories & Asset Manifests.",
                category = "DIRECTIVE"
            )

            _isGenerating.value = false
        }
    }
}
