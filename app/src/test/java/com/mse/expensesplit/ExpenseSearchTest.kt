package com.mse.expensesplit

import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.Member
import com.mse.expensesplit.data.findExpenses
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseSearchTest {
    private val ali = Member(name = "Ali")
    private val taxi = Expense(title = "Taxi home", amount = 90_000, paidById = ali.id, participantIds = listOf(ali.id))
    private val dinner = taxi.copy(id = "meal", title = "Dinner")
    private val trip = Group("trip", "Trip", listOf(ali), listOf(taxi, dinner))

    @Test
    fun search_matchesPartOfTitleIgnoringCaseAndSurroundingSpaces() {
        assertEquals(listOf(taxi), trip.findExpenses("  aXI "))
        assertTrue(trip.findExpenses("Coffee").isEmpty())
        assertEquals(listOf(taxi, dinner), trip.expenses)
    }

    @Test
    fun blankSearch_showsAllInOriginalOrder() {
        assertEquals(trip.expenses, trip.findExpenses("  "))
    }
}
