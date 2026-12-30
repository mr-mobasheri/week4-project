package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IncompleteExpenseTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun saveIncompleteExpense_showsAllErrorsAndLeavesReceiptEmpty() {
        val id = GroupStore.createGroup("Trip").id
        listOf("Sara", "Ali", "Nima").forEach { GroupStore.addMember(id, it) }
        rule.setContent { ExpenseSplitTheme { GroupScreen(id) } }

        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        mapOf(
            "titleError" to "Enter a title.",
            "amountError" to "Enter an amount.",
            "payerError" to "Choose who paid.",
            "participantsError" to "Choose at least one participant.",
            "receiptEmpty" to "No expenses yet."
        ).forEach { (tag, message) ->
            rule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().assertTextEquals(message)
        }
        rule.onNodeWithTag("receiptRow").assertDoesNotExist()
        rule.onNodeWithTag("receiptTotal").assertDoesNotExist()
        rule.runOnIdle { assertTrue(GroupStore.groupById(id)!!.expenses.isEmpty()) }
    }
}
