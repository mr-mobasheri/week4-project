package com.mse.expensesplit

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReceiptActionsTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun search_preservesGroupTotalsAndUndoRestoresTransfers() {
        val id = GroupStore.createGroup("Trip").id
        val members = listOf("Sara", "Ali", "Nima").map { GroupStore.addMember(id, it).id }
        val taxi = Expense(title = "Taxi", amount = 90_000, paidById = members.first(), participantIds = members)
        val dinner = Expense(title = "Dinner", amount = 60_000, paidById = members[1], participantIds = members)
        GroupStore.addExpense(id, taxi)
        GroupStore.addExpense(id, dinner)
        rule.setContent { ExpenseSplitTheme { GroupScreen(id) } }

        rule.onNodeWithTag("receiptSearch").performScrollTo().performTextInput("DIN")
        rule.onAllNodesWithTag("receiptRow").assertCountEquals(1)
        rule.onNodeWithTag("searchSummary").assertTextEquals("1 of 2 expenses · 60,000 tomans")
        rule.onNodeWithTag("receiptTotal").assertTextEquals("Group total: 150,000 tomans")
        rule.onNodeWithText("Clear search").performScrollTo().performClick()
        rule.onAllNodesWithTag("receiptRow").assertCountEquals(2)
        rule.onNodeWithTag("toggleSpending").performScrollTo().performClick()
        rule.onNodeWithText("Paid 60,000 tomans · Share 50,000 tomans").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("remove_${dinner.id}").performScrollTo().performClick()
        rule.onNodeWithTag("receiptTotal").assertTextEquals("Total: 90,000 tomans")
        rule.onNodeWithText("Ali pays Sara 30,000 tomans").assertExists()
        rule.onNodeWithTag("undoRemoval").performScrollTo().performClick()
        rule.onNodeWithTag("receiptTotal").assertTextEquals("Total: 150,000 tomans")
        rule.onNodeWithText("Nima pays Sara 40,000 tomans").assertExists()
        rule.onNodeWithText("Nima pays Ali 10,000 tomans").assertExists()
    }
}
