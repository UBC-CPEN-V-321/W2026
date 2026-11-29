package com.example.cpen321application

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
internal fun SplitSessionContent(
    split: GroupSplitSession,
    members: List<GroupMember>,
    currentUserId: String,
    isOwner: Boolean,
    enabled: Boolean,
    onClaim: (SplitItemUnit, String) -> Unit,
    onFinalize: () -> Unit,
) {
    val memberName = members.associate { it.id to it.displayName }.withDefault { t("group member") }
    val claimedCents = split.units.filter { it.ownerId != null }.sumOf { it.amountCents }
    val unclaimedCents = split.units.filter { it.ownerId == null }.sumOf { it.amountCents }
    SplitTotals(split, memberName.getValue(split.paidBy), claimedCents, unclaimedCents)
    split.units.forEach { unit -> SplitUnitRow(split, unit, memberName, currentUserId, enabled, onClaim) }
    MemberAllocations(split, members)
    if (split.status == "finalized") {
        Text(t("Finalized · saved to group expenses"), color = MaterialTheme.colorScheme.primary)
    } else if (isOwner) {
        FinalizeControls(split, enabled, claimedCents, unclaimedCents, onFinalize)
    }
}

@Composable
private fun SplitTotals(split: GroupSplitSession, payer: String, claimedCents: Long, unclaimedCents: Long) {
    val currency = split.currency
    Text(split.description, style = MaterialTheme.typography.titleLarge)
    Text(tf("Paid by %1\$s · %2\$s", payer, Money.display(split.amountCents, currency)))
    Text(tf("Assigned %1\$s · Unassigned %2\$s", Money.display(claimedCents, currency),
        Money.display(unclaimedCents, currency)))
    Text(tf("%1\$d / %2\$d units claimed", split.units.count { it.ownerId != null }, split.units.size),
        style = MaterialTheme.typography.bodyMedium)
    if (split.taxCents + split.tipCents > 0) {
        Text(tf("Subtotal %1\$s · Tax %2\$s · Tip %3\$s", Money.display(split.subtotalCents, currency),
            Money.display(split.taxCents, currency), Money.display(split.tipCents, currency)))
        Text(t("Tax and tip are shared in proportion to the items each person claims."),
            style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SplitUnitRow(
    split: GroupSplitSession, unit: SplitItemUnit, memberName: Map<String, String>, currentUserId: String,
    enabled: Boolean, onClaim: (SplitItemUnit, String) -> Unit,
) {
    val claimedBy = unit.ownerId?.let { tf("Claimed by %1\$s", memberName.getValue(it)) } ?: t("Unassigned")
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
            Text(unit.description, fontWeight = FontWeight.Medium)
            Text(Money.display(unit.amountCents, split.currency), style = MaterialTheme.typography.bodySmall)
            Text(claimedBy, style = MaterialTheme.typography.bodySmall)
        }
        when {
            split.status != "open" -> Text(t(split.status))
            unit.ownerId == currentUserId -> BarButton(onClick = { onClaim(unit, "unclaim") }, enabled = enabled) {
                Text(t("Release"))
            }
            unit.ownerId == null -> PrimaryBarButton(onClick = { onClaim(unit, "claim") }, enabled = enabled) {
                Text(t("Claim"))
            }
            else -> Text(t("Taken"))
        }
    }
}

@Composable
private fun MemberAllocations(split: GroupSplitSession, members: List<GroupMember>) {
    val shares = splitAllocations(split)
    Text(t("Member allocations"), style = MaterialTheme.typography.titleMedium)
    members.forEach { member ->
        Text("${member.displayName}: ${Money.display(shares.getOrDefault(member.id, 0L), split.currency)}")
    }
}

// The owner can finalize once every unit is claimed and the claims add up to the receipt's subtotal.
@Composable
private fun FinalizeControls(
    split: GroupSplitSession, enabled: Boolean, claimedCents: Long, unclaimedCents: Long, onFinalize: () -> Unit,
) {
    val canFinalize = listOf(enabled, split.status == "open", unclaimedCents == 0L, claimedCents == split.subtotalCents)
        .all { it }
    PrimaryBarButton(onClick = onFinalize, enabled = canFinalize, modifier = Modifier.fillMaxWidth()) {
        Text(t("Finalize split"))
    }
    if (unclaimedCents > 0) Text(t("Assign every unit before finalizing."), style = MaterialTheme.typography.bodyMedium)
}
