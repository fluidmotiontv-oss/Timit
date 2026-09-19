package com.example.temporal

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class IntermissionType {
    NONE,
    MIDDAY_SOLAR_ZENITH,
    MIDNIGHT_RESET
}

data class Dragon9Time(
    val anchorName: String = "Port Waikato / 'pee dub', NZ",
    val timeZone: String = "Pacific/Auckland",
    val gregorianFormatted: String,
    val gregorianDate: String,
    val totalMinutesOfDay: Int,
    val dragonHour: Int,
    val dragonMinute: Int,
    val dragonSecond: Int,
    val intermission: IntermissionType,
    val intermissionMinute: Int = 0,
    val dailyProgressPercent: Float,
    val hourProgressPercent: Float,
    val displayD9String: String,
    val statusSummary: String
)

data class CountryClockNode(
    val id: Int,
    val country: String,
    val city: String,
    val flagEmoji: String,
    val zoneId: String,
    val utcOffsetString: String,
    val isAnchor: Boolean = false,
    val d9Hour: Int = 0,
    val d9Minute: Int = 0,
    val intermissionActive: Boolean = false,
    val gregorianTime: String = "",
    val nodeStatus: String = "SYNCED_TO_PEE_DUB"
)

object Dragon9ClockEngine {
    val PEE_DUB_ZONE: ZoneId = ZoneId.of("Pacific/Auckland")
    private val gregorianTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US)
    private val gregorianDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US)
    private val nodeTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    // 36 Global Country Nodes from the repository backbone fluidmotiontv-oss/Fluidmotiontv-clock
    val GLOBAL_36_NODES = listOf(
        CountryClockNode(1, "New Zealand", "Port Waikato ('pee dub')", "🇳🇿", "Pacific/Auckland", "UTC+12/+13", isAnchor = true),
        CountryClockNode(2, "Australia", "Sydney", "🇦🇺", "Australia/Sydney", "UTC+10/+11"),
        CountryClockNode(3, "Fiji", "Suva", "🇫🇯", "Pacific/Fiji", "UTC+12"),
        CountryClockNode(4, "Japan", "Tokyo", "🇯🇵", "Asia/Tokyo", "UTC+9"),
        CountryClockNode(5, "South Korea", "Seoul", "🇰🇷", "Asia/Seoul", "UTC+9"),
        CountryClockNode(6, "Singapore", "Singapore", "🇸🇬", "Asia/Singapore", "UTC+8"),
        CountryClockNode(7, "China", "Shanghai", "🇨🇳", "Asia/Shanghai", "UTC+8"),
        CountryClockNode(8, "Philippines", "Manila", "🇵🇭", "Asia/Manila", "UTC+8"),
        CountryClockNode(9, "Thailand", "Bangkok", "🇹🇭", "Asia/Bangkok", "UTC+7"),
        CountryClockNode(10, "Indonesia", "Jakarta", "🇮🇩", "Asia/Jakarta", "UTC+7"),
        CountryClockNode(11, "India", "Mumbai", "🇮🇳", "Asia/Kolkata", "UTC+5:30"),
        CountryClockNode(12, "United Arab Emirates", "Dubai", "🇦🇪", "Asia/Dubai", "UTC+4"),
        CountryClockNode(13, "Kenya", "Nairobi", "🇰🇪", "Africa/Nairobi", "UTC+3"),
        CountryClockNode(14, "Egypt", "Cairo", "🇪🇬", "Africa/Cairo", "UTC+2"),
        CountryClockNode(15, "Greece", "Athens", "🇬🇷", "Europe/Athens", "UTC+2/+3"),
        CountryClockNode(16, "South Africa", "Johannesburg", "🇿🇦", "Africa/Johannesburg", "UTC+2"),
        CountryClockNode(17, "Italy", "Rome", "🇮🇹", "Europe/Rome", "UTC+1/+2"),
        CountryClockNode(18, "Germany", "Berlin", "🇩🇪", "Europe/Berlin", "UTC+1/+2"),
        CountryClockNode(19, "France", "Paris", "🇫🇷", "Europe/Paris", "UTC+1/+2"),
        CountryClockNode(20, "United Kingdom", "London", "🇬🇧", "Europe/London", "UTC+0/+1"),
        CountryClockNode(21, "Spain", "Madrid", "🇪🇸", "Europe/Madrid", "UTC+1/+2"),
        CountryClockNode(22, "Iceland", "Reykjavik", "🇮🇸", "Atlantic/Reykjavik", "UTC+0"),
        CountryClockNode(23, "Brazil", "São Paulo", "🇧🇷", "America/Sao_Paulo", "UTC-3"),
        CountryClockNode(24, "Argentina", "Buenos Aires", "🇦🇷", "America/Argentina/Buenos_Aires", "UTC-3"),
        CountryClockNode(25, "Chile", "Santiago", "🇨🇱", "America/Santiago", "UTC-4/-3"),
        CountryClockNode(26, "Colombia", "Bogotá", "🇨🇴", "America/Bogota", "UTC-5"),
        CountryClockNode(27, "Mexico", "Mexico City", "🇲🇽", "America/Mexico_City", "UTC-6"),
        CountryClockNode(28, "United States", "New York (East)", "🇺🇸", "America/New_York", "UTC-5/-4"),
        CountryClockNode(29, "Canada", "Toronto", "🇨🇦", "America/Toronto", "UTC-5/-4"),
        CountryClockNode(30, "United States", "Chicago (Central)", "🇺🇸", "America/Chicago", "UTC-6/-5"),
        CountryClockNode(31, "United States", "Denver (Mountain)", "🇺🇸", "America/Denver", "UTC-7/-6"),
        CountryClockNode(32, "United States", "Los Angeles (West)", "🇺🇸", "America/Los_Angeles", "UTC-8/-7"),
        CountryClockNode(33, "Canada", "Vancouver", "🇨🇦", "America/Vancouver", "UTC-8/-7"),
        CountryClockNode(34, "United States", "Honolulu (Hawaii)", "🇺🇸", "Pacific/Honolulu", "UTC-10"),
        CountryClockNode(35, "French Polynesia", "Papeete", "🇵🇫", "Pacific/Tahiti", "UTC-10"),
        CountryClockNode(36, "Samoa", "Apia", "🇼🇸", "Pacific/Apia", "UTC+13")
    )

    fun calculateDragon9Time(instant: Instant = Instant.now(), zone: ZoneId = PEE_DUB_ZONE): Dragon9Time {
        val zonedDateTime = ZonedDateTime.ofInstant(instant, zone)
        val secondOfDay = zonedDateTime.toLocalTime().toSecondOfDay()
        val totalMinutesOfDay = secondOfDay / 60
        val secondInMinute = secondOfDay % 60

        // 1440 standard minutes allocated to Dragon 9:
        // 26 hours * 54 minutes = 1404 minutes.
        // Midday intermission: 18 minutes (after 13 hours = 702m to 720m)
        // Midnight intermission: 18 minutes (after 26 hours = 1422m to 1440m)
        val intermissionType: IntermissionType
        val intermissionMin: Int
        val d9Hour: Int
        val d9Minute: Int

        when {
            totalMinutesOfDay in 702 until 720 -> {
                intermissionType = IntermissionType.MIDDAY_SOLAR_ZENITH
                intermissionMin = totalMinutesOfDay - 702 + 1
                d9Hour = 13
                d9Minute = 53
            }
            totalMinutesOfDay >= 1422 -> {
                intermissionType = IntermissionType.MIDNIGHT_RESET
                intermissionMin = totalMinutesOfDay - 1422 + 1
                d9Hour = 26
                d9Minute = 53
            }
            else -> {
                intermissionType = IntermissionType.NONE
                intermissionMin = 0
                val activeMinute = if (totalMinutesOfDay < 702) {
                    totalMinutesOfDay
                } else {
                    totalMinutesOfDay - 18 // subtract midday intermission
                }
                d9Hour = (activeMinute / 54).coerceIn(0, 26)
                d9Minute = (activeMinute % 54).coerceIn(0, 53)
            }
        }

        // Dragon 9 second scaled to 54-second flow
        val d9Second = ((secondInMinute * 54) / 60).coerceIn(0, 53)

        val dailyProgressPercent = (totalMinutesOfDay.toFloat() / 1440f).coerceIn(0f, 1f)
        val hourProgressPercent = (d9Minute.toFloat() / 54f).coerceIn(0f, 1f)

        val displayString = when (intermissionType) {
            IntermissionType.MIDDAY_SOLAR_ZENITH -> "D9 ZENITH RECHARGE [M$intermissionMin/18]"
            IntermissionType.MIDNIGHT_RESET -> "D9 MIDNIGHT RESET [M$intermissionMin/18]"
            IntermissionType.NONE -> String.format(Locale.US, "D9 %02d:%02d:%02d", d9Hour, d9Minute, d9Second)
        }

        val summary = when (intermissionType) {
            IntermissionType.MIDDAY_SOLAR_ZENITH -> "Midday Intermission Active (Solar Zenith Reallocation)"
            IntermissionType.MIDNIGHT_RESET -> "Midnight Intermission Active (Harmonic Cycle Reset)"
            IntermissionType.NONE -> "Hour $d9Hour of 26.66 • Active 54m Pulse ($d9Minute/54m)"
        }

        return Dragon9Time(
            gregorianFormatted = zonedDateTime.format(gregorianTimeFormatter),
            gregorianDate = zonedDateTime.format(gregorianDateFormatter),
            totalMinutesOfDay = totalMinutesOfDay,
            dragonHour = d9Hour,
            dragonMinute = d9Minute,
            dragonSecond = d9Second,
            intermission = intermissionType,
            intermissionMinute = intermissionMin,
            dailyProgressPercent = dailyProgressPercent,
            hourProgressPercent = hourProgressPercent,
            displayD9String = displayString,
            statusSummary = summary
        )
    }

    fun computeGlobalNodes(instant: Instant = Instant.now()): List<CountryClockNode> {
        return GLOBAL_36_NODES.map { node ->
            try {
                val nodeZone = ZoneId.of(node.zoneId)
                val d9Time = calculateDragon9Time(instant, nodeZone)
                val zonedDateTime = ZonedDateTime.ofInstant(instant, nodeZone)
                node.copy(
                    d9Hour = d9Time.dragonHour,
                    d9Minute = d9Time.dragonMinute,
                    intermissionActive = d9Time.intermission != IntermissionType.NONE,
                    gregorianTime = zonedDateTime.format(nodeTimeFormatter),
                    nodeStatus = if (node.isAnchor) "PEE_DUB_ANCHOR_LOCKED" else "SYNCHRONIZED"
                )
            } catch (e: Exception) {
                node.copy(
                    nodeStatus = "OFFLINE_FALLBACK"
                )
            }
        }
    }
}
