package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.QuoteCalculator
import com.example.model.QuoteInput
import com.example.model.QuoteResult
import com.example.model.ScheduleDate
import com.example.model.ServiceType
import com.example.model.StoriesOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QuoteUiState(
    val input: QuoteInput = QuoteInput(),
    val result: QuoteResult = QuoteCalculator.calculate(QuoteInput()),
    val showBreakdownSheet: Boolean = false
)

class QuoteViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(QuoteUiState())
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()

    fun updateClientName(name: String) {
        updateInput { it.copy(clientName = name) }
    }

    fun selectServiceType(serviceType: ServiceType) {
        updateInput { it.copy(serviceType = serviceType) }
    }

    fun adjustBedrooms(delta: Int) {
        updateInput {
            val next = (it.bedrooms + delta).coerceIn(
                QuoteCalculator.MIN_BEDROOMS,
                QuoteCalculator.MAX_BEDROOMS
            )
            it.copy(bedrooms = next)
        }
    }

    fun adjustFullBaths(delta: Int) {
        updateInput {
            val next = (it.fullBaths + delta).coerceIn(
                QuoteCalculator.MIN_FULL_BATHS,
                QuoteCalculator.MAX_FULL_BATHS
            )
            it.copy(fullBaths = next)
        }
    }

    fun adjustHalfBaths(delta: Int) {
        updateInput {
            val next = (it.halfBaths + delta).coerceIn(
                QuoteCalculator.MIN_HALF_BATHS,
                QuoteCalculator.MAX_HALF_BATHS
            )
            it.copy(halfBaths = next)
        }
    }

    fun selectStories(stories: StoriesOption) {
        updateInput { it.copy(stories = stories) }
    }

    fun selectCondition(condition: ConditionOption) {
        updateInput { it.copy(condition = condition) }
    }

    fun toggleAddon(addon: QuoteAddon) {
        updateInput { current ->
            val updated = if (addon in current.selectedAddons) {
                current.selectedAddons - addon
            } else {
                current.selectedAddons + addon
            }
            current.copy(selectedAddons = updated)
        }
    }

    fun updateJobDate(date: ScheduleDate) {
        updateInput { it.copy(jobDate = date) }
    }

    fun updateStartTime(hour: Int, minute: Int) {
        updateInput {
            it.copy(
                startHour = hour.coerceIn(0, 23),
                startMinute = minute.coerceIn(0, 59)
            )
        }
    }

    fun updateJobAddress(address: String) {
        updateInput { it.copy(jobAddress = address) }
    }

    fun updateEntryNotes(notes: String) {
        updateInput { it.copy(entryNotes = notes) }
    }

    fun openBreakdownSheet() {
        _uiState.update { it.copy(showBreakdownSheet = true) }
    }

    fun closeBreakdownSheet() {
        _uiState.update { it.copy(showBreakdownSheet = false) }
    }

    fun resetForm() {
        val defaultInput = QuoteInput(jobDate = ScheduleDate.tomorrow())
        _uiState.value = QuoteUiState(
            input = defaultInput,
            result = QuoteCalculator.calculate(defaultInput),
            showBreakdownSheet = false
        )
    }

    private fun updateInput(transform: (QuoteInput) -> QuoteInput) {
        _uiState.update { current ->
            val nextInput = transform(current.input)
            current.copy(
                input = nextInput,
                result = QuoteCalculator.calculate(nextInput)
            )
        }
    }
}
