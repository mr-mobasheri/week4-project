package com.mse.expensesplit.data

fun Group.findExpenses(query: String): List<Expense> {
    val term = query.trim()
    return if (term.isEmpty()) expenses else expenses.filter { it.title.contains(term, ignoreCase = true) }
}

data class MemberSpending(val member: Member, val paid: Long, val share: Long)

fun Group.spendingByMember(): List<MemberSpending> {
    val payments = expenses.groupingBy { it.paidById }.fold(0L) { total, expense -> total + expense.amount }
    return SettlementCalculator.calculateBalances(members, expenses).map { balance ->
        val paid = payments[balance.member.id] ?: 0L
        MemberSpending(balance.member, paid, paid - balance.net)
    }
}

data class RemovedExpense(val groupId: String, val expense: Expense, val index: Int)

fun Group.restore(removed: RemovedExpense): Group {
    if (id != removed.groupId || expenses.any { it.id == removed.expense.id }) return this
    val updated = expenses.toMutableList()
    updated.add(removed.index.coerceIn(0, updated.size), removed.expense)
    return copy(expenses = updated)
}
