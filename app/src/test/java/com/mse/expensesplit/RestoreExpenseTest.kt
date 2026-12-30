package com.mse.expensesplit

import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.Member
import com.mse.expensesplit.data.RemovedExpense
import com.mse.expensesplit.data.restore
import org.junit.Assert.assertEquals
import org.junit.Test

class RestoreExpenseTest {
    private val sara = Member(name = "Sara")
    private val taxi = Expense(title = "Taxi", amount = 90_000, paidById = sara.id, participantIds = listOf(sara.id))
    private val dinner = taxi.copy(id = "meal", title = "Dinner", amount = 60_000)
    private val tea = taxi.copy(id = "tea", title = "Tea", amount = 5_000)
    private val trip = Group("trip", "Trip", listOf(sara), listOf(taxi, tea))
    private val removed = RemovedExpense(trip.id, dinner, 1)

    @Test
    fun undo_restoresOriginalPositionAndDoesNotDuplicateTheExpense() {
        val restored = trip.restore(removed)
        assertEquals(listOf(taxi, dinner, tea), restored.expenses)
        assertEquals(155_000L, restored.expenses.sumOf { it.amount })
        assertEquals(restored, restored.restore(removed))
        assertEquals(listOf(taxi, tea), trip.expenses)
    }

    @Test
    fun undo_worksAfterRemovingLastExpenseAndNeverCrossesGroups() {
        val empty = trip.copy(expenses = emptyList())
        assertEquals(listOf(dinner), empty.restore(removed.copy(index = 0)).expenses)
        assertEquals(trip, trip.restore(removed.copy(groupId = "other")))
    }
}
