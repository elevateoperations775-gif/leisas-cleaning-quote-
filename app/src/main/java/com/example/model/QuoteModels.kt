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
    val quoteLabel: String,
    val multiplier: Double,
    val multiplierBadge: String,
    val rrule: String?,
    val recurrenceDisplay: String?
) {
    WEEKLY("Weekly", "Weekly Maintenance", 1.00, "1.0x", "FREQ=WEEKLY", "Repeats Weekly"),
    BIWEEKLY("Bi-Weekly", "Bi-Weekly Maintenance", 1.10, "1.1x", "FREQ=WEEKLY;INTERVAL=2", "Repeats Bi-Weekly"),
    MONTHLY("Monthly", "Monthly Maintenance", 1.25, "1.25x", "FREQ=MONTHLY", "Repeats Monthly"),
    ONE_TIME("One-Time", "One-Time Standard Clean", 1.35, "1.35x", null, null),
    DEEP("Deep Clean", "First-Time Deep Clean", 1.80, "1.8x", null, null),
    MOVE("Move-In / Out", "Move-In / Move-Out Clean", 2.00, "2.0x", null, null)
}

enum class StoriesOption(
    val storiesCount: Int,
    val title: String,
    val feeLabel: String,
    val fee: Int
) {
    ONE_STORY(1, "1-Story", "$0 buffer", 0),
    TWO_STORY(2, "2-Story", "+$20 buffer", 20),
    THREE_STORY(3, "3-Story / Split", "+$35 buffer", 35)
}

enum class ConditionOption(
    val title: String,
    val shortTitle: String,
    val feeLabel: String,
    val fee: Int
) {
    LIGHT("Light / Well-Maintained", "Light", "+$0", 0),
    MODERATE("Moderate Buildup", "Moderate", "+$25", 25),
    HEAVY("Heavy Buildup / Clutter", "Heavy", "+$55", 55)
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
    WINDOWS("Int. Windows", "Interior Windows", 75),
    BASEBOARDS("Baseboard Wipe", "Baseboard Hand-Wipe", 45),
    PETS("Heavy Pet Hair", "Heavy Pet Hair", 30),
    TRAVEL("Out-of-Area Trip", "Out-of-Area Travel", 20),
    CLIENT_SUPPLIES("Client Supplies", "Use Client Supplies", -15, isCredit = true);

    val formattedPrice: String
        get() = if (amount >= 0) "+$$amount" else "-$${-amount}"
}

/**
 * Simple API-24-compatible local date holder (month is 1..12).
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
    }
}

data class QuoteInput(
    val clientName: String = "",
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

object QuoteCalculator {
    const val MIN_BEDROOMS = 0
    const val MAX_BEDROOMS = 10
    const val MIN_FULL_BATHS = 0
    const val MAX_FULL_BATHS = 10
    const val MIN_HALF_BATHS = 0
    const val MAX_HALF_BATHS = 6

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

        val scaledBase = baseCore * clampedInput.serviceType.multiplier
        val stairFee = clampedInput.stories.fee
        val conditionFee = clampedInput.condition.fee
        val addonsNet = clampedInput.selectedAddons.sumOf { it.amount }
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

        val showOngoingBiweekly = clampedInput.serviceType == ServiceType.DEEP ||
            clampedInput.serviceType == ServiceType.ONE_TIME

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
                        label = "${clampedInput.serviceType.quoteLabel} (${clampedInput.serviceType.multiplierBadge})",
                        detail = "Service scope adjustment",
                        amount = multiplierDelta
                    )
                )
            }
            if (stairFee > 0) {
                add(
                    QuoteBreakdownLine(
                        label = "${clampedInput.stories.title} Buffer",
                        detail = "Stair & multi-level carry",
                        amount = stairFee
                    )
                )
            }
            if (conditionFee > 0) {
                add(
                    QuoteBreakdownLine(
                        label = clampedInput.condition.title,
                        detail = "Extra detail & buildup",
                        amount = conditionFee
                    )
                )
            }
            QuoteAddon.entries.filter { it in clampedInput.selectedAddons }.forEach { addon ->
                add(
                    QuoteBreakdownLine(
                        label = addon.label,
                        detail = if (addon.isCredit) "Supply discount" else "Selected add-on",
                        amount = addon.amount,
                        isCredit = addon.isCredit
                    )
                )
            }
        }

        val clientMessage = buildClientMessage(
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

    private fun buildClientMessage(
        input: QuoteInput,
        total: Int,
        ongoingBiweekly: Int
    ): String {
        val trimmedName = input.clientName.trim()
        val greeting = if (trimmedName.isNotEmpty()) "Hi $trimmedName! " else "Hi! "
        val bathText = when {
            input.halfBaths == 1 -> "${input.fullBaths}.5 bath"
            input.halfBaths > 1 -> "${input.fullBaths} full / ${input.halfBaths} half bath"
            else -> "${input.fullBaths} bath"
        }

        val sb = StringBuilder()
        sb.append(
            "${greeting}Based on a ${input.stories.storiesCount}-story, ${input.bedrooms} bed / $bathText home, " +
                "your estimated flat rate for a ${input.serviceType.quoteLabel} is $$total (all supplies & equipment included)."
        )
        if (input.serviceType == ServiceType.DEEP) {
            sb.append(" After the initial deep clean, ongoing bi-weekly maintenance would be $$ongoingBiweekly/visit.")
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
        // Round duration up to nearest 30 minutes for clean calendar blocking
        val durationMins = ceil((estimatedHours * 60.0) / 30.0).toInt() * 30
        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.MINUTE, durationMins)
        }

        val title = "House Cleaning: $clientName ($$total - ${input.serviceType.quoteLabel})"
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
            add("Service: ${input.serviceType.quoteLabel}")
            add("Quoted Rate: $$total (Est. $hoursDisplay hrs)")
            add("Home Specs: ${input.stories.storiesCount}-Story, ${input.bedrooms} Bed / $bathText")
            if (orderedAddons.isNotEmpty()) {
                add("Add-Ons: ${orderedAddons.joinToString(", ")}")
            }
            if (entryNotes.isNotEmpty()) {
                add("Access / Notes: $entryNotes")
            }
            if (input.serviceType == ServiceType.DEEP) {
                add("Follow-Up Bi-Weekly Rate: $$ongoingBiweekly/visit")
            }
        }
        val description = detailsLines.joinToString("\n")

        val startLabel = formatTime12Hour(startCal.get(Calendar.HOUR_OF_DAY), startCal.get(Calendar.MINUTE))
        val endLabel = formatTime12Hour(endCal.get(Calendar.HOUR_OF_DAY), endCal.get(Calendar.MINUTE))
        val blockHrs = String.format(Locale.US, "%.1f", durationMins / 60.0)
        val timeWindowLabel = "$startLabel – $endLabel ($blockHrs hr block)"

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
