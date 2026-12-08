package com.example.model

import java.net.URLEncoder
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

enum class ServiceType(
    val shortLabel: String,
    val subLabel: String,
    val quoteLabel: String,
    val multiplier: Double,
    val rrule: String?,
    val recurrenceDisplay: String?,
    val isWalkthrough: Boolean = false
) {
    WALKTHROUGH(
        shortLabel = "1-Hr Walkthrough",
        subLabel = "(Free Meeting)",
        quoteLabel = "1-Hour Walkthrough",
        multiplier = 0.0,
        rrule = null,
        recurrenceDisplay = null,
        isWalkthrough = true
    ),
    BIWEEKLY(
        shortLabel = "Bi-Weekly Clean",
        subLabel = "(Every 2 Weeks)",
        quoteLabel = "Bi-Weekly Cleaning",
        multiplier = 1.10,
        rrule = "FREQ=WEEKLY;INTERVAL=2",
        recurrenceDisplay = "Repeats Bi-Weekly"
    ),
    DEEP(
        shortLabel = "First-Time Deep",
        subLabel = "(Heavy Scrub)",
        quoteLabel = "First-Time Deep Clean",
        multiplier = 1.80,
        rrule = null,
        recurrenceDisplay = null
    ),
    WEEKLY(
        shortLabel = "Weekly Clean",
        subLabel = "(Every Week)",
        quoteLabel = "Weekly Cleaning",
        multiplier = 1.00,
        rrule = "FREQ=WEEKLY",
        recurrenceDisplay = "Repeats Weekly"
    ),
    MONTHLY(
        shortLabel = "Monthly Clean",
        subLabel = "(Once a Month)",
        quoteLabel = "Monthly Cleaning",
        multiplier = 1.25,
        rrule = "FREQ=MONTHLY",
        recurrenceDisplay = "Repeats Monthly"
    ),
    MOVE(
        shortLabel = "Move-In / Out",
        subLabel = "(Empty House)",
        quoteLabel = "Move-In / Move-Out Clean",
        multiplier = 2.00,
        rrule = null,
        recurrenceDisplay = null
    );

    companion object {
        fun fromNameSafe(name: String): ServiceType =
            entries.firstOrNull { it.name == name } ?: BIWEEKLY
    }
}

enum class StoriesOption(
    val storiesCount: Int,
    val title: String,
    val feeLabel: String,
    val fee: Int
) {
    ONE_STORY(1, "1 Floor", "$0", 0),
    TWO_STORY(2, "2 Floors", "+$20", 20);

    companion object {
        fun fromCountSafe(count: Int): StoriesOption =
            entries.firstOrNull { it.storiesCount == count } ?: TWO_STORY
    }
}

enum class ConditionOption(
    val title: String,
    val shortTitle: String,
    val feeLabel: String,
    val fee: Int
) {
    LIGHT("Normal", "Normal", "$0", 0),
    MODERATE("Extra Dirty", "Extra Dirty", "+$25", 25),
    HEAVY("Very Heavy", "Very Heavy", "+$55", 55);

    companion object {
        fun fromNameSafe(name: String): ConditionOption =
            entries.firstOrNull { it.name == name } ?: LIGHT
    }
}

enum class QuoteAddon(
    val label: String,
    val calendarLabel: String,
    val amount: Int,
    val isCredit: Boolean = false
) {
    FRIDGE("Inside Fridge", "Inside Fridge", 45),
    OVEN("Inside Oven", "Inside Oven", 50),
    CABINETS("Inside Cabinets", "Inside Cabinets", 60),
    WINDOWS("Inside Windows", "Inside Windows", 75),
    BASEBOARDS("Baseboards", "Baseboards", 45),
    PETS("Heavy Pet Hair", "Heavy Pet Hair", 30),
    TRAVEL("Far Drive", "Far Drive", 20),
    CLIENT_SUPPLIES("Use Their Supplies", "Use Their Supplies", -15, isCredit = true);

    val formattedPrice: String
        get() = if (amount >= 0) "+$$amount" else "-$${-amount}"

    companion object {
        fun fromCsv(csv: String): Set<QuoteAddon> {
            if (csv.isBlank()) return emptySet()
            return csv.split(",")
                .mapNotNull { token -> entries.firstOrNull { it.name == token.trim() } }
                .toSet()
        }
    }
}

