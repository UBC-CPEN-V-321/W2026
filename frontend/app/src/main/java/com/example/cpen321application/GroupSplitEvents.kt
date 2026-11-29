package com.example.cpen321application

internal fun GroupSplitState.installUpdate(update: GroupSplitSession): Boolean {
    if (update.groupId != groupId) return true
    return when (splitUpdateDecision(knownSession(update.id)?.sequence, update.sequence)) {
        SplitUpdateDecision.Ignore -> true
        SplitUpdateDecision.Recover -> false
        SplitUpdateDecision.Apply -> {
            merge(update)
            true
        }
    }
}

internal fun GroupSplitState.drainEvents(): Boolean = bufferedLive.drain(::installUpdate)

internal fun GroupSplitState.buffer(update: GroupSplitSession) = bufferedLive.add(update)

/** A reconnect can deliver later events before the recovery snapshot or an earlier event. */
internal class GroupSplitEventBuffer(private val groupId: String) {
    private val pending = mutableListOf<GroupSplitSession>()

    fun add(update: GroupSplitSession) {
        if (update.groupId == groupId) pending.add(update)
    }

    fun clear() = pending.clear()

    fun isEmpty(): Boolean = pending.isEmpty()

    fun drain(applyUpdate: (GroupSplitSession) -> Boolean): Boolean {
        val ordered = pending.sortedBy { it.sequence }
        clear()
        ordered.filterNotTo(pending, applyUpdate)
        return isEmpty()
    }
}
