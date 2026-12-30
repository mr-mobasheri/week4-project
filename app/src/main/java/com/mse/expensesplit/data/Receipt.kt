package com.mse.expensesplit.data

fun Group.findExpenses(query: String): List<Expense> {
    val term = query.trim()
    return if (term.isEmpty()) expenses else expenses.filter { it.title.contains(term, ignoreCase = true) }
}
