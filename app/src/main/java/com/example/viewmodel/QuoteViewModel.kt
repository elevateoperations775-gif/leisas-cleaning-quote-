package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.InMemorySavedClientRepository
import com.example.data.SavedClientEntity
import com.example.data.SavedClientRepository
import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.QuoteCalculator
import com.example.model.QuoteInput
import com.example.model.QuoteResult
import com.example.model.ScheduleDate
import com.example.model.ServiceType
import com.example.model.StoriesOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    QUOTE,
    SAVED,
    CHECKLIST
}

data class QuoteUiState(
    val input: QuoteInput = QuoteInput(),
    val result: QuoteResult = QuoteCalculator.calculate(QuoteInput()),
    val selectedTab: AppTab = AppTab.QUOTE,
    val checkedQuestions: Set<Int> = emptySet(),
    val showBreakdownSheet: Boolean = false,
    val showHelpDialog: Boolean = false
)

class QuoteViewModel(
    private val repository: SavedClientRepository = InMemorySavedClientRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuoteUiState())
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()

    val savedClients: StateFlow<List<SavedClientEntity>> = repository.savedClients
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openHelpDialog() {
        _uiState.update { it.copy(showHelpDialog = true) }
    }

    fun closeHelpDialog() {
        _uiState.update { it.copy(showHelpDialog = false) }
    }

    fun updateClientName(name: String) {
        updateInput { it.copy(clientName = name) }
    }

    fun updateClientPhone(phone: String) {
        updateInput { it.copy(clientPhone = phone) }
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

    fun saveCurrentJob() {
        val current = _uiState.value
        val entity = SavedClientEntity.fromInputAndResult(
            input = current.input,
            result = current.result
        )
        viewModelScope.launch {
            repository.saveClient(entity)
        }
    }

    fun loadSavedClient(entity: SavedClientEntity) {
        val loadedInput = entity.toQuoteInput()
        _uiState.update { current ->
            current.copy(
                input = loadedInput,
                result = QuoteCalculator.calculate(loadedInput),
                selectedTab = AppTab.QUOTE,
                showBreakdownSheet = false
            )
        }
    }

    fun deleteSavedClient(id: Long) {
        viewModelScope.launch {
            repository.deleteClient(id)
        }
    }

    fun toggleChecklistQuestion(index: Int) {
        _uiState.update { current ->
            val updated = if (index in current.checkedQuestions) {
                current.checkedQuestions - index
            } else {
                current.checkedQuestions + index
            }
            current.copy(checkedQuestions = updated)
        }
    }

    fun resetChecklist() {
        _uiState.update { it.copy(checkedQuestions = emptySet()) }
    }

    fun resetForm() {
        val defaultInput = QuoteInput(jobDate = ScheduleDate.tomorrow())
        _uiState.update { current ->
            current.copy(
                input = defaultInput,
                result = QuoteCalculator.calculate(defaultInput),
                showBreakdownSheet = false
            )
        }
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

    companion object {
        fun provideFactory(repository: SavedClientRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    QuoteViewModel(repository)
                }
            }
    }
}
