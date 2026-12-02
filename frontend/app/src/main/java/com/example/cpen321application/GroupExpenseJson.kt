package com.example.cpen321application

import org.json.JSONArray
import org.json.JSONObject

/** Reads `GET /api/groups/{groupId}/summary`; amounts in a custom meal use the group currency's decimals. */
internal fun parseGroupSummary(json: JSONObject): GroupExpenseSummary {
    val group = json.getJSONObject("group")
    val digits = Money.digits(group.getString("currency"))
    val members = group.getJSONArray("members")
    val expenses = json.getJSONArray("expenses")
    return GroupExpenseSummary(
        parseExpenseGroup(group),
        List(members.length()) { parseMember(members.getJSONObject(it)) },
        json.getLong("totalCents"), json.getInt("expenseCount"), parseShares(json.getJSONArray("memberShares")),
        List(expenses.length()) { parseBill(expenses.getJSONObject(it), digits) },
    )
}

private fun parseMember(json: JSONObject) =
    GroupMember(json.getString("id"), json.getString("displayName"), json.optString("role", "member"))

private fun parseBill(bill: JSONObject, digits: Int): GroupBill {
    val amountCents = bill.getLong("amountCents")
    return GroupBill(
        bill.getString("id"), bill.getString("description"), amountCents, bill.getString("paidBy"),
        bill.getString("splitMode"), bill.getString("createdAt"), parseShares(bill.getJSONArray("shares")),
        bill.optBoolean("canEdit"), bill.optInt("revision"),
        bill.optLong("subtotalCents", amountCents), bill.optLong("taxCents"), bill.optLong("tipCents"),
        parseMeal(bill.optJSONObject("customCalculation"), digits),
        bill.optJSONObject("personalEntry")?.optJSONObject("input")?.let(LedgerDatabase::inputFromJson),
        bill.optBoolean("importedByMe"), bill.optBoolean("canDelete", bill.optBoolean("canEdit")),
    )
}

private fun parseMeal(json: JSONObject?, digits: Int): MealCalculation? {
    if (json == null) return null
    val members = json.getJSONArray("members")
    // Preserve historical extra-tax bills as saved final shares until explicitly recalculated.
    if ((0 until members.length()).any { Money.parse(members.getJSONObject(it).optString("extraTaxRate", "0"), true) != 0L }) return null
    return MealCalculation(List(members.length()) { index ->
        val member = members.getJSONObject(index)
        val subtotal = Money.parse(member.getString("subtotal"), true, digits)!!
        MealMember(member.getString("userId"), subtotal, member.optString("tipRate", json.optString("tipRate", "0")))
    })
}

private fun parseShares(items: JSONArray) = List(items.length()) { parseShare(items.getJSONObject(it)) }

private fun parseShare(share: JSONObject) = BillShare(
    share.getString("userId"), share.getLong("amountCents"),
    share.optLongOrNull("percentageBasisPoints")?.toInt(), share.optLongOrNull("adjustmentCents"),
)

// A missing key and an explicit JSON null both mean the share has no such value.
private fun JSONObject.optLongOrNull(key: String): Long? = if (isNull(key)) null else getLong(key)
