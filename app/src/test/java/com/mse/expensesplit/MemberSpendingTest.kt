package com.mse.expensesplit

import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.Member
import com.mse.expensesplit.data.MemberSpending
import com.mse.expensesplit.data.spendingByMember
import org.junit.Assert.assertEquals
import org.junit.Test

class MemberSpendingTest {
    private val sara = Member(name = "Sara")
    private val ali = Member(name = "Ali")
    private val nima = Member(name = "Nima")
    private val members = listOf(sara, ali, nima)
    private val trip = Group("trip", "Trip", members, emptyList())

    @Test
    fun spending_separatesPaymentsFromSharesAndIncludesNonPayers() {
        val ids = members.map { it.id }
        val expenses = listOf(
            Expense(title = "Taxi", amount = 90_000, paidById = sara.id, participantIds = ids),
            Expense(title = "Dinner", amount = 60_000, paidById = ali.id, participantIds = ids),
            Expense(title = "Tea", amount = 5, paidById = sara.id, participantIds = listOf(ali.id, nima.id))
        )
        assertEquals(
            listOf(MemberSpending(sara, 90_005, 50_000), MemberSpending(ali, 60_000, 50_003),
                MemberSpending(nima, 0, 50_002)),
            trip.copy(expenses = expenses).spendingByMember()
        )
    }

    @Test
    fun noExpenses_returnsZerosInMemberOrder() {
        assertEquals(members.map { MemberSpending(it, 0, 0) }, trip.spendingByMember())
    }
}