/**
 * API-24-compatible local date holder (month is 1..12).
 */
data class ScheduleDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int
) {
    fun toUtcMidnightMillis(): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, dayOfMonth, 0, 0, 0)
        }
        return cal.timeInMillis
    }

    fun formatDisplay(): String {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, dayOfMonth)
        }
        val dayName = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.US) ?: ""
        val monthName = cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.US) ?: ""
        return "$dayName, $monthName $dayOfMonth"
    }

    fun toIsoString(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)

    companion object {
        fun tomorrow(): ScheduleDate {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            return ScheduleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromUtcMidnightMillis(utcMillis: Long): ScheduleDate {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = utcMillis
            }
            return ScheduleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromIsoString(iso: String): ScheduleDate {
            val parts = iso.split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
                    return ScheduleDate(y, m, d)
                }
            }
            return tomorrow()
        }
    }
}

data class QuoteInput(
    val clientName: String = "",
    val clientPhone: String = "",
    val serviceType: ServiceType = ServiceType.BIWEEKLY,
    val bedrooms: Int = 3,
    val fullBaths: Int = 2,
    val halfBaths: Int = 0,
    val stories: StoriesOption = StoriesOption.TWO_STORY,
    val condition: ConditionOption = ConditionOption.LIGHT,
    val selectedAddons: Set<QuoteAddon> = emptySet(),
    val jobDate: ScheduleDate = ScheduleDate.tomorrow(),
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val jobAddress: String = "",
    val entryNotes: String = ""
)

data class QuoteBreakdownLine(
    val label: String,
    val detail: String,
    val amount: Int,
    val isCredit: Boolean = false
)

data class CalendarEventSpec(
    val title: String,
    val description: String,
    val location: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationMinutes: Int,
    val rrule: String?,
    val timeWindowLabel: String,
    val googleCalendarWebUrl: String
)

data class QuoteResult(
    val isWalkthrough: Boolean,
    val baseCore: Int,
    val scaledBase: Double,
    val stairFee: Int,
    val conditionFee: Int,
    val addonsTotal: Int,
    val total: Int,
    val estimatedHours: Double,
    val effectiveHourlyRate: Int,
    val ongoingBiweekly: Int,
    val showOngoingBiweekly: Boolean,
    val clientMessage: String,
    val breakdownLines: List<QuoteBreakdownLine>,
    val calendarEvent: CalendarEventSpec
)

object WalkthroughChecklistDefaults {
    val questions: List<String> = listOf(
        "How many bedrooms and bathrooms need cleaning?",
        "Are any rooms off-limits or skipped?",
        "Do you have pets? Any doors that must stay shut?",
        "Any stone counters or wood floors needing special cleaner?",
        "What are your top 2 priorities for the house?",
        "How will I get in? (Lockbox, garage code, or someone home?)"
    )
}

object QuoteCalculator {
    const val MIN_BEDROOMS = 0
    const val MAX_BEDROOMS = 10
    const val MIN_FULL_BATHS = 0
    const val MAX_FULL_BATHS = 10
    const val MIN_HALF_BATHS = 0
    const val MAX_HALF_BATHS = 10

    private const val CORE_FLAT_BASE = 75
    private const val PER_BEDROOM = 12
    private const val PER_FULL_BATH = 25
    private const val PER_HALF_BATH = 12
    private const val MINIMUM_QUOTE = 100
    private const val TARGET_HOURLY_DIVISOR = 48.0

