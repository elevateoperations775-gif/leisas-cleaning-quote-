package com.example

import com.example.model.ConditionOption
import com.example.model.QuoteAddon
import com.example.model.ScheduleDate
import com.example.model.ServiceType
import com.example.model.StoriesOption
import com.example.viewmodel.QuoteViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteViewModelTest {

    @Test
    fun roomSteppersClampWithinValidBounds() {
        val vm = QuoteViewModel()
        repeat(15) { vm.adjustBedrooms(1) }
        assertEquals(10, vm.uiState.value.input.bedrooms)
        repeat(15) { vm.adjustBedrooms(-1) }
        assertEquals(0, vm.uiState.value.input.bedrooms)

        repeat(10) { vm.adjustHalfBaths(1) }
        assertEquals(6, vm.uiState.value.input.halfBaths)
        repeat(10) { vm.adjustHalfBaths(-1) }
        assertEquals(0, vm.uiState.value.input.halfBaths)
    }

    @Test
    fun resetRestoresAllDefaultsIncludingScheduleFields() {
        val vm = QuoteViewModel()
        vm.updateClientName("Jordan K.")
        vm.selectServiceType(ServiceType.MOVE)
        vm.selectStories(StoriesOption.THREE_STORY)
        vm.selectCondition(ConditionOption.HEAVY)
        vm.toggleAddon(QuoteAddon.OVEN)
        vm.toggleAddon(QuoteAddon.WINDOWS)
        vm.updateJobDate(ScheduleDate(2027, 1, 20))
        vm.updateStartTime(14, 15)
        vm.updateJobAddress("900 Pine Ave")
        vm.updateEntryNotes("Side door code 9911")
        vm.openBreakdownSheet()

        assertTrue(vm.uiState.value.showBreakdownSheet)
        assertTrue(vm.uiState.value.result.total > 195)

        vm.resetForm()

        val resetState = vm.uiState.value
        assertEquals("", resetState.input.clientName)
        assertEquals(ServiceType.BIWEEKLY, resetState.input.serviceType)
        assertEquals(3, resetState.input.bedrooms)
        assertEquals(2, resetState.input.fullBaths)
        assertEquals(0, resetState.input.halfBaths)
        assertEquals(StoriesOption.TWO_STORY, resetState.input.stories)
        assertEquals(ConditionOption.LIGHT, resetState.input.condition)
        assertTrue(resetState.input.selectedAddons.isEmpty())
        assertEquals(9, resetState.input.startHour)
        assertEquals(0, resetState.input.startMinute)
        assertEquals("", resetState.input.jobAddress)
        assertEquals("", resetState.input.entryNotes)
        assertFalse(resetState.showBreakdownSheet)
        assertEquals(195, resetState.result.total)
    }
}
