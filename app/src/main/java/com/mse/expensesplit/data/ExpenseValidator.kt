package com.mse.expensesplit.data

data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
)

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: List<String>,
        members: List<Member>
    ): ExpenseErrors {
        val memberIds = members.mapTo(HashSet()) { it.id }
        val titleError = if (title.isBlank()) "Enter a title" else null
        val amount = amountText.toLongOrNull()
        val amountError = if (amount == null || amount <= 0) "Enter a positive whole amount" else null
        val payerError = if (payerId == null || payerId !in memberIds) "Select a payer" else null
        val validParticipants = participantIds.filter { it in memberIds }
        val participantsError = if (validParticipants.isEmpty()) "Select at least one participant" else null
        return ExpenseErrors(
            title = titleError,
            amount = amountError,
            payer = payerError,
            participants = participantsError
        )
    }
}