    fun calculate(input: QuoteInput): QuoteResult {
        val beds = input.bedrooms.coerceIn(MIN_BEDROOMS, MAX_BEDROOMS)
        val fullBaths = input.fullBaths.coerceIn(MIN_FULL_BATHS, MAX_FULL_BATHS)
        val halfBaths = input.halfBaths.coerceIn(MIN_HALF_BATHS, MAX_HALF_BATHS)
        val clampedInput = input.copy(
            bedrooms = beds,
            fullBaths = fullBaths,
            halfBaths = halfBaths
        )

        val baseCore = CORE_FLAT_BASE +
            (beds * PER_BEDROOM) +
            (fullBaths * PER_FULL_BATH) +
            (halfBaths * PER_HALF_BATH)

        val stairFee = clampedInput.stories.fee
        val conditionFee = clampedInput.condition.fee
        val addonsNet = clampedInput.selectedAddons.sumOf { it.amount }
        val biweeklyBallpark = (((baseCore * ServiceType.BIWEEKLY.multiplier) + stairFee) / 5.0).roundToInt() * 5

        if (clampedInput.serviceType.isWalkthrough) {
            val message = buildWalkthroughMessage(clampedInput)
            val calendarEvent = buildCalendarEvent(
                input = clampedInput,
                total = 0,
                estimatedHours = 1.0,
                ongoingBiweekly = biweeklyBallpark
            )
            return QuoteResult(
                isWalkthrough = true,
                baseCore = baseCore,
                scaledBase = 0.0,
                stairFee = stairFee,
                conditionFee = conditionFee,
                addonsTotal = addonsNet,
                total = 0,
                estimatedHours = 1.0,
                effectiveHourlyRate = 0,
                ongoingBiweekly = biweeklyBallpark,
                showOngoingBiweekly = true,
                clientMessage = message,
                breakdownLines = listOf(
                    QuoteBreakdownLine(
                        label = "1-Hour Walkthrough Meeting",
                        detail = "Free on-site estimate (blocks 1 hr)",
                        amount = 0
                    ),
                    QuoteBreakdownLine(
                        label = "Bi-Weekly Ballpark Reference",
                        detail = "$beds bed / ${formatBathShort(fullBaths, halfBaths)}, ${clampedInput.stories.title}",
                        amount = biweeklyBallpark
                    )
                ),
                calendarEvent = calendarEvent
            )
        }

        val scaledBase = baseCore * clampedInput.serviceType.multiplier
        val totalAdjustments = conditionFee + stairFee + addonsNet
        val rawSum = scaledBase + totalAdjustments
        val roundedTotal = ((rawSum / 5.0).roundToInt()) * 5
        val total = max(MINIMUM_QUOTE, roundedTotal)

        val estimatedHours = ((total / TARGET_HOURLY_DIVISOR) * 10.0).roundToInt() / 10.0
        val effectiveHourlyRate = if (estimatedHours > 0.0) {
            (total / estimatedHours).roundToInt()
        } else {
            0
        }

        val recurringPets = if (QuoteAddon.PETS in clampedInput.selectedAddons) QuoteAddon.PETS.amount else 0
        val recurringTravel = if (QuoteAddon.TRAVEL in clampedInput.selectedAddons) QuoteAddon.TRAVEL.amount else 0
        val recurringSupplies = if (QuoteAddon.CLIENT_SUPPLIES in clampedInput.selectedAddons) QuoteAddon.CLIENT_SUPPLIES.amount else 0
        val ongoingBiweeklyRaw = (baseCore * ServiceType.BIWEEKLY.multiplier) +
            stairFee +
            recurringPets +
            recurringTravel +
            recurringSupplies
        val ongoingBiweekly = ((ongoingBiweeklyRaw / 5.0).roundToInt()) * 5
        val showOngoingBiweekly = clampedInput.serviceType == ServiceType.DEEP

        val breakdownLines = buildList {
            val bathSummary = if (halfBaths > 0) "$fullBaths full, $halfBaths half bath" else "$fullBaths full bath"
            add(
                QuoteBreakdownLine(
                    label = "Core Base & Rooms",
                    detail = "Core $75 + $beds bed, $bathSummary",
                    amount = baseCore
                )
            )
            val multiplierDelta = (scaledBase - baseCore).roundToInt()
            if (multiplierDelta != 0) {
                add(
                    QuoteBreakdownLine(
                        label = clampedInput.serviceType.quoteLabel,
                        detail = "Service scope adjustment",
                        amount = multiplierDelta
                    )
                )
            }
            if (stairFee > 0) {
                add(
                    QuoteBreakdownLine(
                        label = "${clampedInput.stories.title} Buffer",
                        detail = "Multi-level stairs",
                        amount = stairFee
                    )
                )
            }
            if (conditionFee > 0) {
                add(
                    QuoteBreakdownLine(
                        label = clampedInput.condition.title,
                        detail = "Extra buildup & detail",
                        amount = conditionFee
                    )
                )
            }
            QuoteAddon.entries.filter { it in clampedInput.selectedAddons }.forEach { addon ->
                add(
                    QuoteBreakdownLine(
                        label = addon.label,
                        detail = if (addon.isCredit) "Supply discount" else "Selected extra task",
                        amount = addon.amount,
                        isCredit = addon.isCredit
                    )
                )
            }
        }

        val clientMessage = buildCleaningMessage(
            input = clampedInput,
            total = total,
            ongoingBiweekly = ongoingBiweekly
        )

        val calendarEvent = buildCalendarEvent(
            input = clampedInput,
            total = total,
            estimatedHours = estimatedHours,
            ongoingBiweekly = ongoingBiweekly
        )

        return QuoteResult(
            isWalkthrough = false,
            baseCore = baseCore,
            scaledBase = scaledBase,
            stairFee = stairFee,
            conditionFee = conditionFee,
            addonsTotal = addonsNet,
            total = total,
            estimatedHours = estimatedHours,
            effectiveHourlyRate = effectiveHourlyRate,
            ongoingBiweekly = ongoingBiweekly,
            showOngoingBiweekly = showOngoingBiweekly,
            clientMessage = clientMessage,
            breakdownLines = breakdownLines,
            calendarEvent = calendarEvent
        )
    }

