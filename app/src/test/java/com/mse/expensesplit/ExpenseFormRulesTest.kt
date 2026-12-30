package com.mse.expensesplit

import com.mse.expensesplit.data.ExpenseErrors
import com.mse.expensesplit.data.ExpenseValidator
import com.mse.expensesplit.data.Member
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExpenseFormRulesTest {
    private val sara = Member("sara", "Sara")

    private fun validate(
        title: String = "Taxi",
        amount: String = "90000",
        payer: String? = sara.id,
        sharedBy: List<String> = listOf(sara.id)
    ) = ExpenseValidator.validate(title, amount, payer, sharedBy, listOf(sara))

    @Test
    fun incompleteExpense_returnsEachFieldError() {
        val errors = validate("  ", "", null, emptyList())
        assertNotNull(errors.title)
        assertNotNull(errors.amount)
        assertNotNull(errors.payer)
        assertNotNull(errors.participants)
    }

    @Test
    fun unknownPayerAndParticipants_areRejected() {
        assertNotNull(validate(payer = "other").payer)
        assertNotNull(validate(sharedBy = listOf("other")).participants)
        assertNotNull(validate(sharedBy = listOf(sara.id, "other")).participants)
    }

    @Test
    fun amount_mustBePositiveWholeTomansWithinLongRange() {
        listOf("-1", "1.5", "9223372036854775808", "+2").forEach {
            assertNotNull(it, validate(amount = it).amount)
        }
        assertEquals(ExpenseErrors(), validate(amount = Long.MAX_VALUE.toString()))
        assertEquals(ExpenseErrors(), validate())
    }
}
