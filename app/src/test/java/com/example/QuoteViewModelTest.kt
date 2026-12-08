package com.example

import com.example.data.InMemorySavedClientRepository
import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.ScheduleDate
import com.example.model.ServiceType
import com.example.model.StoriesOption
import com.example.viewmodel.AppTab
import com.example.viewmodel.QuoteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuoteViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun roomSteppersClampWithinValidBounds() {
        val vm = QuoteViewModel(InMemorySavedClientRepository())
        repeat(15) { vm.adjustBedrooms(1) }
        assertEquals(10, vm.uiState.value.input.bedrooms)
        repeat(15) { vm.adjustBedrooms(-1) }
        assertEquals(0, vm.uiState.value.input.bedrooms)

        repeat(15) { vm.adjustHalfBaths(1) }
        assertEquals(10, vm.uiState.value.input.halfBaths)
        repeat(15) { vm.adjustHalfBaths(-1) }
        assertEquals(0, vm.uiState.value.input.halfBaths)
    }

    @Test
    fun saveLoadAndDeleteSavedClientRoundTripsState() = runTest {
        val repo = InMemorySavedClientRepository()
        val vm = QuoteViewModel(repo)

        vm.updateClientName("Elena R.")
        vm.updateClientPhone("775-555-8821")
        vm.selectServiceType(ServiceType.WALKTHROUGH)
        vm.updateJobAddress("400 Sierra Vista Dr")
        vm.updateEntryNotes("Ring doorbell twice")
        vm.saveCurrentJob()
        advanceUntilIdle()

        val savedList = repo.savedClients.first()
        assertEquals(1, savedList.size)
        val saved = savedList.first()
        assertEquals("Elena R.", saved.clientName)
        assertTrue(saved.isWalkthrough)

        vm.resetForm()
        assertEquals("", vm.uiState.value.input.clientName)
        assertEquals(ServiceType.BIWEEKLY, vm.uiState.value.input.serviceType)

        vm.selectTab(AppTab.SAVED)
        vm.loadSavedClient(saved)
        assertEquals(AppTab.QUOTE, vm.uiState.value.selectedTab)
        assertEquals("Elena R.", vm.uiState.value.input.clientName)
        assertEquals("775-555-8821", vm.uiState.value.input.clientPhone)
        assertEquals(ServiceType.WALKTHROUGH, vm.uiState.value.input.serviceType)

        vm.deleteSavedClient(saved.id)
        advanceUntilIdle()
        assertTrue(repo.savedClients.first().isEmpty())
    }

    @Test
    fun checklistAndResetWorkAsExpected() {
        val vm = QuoteViewModel(InMemorySavedClientRepository())
        vm.toggleChecklistQuestion(0)
        vm.toggleChecklistQuestion(3)
        assertEquals(setOf(0, 3), vm.uiState.value.checkedQuestions)
        vm.toggleChecklistQuestion(0)
        assertEquals(setOf(3), vm.uiState.value.checkedQuestions)
        vm.resetChecklist()
        assertTrue(vm.uiState.value.checkedQuestions.isEmpty())

        vm.updateClientName("Jordan K.")
        vm.selectServiceType(ServiceType.MOVE)
        vm.selectStories(StoriesOption.ONE_STORY)
        vm.selectCondition(ConditionOption.HEAVY)
        vm.toggleAddon(QuoteAddon.OVEN)
        vm.updateJobDate(ScheduleDate(2027, 1, 20))
        vm.updateStartTime(14, 15)
        vm.resetForm()

        val resetState = vm.uiState.value
        assertEquals("", resetState.input.clientName)
        assertEquals(ServiceType.BIWEEKLY, resetState.input.serviceType)
        assertEquals(2, resetState.input.stories.storiesCount)
        assertEquals(ConditionOption.LIGHT, resetState.input.condition)
        assertFalse(resetState.showBreakdownSheet)
        assertEquals(195, resetState.result.total)
    }
}