    fun formatTime12Hour(hour24: Int, minute: Int): String {
        val period = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun formatBathShort(fullBaths: Int, halfBaths: Int): String = when {
        halfBaths == 1 -> "$fullBaths.5 bath"
        halfBaths > 1 -> "$fullBaths full / $halfBaths half bath"
        else -> "$fullBaths bath"
    }

    private fun buildWalkthroughMessage(input: QuoteInput): String {
        val trimmedName = input.clientName.trim()
        val greeting = if (trimmedName.isNotEmpty()) "Hi $trimmedName! " else "Hi! "
        val dateText = input.jobDate.formatDisplay()
        val timeText = formatTime12Hour(input.startHour, input.startMinute)
        val addressPart = input.jobAddress.trim().let { addr ->
            if (addr.isNotEmpty()) " at $addr" else ""
        }
        return "${greeting}Just confirming our free 1-hour house cleaning walkthrough on $dateText at $timeText$addressPart. Looking forward to meeting you—let me know if anything comes up!"
    }

    private fun buildCleaningMessage(
        input: QuoteInput,
        total: Int,
        ongoingBiweekly: Int
    ): String {
        val trimmedName = input.clientName.trim()
        val greeting = if (trimmedName.isNotEmpty()) "Hi $trimmedName! " else "Hi! "
        val bathText = formatBathShort(input.fullBaths, input.halfBaths)

        val sb = StringBuilder()
        sb.append(
            "${greeting}Based on a ${input.stories.storiesCount}-floor, ${input.bedrooms} bed / $bathText home, " +
                "your estimated flat rate for a ${input.serviceType.quoteLabel} is $$total (all supplies & equipment included)."
        )
        if (input.serviceType == ServiceType.DEEP) {
            sb.append(" After the initial deep clean, ongoing bi-weekly cleaning would be $$ongoingBiweekly/visit.")
        }
        sb.append(" Let me know if you'd like to lock in a date!")
        return sb.toString()
    }

    private fun buildCalendarEvent(
        input: QuoteInput,
        total: Int,
        estimatedHours: Double,
        ongoingBiweekly: Int
    ): CalendarEventSpec {
        val clientName = input.clientName.trim().ifEmpty { "Client" }
        val phone = input.clientPhone.trim()
        val address = input.jobAddress.trim()
        val entryNotes = input.entryNotes.trim()

        val startCal = Calendar.getInstance().apply {
            clear()
            set(
                input.jobDate.year,
                input.jobDate.month - 1,
                input.jobDate.dayOfMonth,
                input.startHour,
                input.startMinute,
                0
            )
        }
        val durationMins = if (input.serviceType.isWalkthrough) {
            60
        } else {
            ceil((estimatedHours * 60.0) / 30.0).toInt() * 30
        }
        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.MINUTE, durationMins)
        }

