package com.mse.expensesplit.data

fun Group.findExpenses(query: String): List<Expense> {
    val term = query.trim()
    return if (term.isEmpty()) expenses else expenses.filter { it.title.contains(term, ignoreCase = true) }
}

data class MemberSpending(val member: Member, val paid: Long, val share: Long)

fun Group.spendingByMember(): List<MemberSpending> = emptyList()
