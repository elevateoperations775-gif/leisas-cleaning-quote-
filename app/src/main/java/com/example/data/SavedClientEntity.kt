package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.QuoteInput
import com.example.model.QuoteResult
import com.example.model.ScheduleDate
import com.example.model.ServiceType
import com.example.model.StoriesOption

@Entity(tableName = "saved_clients")
data class SavedClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val clientName: String,
    val clientPhone: String,
    val serviceTypeName: String,
    val serviceLabel: String,
    val isWalkthrough: Boolean,
    val bedrooms: Int,
    val fullBaths: Int,
    val halfBaths: Int,
    val storiesCount: Int,
    val conditionName: String,
    val addonsCsv: String,
    val jobDateIso: String,
    val startHour: Int,
    val startMinute: Int,
    val jobAddress: String,
    val entryNotes: String,
    val quotedTotal: Int,
    val estimatedHours: Double,
    val savedAtMillis: Long = System.currentTimeMillis()
) {
    fun toQuoteInput(): QuoteInput = QuoteInput(
        clientName = clientName,
        clientPhone = clientPhone,
        serviceType = ServiceType.fromNameSafe(serviceTypeName),
        bedrooms = bedrooms,
        fullBaths = fullBaths,
        halfBaths = halfBaths,
        stories = StoriesOption.fromCountSafe(storiesCount),
        condition = ConditionOption.fromNameSafe(conditionName),
        selectedAddons = QuoteAddon.fromCsv(addonsCsv),
        jobDate = ScheduleDate.fromIsoString(jobDateIso),
        startHour = startHour,
        startMinute = startMinute,
        jobAddress = jobAddress,
        entryNotes = entryNotes
    )

    companion object {
        fun fromInputAndResult(
            input: QuoteInput,
            result: QuoteResult,
            savedAtMillis: Long = System.currentTimeMillis()
        ): SavedClientEntity = SavedClientEntity(
            clientName = input.clientName.trim().ifEmpty { "Unnamed Client" },
            clientPhone = input.clientPhone.trim(),
            serviceTypeName = input.serviceType.name,
            serviceLabel = input.serviceType.quoteLabel,
            isWalkthrough = result.isWalkthrough,
            bedrooms = input.bedrooms,
            fullBaths = input.fullBaths,
            halfBaths = input.halfBaths,
            storiesCount = input.stories.storiesCount,
            conditionName = input.condition.name,
            addonsCsv = input.selectedAddons.joinToString(",") { it.name },
            jobDateIso = input.jobDate.toIsoString(),
            startHour = input.startHour,
            startMinute = input.startMinute,
            jobAddress = input.jobAddress.trim(),
            entryNotes = input.entryNotes.trim(),
            quotedTotal = result.total,
            estimatedHours = result.estimatedHours,
            savedAtMillis = savedAtMillis
        )
    }
}
