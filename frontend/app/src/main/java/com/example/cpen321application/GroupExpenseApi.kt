package com.example.cpen321application

import org.json.JSONArray
import org.json.JSONObject

internal data class ExpenseGroup(val id: String, val name: String, val currency: String,
    val description: String = "", val ownerId: String = "", val memberCount: Int = 0)
internal data class GroupMember(val id: String, val displayName: String, val role: String = "member")
internal data class GroupBill(
    val id: String, val description: String, val amountCents: Long, val paidBy: String,
    val splitMode: String, val createdAt: String, val shares: List<BillShare>,
    val canEdit: Boolean = false, val revision: Int = 0,
    val subtotalCents: Long = amountCents, val taxCents: Long = 0, val tipCents: Long = 0,
    val customCalculation: MealCalculation? = null,
    val personalInput: LedgerInput? = null,
    val importedByMe: Boolean = false,
)
internal data class GroupExpenseSummary(
    val group: ExpenseGroup, val members: List<GroupMember>, val totalCents: Long,
    val expenseCount: Int, val memberShares: List<BillShare>, val expenses: List<GroupBill>,
)
internal data class BillAmounts(val totalCents: Long, val subtotalCents: Long = totalCents,
    val taxCents: Long = 0, val tipCents: Long = 0)
internal data class BillSubmission(val description: String, val paidBy: String, val splitMode: String,
    val shares: List<BillShare>, val amounts: BillAmounts, val meal: MealCalculation? = null,
    /** Decimal places of the group currency: 0 for JPY and KRW. */
    val digits: Int = 2)

internal interface GroupExpenseReader {
    fun groups(token: String): List<ExpenseGroup>
    fun summary(token: String, groupId: String): GroupExpenseSummary
    fun openSplits(token: String, groupId: String): List<GroupSplitSession> = emptyList()
}

internal object GroupExpenseApi : GroupExpenseReader {
    override fun groups(token: String): List<ExpenseGroup> {
        val items = AccountApi.request("GET", "/api/groups", token = token).getJSONArray("groups")
        return List(items.length()) { parseExpenseGroup(items.getJSONObject(it)) }
    }

    override fun summary(token: String, groupId: String): GroupExpenseSummary {
        return parseGroupSummary(AccountApi.request("GET", "/api/groups/$groupId/summary", token = token))
    }

    override fun openSplits(token: String, groupId: String): List<GroupSplitSession> =
        GroupLiveSplitApi.snapshot(token, groupId).splitSessions.filter { it.status != "finalized" }

    fun addBill(token: String, groupId: String, input: BillSubmission, requestId: String) {
        val body = billBody(input).put("requestId", requestId)
        AccountApi.request("POST", "/api/groups/$groupId/expenses", body, token)
    }

    fun updateDescription(token: String, groupId: String, billId: String, description: String, revision: Int) {
        val body = JSONObject().put("description", description).put("revision", revision)
        AccountApi.request("PUT", "/api/groups/$groupId/expenses/$billId", body, token)
    }

    fun updateBill(token: String, groupId: String, billId: String, input: BillSubmission, revision: Int) {
        val body = billBody(input).put("revision", revision)
        AccountApi.request("PUT", "/api/groups/$groupId/expenses/$billId", body, token)
    }

    /** Only the creator or group owner may delete; a stale [revision] or a split-session expense returns 409. */
    fun deleteBill(token: String, groupId: String, billId: String, revision: Int) {
        AccountApi.request("DELETE", "/api/groups/$groupId/expenses/$billId?revision=$revision", token = token)
    }

    private fun billBody(input: BillSubmission): JSONObject {
        val amounts = input.amounts
        return JSONObject().put("description", input.description)
            .put("amount", Money.format(amounts.totalCents, input.digits))
            .put("customCalculation", input.meal?.toJson(input.digits) ?: JSONObject.NULL)
            .put("subtotal", Money.format(amounts.subtotalCents, input.digits))
            .put("tax", Money.format(amounts.taxCents, input.digits))
            .put("tip", Money.format(amounts.tipCents, input.digits))
            .put("paidBy", input.paidBy).put("splitMode", input.splitMode)
            .put("shares", JSONArray(input.shares.map { shareJson(it, input) }))
    }

    // Each mode sends only what the server recomputes the share from.
    private fun shareJson(share: BillShare, input: BillSubmission): JSONObject {
        val item = JSONObject().put("userId", share.userId)
        return when (input.splitMode) {
            "percentage" -> item.put("percentage", Money.format(requireNotNull(share.percentageBasisPoints).toLong()))
            "adjusted" -> {
                val adjustment = adjustmentText(requireNotNull(share.adjustmentCents), input.digits)
                item.put("adjustment", adjustment.ifEmpty { "0" })
            }
            else -> item.put("amount", Money.format(share.amountCents, input.digits))
        }
    }
}

private fun MealCalculation.toJson(digits: Int): JSONObject {
    val people = members.map {
        JSONObject().put("userId", it.userId).put("subtotal", Money.format(it.subtotalCents, digits))
            .put("extraTaxRate", it.extraTaxRate)
    }
    return JSONObject().put("tipRate", tipRate).put("members", JSONArray(people))
}