        val title = if (input.serviceType.isWalkthrough) {
            "Walkthrough: $clientName (FREE 1-Hr Meeting)"
        } else {
            "House Cleaning: $clientName ($$total - ${input.serviceType.quoteLabel})"
        }
        val bathText = when {
            input.halfBaths == 1 -> "${input.fullBaths}.5 Bath"
            input.halfBaths > 1 -> "${input.fullBaths} Full / ${input.halfBaths} Half Bath"
            else -> "${input.fullBaths} Bath"
        }
        val hoursDisplay = String.format(Locale.US, "%.1f", estimatedHours)
        val orderedAddons = QuoteAddon.entries
            .filter { it in input.selectedAddons }
            .map { it.calendarLabel }

        val detailsLines = buildList {
            add("Client: $clientName")
            if (phone.isNotEmpty()) {
                add("Phone: $phone")
            }
            add("Service: ${input.serviceType.quoteLabel}")
            if (input.serviceType.isWalkthrough) {
                add("Meeting: Free 1-Hour Walkthrough (Bi-Weekly Ballpark: ~$$ongoingBiweekly)")
            } else {
                add("Quoted Rate: $$total (Est. $hoursDisplay hrs)")
            }
            add("Home Specs: ${input.stories.title}, ${input.bedrooms} Bed / $bathText")
            if (!input.serviceType.isWalkthrough && orderedAddons.isNotEmpty()) {
                add("Extra Tasks: ${orderedAddons.joinToString(", ")}")
            }
            if (entryNotes.isNotEmpty()) {
                add("Notes: $entryNotes")
            }
            if (input.serviceType == ServiceType.DEEP) {
                add("Follow-Up Bi-Weekly Rate: $$ongoingBiweekly/visit")
            }
        }
        val description = detailsLines.joinToString("\n")

        val startLabel = formatTime12Hour(startCal.get(Calendar.HOUR_OF_DAY), startCal.get(Calendar.MINUTE))
        val endLabel = formatTime12Hour(endCal.get(Calendar.HOUR_OF_DAY), endCal.get(Calendar.MINUTE))
        val blockHrs = if (durationMins == 60) "1 hr" else "${String.format(Locale.US, "%.1f", durationMins / 60.0)} hr"
        val timeWindowLabel = "$startLabel – $endLabel ($blockHrs block)"

        val gcalDates = "${formatGCalTimestamp(startCal)}/${formatGCalTimestamp(endCal)}"
        val webUrlBuilder = StringBuilder("https://calendar.google.com/calendar/render?action=TEMPLATE")
            .append("&text=").append(urlEncode(title))
            .append("&dates=").append(urlEncode(gcalDates))
            .append("&details=").append(urlEncode(description))
            .append("&location=").append(urlEncode(address))

        input.serviceType.rrule?.let { rule ->
            webUrlBuilder.append("&recur=").append(urlEncode("RRULE:$rule"))
        }

        return CalendarEventSpec(
            title = title,
            description = description,
            location = address,
            startTimeMillis = startCal.timeInMillis,
            endTimeMillis = endCal.timeInMillis,
            durationMinutes = durationMins,
            rrule = input.serviceType.rrule,
            timeWindowLabel = timeWindowLabel,
            googleCalendarWebUrl = webUrlBuilder.toString()
        )
    }

    private fun formatGCalTimestamp(cal: Calendar): String {
        return String.format(
            Locale.US,
            "%04d%02d%02dT%02d%02d00",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE)
        )
    }

    private fun urlEncode(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
