package com.example.cpen321application

internal fun GroupSplitState.knownSession(id: String): GroupSplitSession? = listOfNotNull(
    snapshot?.splitSessions?.firstOrNull { it.id == id }, activeSplit?.takeIf { it.id == id },
).maxByOrNull { it.sequence }

internal fun newestSplitSession(known: GroupSplitSession?, incoming: GroupSplitSession): GroupSplitSession =
    if (known != null && !shouldReplaceSplitState(known.sequence, known.status, incoming.sequence, incoming.status)) {
        known
    } else incoming

internal fun GroupSplitSnapshot?.including(groupId: String, latest: GroupSplitSession): GroupSplitSnapshot {
    val sessions = this?.splitSessions.orEmpty()
    val merged = if (sessions.none { it.id == latest.id }) {
        listOf(latest) + sessions
    } else {
        sessions.map { if (it.id == latest.id) latest else it }
    }
    return GroupSplitSnapshot(groupId, merged)
}

internal fun GroupSplitSnapshot.reconcileWith(previous: GroupSplitSnapshot?): GroupSplitSnapshot {
    val known = previous?.splitSessions.orEmpty().associateBy { it.id }
    val merged = splitSessions.map { newestSplitSession(known[it.id], it) }
    val incomingIds = splitSessions.mapTo(mutableSetOf()) { it.id }
    return copy(splitSessions = merged + known.values.filterNot { it.id in incomingIds })
}
